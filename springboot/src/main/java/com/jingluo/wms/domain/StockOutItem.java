package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 9:55
 * @Desc: 出库单明细对象 stock_out_item
 * @Note: 主子表结构的子表: 每条明细 = 商品 + 数量 + 批次 + 拣货库位。
 * @Note: 商品+库位+批次三者共同定位要扣减的库存维度(与 inventory 的唯一维度一致)。
 * @Note: 批次号选填, 未填统一存空串(与 inventory 表的约定一致, 避开唯一索引对 NULL 不去重的问题)。
 * @Note: 字段裁剪说明(按需求): 无单价/生产日期/失效日期 —— 出库不产生这些信息, 效期信息在库存/入库侧。
 */
@Data
@TableName(BaseConstant.STOCK_OUT_ITEM_TABLE_NAME)
@SuppressWarnings("unused")
public class StockOutItem {

    //明细ID(主键)
    @TableId(value = BaseConstant.STOCK_OUT_ITEM_ID_COLUMN, type = IdType.AUTO)
    private Long itemId;

    //所属出库单ID(关联stock_out.stock_out_id)
    @TableField(BaseConstant.STOCK_OUT_ID_COLUMN)
    private Long stockOutId;

    //商品ID(关联goods.goods_id)
    @TableField(BaseConstant.GOODS_ID_COLUMN)
    private Long goodsId;

    //出库数量(必须大于0)
    @TableField(BaseConstant.STOCK_OUT_ITEM_QTY_COLUMN)
    private Integer qty;

    //批次号(选填, 未填存空串, 出库时按空串维度扣减"无批次"库存)
    @TableField(BaseConstant.STOCK_OUT_ITEM_BATCH_NO_COLUMN)
    private String batchNo;

    //拣货库位ID(关联location.location_id, 必须属于主单仓库)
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
