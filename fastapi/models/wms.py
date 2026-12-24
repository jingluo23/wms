"""
WMS 业务表 ORM 模型（库存域: 商品/分类/仓库/库区/库位/实时库存/库存流水；单据域: 入库/出库/移库/调整/盘点/冻结及其往来对象）

为仓储多Agent数据工具提供查询与代建草稿映射；
单据域写操作仅限 status=0 草稿, 绝不动 inventory / inventory_log。
"""
# 标准库: 日期/日期时间类型注解(入库明细的生产/失效日期为 date, 其余为 datetime)
from datetime import date, datetime
# 标准库: 高精度小数(入库明细单价 Numeric(12,2) 的 Python 侧类型)
from decimal import Decimal

# 第三方: SQLAlchemy 列类型与 ORM 映射注解
from sqlalchemy import BigInteger, Date, DateTime, Integer, Numeric, SmallInteger, String, func
from sqlalchemy.orm import Mapped, mapped_column

# 项目内: ORM 声明基类
from core.database import Base


class Goods(Base):
    """
    商品（Agent 各查询工具的入口维度, 含安全库存上下限）
    """
    __tablename__ = "goods"

    # 商品ID(自增)
    goods_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 商品编码(全局唯一)
    goods_code: Mapped[str] = mapped_column(String(50))

    # 商品名称
    goods_name: Mapped[str] = mapped_column(String(100))

    # 商品分类ID(关联goods_category)
    category_id: Mapped[int] = mapped_column(BigInteger)

    # 规格型号
    spec: Mapped[str | None] = mapped_column(String(100), default=None)

    # 基本单位(个/条/盒/米...)
    unit: Mapped[str | None] = mapped_column(String(20), default=None)

    # 安全库存下限(低库存预警依据)
    min_stock: Mapped[int] = mapped_column(Integer, default=0)

    # 库存上限(NULL=不设上限)
    max_stock: Mapped[int | None] = mapped_column(Integer, default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class GoodsCategory(Base):
    """
    商品分类（parent_id 两级树形结构, 0=顶级分类）
    """
    __tablename__ = "goods_category"

    # 分类ID(自增)
    category_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 父分类ID(0=顶级分类)
    parent_id: Mapped[int] = mapped_column(BigInteger, default=0)

    # 分类名称
    category_name: Mapped[str] = mapped_column(String(100))

    # 显示排序
    sort: Mapped[int] = mapped_column(Integer, default=0)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class Warehouse(Base):
    """
    仓库（层级结构顶层: 仓库-库区-库位）
    """
    __tablename__ = "warehouse"

    # 仓库ID(自增)
    warehouse_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 仓库编码(全局唯一)
    warehouse_code: Mapped[str] = mapped_column(String(50))

    # 仓库名称
    warehouse_name: Mapped[str] = mapped_column(String(100))

    # 仓库地址
    address: Mapped[str | None] = mapped_column(String(255), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class Area(Base):
    """
    库区（隶属于仓库, warehouse_id 关联; 编码仓库内唯一）
    """
    __tablename__ = "area"

    # 库区ID(自增)
    area_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 所属仓库ID(关联warehouse)
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 库区编码(仓库内唯一)
    area_code: Mapped[str] = mapped_column(String(50))

    # 库区名称
    area_name: Mapped[str] = mapped_column(String(100))

    # 库区类型(1存储区 2拣货区 3暂存区 4不合格品区 5退货区)
    area_type: Mapped[int] = mapped_column(SmallInteger)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class Location(Base):
    """
    库位（隶属于库区, area_id 关联; 编码库区内唯一）
    """
    __tablename__ = "location"

    # 库位ID(自增)
    location_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 所属库区ID(关联area)
    area_id: Mapped[int] = mapped_column(BigInteger)

    # 库位编码(库区内唯一, 如 A-01-01)
    location_code: Mapped[str] = mapped_column(String(50))

    # 库位类型(1存储 2拣货 3暂存 4不合格)
    location_type: Mapped[int] = mapped_column(SmallInteger)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class Inventory(Base):
    """
    实时库存（仓库+库位+商品+批次 唯一维度上的数量记录）
    """
    __tablename__ = "inventory"

    # 库存ID(自增)
    inventory_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 仓库ID
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 库位ID
    location_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID(idx_inv_goods 索引)
    goods_id: Mapped[int] = mapped_column(BigInteger, index=True)

    # 批次号(无批次商品存空串)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 在库数量
    qty: Mapped[int] = mapped_column(Integer, default=0)

    # 冻结数量(可用数量=qty-frozen_qty)
    frozen_qty: Mapped[int] = mapped_column(Integer, default=0)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 最后变动时间(库端自动维护)
    update_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now(), onupdate=func.now())


class InventoryLog(Base):
    """
    库存流水（每次库存变动的不可变记录, 入库+ 出库-）
    """
    __tablename__ = "inventory_log"

    # 流水ID(自增)
    log_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 业务类型(1入库 2出库 3调整 4移库 5盘点)
    biz_type: Mapped[int] = mapped_column(SmallInteger)

    # 业务单号(如 RK202610290001)
    biz_no: Mapped[str] = mapped_column(String(50))

    # 仓库ID
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 库位ID
    location_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 批次号
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 变动前数量
    before_qty: Mapped[int] = mapped_column(Integer)

    # 变动数量(入库正 出库负)
    change_qty: Mapped[int] = mapped_column(Integer)

    # 变动后数量
    after_qty: Mapped[int] = mapped_column(Integer)

    # 操作时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())


class Supplier(Base):
    """
    供应商（采购入库的往来对象, stock_in.biz_id 指向本表）
    """
    __tablename__ = "supplier"

    # 供应商ID(自增)
    supplier_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 供应商编码(全局唯一)
    supplier_code: Mapped[str] = mapped_column(String(50))

    # 供应商名称
    supplier_name: Mapped[str] = mapped_column(String(100))

    # 联系人
    contact: Mapped[str | None] = mapped_column(String(50), default=None)

    # 联系电话
    phone: Mapped[str | None] = mapped_column(String(20), default=None)

    # 地址
    address: Mapped[str | None] = mapped_column(String(255), default=None)

    # 状态(0停用 1启用)
    status: Mapped[int] = mapped_column(SmallInteger, default=1)

    # 创建者
    create_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 更新者
    update_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 更新时间(库端自动维护)
    update_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now(), onupdate=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class Customer(Base):
    """
    客户（销售出库/销售退货入库的往来对象）
    """
    __tablename__ = "customer"

    # 客户ID(自增)
    customer_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 客户名称
    customer_name: Mapped[str] = mapped_column(String(100))

    # 联系人
    contact: Mapped[str | None] = mapped_column(String(50), default=None)

    # 联系电话
    phone: Mapped[str | None] = mapped_column(String(20), default=None)

    # 地址
    address: Mapped[str | None] = mapped_column(String(255), default=None)

    # 创建者
    create_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class StockIn(Base):
    """
    入库单（主表; Agent 代建仅产 status=0 草稿, 审核入库走人工流程）
    """
    __tablename__ = "stock_in"

    # 入库单ID(自增)
    stock_in_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 入库单号(RK+yyyyMMdd+4位流水, 全局唯一)
    stock_in_no: Mapped[str] = mapped_column(String(50))

    # 入库类型(1采购入库 2销售退货入库 3调拨入库 4其他入库)
    in_type: Mapped[int] = mapped_column(Integer)

    # 往来对象ID(采购=供应商ID, 退货=客户ID, 调拨/其他=NULL)
    biz_id: Mapped[int | None] = mapped_column(BigInteger, default=None)

    # 仓库ID(整单共用一个仓库)
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 总数量(明细汇总)
    total_qty: Mapped[int] = mapped_column(Integer, default=0)

    # 状态(0草稿 1待审核 2已审核 3已入库 4已取消)
    status: Mapped[int] = mapped_column(SmallInteger, default=0)

    # 制单人
    create_by: Mapped[str | None] = mapped_column(String(64), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class StockInItem(Base):
    """
    入库单明细（每行一个商品的上架计划, 批次/生产/失效日期为入库建档信息）
    """
    __tablename__ = "stock_in_item"

    # 明细ID(自增)
    item_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 入库单ID(关联stock_in)
    stock_in_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID(关联goods)
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 入库数量
    qty: Mapped[int] = mapped_column(Integer)

    # 单价(选填)
    price: Mapped[Decimal | None] = mapped_column(Numeric(12, 2), default=None)

    # 批次号(选填, 未填存空串)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 生产日期(选填)
    production_date: Mapped[date | None] = mapped_column(Date, default=None)

    # 失效日期(选填)
    expire_date: Mapped[date | None] = mapped_column(Date, default=None)

    # 上架库位ID(关联location)
    location_id: Mapped[int] = mapped_column(BigInteger)


class StockOut(Base):
    """
    出库单（主表; Agent 代建仅产 status=0 草稿且先校验可用库存）
    """
    __tablename__ = "stock_out"

    # 出库单ID(自增)
    stock_out_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 出库单号(CK+yyyyMMdd+4位流水, 全局唯一)
    stock_out_no: Mapped[str] = mapped_column(String(50))

    # 出库类型(1销售出库 2调拨出库 3报废出库 4其他出库)
    out_type: Mapped[int] = mapped_column(Integer)

    # 客户ID(销售出库必填, 其余类型NULL)
    customer_id: Mapped[int | None] = mapped_column(BigInteger, default=None)

    # 仓库ID(整单共用一个仓库)
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 总数量(明细汇总)
    total_qty: Mapped[int] = mapped_column(Integer, default=0)

    # 状态(0草稿 1待审核 2已审核 3已出库 4已取消)
    status: Mapped[int] = mapped_column(SmallInteger, default=0)

    # 制单人
    create_by: Mapped[str | None] = mapped_column(String(64), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class StockOutItem(Base):
    """
    出库单明细（每行从指定拣货库位出指定商品/批次的计划）
    """
    __tablename__ = "stock_out_item"

    # 明细ID(自增)
    item_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 出库单ID(关联stock_out)
    stock_out_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID(关联goods)
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 出库数量
    qty: Mapped[int] = mapped_column(Integer)

    # 批次号(选填, 未填存空串)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 拣货库位ID(关联location)
    location_id: Mapped[int] = mapped_column(BigInteger)


class StockMove(Base):
    """
    移库单（无明细表, 单行即一条移库指令: 源库位 → 目标库位）
    """
    __tablename__ = "stock_move"

    # 移库单ID(自增)
    move_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 移库单号(YK+yyyyMMdd+4位流水, 全局唯一)
    move_no: Mapped[str] = mapped_column(String(50))

    # 仓库ID(移库不跨仓)
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 批次号(空串=无批次商品)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 源库位ID
    from_location_id: Mapped[int] = mapped_column(BigInteger)

    # 目标库位ID
    to_location_id: Mapped[int] = mapped_column(BigInteger)

    # 移库数量(正数)
    qty: Mapped[int] = mapped_column(Integer)

    # 状态(0待移库 1已完成 2已取消)
    status: Mapped[int] = mapped_column(SmallInteger, default=0)

    # 制单人
    create_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class StockAdjust(Base):
    """
    库存调整单（无明细表, 单行即一条调整指令, 数量带符号）
    """
    __tablename__ = "stock_adjust"

    # 调整单ID(自增)
    adjust_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 调整单号(TZ+yyyyMMdd+4位流水, 全局唯一)
    adjust_no: Mapped[str] = mapped_column(String(50))

    # 调整类型(1报损 2报溢 3赠品 4盘盈 5盘亏 6其他)
    adjust_type: Mapped[int] = mapped_column(SmallInteger)

    # 仓库ID
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 库位ID
    location_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 批次号(空串=无批次商品)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 调整数量(报损/盘亏为负, 报溢/赠品/盘盈为正)
    qty: Mapped[int] = mapped_column(Integer)

    # 调整原因
    reason: Mapped[str | None] = mapped_column(String(500), default=None)

    # 状态(0草稿 1待审核 2已审核 3已执行 4已取消)
    status: Mapped[int] = mapped_column(SmallInteger, default=0)

    # 制单人
    create_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class StockCheck(Base):
    """
    盘点单（主表; 创建时按范围固化库存快照到 stock_check_item）
    """
    __tablename__ = "stock_check"

    # 盘点单ID(自增)
    check_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 盘点单号(PD+yyyyMMdd+4位流水, 全局唯一)
    check_no: Mapped[str] = mapped_column(String(50))

    # 盘点范围(1全仓 2按库区 3按商品分类 4按指定商品)
    scope: Mapped[int] = mapped_column(SmallInteger)

    # 仓库ID
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 库区ID(scope=2时必填, 其余NULL)
    area_id: Mapped[int | None] = mapped_column(BigInteger, default=None)

    # 商品分类ID(scope=3时必填, 其余NULL)
    category_id: Mapped[int | None] = mapped_column(BigInteger, default=None)

    # 指定商品ID集合(scope=4时必填, 逗号分隔)
    goods_ids: Mapped[str | None] = mapped_column(String(1000), default=None)

    # 盘点明细条数(快照时固化)
    total_items: Mapped[int] = mapped_column(Integer, default=0)

    # 状态(0待盘点 1盘点中 2待审核 3已完成 4已取消)
    status: Mapped[int] = mapped_column(SmallInteger, default=0)

    # 制单人
    create_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)


class StockCheckItem(Base):
    """
    盘点单明细（创建时的库存快照, 实盘后回填实际数量与差异）
    """
    __tablename__ = "stock_check_item"

    # 明细ID(自增)
    item_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 盘点单ID(关联stock_check)
    check_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 库位ID
    location_id: Mapped[int] = mapped_column(BigInteger)

    # 批次号(空串=无批次商品)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 账面数量(快照固化)
    book_qty: Mapped[int] = mapped_column(Integer)

    # 实盘数量(未录入为NULL)
    actual_qty: Mapped[int | None] = mapped_column(Integer, default=None)

    # 差异数量(实盘-账面, 提交时计算)
    diff_qty: Mapped[int | None] = mapped_column(Integer, default=None)


class StockFreeze(Base):
    """
    库存冻结记录（无明细表, 单行即一条冻结指令, 解冻累计满额自动翻状态）
    """
    __tablename__ = "stock_freeze"

    # 冻结单ID(自增)
    freeze_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 冻结单号(DJ+yyyyMMdd+4位流水, 全局唯一)
    freeze_no: Mapped[str] = mapped_column(String(50))

    # 仓库ID
    warehouse_id: Mapped[int] = mapped_column(BigInteger)

    # 库位ID
    location_id: Mapped[int] = mapped_column(BigInteger)

    # 商品ID
    goods_id: Mapped[int] = mapped_column(BigInteger)

    # 批次号(空串=无批次商品)
    batch_no: Mapped[str] = mapped_column(String(50), default="")

    # 冻结数量(正数)
    qty: Mapped[int] = mapped_column(Integer)

    # 累计已解冻数量(0 ≤ unfreeze_qty ≤ qty)
    unfreeze_qty: Mapped[int] = mapped_column(Integer, default=0)

    # 冻结类型(1质量存疑 2客诉 3待报废 4其他)
    freeze_type: Mapped[int] = mapped_column(SmallInteger)

    # 冻结原因说明
    reason: Mapped[str | None] = mapped_column(String(500), default=None)

    # 状态(0冻结中 1已解冻)
    status: Mapped[int] = mapped_column(SmallInteger, default=0)

    # 解冻人(最后一次解冻)
    unfreeze_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 解冻时间(最后一次解冻)
    unfreeze_time: Mapped[datetime | None] = mapped_column(DateTime, default=None)

    # 冻结人
    create_by: Mapped[str | None] = mapped_column(String(50), default=None)

    # 冻结时间(库端默认)
    create_time: Mapped[datetime | None] = mapped_column(DateTime, server_default=func.now())

    # 备注
    remark: Mapped[str | None] = mapped_column(String(500), default=None)
