"""
通用工具函数

除日期工具外, 还沉淀了各业务模块通用的泛型工具:
- 键名转换: snake_to_camel / camel_to_snake
- 行转换: row_to_dict(数据库行 -> camelCase 字典)
- 请求体转换: body_fields(请求体 -> 数据库列字典, 仅非 null 字段)
- 查询条件工厂: eq_if / like_if / between_if(值非空才生成条件) + where_if(条件拼接)
- 分页与 CRUD: paginate / insert_row / update_by_pk / delete_by_pks
- 路由辅助: split_ids(删除接口的 "1,2,3" 路径参数解析)

新增业务模块时优先复用这些函数, service 内只写真正有业务差异的部分。
"""
# 标准库: 正则表达式(camelCase 键名转换)
import re
# 标准库: 日期时间类型与字符串解析
from datetime import datetime

# 第三方: 请求体模型基类(类型标注)
from pydantic import BaseModel
# 第三方: 通用 CRUD/计数列表达式
from sqlalchemy import delete, func, select, update
# 第三方: 会话类型标注
from sqlalchemy.orm import Session


# 统一日期输出格式
DT_FORMAT = "%Y-%m-%d %H:%M:%S"


def fmt_dt(value) -> str | None:
    """将 datetime 格式化为 'yyyy-MM-dd HH:mm:ss' 字符串。

    Args:
        value: 待格式化的值; None 或字符串原样返回。

    Returns:
        统一格式的时间字符串, 或 None/原字符串。
    """
    # 可空列的空值原样返回
    if value is None:
        return None

    # 已是字符串则无需转换
    if isinstance(value, str):
        return value

    # datetime 按统一格式输出
    return value.strftime(DT_FORMAT)


def parse_dt(value: str | None) -> datetime | None:
    """将 'yyyy-MM-dd HH:mm:ss' 或 'yyyy-MM-dd' 字符串解析为 datetime。

    Args:
        value: 待解析的时间字符串。

    Returns:
        解析成功的 datetime, 解析失败或空值返回 None。
    """
    # 空字符串/None 直接放弃解析
    if not value:
        return None

    # 依次尝试: 完整时间格式 -> 纯日期格式
    for pattern in (DT_FORMAT, "%Y-%m-%d"):
        try:
            # 匹配成功立即返回
            return datetime.strptime(value, pattern)
        except ValueError:
            # 当前格式不匹配, 尝试下一个
            continue

    # 所有格式均失败, 返回 None
    return None


# ==================== 键名转换 ====================


def snake_to_camel(key: str) -> str:
    """将 snake_case 键名转换为 camelCase。

    Args:
        key: snake_case 形式的键名, 如 user_name。

    Returns:
        camelCase 形式的键名, 如 userName。
    """
    # 按下划线拆分(首段保留原样)
    head, *rest = key.split("_")

    # 首段 + 后续段首字母大写拼接
    return head + "".join(i.capitalize() for i in rest)


def camel_to_snake(key: str) -> str:
    """将 camelCase 键名转换为 snake_case。

    Args:
        key: camelCase 形式的键名, 如 userName。

    Returns:
        snake_case 形式的键名, 如 user_name。
    """
    # 大写字母前插下划线(首字母除外)后转小写
    return re.sub(r"(?<!^)(?=[A-Z])", "_", key).lower()


# ==================== 行 / 请求体转换 ====================


def row_to_dict(row, extra: dict | None = None) -> dict:
    """将数据库行转换为 camelCase 字典, datetime 值自动格式化。

    Args:
        row: SQLAlchemy 查询返回的行对象。
        extra: 需要补充的附加字段, 用于映射不出来的占位字段或 join 计算列,
            如 role 的 menuIds、menu 的 children。

    Returns:
        键名为 camelCase 的字典。
    """
    # 结果字典
    d: dict = {}

    # 遍历行的 列名->值 映射
    for k, v in dict(row._mapping).items():
        # 键转 camelCase, datetime 统一格式
        d[snake_to_camel(k)] = fmt_dt(v) if isinstance(v, datetime) else v

    # 有附加字段则合并(不覆盖已转换的同名列)
    if extra:
        d.update(extra)

    return d


# 参与日期解析的请求体字段(camelCase): 字符串 -> datetime, 新增日期字段在此登记
_DATE_FIELDS = {"createTime", "updateTime"}


def body_fields(body: BaseModel, skip: tuple = ()) -> dict:
    """将 Pydantic 请求体转换为数据库列字典(仅非 null 字段, 键转 snake_case)。

    Args:
        body: Pydantic 请求体模型。
        skip: 不需要写入数据库的字段名(主键、非列字段如 menuIds 等)。

    Returns:
        键名为 snake_case 的字段字典。
    """
    # 结果字典
    fields: dict = {}

    # 只遍历非 null 字段
    for key, value in body.model_dump(exclude_none=True).items():
        # 跳过主键等不写入数据库的字段
        if key in skip:
            continue

        # 日期字段特判: 字符串 -> datetime
        if key in _DATE_FIELDS:
            # 解析失败返回 None
            dt = parse_dt(value)

            # 解析成功才写入
            if dt is not None:
                fields[camel_to_snake(key)] = dt
        else:
            # 其余字段键转 snake_case 后原样写入
            fields[camel_to_snake(key)] = value

    return fields


# ==================== 查询条件工厂 ====================


def eq_if(col, value):
    """值非 None 时生成等值条件, 否则返回 None。

    Args:
        col: 数据库列。
        value: 等值匹配的目标值。

    Returns:
        SQLAlchemy 条件表达式或 None。
    """
    return col == value if value is not None else None


def like_if(col, value: str | None):
    """值非空字符串时生成模糊查询条件, 否则返回 None。

    Args:
        col: 数据库列。
        value: 模糊匹配的关键词。

    Returns:
        SQLAlchemy 条件表达式或 None。
    """
    return col.like(f"%{value}%") if value else None


def between_if(col, begin, end):
    """生成范围条件: begin/end 至少一个非空才生成条件, 空的一端自动开放。

    Args:
        col: 数据库列。
        begin: 范围下界(含), None 表示不设下界。
        end: 范围上界(含), None 表示不设上界。

    Returns:
        SQLAlchemy 条件表达式或 None。
    """
    # 两端都为空不生成条件
    if begin is None and end is None:
        return None

    # 单端非空: 用 >= / <= 开放区间, 避免 BETWEEN NULL 导致条件恒不成立
    if begin is None:
        return col <= end
    if end is None:
        return col >= begin

    # 两端都非空: 闭区间条件
    return col.between(begin, end)


def where_if(sql, *conds):
    """过滤掉 None 条件后拼接 where 子句; 无有效条件时原样返回。

    Args:
        sql: 已构建的 Select 查询。
        *conds: 由 eq_if/like_if/between_if 等生成的条件表达式。

    Returns:
        拼接了 where 条件的查询对象。
    """
    # 只保留非空条件
    valid = [c for c in conds if c is not None]

    # 有条件才拼 where
    return sql.where(*valid) if valid else sql


# ==================== 通用分页 / CRUD ====================


def paginate(db: Session, sql, page_num: int, page_size: int) -> tuple[int, list]:
    """执行 count + offset/limit 分页查询。

    Args:
        db: 数据库会话。
        sql: 已拼好 join/where/order_by 的查询, 计数时自动去掉排序。
        page_num: 页码, 内部下限防护为最小 1。
        page_size: 每页条数, 内部防护范围为 [1, 500]。

    Returns:
        (总条数, 当前页行列表)。
    """
    # 页码下限防护(0/负数会导致 offset 为负触发 SQL 报错)
    page_num = max(1, page_num)

    # 页大小下限 1, 上限 500(防止 pageSize 传超大值拖库)
    page_size = min(max(1, page_size), 500)

    # 去掉排序后子查询计数
    total = db.scalar(select(func.count()).select_from(sql.order_by(None).subquery())) or 0

    # 跳过前 (页码-1)*页大小 条
    rows = db.execute(sql.offset((page_num - 1) * page_size).limit(page_size)).all()

    return total, list(rows)


def insert_row(db: Session, model, fields: dict) -> int:
    """插入一行记录并直接提交。

    Args:
        db: 数据库会话。
        model: ORM 模型类。
        fields: 待写入的列字典。

    Returns:
        恒定返回 1(插入一条记录)。
    """
    # 构造实体加入会话
    db.add(model(**fields))

    # 单条单表写操作直接提交
    db.commit()

    return 1


def update_by_pk(db: Session, model, pk_col, pk_value, fields: dict) -> int:
    """按主键动态更新非 null 字段并直接提交。

    Args:
        db: 数据库会话。
        model: ORM 模型类。
        pk_col: 主键列。
        pk_value: 主键值。
        fields: 待更新的列字典, 值为 None 的字段会被过滤。

    Returns:
        数据库受影响行数。
    """
    # 过滤 null 值(动态更新)
    fields = {k: v for k, v in fields.items() if v is not None}
    # 无可更新字段直接返回
    if not fields:
        return 0

    # 按主键更新非空列
    result = db.execute(update(model).where(pk_col == pk_value).values(**fields))

    # 提交事务
    db.commit()

    return result.rowcount


def delete_by_pks(db: Session, model, pk_col, ids: list) -> int:
    """按主键批量删除并直接提交。

    Args:
        db: 数据库会话。
        model: ORM 模型类。
        pk_col: 主键列。
        ids: 待删除的主键列表。

    Returns:
        数据库受影响行数。
    """
    # 按ID批量删除
    result = db.execute(delete(model).where(pk_col.in_(ids)))

    # 提交事务
    db.commit()

    return result.rowcount


def split_ids(raw: str) -> list[int]:
    """解析删除接口的逗号分隔 ID 路径参数: "1,2,3" -> [1, 2, 3]。

    容忍空串与多余逗号; 含非数字片段时抛 ValueError(由全局异常处理器兜底)。

    Args:
        raw: 逗号分隔的主键字符串。

    Returns:
        整数主键列表。
    """
    # 逐段去空白后转整数
    return [int(x) for x in raw.split(",") if x.strip()]
