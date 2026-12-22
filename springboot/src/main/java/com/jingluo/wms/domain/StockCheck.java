package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 9:20
 * @Desc: 盘点单对象 stock_check
 * @Note: 主子表结构的主表: 一张盘点单 = 主单(单号/范围/仓库/状态) + 多条明细(stock_check_item, 创建时按范围固化账面快照)。
 * @Note: 状态机: 0待盘点 → 1盘点中 → 2待审核 → 3已完成(终态, 审核通过自动调账) / 4已取消(终态), 驳回 2→1。
 * @Note: P0 简化说明:
 * @Note: 1. 快照仅基于账面存在的库存行(qty > 0), 纯账外物资的盘盈走库存调整"报溢"处理
 * @Note: 2. 调账量为快照差异 diff(实盘-账面), 盘点期间库存再变动会被抹平到实盘值, 属快照盘点的固有语义
 */
@Data
@TableName(BaseConstant.STOCK_CHECK_TABLE_NAME)
@SuppressWarnings("unused")
public class StockCheck {

    //盘点单ID(主键)
    @TableId(value = BaseConstant.STOCK_CHECK_ID_COLUMN, type = IdType.AUTO)
    private Long checkId;

    //盘点单号(PD+日期+4位流水, 全系统唯一, 由后端自动生成)
    @TableField(BaseConstant.STOCK_CHECK_NO_COLUMN)
    private String checkNo;

    //盘点范围(1全仓 2按库区 3按商品分类 4按指定商品)
    @TableField(BaseConstant.STOCK_CHECK_SCOPE_COLUMN)
    private Integer scope;

    //仓库ID(关联warehouse.warehouse_id, 整单共用一个仓库)
    @TableField(BaseConstant.WAREHOUSE_ID_COLUMN)
    private Long warehouseId;

    //库区ID(scope=2时必填且须挂靠所选仓库, 其余范围存NULL)
    @TableField(BaseConstant.AREA_ID_COLUMN)
    private Long areaId;

    //商品分类ID(scope=3时必填, 含其全部子分类, 其余范围存NULL)
    @TableField(BaseConstant.GOODS_CATEGORY_ID_COLUMN)
    private Long categoryId;

    //指定商品ID集合(scope=4时必填, 逗号分隔, 仅创建时生成快照用, 其余范围存NULL)
    @TableField(BaseConstant.STOCK_CHECK_GOODS_IDS_COLUMN)
    private String goodsIds;

    //盘点明细条数(快照时固化, 不由前端传入为准)
    @TableField(BaseConstant.STOCK_CHECK_TOTAL_ITEMS_COLUMN)
    private Integer totalItems;

    //状态(0待盘点 1盘点中 2待审核 3已完成 4已取消)
    @TableField(BaseConstant.STOCK_CHECK_STATUS_COLUMN)
    private Integer status;

    //制单人(插入时由后端从登录上下文取用户名填充)
    @TableField(BaseConstant.STOCK_CHECK_CREATE_BY_COLUMN)
    private String createBy;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.STOCK_CHECK_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.STOCK_CHECK_REMARK_COLUMN)
    private String remark;

    //盘点明细列表(非数据库字段: 盘点录入时前端传入, 详情查询时后端填充)
    @TableField(exist = false)
    private List<StockCheckItem> itemList;

    //仓库名称(非数据库字段, 列表联表查询填充, 前端直接显示)
    @TableField(exist = false)
    private String warehouseName;

    //库区名称(非数据库字段, scope=2时联表填充, 前端拼接范围描述用)
    @TableField(exist = false)
    private String areaName;

    //商品分类名称(非数据库字段, scope=3时联表填充, 前端拼接范围描述用)
    @TableField(exist = false)
    private String categoryName;

    //创建时间范围-起(非数据库字段, 列表时间段查询条件专用, 格式 yyyy-MM-dd)
    @TableField(exist = false)
    private String beginTime;

    //创建时间范围-止(非数据库字段, 同上)
    @TableField(exist = false)
    private String endTime;
}
