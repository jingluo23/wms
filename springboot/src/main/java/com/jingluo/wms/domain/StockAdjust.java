package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

import java.util.Date;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 9:17
 * @Desc: 库存调整单对象 stock_adjust
 * @Note: 单表结构, 无子表明细: 一张调整单只调整一个库存维度(仓库+库位+商品+批次)。
 * @Note: 状态机: 0草稿 → 1待审核 → 2已审核 → 3已执行(终态) / 4已取消(终态), 驳回 1→0,
 * @Note: 与出入库单同一套模式。
 * @Note: 数量符号约定: qty 带符号存储, 由后端按调整类型规范(报损/盘亏为负, 报溢/赠品/盘盈为正,
 * @Note: 其他保留传入符号), 前端录单只填正数; 盘盈(4)/盘亏(5)为盘点模块预留类型。
 */
@Data
@TableName(BaseConstant.STOCK_ADJUST_TABLE_NAME)
@SuppressWarnings("unused")
public class StockAdjust {

    //调整单ID(主键)
    @TableId(value = BaseConstant.STOCK_ADJUST_ID_COLUMN, type = IdType.AUTO)
    private Long adjustId;

    //调整单号(TZ+日期+4位流水, 全系统唯一, 由后端自动生成)
    @TableField(BaseConstant.STOCK_ADJUST_NO_COLUMN)
    private String adjustNo;

    //调整类型(1报损 2报溢 3赠品 4盘盈 5盘亏 6其他)
    @TableField(BaseConstant.STOCK_ADJUST_TYPE_COLUMN)
    private Integer adjustType;

    //仓库ID(关联warehouse.warehouse_id)
    @TableField(BaseConstant.WAREHOUSE_ID_COLUMN)
    private Long warehouseId;

    //库位ID(关联location.location_id)
    @TableField(BaseConstant.LOCATION_ID_COLUMN)
    private Long locationId;

    //商品ID(关联goods.goods_id)
    @TableField(BaseConstant.GOODS_ID_COLUMN)
    private Long goodsId;

    //批次号(录单必填, 调整单按批次维度修正账实)
    @TableField(BaseConstant.STOCK_ADJUST_BATCH_NO_COLUMN)
    private String batchNo;

    //调整数量(带符号: 报损/盘亏为负, 报溢/赠品/盘盈为正, 不允许为0)
    @TableField(BaseConstant.STOCK_ADJUST_QTY_COLUMN)
    private Integer qty;

    //调整原因(账实修正留痕, 录单必填)
    @TableField(BaseConstant.STOCK_ADJUST_REASON_COLUMN)
    private String reason;

    //状态(0草稿 1待审核 2已审核 3已执行 4已取消)
    @TableField(BaseConstant.STOCK_ADJUST_STATUS_COLUMN)
    private Integer status;

    //制单人(插入时由后端从登录上下文取用户名填充)
    @TableField(BaseConstant.STOCK_ADJUST_CREATE_BY_COLUMN)
    private String createBy;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.STOCK_ADJUST_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.STOCK_ADJUST_REMARK_COLUMN)
    private String remark;

    //仓库名称(非数据库字段, 列表联表查询填充, 前端直接显示)
    @TableField(exist = false)
    private String warehouseName;

    //库位编码(非数据库字段, 同上)
    @TableField(exist = false)
    private String locationCode;

    //商品编码(非数据库字段, 同上)
    @TableField(exist = false)
    private String goodsCode;

    //商品名称(非数据库字段, 同上)
    @TableField(exist = false)
    private String goodsName;

    //商品关键词(非数据库字段, 查询条件, 模糊匹配商品编码或名称)
    @TableField(exist = false)
    private String goodsKeyword;

    //创建时间范围-起(非数据库字段, 列表时间段查询条件专用, 格式 yyyy-MM-dd)
    @TableField(exist = false)
    private String beginTime;

    //创建时间范围-止(非数据库字段, 同上)
    @TableField(exist = false)
    private String endTime;
}
