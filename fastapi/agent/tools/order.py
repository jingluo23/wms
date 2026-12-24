"""
单据工具 (单据管理专家 order_agent 专用, 4个查询 + 2个代建草稿)
"""
# 标准库: json序列化 / 日期时间计算 / 高精度小数
import json  # 把查询到的结果序列化为中文的json文本(大模型读结构化文本时最稳的)
from datetime import datetime, timedelta
from decimal import Decimal, InvalidOperation  # 单价精确解析(12,2) / 捕获非法数字输入

# langchain中的工具装饰器 / 查询构件
from langchain_core.tools import tool  # @tool装饰器: 把普通函数注册为大模型的可以调用的工具(函数名=工具名, docstring=工具描述)
from sqlalchemy import and_, func, or_, select  # and_/or_ 组合条件 / select 构建查询语句 / func 聚合与单号取最大值
from sqlalchemy.orm import aliased

# 项目内: 数据库会话与相关业务实体
from core.database import SessionLocal  # session工厂: 工具内自建会话查询, with结束后会自动关闭
from models.wms import (  # 单据域 13 张表 + 库存域 4 张表的 ORM 映射
    Area, Customer, Goods, Inventory, Location, StockAdjust, StockCheck, StockCheckItem,
    StockFreeze, StockIn, StockInItem, StockMove, StockOut, StockOutItem, Supplier, Warehouse,
)

# 入库类型中文映射
IN_TYPE_LABELS = {
    1: "采购入库",
    2: "销售退货入库",
    3: "调拨入库",
    4: "其他入库",
}
# 出库类型中文映射
OUT_TYPE_LABELS = {
    1: "销售出库",
    2: "调拨出库",
    3: "报废出库",
    4: "其他出库",
}
# 入库状态中文映射
IN_STATUS_LABELS = {
    0: "草稿",
    1: "待审核",
    2: "已审核",
    3: "已入库",
    4: "已取消",
}
# 出库状态中文映射
OUT_STATUS_LABELS = {
    0: "草稿",
    1: "待审核",
    2: "已审核",
    3: "已出库",
    4: "已取消",
}
# ---- 移库/调整/盘点/冻结四类单据的类型·范围·状态中文映射 ----
MOVE_STATUS_LABELS = {
    0: "待移库",  # 已创建未执行
    1: "已完成",  # 库位间转移已落账
    2: "已取消",  # 作废单据
}
ADJUST_TYPE_LABELS = {
    1: "报损",  # 质量损坏核减(数量为负)
    2: "报溢",  # 盘点外多出核增(数量为正)
    3: "赠品",  # 赠品入库核增(数量为正)
    4: "盘盈",  # 盘点多出核增(数量为正)
    5: "盘亏",  # 盘点短缺核减(数量为负)
    6: "其他",  # 以上之外的特殊调整
}
ADJUST_STATUS_LABELS = {
    0: "草稿", 1: "待审核", 2: "已审核", 3: "已执行", 4: "已取消",  # 调整终态是"已执行"(落账完成)
}
CHECK_SCOPE_LABELS = {
    1: "全仓",  # 整仓全量盘点
    2: "按库区",  # 仅盘点指定库区(area_id 必填)
    3: "按商品分类",  # 盘点指定分类(含子分类)商品
    4: "按指定商品",  # 仅盘点 goods_ids 列出的商品
}
CHECK_STATUS_LABELS = {
    0: "待盘点", 1: "盘点中", 2: "待审核", 3: "已完成", 4: "已取消",  # 盘点流程: 待盘→盘点→审核→完成
}
FREEZE_TYPE_LABELS = {
    1: "质量存疑",  # 质检未结论先冻结
    2: "客诉",  # 客户投诉冻结待查
    3: "待报废",  # 等待报废处置
    4: "其他",  # 以上之外的原因
}
FREEZE_STATUS_LABELS = {
    0: "冻结中",  # 可用量已被扣减(frozen_qty 占用)
    1: "已解冻",  # 累计解冻满额后自动翻状态
}


def _next_order_no(db, no_column, prefix: str) -> str:
    """
    生成单据编号: prefix(含日期) + 4位流水, 取当日前缀下最大单号尾号+1
    """
    max_no = db.execute(  # 查询当前前缀下的最大单号, 如果无单就返回 None
        select(func.max(no_column)).where(no_column.like(f"{prefix}%"))  # 这里的单号取列的MAX, like限定当日同前缀范围
    ).scalar()
    seq = 1  # 如果当日没有单的话, 流水就从1开始
    if max_no and len(max_no) > len(prefix):  # 如果有单则尾号+1
        seq = int(max_no[len(prefix):]) + 1
    return f"{prefix}{seq:04d}"  # 如果不足4位就在前面补零, 比如0001


def _search_candidates(db, model, name_field, pk_field, name: str, limit: int = 5):
    """根据名称前缀模糊匹配候选记录, 供写工具判断名称是否能唯一定位。

    Args:
        db: 数据库会话。
        model: ORM 模型类。
        name_field: 用于匹配名称的列。
        pk_field: 用于排序的主键列。
        name: 待匹配的名称。
        limit: 最多返回的候选条数。

    Returns:
        按主键升序排列的候选 ORM 对象列表; 名称为空时返回空列表。
    """
    keyword = (name or "").strip()
    if not keyword:  # 空名称不参与匹配, 避免 LIKE '%%' 命中全部记录
        return []
    return db.execute(  # 执行模糊查询, 返回候选的ORM对象列表
        select(model).where(name_field.like(f"{keyword}%")).order_by(pk_field).limit(limit)
        # like模糊查询+主键排序保证结果稳定并且限量防止候选列表过多
    ).scalars().all()  # .scalars(): 单实体查询直接取 ORM 对象列表


def _candidates_hint(rows, name_attr: str, id_attr: str) -> str:
    """
    把候选记录拼成 [名称(ID:x)、名称(ID:y)] 提示文本, 引导用户或者大模型更换更精切的名称重试
    """
    return "、".join(f"{getattr(r, name_attr)}(ID:{getattr(r, id_attr)})" for r in rows)


def _resolve_draft_items(db, warehouse, items_json: str, with_price: bool):
    """
    解析草稿单明细 JSON 并逐行解析为可以写入数据库的实体引用

    返回 (rows, err): rows 就是解析成功后的明细行列表(每行包含商品/库位/数量/单价/批次)
    err 就是代表解析失败(调用方直接把 err 作为工具返回值转告给用户, 整体不需要写入进数据库)
    """
    try:  # 明细是大模型拼接出的 JSON 字符串, 先做容错解析
        items = json.loads(items_json)  # 解析为一个 list[dict], 每个dict都是一行明细
    except (TypeError, json.JSONDecodeError):  # 非json字符串或者结构不合法都走这里
        return None, "明细 items_json 不是合法的 JSON, 请按数组格式重传"
    if not isinstance(items, list) or not items:  # 如果明细是空的, 没有任何业务意义
        return None, "明细列表不能为空, 至少需要一行商品明细"

    rows = []  # 解析结果: 每行已把商品名/库位编码换成数据库主键
    for idx, it in enumerate(items, 1):  # 行号从1开始, 报错时能指明第几行
        if not isinstance(it, dict):  # 每个明细项必须是对象
            return None, f"第{idx}行明细格式不是对象(dict)"
        goods_name = str(it.get("goods_name") or "").strip()  # 商品名是唯一定位商品的关键
        if not goods_name:
            return None, f"第{idx}行缺少 goods_name(商品名称), 无法定位商品"

        # 商品: 模糊匹配必须唯一命中, 否则把候选返回让用户确定
        goods_list = _search_candidates(db, Goods, Goods.goods_name, Goods.goods_id, goods_name)
        if not goods_list:  # 一个都没有匹配到: 商品名大概率写错
            return None, f"第{idx}行未找到商品[{goods_name}], 请先核实商品名称"
        if len(goods_list) > 1:  # 名称歧义(如"充电器"命中了多个商品)不擅自选第一个
            return None, f"第{idx}行商品名为[{goods_name}]命中多条, 请改用更精确的名称: {_candidates_hint(goods_list, 'goods_name', 'goods_id')}"
        goods = goods_list[0]  # 唯一命中, 取该商品作为本行明细的商品

        # 库位: 编码精确匹配, 并且经库区校验必须属于入库单指定的仓库
        code = str(it.get("location_code") or "").strip()  # 取库位编码并且去除空白(Node 兜底空串)
        if not code:  # 缺库位编码无法将明细写入
            return None, f"第{idx}行缺少 location_code(上架/拣货库位编码, 如 A-01-01)"
        loc_rows = db.execute(  # join area 是因为 location 表中没有 warehouse_id, 只能经库区间接归属
            select(Location, Area)
            .join(Area, Location.area_id == Area.area_id)  # 库位经库区间接挂到仓库
            .where(Location.location_code == code, Area.warehouse_id == warehouse.warehouse_id)  # 编码精确 + 必须属于指定仓库
        ).all()
        if not loc_rows:  # 编码不存在或者不属于该仓库
            return None, f"第{idx}行库位[{code}]不存在或不属于该仓库[{warehouse.warehouse_name}]"
        if len(loc_rows) > 1:  # 库位编码仅库区内唯一, 同仓不同库区可能重名: 不擅自选择
            hint = "、".join(f"{loc.location_code}(库区:{area.area_name})" for loc, area in loc_rows)
            return None, f"第{idx}行库位[{code}]在仓库[{warehouse.warehouse_name}]内命中多条, 请确认库区: {hint}"
        location = loc_rows[0][0]  # 唯一命中, 取该库位作为本行明细库位

        # 数量: 必须为正整数(入库和出库都按整数管理)
        raw_qty = it.get("qty")  # 原始数量, 做类型与小数校验
        if isinstance(raw_qty, bool):  # bool 是 int 子类, 需单独排除
            return None, f"第{idx}行数量 qty 必须为正整数"
        if isinstance(raw_qty, float) and not raw_qty.is_integer():  # 拒绝非整数小数, 避免静默截断
            return None, f"第{idx}行数量 qty 必须为正整数"
        try:
            qty = int(raw_qty)  # 整数/整数值浮点/数字字符串统一转整数
        except (TypeError, ValueError):  # None/非数字字符串转不成整数
            return None, f"第{idx}行数量 qty 必须为正整数"
        if qty <= 0:
            return None, f"第{idx}行数量 qty 必须大于0"

        # 单价: 选填, 如果明细中有, 就统一两位小数
        price = None  # 默认未填单价
        if with_price and it.get("price") not in (None, ""):  # 仅入库明细且用户给了单价才解析
            try:
                raw_price = Decimal(str(it["price"]))  # 先解析原始值, 在量化前校验负数(避免 -0.004 量化成 -0.00 绕过)
                if raw_price < 0:  # 单价允许为 0(赠品), 但负数无业务含义
                    return None, f"第{idx}行单价 price 不能为负数"
                price = raw_price.quantize(Decimal("0.01"))  # 统一量化到两位小数
            except InvalidOperation:  # 非数字输入解析/量化失败
                return None, f"第{idx}行单价 price 不是合法数字"

        rows.append({
            "goods_id": goods.goods_id,  # 商品ID(落明细表外键)
            "goods_name": goods.goods_name,  # 保留名称用于结果摘要展示
            "location_id": location.location_id,  # 库位ID(落明细表外键)
            "location_code": location.location_code,  # 保留编码用于结果摘要展示
            "qty": qty,  # 正整数数量
            "price": price,  # 未填为 None(数据库存 NULL)
            "batch_no": str(it.get("batch_no") or "").strip(),  # 批次选填, 未填统一空串(与库存表约定一致)
        })

    return rows, ""  # 如果err为空字符串就代表全部解析成功


@tool
def query_stock_in(status: int = -1, keyword: str = "", days: int = 30) -> str:
    """
    查询入库单列表。按状态/关键词/创建时间过滤, 返回单号、入库类型、供应商或客户、仓库、总数量、状态。

    Args:
        status: 单据过滤状态, -1=全部, 0=草稿, 1=待审核, 2=已审核, 3=已入库, 4=已取消
        keyword: 关键词, 模糊匹配入库单号/供应商名称/客户名称/仓库名称, 留空不过滤
        days: 查询最近多少天创建的入库单, 默认 30, 0=不限时间
    """
    with SessionLocal() as db:  # 自建会话
        stmt = (
            select(StockIn, Warehouse, Supplier, Customer)
            .outerjoin(Warehouse, StockIn.warehouse_id == Warehouse.warehouse_id)
            .outerjoin(Supplier, and_(StockIn.in_type != 2, StockIn.biz_id == Supplier.supplier_id))
            .outerjoin(Customer, and_(StockIn.in_type == 2, StockIn.biz_id == Customer.customer_id))
            .order_by(StockIn.create_time.desc())
            .limit(50)
        )
        if status >= 0:  # -1代表查询全部, 因此这里代表的是根据具体的状态查询
            stmt = stmt.where(StockIn.status == status)  # 根据状态值精确过滤
        if keyword.strip():  # 关键词可选
            kw = f"%{keyword.strip()}%"
            stmt = stmt.where(or_(
                StockIn.stock_in_no.like(kw),
                Warehouse.warehouse_name.like(kw),
                func.ifnull(Supplier.supplier_name, "").like(kw),
                func.ifnull(Customer.customer_name, "").like(kw),
            ))
        if days > 0:  # 0 表示不限时间
            stmt = stmt.where(StockIn.create_time >= datetime.now() - timedelta(days=days))  # 只保留近 N 天创建的单据
        rows = db.execute(stmt).all()  # 每行是 (入库单, 仓库, 供应商或None, 客户或None) 四元组

    if not rows:
        return "未查询到符合条件的入库单"

    items = [
        {
            "单号": si.stock_in_no,  # 入库单号(RK 前缀)
            "类型": IN_TYPE_LABELS.get(si.in_type, str(si.in_type)),  # 类型数字转中文, 未知值兜底原数字
            # 往来对象按入库类型取自供应商或客户, 调拨/其他入库无往来对象
            "供应商/客户": (s.supplier_name if s else None) or (c.customer_name if c else None) or "无",
            "仓库": w.warehouse_name if w else "",  # 入库仓库名称(兜底空串)
            "总数量": si.total_qty,  # 明细数量汇总
            "状态": IN_STATUS_LABELS.get(si.status, str(si.status)),  # 状态数字转中文, 未知值兜底原数字
            "制单人": si.create_by or "",  # 制单人(AI助手/用户名, 可空兜底空串)
            "创建时间": si.create_time.strftime("%Y-%m-%d %H:%M:%S") if si.create_time else "",  # 格式化创建时间
        }
        for si, w, s, c in rows
    ]
    return json.dumps({"入库单数": len(items), "入库单列表": items}, ensure_ascii=False)

@tool  # 注册为 LangChain 工具
def query_stock_out(status: int = -1, keyword: str = "", days: int = 30) -> str:
    """查询出库单列表。按状态/关键词/创建时间过滤, 返回单号、出库类型、客户、仓库、总数量、状态。

    Args:
        status: 单据状态过滤, -1=全部, 0=草稿, 1=待审核, 2=已审核, 3=已出库, 4=已取消
        keyword: 关键词, 模糊匹配出库单号/客户名称/仓库名称, 留空不过滤
        days: 查询最近多少天创建的出库单, 默认 30, 0=不限时间
    """
    with SessionLocal() as db:  # 自建会话
        stmt = (  # 主表关联仓库与客户(调拨/报废/其他出库无客户, 用 outerjoin 保留)
            select(StockOut, Warehouse, Customer)  # 一次取回出库单及仓库/客户名称
            .outerjoin(Warehouse, StockOut.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
            .outerjoin(Customer, StockOut.customer_id == Customer.customer_id)  # 客户维: 仅销售出库有值, 其余为 NULL
            .order_by(StockOut.create_time.desc())  # 创建时间倒序: 最新单据排最前
            .limit(50)  # 上限 50 条, 控制返回文本长度
        )
        if status >= 0:  # -1 表示不过滤状态
            stmt = stmt.where(StockOut.status == status)  # 按状态精确过滤
        if keyword.strip():  # 关键词可选: 命中单号/客户/仓库名任一即返回
            kw = f"%{keyword.strip()}%"  # 拼模糊匹配通配符
            stmt = stmt.where(or_(  # 三个字段"或"关系, 任一命中即保留
                StockOut.stock_out_no.like(kw),  # 条件1: 出库单号模糊匹配
                Warehouse.warehouse_name.like(kw),  # 条件2: 仓库名称模糊匹配
                func.ifnull(Customer.customer_name, "").like(kw),  # 条件3: 客户名模糊; ifnull 保证无客户单据不因 NULL 被误过滤
            ))
        if days > 0:  # 0 表示不限时间
            stmt = stmt.where(StockOut.create_time >= datetime.now() - timedelta(days=days))  # 只保留近 N 天创建的单据
        rows = db.execute(stmt).all()  # 每行是 (出库单, 仓库, 客户或None) 三元组

    if not rows:  # 无命中返回中文提示
        return "未查询到符合条件的出库单。"

    items = [  # 组装出库单列表
        {
            "单号": so.stock_out_no,  # 出库单号(CK 前缀)
            "类型": OUT_TYPE_LABELS.get(so.out_type, str(so.out_type)),  # 类型数字转中文, 未知值兜底原数字
            "客户": c.customer_name if c else "无",  # 调拨/报废/其他出库无客户
            "仓库": w.warehouse_name if w else "",  # 出库仓库名称(兜底空串)
            "总数量": so.total_qty,  # 明细数量汇总
            "状态": OUT_STATUS_LABELS.get(so.status, str(so.status)),  # 状态数字转中文, 未知值兜底原数字
            "制单人": so.create_by or "",  # 制单人(AI助手/用户名, 可空兜底空串)
            "创建时间": so.create_time.strftime("%Y-%m-%d %H:%M:%S") if so.create_time else "",  # 格式化创建时间
        }
        for so, w, c in rows  # 行数已在 SQL 层 limit(50) 控制
    ]
    return json.dumps({"出库单数": len(items), "出库单列表": items}, ensure_ascii=False)  # 条数+列表, 中文 JSON 文本返回给 LLM


@tool  # 注册为 LangChain 工具
def query_other_orders(biz_type: str) -> str:
    """查询四类其他单据之一：移库单、库存调整单、盘点单、库存冻结单。每次调用查询一种类型。

    Args:
        biz_type: 单据类型, 可传中文或英文标识: move/移库, adjust/调整, check/盘点, freeze/冻结
    """
    key = biz_type.strip().lower()  # 归一化: 去空白 + 转小写, 兼容 LLM 传中英文标识
    if key in ("move", "移库", "移库单"):  # 移库: 英文标识或中文词均归一到 move
        branch = "move"
    elif key in ("adjust", "调整", "调整单", "库存调整"):  # 调整: 多个中文同义词都接受
        branch = "adjust"
    elif key in ("check", "盘点", "盘点单"):  # 盘点
        branch = "check"
    elif key in ("freeze", "冻结", "冻结单", "库存冻结"):  # 冻结
        branch = "freeze"
    else:  # 非法取值直接返回取值说明, 引导 LLM 修正后重调
        return "biz_type 取值不正确, 可选: move(移库)/adjust(调整)/check(盘点)/freeze(冻结)。"

    with SessionLocal() as db:  # 一个工具调用共用一个会话, 四个分支各自只查一种单据
        if branch == "move":  # ---- 移库单: 单表关联商品/仓库/源库位/目标库位 ----
            from_loc = aliased(Location)  # location 表在一查询中扮演两个角色
            to_loc = aliased(Location)    # 源库位/目标库位各 join 一次
            rows = db.execute(  # 查移库单列表, 每行是 (移库单, 商品, 仓库, 源库位, 目标库位) 五元组
                select(StockMove, Goods, Warehouse, from_loc, to_loc)  # 一次取回移库单及四个维度名称
                .join(Goods, StockMove.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Warehouse, StockMove.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .join(from_loc, StockMove.from_location_id == from_loc.location_id)  # 源库位维: join 拿源库位编码
                .join(to_loc, StockMove.to_location_id == to_loc.location_id)  # 目标库位维: join 拿目标库位编码
                .order_by(StockMove.create_time.desc()).limit(50)  # 创建时间倒序, 上限 50 条
            ).all()
            if not rows:  # 无命中返回中文提示
                return "未查询到移库单。"
            items = [  # 组装移库单列表
                {
                    "单号": m.move_no,  # 移库单号(YK 前缀)
                    "仓库": w.warehouse_name,  # 所属仓库(移库不跨仓)
                    "商品": g.goods_name,  # 移库商品名称
                    "批次": m.batch_no or "无批次",  # 空批次号展示为"无批次"
                    "移库路径": f"{f.location_code} → {t.location_code}",  # 源库位 → 目标库位
                    "数量": m.qty,  # 移库数量(正数)
                    "状态": MOVE_STATUS_LABELS.get(m.status, str(m.status)),  # 状态数字转中文, 未知值兜底原数字
                    "制单人": m.create_by or "",  # 制单人(可空兜底空串)
                    "创建时间": m.create_time.strftime("%Y-%m-%d %H:%M:%S") if m.create_time else "",  # 格式化创建时间
                }
                for m, g, w, f, t in rows  # 行数已在 SQL 层 limit(50) 控制
            ]
            return json.dumps({"移库单数": len(items), "移库单列表": items}, ensure_ascii=False)  # 条数+列表, 中文 JSON 文本返回给 LLM

        if branch == "adjust":  # ---- 调整单: 单表关联商品/仓库/库位 ----
            rows = db.execute(  # 查调整单列表, 每行是 (调整单, 商品, 仓库, 库位) 四元组
                select(StockAdjust, Goods, Warehouse, Location)  # 一次取回调整单及三个维度名称
                .join(Goods, StockAdjust.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Warehouse, StockAdjust.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .join(Location, StockAdjust.location_id == Location.location_id)  # 库位维: join 拿库位编码
                .order_by(StockAdjust.create_time.desc()).limit(50)  # 创建时间倒序, 上限 50 条
            ).all()
            if not rows:  # 无命中返回中文提示
                return "未查询到库存调整单。"
            items = [  # 组装调整单列表
                {
                    "单号": a.adjust_no,  # 调整单号(TZ 前缀)
                    "类型": ADJUST_TYPE_LABELS.get(a.adjust_type, str(a.adjust_type)),  # 类型数字转中文, 未知值兜底原数字
                    "仓库": w.warehouse_name,  # 所属仓库
                    "库位": loc.location_code,  # 调整发生库位编码
                    "商品": g.goods_name,  # 调整商品名称
                    "批次": a.batch_no or "无批次",  # 空批次号展示为"无批次"
                    "调整数量": f"{a.qty:+d}",  # 带符号: 报损/盘亏为负, 报溢/赠品/盘盈为正
                    "原因": a.reason or "",  # 调整原因(可空兜底空串)
                    "状态": ADJUST_STATUS_LABELS.get(a.status, str(a.status)),  # 状态数字转中文, 未知值兜底原数字
                    "制单人": a.create_by or "",  # 制单人(可空兜底空串)
                    "创建时间": a.create_time.strftime("%Y-%m-%d %H:%M:%S") if a.create_time else "",  # 格式化创建时间
                }
                for a, g, w, loc in rows  # 行数已在 SQL 层 limit(50) 控制
            ]
            return json.dumps({"调整单数": len(items), "调整单列表": items}, ensure_ascii=False)  # 条数+列表, 中文 JSON 文本返回给 LLM

        if branch == "check":  # ---- 盘点单: 主表关联仓库/库区(无明细展开, 明细走 get_order_detail) ----
            rows = db.execute(  # 查盘点单列表, 每行是 (盘点单, 仓库, 库区或None) 三元组
                select(StockCheck, Warehouse, Area)  # 一次取回盘点单及仓库/库区名称
                .join(Warehouse, StockCheck.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .outerjoin(Area, StockCheck.area_id == Area.area_id)  # 库区维: 盘点范围=按库区时才有 area_id, 故用 outerjoin
                .order_by(StockCheck.create_time.desc()).limit(50)  # 创建时间倒序, 上限 50 条
            ).all()
            if not rows:  # 无命中返回中文提示
                return "未查询到盘点单。"
            items = [  # 组装盘点单列表
                {
                    "单号": c.check_no,  # 盘点单号(PD 前缀)
                    "盘点范围": CHECK_SCOPE_LABELS.get(c.scope, str(c.scope)),  # 范围数字转中文, 未知值兜底原数字
                    "仓库": w.warehouse_name,  # 盘点仓库
                    "库区": a.area_name if a else "",  # 仅"按库区"盘点时有值
                    "明细条数": c.total_items,  # 盘点快照明细条数(创建时固化)
                    "状态": CHECK_STATUS_LABELS.get(c.status, str(c.status)),  # 状态数字转中文, 未知值兜底原数字
                    "制单人": c.create_by or "",  # 制单人(可空兜底空串)
                    "创建时间": c.create_time.strftime("%Y-%m-%d %H:%M:%S") if c.create_time else "",  # 格式化创建时间
                }
                for c, w, a in rows  # 行数已在 SQL 层 limit(50) 控制
            ]
            return json.dumps({"盘点单数": len(items), "盘点单列表": items}, ensure_ascii=False)  # 条数+列表, 中文 JSON 文本返回给 LLM

        # branch == "freeze"  # ---- 冻结单: 单表关联商品/仓库/库位 ----
        rows = db.execute(  # 查冻结单列表, 每行是 (冻结单, 商品, 仓库, 库位) 四元组
            select(StockFreeze, Goods, Warehouse, Location)  # 一次取回冻结单及三个维度名称
            .join(Goods, StockFreeze.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
            .join(Warehouse, StockFreeze.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
            .join(Location, StockFreeze.location_id == Location.location_id)  # 库位维: join 拿库位编码
            .order_by(StockFreeze.create_time.desc()).limit(50)  # 冻结时间倒序, 上限 50 条
        ).all()
        if not rows:  # 无命中返回中文提示
            return "未查询到库存冻结单。"
        items = [  # 组装冻结单列表
            {
                "单号": f.freeze_no,  # 冻结单号(DJ 前缀)
                "仓库": w.warehouse_name,  # 冻结所在仓库
                "库位": loc.location_code,  # 冻结所在库位编码
                "商品": g.goods_name,  # 冻结商品名称
                "批次": f.batch_no or "无批次",  # 空批次号展示为"无批次"
                "冻结数量": f.qty,  # 冻结数量(正数)
                "已解冻数量": f.unfreeze_qty,  # 累计已解冻数量
                "冻结类型": FREEZE_TYPE_LABELS.get(f.freeze_type, str(f.freeze_type)),  # 类型数字转中文, 未知值兜底原数字
                "原因": f.reason or "",  # 冻结原因(可空兜底空串)
                "状态": FREEZE_STATUS_LABELS.get(f.status, str(f.status)),  # 状态数字转中文, 未知值兜底原数字
                "创建时间": f.create_time.strftime("%Y-%m-%d %H:%M:%S") if f.create_time else "",  # 格式化冻结时间
            }
            for f, g, w, loc in rows  # 行数已在 SQL 层 limit(50) 控制
        ]
        return json.dumps({"冻结单数": len(items), "冻结单列表": items}, ensure_ascii=False)  # 条数+列表, 中文 JSON 文本返回给 LLM


@tool  # 注册为 LangChain 工具
def get_order_detail(order_no: str) -> str:
    """按单号查任意一类单据的完整明细（主表信息 + 明细行）。自动按单号前缀识别类型：RK=入库单, CK=出库单, YK=移库单, TZ=调整单, PD=盘点单, DJ=冻结单。

    Args:
        order_no: 完整单据编号(如 RK202610290001)
    """
    no = order_no.strip().upper()  # 去空白 + 统一大写, 兼容 LLM 传小写单号
    with SessionLocal() as db:  # 一个会话内完成主表+明细两次查询
        if no.startswith("RK"):  # ---- 入库单: 主表 + 上架明细 ----
            row = db.execute(  # 按单号查主表, 每行是 (入库单, 仓库, 供应商或None, 客户或None) 四元组
                select(StockIn, Warehouse, Supplier, Customer)  # 一次取回入库单及仓库/往来对象名称
                .outerjoin(Warehouse, StockIn.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .outerjoin(Supplier, and_(StockIn.in_type != 2, StockIn.biz_id == Supplier.supplier_id))  # 采购/调拨/其他入库时 biz_id 指向供应商
                .outerjoin(Customer, and_(StockIn.in_type == 2, StockIn.biz_id == Customer.customer_id))  # 退货入库时 biz_id 指向客户
                .where(StockIn.stock_in_no == no)  # 单号精确匹配
            ).first()  # 单号全局唯一, 至多一条
            if not row:  # 单号不存在返回中文提示
                return f"未找到入库单「{no}」。"
            si, w, s, c = row  # 解包四元组
            details = db.execute(  # 明细行关联商品与库位
                select(StockInItem, Goods, Location)  # 一次取回明细及商品名/库位编码
                .join(Goods, StockInItem.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Location, StockInItem.location_id == Location.location_id)  # 库位维: join 拿库位编码
                .where(StockInItem.stock_in_id == si.stock_in_id)  # 按主表主键过滤明细
                .order_by(StockInItem.item_id)  # 按明细ID升序, 结果稳定
            ).all()
            return json.dumps({  # 主表信息 + 明细行两层结构
                "单号": si.stock_in_no,  # 入库单号
                "类型": IN_TYPE_LABELS.get(si.in_type, str(si.in_type)),  # 类型数字转中文, 未知值兜底原数字
                "供应商/客户": (s.supplier_name if s else None) or (c.customer_name if c else None) or "无",  # 往来对象按入库类型取供应商或客户
                "仓库": w.warehouse_name if w else "",  # 入库仓库名称(兜底空串)
                "总数量": si.total_qty,  # 明细数量汇总
                "状态": IN_STATUS_LABELS.get(si.status, str(si.status)),  # 状态数字转中文, 未知值兜底原数字
                "创建时间": si.create_time.strftime("%Y-%m-%d %H:%M:%S") if si.create_time else "",  # 格式化创建时间
                "明细": [  # 逐行上架明细
                    {
                        "商品": g.goods_name,  # 商品名称
                        "数量": i.qty,  # 入库数量
                        "单价": float(i.price) if i.price is not None else None,  # Decimal 转 float, 便于 JSON 序列化; 未填为 None
                        "批次": i.batch_no or "无批次",  # 空批次号展示为"无批次"
                        "生产日期": str(i.production_date) if i.production_date else "",  # date 转 YYYY-MM-DD 字符串
                        "失效日期": str(i.expire_date) if i.expire_date else "",  # date 转 YYYY-MM-DD 字符串, 未填为空串
                        "上架库位": loc.location_code,  # 上架库位编码
                    }
                    for i, g, loc in details  # 全部明细完整展示(单张单据明细有限)
                ],
            }, ensure_ascii=False)

        if no.startswith("CK"):  # ---- 出库单: 主表 + 拣货明细 ----
            row = db.execute(  # 按单号查主表, 每行是 (出库单, 仓库, 客户或None) 三元组
                select(StockOut, Warehouse, Customer)  # 一次取回出库单及仓库/客户名称
                .outerjoin(Warehouse, StockOut.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .outerjoin(Customer, StockOut.customer_id == Customer.customer_id)  # 客户维: 仅销售出库有值
                .where(StockOut.stock_out_no == no)  # 单号精确匹配
            ).first()  # 单号全局唯一, 至多一条
            if not row:  # 单号不存在返回中文提示
                return f"未找到出库单「{no}」。"
            so, w, c = row  # 解包三元组
            details = db.execute(  # 明细行关联商品与库位
                select(StockOutItem, Goods, Location)  # 一次取回明细及商品名/库位编码
                .join(Goods, StockOutItem.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Location, StockOutItem.location_id == Location.location_id)  # 库位维: join 拿库位编码
                .where(StockOutItem.stock_out_id == so.stock_out_id)  # 按主表主键过滤明细
                .order_by(StockOutItem.item_id)  # 按明细ID升序, 结果稳定
            ).all()
            return json.dumps({  # 主表信息 + 明细行两层结构
                "单号": so.stock_out_no,  # 出库单号
                "类型": OUT_TYPE_LABELS.get(so.out_type, str(so.out_type)),  # 类型数字转中文, 未知值兜底原数字
                "客户": c.customer_name if c else "无",  # 调拨/报废/其他出库无客户
                "仓库": w.warehouse_name if w else "",  # 出库仓库名称(兜底空串)
                "总数量": so.total_qty,  # 明细数量汇总
                "状态": OUT_STATUS_LABELS.get(so.status, str(so.status)),  # 状态数字转中文, 未知值兜底原数字
                "创建时间": so.create_time.strftime("%Y-%m-%d %H:%M:%S") if so.create_time else "",  # 格式化创建时间
                "明细": [  # 逐行拣货明细
                    {
                        "商品": g.goods_name,  # 商品名称
                        "数量": i.qty,  # 出库数量
                        "批次": i.batch_no or "无批次",  # 空批次号展示为"无批次"
                        "拣货库位": loc.location_code,  # 拣货库位编码
                    }
                    for i, g, loc in details  # 全部明细完整展示(单张单据明细有限)
                ],
            }, ensure_ascii=False)

        if no.startswith("YK"):  # ---- 移库单: 单表一行(无明细表) ----
            from_loc = aliased(Location)  # location 表扮演两个角色: 源库位
            to_loc = aliased(Location)  # 目标库位
            row = db.execute(  # 按单号查移库单, 每行是 (移库单, 商品, 仓库, 源库位, 目标库位) 五元组
                select(StockMove, Goods, Warehouse, from_loc, to_loc)  # 一次取回移库单及四个维度名称
                .join(Goods, StockMove.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Warehouse, StockMove.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .join(from_loc, StockMove.from_location_id == from_loc.location_id)  # 源库位维: join 拿源库位编码
                .join(to_loc, StockMove.to_location_id == to_loc.location_id)  # 目标库位维: join 拿目标库位编码
                .where(StockMove.move_no == no)  # 单号精确匹配
            ).first()  # 单号全局唯一, 至多一条
            if not row:  # 单号不存在返回中文提示
                return f"未找到移库单「{no}」。"
            m, g, w, f_, t_ = row  # 解包五元组
            return json.dumps({  # 移库单单行信息
                "单号": m.move_no,  # 移库单号
                "仓库": w.warehouse_name,  # 所属仓库(移库不跨仓)
                "商品": g.goods_name,  # 移库商品名称
                "批次": m.batch_no or "无批次",  # 空批次号展示为"无批次"
                "源库位": f_.location_code,  # 移出库位编码
                "目标库位": t_.location_code,  # 移入库位编码
                "数量": m.qty,  # 移库数量(正数)
                "状态": MOVE_STATUS_LABELS.get(m.status, str(m.status)),  # 状态数字转中文, 未知值兜底原数字
                "创建时间": m.create_time.strftime("%Y-%m-%d %H:%M:%S") if m.create_time else "",  # 格式化创建时间
            }, ensure_ascii=False)

        if no.startswith("TZ"):  # ---- 调整单: 单表一行(无明细表) ----
            row = db.execute(  # 按单号查调整单, 每行是 (调整单, 商品, 仓库, 库位) 四元组
                select(StockAdjust, Goods, Warehouse, Location)  # 一次取回调整单及三个维度名称
                .join(Goods, StockAdjust.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Warehouse, StockAdjust.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .join(Location, StockAdjust.location_id == Location.location_id)  # 库位维: join 拿库位编码
                .where(StockAdjust.adjust_no == no)  # 单号精确匹配
            ).first()  # 单号全局唯一, 至多一条
            if not row:  # 单号不存在返回中文提示
                return f"未找到调整单「{no}」。"
            a, g, w, loc = row  # 解包四元组
            return json.dumps({  # 调整单单行信息
                "单号": a.adjust_no,  # 调整单号
                "类型": ADJUST_TYPE_LABELS.get(a.adjust_type, str(a.adjust_type)),  # 类型数字转中文, 未知值兜底原数字
                "仓库": w.warehouse_name,  # 所属仓库
                "库位": loc.location_code,  # 调整发生库位编码
                "商品": g.goods_name,  # 调整商品名称
                "批次": a.batch_no or "无批次",  # 空批次号展示为"无批次"
                "调整数量": a.qty,  # 数字保留符号语义, 报损/盘亏为负
                "原因": a.reason or "",  # 调整原因(可空兜底空串)
                "状态": ADJUST_STATUS_LABELS.get(a.status, str(a.status)),  # 状态数字转中文, 未知值兜底原数字
                "创建时间": a.create_time.strftime("%Y-%m-%d %H:%M:%S") if a.create_time else "",  # 格式化创建时间
            }, ensure_ascii=False)

        if no.startswith("PD"):  # ---- 盘点单: 主表 + 盘点快照明细 ----
            row = db.execute(  # 按单号查主表, 每行是 (盘点单, 仓库, 库区或None) 三元组
                select(StockCheck, Warehouse, Area)  # 一次取回盘点单及仓库/库区名称
                .join(Warehouse, StockCheck.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .outerjoin(Area, StockCheck.area_id == Area.area_id)  # 库区维: 仅"按库区"盘点有值, 故用 outerjoin
                .where(StockCheck.check_no == no)  # 单号精确匹配
            ).first()  # 单号全局唯一, 至多一条
            if not row:  # 单号不存在返回中文提示
                return f"未找到盘点单「{no}」。"
            ck, w, a = row  # 解包三元组
            details = db.execute(  # 盘点快照明细关联商品与库位
                select(StockCheckItem, Goods, Location)  # 一次取回明细及商品名/库位编码
                .join(Goods, StockCheckItem.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Location, StockCheckItem.location_id == Location.location_id)  # 库位维: join 拿库位编码
                .where(StockCheckItem.check_id == ck.check_id)  # 按主表主键过滤明细
                .order_by(StockCheckItem.item_id)  # 按明细ID升序, 结果稳定
            ).all()
            return json.dumps({  # 主表信息 + 盘点明细两层结构
                "单号": ck.check_no,  # 盘点单号
                "盘点范围": CHECK_SCOPE_LABELS.get(ck.scope, str(ck.scope)),  # 范围数字转中文, 未知值兜底原数字
                "仓库": w.warehouse_name,  # 盘点仓库
                "库区": a.area_name if a else "",  # 仅"按库区"盘点时有值
                "状态": CHECK_STATUS_LABELS.get(ck.status, str(ck.status)),  # 状态数字转中文, 未知值兜底原数字
                "创建时间": ck.create_time.strftime("%Y-%m-%d %H:%M:%S") if ck.create_time else "",  # 格式化创建时间
                "明细": [  # 逐行盘点快照
                    {
                        "商品": g.goods_name,  # 商品名称
                        "库位": loc.location_code,  # 盘点库位编码
                        "批次": i.batch_no or "无批次",  # 空批次号展示为"无批次"
                        "账面数量": i.book_qty,  # 创建时快照固化的账面数量
                        "实盘数量": i.actual_qty if i.actual_qty is not None else "未盘",  # NULL=尚未录入实盘
                        "差异": i.diff_qty if i.diff_qty is not None else "-",  # 实盘-账面, 未提交为"-"
                    }
                    for i, g, loc in details  # 全部明细完整展示(单张单据明细有限)
                ],
            }, ensure_ascii=False)

        if no.startswith("DJ"):  # ---- 冻结单: 单表一行(无明细表) ----
            row = db.execute(  # 按单号查冻结单, 每行是 (冻结单, 商品, 仓库, 库位) 四元组
                select(StockFreeze, Goods, Warehouse, Location)  # 一次取回冻结单及三个维度名称
                .join(Goods, StockFreeze.goods_id == Goods.goods_id)  # 商品维: join 拿商品名称
                .join(Warehouse, StockFreeze.warehouse_id == Warehouse.warehouse_id)  # 仓库维: join 拿仓库名称
                .join(Location, StockFreeze.location_id == Location.location_id)  # 库位维: join 拿库位编码
                .where(StockFreeze.freeze_no == no)  # 单号精确匹配
            ).first()  # 单号全局唯一, 至多一条
            if not row:  # 单号不存在返回中文提示
                return f"未找到冻结单「{no}」。"
            fz, g, w, loc = row  # 解包四元组
            return json.dumps({  # 冻结单单行信息
                "单号": fz.freeze_no,  # 冻结单号
                "仓库": w.warehouse_name,  # 冻结所在仓库
                "库位": loc.location_code,  # 冻结所在库位编码
                "商品": g.goods_name,  # 冻结商品名称
                "批次": fz.batch_no or "无批次",  # 空批次号展示为"无批次"
                "冻结数量": fz.qty,  # 冻结数量(正数)
                "已解冻数量": fz.unfreeze_qty,  # 累计已解冻数量
                "冻结类型": FREEZE_TYPE_LABELS.get(fz.freeze_type, str(fz.freeze_type)),  # 类型数字转中文, 未知值兜底原数字
                "原因": fz.reason or "",  # 冻结原因(可空兜底空串)
                "状态": FREEZE_STATUS_LABELS.get(fz.status, str(fz.status)),  # 状态数字转中文, 未知值兜底原数字
                "冻结时间": fz.create_time.strftime("%Y-%m-%d %H:%M:%S") if fz.create_time else "",  # 格式化冻结时间
            }, ensure_ascii=False)

    return "无法识别单据类型, 单号须以 RK/CK/YK/TZ/PD/DJ 开头。"  # 前缀都不匹配时返回取值说明


# ==================== 写工具(2 个代建草稿, 本功能唯一的写操作) ====================

@tool  # 注册为 LangChain 工具
def create_stock_in_draft(warehouse_name: str, in_type: int, supplier_name: str, items_json: str) -> str:
    """创建入库单草稿（status=0, 不动库存, 需人工审核后才真正入库）。用户说"帮我建一笔入库单/采购入库/退货入库"时调用。

    Args:
        warehouse_name: 入库仓库名称(必须能唯一匹配一个仓库)
        in_type: 入库类型: 1=采购入库, 2=销售退货入库, 3=调拨入库, 4=其他入库
        supplier_name: 往来对象名称——采购入库传供应商名称, 销售退货入库传客户名称, 调拨/其他入库传空字符串
        items_json: 明细列表 JSON 字符串, 如 [{"goods_name":"充电器","qty":100,"price":25.5,"batch_no":"PC20261101A","location_code":"A-01-01"}], 其中 price/batch_no 选填, goods_name/qty/location_code 必填
    """
    if in_type not in IN_TYPE_LABELS:  # 类型合法性前置校验(避免白开数据库会话)
        return "入库类型 in_type 取值不正确, 可选: 1=采购入库, 2=销售退货入库, 3=调拨入库, 4=其他入库。"  # 返回全部合法取值引导 LLM 修正
    wh_name = (warehouse_name or "").strip()  # 归一化仓库名称
    if not wh_name:  # 空仓库名会命中全部仓库, 必须前置拦截
        return "未提供仓库名称(参数 warehouse_name)。"
    biz_name = (supplier_name or "").strip()  # 归一化往来对象名称(采购=供应商/退货=客户)
    if in_type in (1, 2) and not biz_name:  # 采购/退货入库必须有往来对象
        return "采购入库需提供供应商名称, 销售退货入库需提供客户名称(参数 supplier_name)。"  # 说明缺什么与对应参数名

    with SessionLocal() as db:  # 整个建单过程共用一个会话: 校验+写主表+写明细同一事务边界
        # ---- 1. 唯一定位仓库 ----
        wh_list = _search_candidates(db, Warehouse, Warehouse.warehouse_name, Warehouse.warehouse_id, wh_name)
        if not wh_list:  # 一个都没匹配到: 仓库名大概率写错
            return f"未找到仓库「{wh_name}」, 请核实仓库名称。"
        if len(wh_list) > 1:  # 仓库名歧义时把候选返回, 不擅自选择
            return f"仓库名「{wh_name}」命中多条, 请改用更精确的名称: {_candidates_hint(wh_list, 'warehouse_name', 'warehouse_id')}"
        warehouse = wh_list[0]  # 唯一命中, 取该仓库作为入库仓库

        # ---- 2. 解析往来对象: 采购→供应商, 退货→客户, 调拨/其他→无 ----
        biz_id = None  # 往来对象ID(调拨/其他入库保持 None)
        if in_type == 1:  # 采购入库: 按名称唯一定位供应商
            sup_list = _search_candidates(db, Supplier, Supplier.supplier_name, Supplier.supplier_id, biz_name)
            if not sup_list:  # 供应商名无命中
                return f"未找到供应商「{biz_name}」。"
            if len(sup_list) > 1:  # 供应商名歧义, 返回候选
                return f"供应商名「{biz_name}」命中多条, 请改用更精确的名称: {_candidates_hint(sup_list, 'supplier_name', 'supplier_id')}"
            if sup_list[0].status != 1:  # 停用供应商不允许再走采购入库(与人工建单口径一致)
                return f"供应商「{sup_list[0].supplier_name}」已停用, 不能创建采购入库单。"
            biz_id = sup_list[0].supplier_id  # 唯一且启用的供应商, 记下其ID
        elif in_type == 2:  # 销售退货入库: 按名称唯一定位客户
            cus_list = _search_candidates(db, Customer, Customer.customer_name, Customer.customer_id, biz_name)
            if not cus_list:  # 客户名无命中
                return f"未找到客户「{biz_name}」。"
            if len(cus_list) > 1:  # 客户名歧义, 返回候选
                return f"客户名「{biz_name}」命中多条, 请改用更精确的名称: {_candidates_hint(cus_list, 'customer_name', 'customer_id')}"
            biz_id = cus_list[0].customer_id  # 唯一命中的客户, 记下其ID

        # ---- 3. 解析明细(商品/库位/数量校验失败会直接 return, 未提交的变更随会话关闭丢弃) ----
        rows, err = _resolve_draft_items(db, warehouse, items_json, with_price=True)  # 入库明细含单价
        if err:  # 明细解析失败, 原因直接转告用户
            return err

        # ---- 4. 同一事务写主表 + 明细: 生成 RK 单号 → 写 stock_in → flush 拿主键 → 写 stock_in_item ----
        order_no = _next_order_no(db, StockIn.stock_in_no, "RK" + datetime.now().strftime("%Y%m%d"))  # RK+今日日期前缀取下一流水
        order = StockIn(  # status 默认 0=草稿; 不写 inventory、不写 inventory_log
            stock_in_no=order_no,  # 新生成的入库单号
            in_type=in_type,  # 入库类型(前面已校验合法)
            biz_id=biz_id,  # 往来对象ID(采购=供应商/退货=客户/其他=None)
            warehouse_id=warehouse.warehouse_id,  # 入库仓库ID
            total_qty=sum(r["qty"] for r in rows),  # 总数量=明细数量汇总
            status=0,  # 固定草稿态: 需人工审核后才真正入库
            create_by="AI助手",  # 与人工制单区分, 页面上一眼可辨
        )
        db.add(order)  # 主表对象进入会话待写区
        db.flush()  # 手动 flush 取回自增主键 stock_in_id(SessionLocal 为 autoflush=False)
        for r in rows:  # 逐行写入上架明细
            db.add(StockInItem(  # 每行明细挂到主表主键下
                stock_in_id=order.stock_in_id,  # 所属入库单ID(flush 后已取到)
                goods_id=r["goods_id"],  # 商品ID(解析阶段已唯一定位)
                qty=r["qty"],  # 入库数量(正整数)
                price=r["price"],  # 单价(未填为 None, 库里存 NULL)
                batch_no=r["batch_no"],  # 批次号(未填统一空串)
                location_id=r["location_id"],  # 上架库位ID(已校验属于本仓库)
            ))
        db.commit()  # 主表+明细原子提交; 中途任何 return 均未走到此步, 天然整体回滚

    return json.dumps({  # 成功: 返回单号与明细摘要供前端核对
        "创建成功": True,  # 成功标志(LLM 据此告知用户建单完成)
        "单号": order_no,  # 新生成的入库单号(前端到入库管理页核对)
        "类型": IN_TYPE_LABELS[in_type],  # 入库类型中文
        "仓库": warehouse.warehouse_name,  # 入库仓库名称
        "总数量": sum(r["qty"] for r in rows),  # 明细数量汇总
        "明细摘要": [f"{r['goods_name']} x{r['qty']} → {r['location_code']}" for r in rows],  # 每行"商品 x数量 → 库位"
        "提示": "草稿已保存(status=草稿), 尚未变动库存, 请到入库管理页面人工审核后完成入库。",  # 强调不动库存, 引导人工审核
    }, ensure_ascii=False)


@tool  # 注册为 LangChain 工具
def create_stock_out_draft(warehouse_name: str, out_type: int, customer_name: str, items_json: str) -> str:
    """创建出库单草稿（status=0, 不动库存）。创建前会逐明细校验指定库位的可用库存(在库量-冻结量), 任一明细不足则整体不创建并说明原因。用户说"帮我建一笔出库单/销售出库"时调用。

    Args:
        warehouse_name: 出库仓库名称(必须能唯一匹配一个仓库)
        out_type: 出库类型: 1=销售出库, 2=调拨出库, 3=报废出库, 4=其他出库
        customer_name: 客户名称(销售出库必填, 调拨/报废/其他出库传空字符串)
        items_json: 明细列表 JSON 字符串, 如 [{"goods_name":"充电器","qty":10,"batch_no":"PC20261101A","location_code":"A-01-01"}], 其中 batch_no 选填(不填按库位汇总校验), goods_name/qty/location_code 必填
    """
    if out_type not in OUT_TYPE_LABELS:  # 类型合法性前置校验
        return "出库类型 out_type 取值不正确, 可选: 1=销售出库, 2=调拨出库, 3=报废出库, 4=其他出库。"  # 返回全部合法取值引导 LLM 修正
    wh_name = (warehouse_name or "").strip()  # 归一化仓库名称
    if not wh_name:  # 空仓库名会命中全部仓库, 必须前置拦截
        return "未提供仓库名称(参数 warehouse_name)。"
    cust_name = (customer_name or "").strip()  # 归一化客户名称
    if out_type == 1 and not cust_name:  # 销售出库必须有客户
        return "销售出库需提供客户名称(参数 customer_name)。"  # 说明缺什么与对应参数名

    with SessionLocal() as db:  # 校验+写库同一会话同一事务边界
        # ---- 1. 唯一定位仓库 ----
        wh_list = _search_candidates(db, Warehouse, Warehouse.warehouse_name, Warehouse.warehouse_id, wh_name)
        if not wh_list:  # 一个都没匹配到: 仓库名大概率写错
            return f"未找到仓库「{wh_name}」, 请核实仓库名称。"
        if len(wh_list) > 1:  # 仓库名歧义时把候选返回, 不擅自选择
            return f"仓库名「{wh_name}」命中多条, 请改用更精确的名称: {_candidates_hint(wh_list, 'warehouse_name', 'warehouse_id')}"
        warehouse = wh_list[0]  # 唯一命中, 取该仓库作为出库仓库

        # ---- 2. 解析客户(仅销售出库) ----
        customer_id = None  # 客户ID(调拨/报废/其他出库保持 None)
        if out_type == 1:  # 销售出库: 按名称唯一定位客户
            cus_list = _search_candidates(db, Customer, Customer.customer_name, Customer.customer_id, cust_name)
            if not cus_list:  # 客户名无命中
                return f"未找到客户「{cust_name}」。"
            if len(cus_list) > 1:  # 客户名歧义, 返回候选
                return f"客户名「{cust_name}」命中多条, 请改用更精确的名称: {_candidates_hint(cus_list, 'customer_name', 'customer_id')}"
            customer_id = cus_list[0].customer_id  # 唯一命中的客户, 记下其ID

        # ---- 3. 解析明细(商品/库位/数量校验) ----
        rows, err = _resolve_draft_items(db, warehouse, items_json, with_price=False)  # 出库明细无单价
        if err:  # 明细解析失败, 原因直接转告用户
            return err

        # ---- 4. 校验可用库存(可用量=qty-frozen_qty): 合并同维度需求, 防多行分别通过但合计超卖 ----
        def _available(goods_id: int, location_id: int, batch_no: str | None) -> int:
            """查询指定仓库+库位+商品在给定批次(None=全部批次)下的可用库存合计。"""
            cond = [  # 仓库+库位+商品三维必查
                Inventory.warehouse_id == warehouse.warehouse_id,  # 维度1: 限定出库仓库
                Inventory.location_id == location_id,  # 维度2: 限定明细指定库位
                Inventory.goods_id == goods_id,  # 维度3: 限定明细商品
            ]
            if batch_no is not None:  # 指定批次: 校验口径精确到批次
                cond.append(Inventory.batch_no == batch_no)  # 追加维度4: 批次
            return int(db.execute(  # 汇总该维度下全部匹配记录的可用量之和
                select(func.coalesce(func.sum(Inventory.qty - Inventory.frozen_qty), 0)).where(and_(*cond))  # SUM(在库-冻结), 无记录 coalesce 兜底 0
            ).scalar() or 0)  # scalar 取标量并兜底 0

        explicit_need: dict[tuple[int, int, str], int] = {}  # 指定批次需求: (商品,库位,批次) -> 合计
        any_batch_need: dict[tuple[int, int], int] = {}  # 未指定批次需求: (商品,库位) -> 合计
        batch_meta: dict[tuple[int, int, str], dict] = {}  # 指定批次维度 -> 代表行(错误提示用)
        loc_meta: dict[tuple[int, int], dict] = {}  # 商品+库位维度 -> 代表行(错误提示用)
        for r in rows:  # 逐行归类汇总需求
            loc_key = (r["goods_id"], r["location_id"])  # 商品+库位维度
            loc_meta.setdefault(loc_key, r)  # 保留首行用于提示
            if r["batch_no"]:  # 指定了批次: 归入精确批次维度
                batch_key = (r["goods_id"], r["location_id"], r["batch_no"])
                explicit_need[batch_key] = explicit_need.get(batch_key, 0) + r["qty"]  # 累加同批次需求
                batch_meta.setdefault(batch_key, r)  # 保留首行用于提示
            else:  # 未指定批次: 可动用该库位全部批次
                any_batch_need[loc_key] = any_batch_need.get(loc_key, 0) + r["qty"]  # 累加未指定批次需求

        reserved: dict[tuple[int, int], int] = {}  # 指定批次已占用量: (商品,库位) -> 数量
        for (goods_id, location_id, batch_no), need in explicit_need.items():  # 先校验指定批次需求
            r = batch_meta[(goods_id, location_id, batch_no)]  # 取提示用代表行
            available = _available(goods_id, location_id, batch_no)  # 该批次可用量
            if available < need:  # 不足则整体不落库, 返回明确中文原因供 LLM 转告用户
                return (f"创建失败: 商品「{r['goods_name']}」在仓库「{warehouse.warehouse_name}」库位"
                        f"「{r['location_code']}」批次「{batch_no}」的可用库存仅 {available}, 小于本次出库数量 {need}。"
                        f"草稿未创建, 可减少数量或更换库位/批次后重试。")  # 三段拼接: 失败原因+可用量+建议
            loc_key = (goods_id, location_id)  # 累计该库位已预留的指定批次数量
            reserved[loc_key] = reserved.get(loc_key, 0) + need

        for (goods_id, location_id), need in any_batch_need.items():  # 再校验未指定批次需求(需扣除指定批次占用)
            r = loc_meta[(goods_id, location_id)]  # 取提示用代表行
            available = _available(goods_id, location_id, None) - reserved.get((goods_id, location_id), 0)  # 全部批次可用量扣除已预留
            if available < need:  # 不足则整体不落库
                return (f"创建失败: 商品「{r['goods_name']}」在仓库「{warehouse.warehouse_name}」库位"
                        f"「{r['location_code']}」全部批次的可用库存仅 {available}, 小于本次出库数量 {need}。"
                        f"草稿未创建, 可减少数量或更换库位/批次后重试。")  # 三段拼接: 失败原因+可用量+建议

        # ---- 5. 校验全部通过: 同一事务写主表 + 明细(CK 单号规则与人工建单一致) ----
        order_no = _next_order_no(db, StockOut.stock_out_no, "CK" + datetime.now().strftime("%Y%m%d"))  # CK+今日日期前缀取下一流水
        order = StockOut(  # status 默认 0=草稿; 不写 inventory、不写 inventory_log
            stock_out_no=order_no,  # 新生成的出库单号
            out_type=out_type,  # 出库类型(前面已校验合法)
            customer_id=customer_id,  # 客户ID(销售出库=客户/其他类型=None)
            warehouse_id=warehouse.warehouse_id,  # 出库仓库ID
            total_qty=sum(r["qty"] for r in rows),  # 总数量=明细数量汇总
            status=0,  # 固定草稿态: 需人工审核后才真正出库
            create_by="AI助手",  # 与人工制单区分, 页面上一眼可辨
        )
        db.add(order)  # 主表对象进入会话待写区
        db.flush()  # 取回自增主键 stock_out_id
        for r in rows:  # 逐行写入拣货明细(未指定批次存空串, 人工审核时再确认)
            db.add(StockOutItem(  # 每行明细挂到主表主键下
                stock_out_id=order.stock_out_id,  # 所属出库单ID(flush 后已取到)
                goods_id=r["goods_id"],  # 商品ID(解析阶段已唯一定位)
                qty=r["qty"],  # 出库数量(正整数)
                batch_no=r["batch_no"],  # 批次号(未指定统一空串)
                location_id=r["location_id"],  # 拣货库位ID(库存校验已通过)
            ))
        db.commit()  # 原子提交: 主表+明细要么全落库要么全不落

    return json.dumps({  # 成功: 返回单号与明细摘要供前端核对
        "创建成功": True,  # 成功标志(LLM 据此告知用户建单完成)
        "单号": order_no,  # 新生成的出库单号(前端到出库管理页核对)
        "类型": OUT_TYPE_LABELS[out_type],  # 出库类型中文
        "仓库": warehouse.warehouse_name,  # 出库仓库名称
        "总数量": sum(r["qty"] for r in rows),  # 明细数量汇总
        "明细摘要": [f"{r['goods_name']} x{r['qty']} ← {r['location_code']}" for r in rows],  # 每行"商品 x数量 ← 库位"
        "提示": "草稿已保存(status=草稿), 尚未扣减库存, 请到出库管理页面人工审核后完成出库。",  # 强调不动库存, 引导人工审核
    }, ensure_ascii=False)
