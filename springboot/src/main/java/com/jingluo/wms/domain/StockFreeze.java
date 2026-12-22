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
 * @Date: 2026/12/21 9:34
 * @Desc: 库存冻结记录对象 stock_freeze
 * @Note: 单表结构: 一条记录冻结一个库存维度(仓库+库位+商品+批次)的部分数量。
 * @Note: 即时生效模式, 无审核流: 登记冻结立即累加 inventory.frozen_qty(可用数量相应减少),
 * @Note: 冻结不可撤单、不可修改, 只能解冻; 与出入库/移库的审核流单据不同。
 * @Note: 状态机: 0冻结中 → 1已解冻(累计解冻 = 冻结数量时翻转, 终态)。
 * @Note: 解冻支持多次部分解冻: unfreeze_qty 为累计解冻数量(不超过 qty),
 * @Note: unfreeze_by/unfreeze_time 记录最后一次解冻的操作人与时间。
 * @Note: 冻结/解冻不改变在库数量, 不写库存流水(流水业务类型仅 入库/出库/调整/移库/盘点),
 * @Note: 冻结/解冻历史留痕由本表自身承担。
 */
@Data
@TableName(BaseConstant.STOCK_FREEZE_TABLE_NAME)
@SuppressWarnings("unused")
public class StockFreeze {

    //冻结单ID(主键)
    @TableId(value = BaseConstant.STOCK_FREEZE_ID_COLUMN, type = IdType.AUTO)
    private Long freezeId;

    //冻结单号(DJ+日期+4位流水, 全系统唯一, 由后端自动生成)
    @TableField(BaseConstant.STOCK_FREEZE_NO_COLUMN)
    private String freezeNo;

    //仓库ID(关联warehouse.warehouse_id)
    @TableField(BaseConstant.WAREHOUSE_ID_COLUMN)
    private Long warehouseId;

    //库位ID(关联location.location_id)
    @TableField(BaseConstant.LOCATION_ID_COLUMN)
    private Long locationId;

    //商品ID(关联goods.goods_id)
    @TableField(BaseConstant.GOODS_ID_COLUMN)
    private Long goodsId;

    //批次号(跟随所选库存维度, 无批次商品存空串, 与inventory表约定一致)
    @TableField(BaseConstant.STOCK_FREEZE_BATCH_NO_COLUMN)
    private String batchNo;

    //冻结数量(正数)
    @TableField(BaseConstant.STOCK_FREEZE_QTY_COLUMN)
    private Integer qty;

    //累计已解冻数量(0 ≤ unfreeze_qty ≤ qty, 累计等于qty时状态翻为已解冻)
    @TableField(BaseConstant.STOCK_FREEZE_UNFREEZE_QTY_COLUMN)
    private Integer unfreezeQty;

    //冻结类型(1质量存疑 2客诉 3待报废 4其他)
    @TableField(BaseConstant.STOCK_FREEZE_TYPE_COLUMN)
    private Integer freezeType;

    //冻结原因说明
    @TableField(BaseConstant.STOCK_FREEZE_REASON_COLUMN)
    private String reason;

    //状态(0冻结中 1已解冻)
    @TableField(BaseConstant.STOCK_FREEZE_STATUS_COLUMN)
    private Integer status;

    //解冻人(最后一次解冻的操作人, 插入时由后端从登录上下文取用户名填充)
    @TableField(BaseConstant.STOCK_FREEZE_UNFREEZE_BY_COLUMN)
    private String unfreezeBy;

    //解冻时间(最后一次解冻的操作时间)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.STOCK_FREEZE_UNFREEZE_TIME_COLUMN)
    private Date unfreezeTime;

    //冻结人(插入时由后端从登录上下文取用户名填充)
    @TableField(BaseConstant.STOCK_FREEZE_CREATE_BY_COLUMN)
    private String createBy;

    //冻结时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.STOCK_FREEZE_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.STOCK_FREEZE_REMARK_COLUMN)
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

    //本次解冻数量(非数据库字段, 解冻接口入参专用: 单次解冻量, 与库表累计值unfreezeQty区分)
    @TableField(exist = false)
    private Integer thisUnfreezeQty;

    //商品关键词(非数据库字段, 查询条件, 模糊匹配商品编码或名称)
    @TableField(exist = false)
    private String goodsKeyword;

    //冻结时间范围-起(非数据库字段, 列表时间段查询条件专用, 格式 yyyy-MM-dd)
    @TableField(exist = false)
    private String beginTime;

    //冻结时间范围-止(非数据库字段, 同上)
    @TableField(exist = false)
    private String endTime;
}
