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
 * @Date: 2026/12/21 8:56
 * @Desc: 库区对象 area
 * @Note: 挂靠仓库(warehouse_id), 是仓库→库区→库位三级结构的中间层。
 * @Note: 编码唯一性限定在"同一仓库内", 不同仓库下允许出现同编码库区。
 */
@Data
@TableName(BaseConstant.AREA_TABLE_NAME)
@SuppressWarnings("unused")
public class Area {

    //库区ID(主键)
    @TableId(value = BaseConstant.AREA_ID_COLUMN, type = IdType.AUTO)
    private Long areaId;

    //所属仓库ID(关联warehouse.warehouse_id)
    @TableField(BaseConstant.WAREHOUSE_ID_COLUMN)
    private Long warehouseId;

    //库区编码(同一仓库内唯一)
    @TableField(BaseConstant.AREA_CODE_COLUMN)
    private String areaCode;

    //库区名称
    @TableField(BaseConstant.AREA_NAME_COLUMN)
    private String areaName;

    //库区类型(1存储区 2拣货区 3暂存区 4不合格品区 5退货区)
    @TableField(BaseConstant.AREA_TYPE_COLUMN)
    private Integer areaType;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充, 后端不用手动赋值)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.AREA_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.AREA_REMARK_COLUMN)
    private String remark;

    //下属库位列表(非数据库字段, 三级树形结构组装使用, 查询时初始化为空列表避免前端判空)
    @TableField(exist = false)
    private List<Location> children = new ArrayList<>();

    //所属仓库名称(非数据库字段, 列表展示"所属仓库"时由联表查询填充)
    @TableField(exist = false)
    private String warehouseName;
}
