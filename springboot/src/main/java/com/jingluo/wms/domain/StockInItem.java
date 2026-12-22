package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 9:45
 * @Desc: 入库单明细对象 stock_in_item
 * @Note: 主子表结构的子表: 每条明细 = 商品 + 数量 + 批次效期 + 上架库位。
 * @Note: 批次号选填, 未填统一存空串(与 inventory 表的约定一致, 避开唯一索引对 NULL 不去重的问题)。
 */
@Data
@TableName(BaseConstant.STOCK_IN_ITEM_TABLE_NAME)
@SuppressWarnings("unused")
public class StockInItem {

    //明细ID(主键)
    @TableId(value = BaseConstant.STOCK_IN_ITEM_ID_COLUMN, type = IdType.AUTO)
    private Long itemId;

    //所属入库单ID(关联stock_in.stock_in_id)
    @TableField(BaseConstant.STOCK_IN_ID_COLUMN)
    private Long stockInId;

    //商品ID(关联goods.goods_id)
    @TableField(BaseConstant.GOODS_ID_COLUMN)
    private Long goodsId;

    //入库数量(必须大于0)
    @TableField(BaseConstant.STOCK_IN_ITEM_QTY_COLUMN)
    private Integer qty;

    //单价(选填, 不能为负, 为后续库存总值统计预留)
    @TableField(BaseConstant.STOCK_IN_ITEM_PRICE_COLUMN)
    private BigDecimal price;

    //批次号(选填, 未填存空串)
    @TableField(BaseConstant.STOCK_IN_ITEM_BATCH_NO_COLUMN)
    private String batchNo;

    //生产日期(选填, 格式 yyyy-MM-dd)
    @JsonFormat(pattern = BaseConstant.DATE_PATTERN)
    @TableField(BaseConstant.STOCK_IN_ITEM_PRODUCTION_DATE_COLUMN)
    private Date productionDate;

    //失效日期(选填, 格式 yyyy-MM-dd, 填了不能早于生产日期)
    @JsonFormat(pattern = BaseConstant.DATE_PATTERN)
    @TableField(BaseConstant.STOCK_IN_ITEM_EXPIRE_DATE_COLUMN)
    private Date expireDate;

    //上架库位ID(关联location.location_id, 必须属于主单仓库)
    @TableField(BaseConstant.LOCATION_ID_COLUMN)
    private Long locationId;

    //商品编码(非数据库字段, 详情联表查询填充)
    @TableField(exist = false)
    private String goodsCode;

    //商品名称(非数据库字段, 同上)
    @TableField(exist = false)
    private String goodsName;

    //规格型号(非数据库字段, 同上)
    @TableField(exist = false)
    private String spec;

    //基本单位(非数据库字段, 同上)
    @TableField(exist = false)
    private String unit;

    //库位编码(非数据库字段, 详情联表查询填充, 前端直接显示)
    @TableField(exist = false)
    private String locationCode;
}
