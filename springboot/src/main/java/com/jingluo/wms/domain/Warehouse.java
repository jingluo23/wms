package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 10:06
 * @Desc: 仓库对象 warehouse
 * @Note: 仓库→库区→库位三级结构的顶层。
 * @Note: selectWarehouseTree 查询时后端把下属库区(及库位)组装进 children 返回三级树, 前端直接渲染。
 */
@Data
@TableName(BaseConstant.WAREHOUSE_TABLE_NAME)
@SuppressWarnings("unused")
public class Warehouse {

    //仓库ID(主键)
    @TableId(value = BaseConstant.WAREHOUSE_ID_COLUMN, type = IdType.AUTO)
    private Long warehouseId;

    //仓库编码(全局唯一)
    @TableField(BaseConstant.WAREHOUSE_CODE_COLUMN)
    private String warehouseCode;

    //仓库名称
    @TableField(BaseConstant.WAREHOUSE_NAME_COLUMN)
    private String warehouseName;

    //仓库地址
    @TableField(BaseConstant.WAREHOUSE_ADDRESS_COLUMN)
    private String address;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充, 后端不用手动赋值)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.WAREHOUSE_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.WAREHOUSE_REMARK_COLUMN)
    private String remark;

    //下属库区列表(非数据库字段, 三级树形结构组装使用, 查询时初始化为空列表避免前端判空)
    @TableField(exist = false)
    private List<Area> children = new ArrayList<>();
}
