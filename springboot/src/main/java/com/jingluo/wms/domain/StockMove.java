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
 * @Date: 2026/12/21 9:48
 * @Desc: 移库单对象 stock_move
 * @Note: 单表结构, 无子表明细: 一张移库单只移动一个库存维度(仓库+源库位+商品+批次 → 目标库位)。
 * @Note: 状态机(无审核流, 一步执行): 0待移库 → 1已完成(终态) / 2已取消(终态)。
 * @Note: 数量符号约定: qty 恒为正数, 方向由 from/to 两个库位表达; 源维度必须来自真实库存记录,
 * @Note: 批次号跟随所选库存维度(无批次商品存空串), 与 inventory 表约定一致。
 */
@Data
@TableName(BaseConstant.STOCK_MOVE_TABLE_NAME)
@SuppressWarnings("unused")
public class StockMove {

    //移库单ID(主键)
    @TableId(value = BaseConstant.STOCK_MOVE_ID_COLUMN, type = IdType.AUTO)
    private Long moveId;

    //移库单号(YK+日期+4位流水, 全系统唯一, 由后端自动生成)
    @TableField(BaseConstant.STOCK_MOVE_NO_COLUMN)
    private String moveNo;

    //仓库ID(关联warehouse.warehouse_id)
    @TableField(BaseConstant.WAREHOUSE_ID_COLUMN)
    private Long warehouseId;

    //商品ID(关联goods.goods_id)
    @TableField(BaseConstant.GOODS_ID_COLUMN)
    private Long goodsId;

    //批次号(跟随源维度库存记录, 无批次商品存空串)
    @TableField(BaseConstant.STOCK_MOVE_BATCH_NO_COLUMN)
    private String batchNo;

    //源库位ID(关联location.location_id)
    @TableField(BaseConstant.STOCK_MOVE_FROM_LOCATION_ID_COLUMN)
    private Long fromLocationId;

    //目标库位ID(关联location.location_id)
    @TableField(BaseConstant.STOCK_MOVE_TO_LOCATION_ID_COLUMN)
    private Long toLocationId;

    //移库数量(正数)
    @TableField(BaseConstant.STOCK_MOVE_QTY_COLUMN)
    private Integer qty;

    //状态(0待移库 1已完成 2已取消)
    @TableField(BaseConstant.STOCK_MOVE_STATUS_COLUMN)
    private Integer status;

    //制单人(插入时由后端从登录上下文取用户名填充)
    @TableField(BaseConstant.STOCK_MOVE_CREATE_BY_COLUMN)
    private String createBy;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.STOCK_MOVE_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.STOCK_MOVE_REMARK_COLUMN)
    private String remark;

    //仓库名称(非数据库字段, 列表联表查询填充, 前端直接显示)
    @TableField(exist = false)
    private String warehouseName;

    //商品编码(非数据库字段, 同上)
    @TableField(exist = false)
    private String goodsCode;

    //商品名称(非数据库字段, 同上)
    @TableField(exist = false)
    private String goodsName;

    //源库位编码(非数据库字段, 同上)
    @TableField(exist = false)
    private String fromLocationCode;

    //目标库位编码(非数据库字段, 同上)
    @TableField(exist = false)
    private String toLocationCode;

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
