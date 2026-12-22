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
 * @Date: 2026/12/21 8:57
 * @Desc: 库位对象 location
 * @Note: 挂靠库区(area_id), 是仓库→库区→库位三级结构的最底层, 也是后续库存管理的最小空间单元。
 * @Note: 编码唯一性限定在"同一库区内", 不同库区下允许出现同编码库位。
 */
@Data
@TableName(BaseConstant.LOCATION_TABLE_NAME)
@SuppressWarnings("unused")
public class Location {

    //库位ID(主键)
    @TableId(value = BaseConstant.LOCATION_ID_COLUMN, type = IdType.AUTO)
    private Long locationId;

    //所属库区ID(关联area.area_id)
    @TableField(BaseConstant.AREA_ID_COLUMN)
    private Long areaId;

    //库位编码(同一库区内唯一)
    @TableField(BaseConstant.LOCATION_CODE_COLUMN)
    private String locationCode;

    //库位类型(1存储 2拣货 3暂存 4不合格)
    @TableField(BaseConstant.LOCATION_TYPE_COLUMN)
    private Integer locationType;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充, 后端不用手动赋值)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.LOCATION_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.LOCATION_REMARK_COLUMN)
    private String remark;

    //所属库区ID的非持久化镜像(非数据库字段, 联表查询填充; 供编辑库位时回显"仓库→库区"级联下拉的第一级)
    @TableField(exist = false)
    private Long warehouseId;

    //所属库区名称(非数据库字段, 列表展示"所属库区"时由联表查询填充)
    @TableField(exist = false)
    private String areaName;

    //所属仓库名称(非数据库字段, 列表展示"所属仓库"时由联表查询填充)
    @TableField(exist = false)
    private String warehouseName;
}
