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
 * @Date: 2026/12/21 9:15
 * @Desc: 库存流水对象 inventory_log
 * @Note: 所有库存变动的留痕表: 每次入库/出库/调整/移库/盘点引起的数量变化都写一条,
 * @Note: 变动前(beforeQty) + 变动量(changeQty) + 变动后(afterQty) 三段数量保证随时可还原库存变化过程。
 * @Note: 与库存增减在同一事务内写入, 账实一致。
 */
@Data
@TableName(BaseConstant.INVENTORY_LOG_TABLE_NAME)
@SuppressWarnings("unused")
public class InventoryLog {

    //流水ID(主键)
    @TableId(value = BaseConstant.INVENTORY_LOG_ID_COLUMN, type = IdType.AUTO)
    private Long logId;

    //业务类型(1入库 2出库 3调整 4移库 5盘点)
    @TableField(BaseConstant.INVENTORY_LOG_BIZ_TYPE_COLUMN)
    private Integer bizType;

    //业务单号(如 RK202610300002, 流水与单据关联的纽带)
    @TableField(BaseConstant.INVENTORY_LOG_BIZ_NO_COLUMN)
    private String bizNo;

    //仓库ID
    @TableField(BaseConstant.WAREHOUSE_ID_COLUMN)
    private Long warehouseId;

    //库位ID
    @TableField(BaseConstant.LOCATION_ID_COLUMN)
    private Long locationId;

    //商品ID
    @TableField(BaseConstant.GOODS_ID_COLUMN)
    private Long goodsId;

    //批次号(无批次统一存空串)
    @TableField(BaseConstant.INVENTORY_LOG_BATCH_NO_COLUMN)
    private String batchNo;

    //变动前数量
    @TableField(BaseConstant.INVENTORY_LOG_BEFORE_QTY_COLUMN)
    private Integer beforeQty;

    //变动数量(入库为正, 出库为负)
    @TableField(BaseConstant.INVENTORY_LOG_CHANGE_QTY_COLUMN)
    private Integer changeQty;

    //变动后数量(= beforeQty + changeQty)
    @TableField(BaseConstant.INVENTORY_LOG_AFTER_QTY_COLUMN)
    private Integer afterQty;

    //操作时间(由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.INVENTORY_LOG_CREATE_TIME_COLUMN)
    private Date createTime;

    //仓库名称(非数据库字段, 商品列表「库存」弹窗联表查询填充)
    @TableField(exist = false)
    private String warehouseName;

    //库位编码(非数据库字段, 同上)
    @TableField(exist = false)
    private String locationCode;

    //商品编码
    @TableField(exist = false)
    private String goodsCode;

    //商品名称
    @TableField(exist = false)
    private String goodsName;

    //规格型号
    @TableField(exist = false)
    private String spec;

    //基本单位
    @TableField(exist = false)
    private String unit;

    //商品关键词
    @TableField(exist = false)
    private String goodsKeyword;

    //操作时间范围-起(非数据库字段, 列表时间段查询条件专用, 格式 yyyy-MM-dd)
    @TableField(exist = false)
    private String beginTime;

    //操作时间范围-止(非数据库字段, 同上)
    @TableField(exist = false)
    private String endTime;
}
