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
 * @Date: 2026/12/21 9:11
 * @Desc: 商品分类对象 goods_category
 * @Note: 树形结构说明:
 * @Note: 表通过 parent_id 字段自关联(指向本表 category_id), parent_id=0 表示顶级分类
 * @Note: 后端返回平铺列表, 由前端按 parentId 递归组装成树形结构展示
 */
@Data
@TableName(BaseConstant.GOODS_CATEGORY_TABLE_NAME)
@SuppressWarnings("unused")
public class GoodsCategory {

    //分类ID(主键)
    @TableId(value = BaseConstant.GOODS_CATEGORY_ID_COLUMN, type = IdType.AUTO)
    private Long categoryId;

    //父分类ID(0=顶级分类)
    @TableField(BaseConstant.GOODS_CATEGORY_PARENT_ID_COLUMN)
    private Long parentId;

    //分类名称
    @TableField(BaseConstant.GOODS_CATEGORY_NAME_COLUMN)
    private String categoryName;

    //显示排序(数字越小越靠前)
    @TableField(BaseConstant.GOODS_CATEGORY_SORT_COLUMN)
    private Integer sort;

    //创建时间(插入时由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充, 后端不用手动赋值)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.GOODS_CATEGORY_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @TableField(BaseConstant.GOODS_CATEGORY_REMARK_COLUMN)
    private String remark;

    //子分类列表(非数据库字段, 供树形结构组装使用, 查询时初始化为空列表避免前端判空)
    @TableField(exist = false)
    private List<GoodsCategory> children = new ArrayList<>();
}
