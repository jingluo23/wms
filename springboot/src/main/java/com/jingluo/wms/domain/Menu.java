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
 * @Date: 2026/12/18 17:20
 * @Desc: 菜单 menu
 */
@Data
@TableName(BaseConstant.MENU_TABLE_NAME)
public class Menu {

    //菜单ID
    @TableId(value = BaseConstant.MENU_ID_COLUMN, type = IdType.AUTO)
    private Long menuId;

    //菜单名称
    @TableField(BaseConstant.MENU_NAME_COLUMN)
    private String menuName;

    //父菜单ID
    @TableField(BaseConstant.MENU_PARENT_ID_COLUMN)
    private Long parentId;

    //菜单排序
    @TableField(BaseConstant.MENU_SORT_COLUMN)
    private Integer menuSort;

    //路由地址
    private String path;

    //组件路径
    private String component;

    //菜单类型(M目录 C菜单)
    @TableField(BaseConstant.MENU_TYPE_COLUMN)
    private String menuType;

    //菜单图标
    private String icon;

    //创建时间
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.MENU_CREATE_TIME_COLUMN)
    private Date createTime;

    //子菜单
    @TableField(exist = false)
    private List<Menu> children = new ArrayList<>();

    //用户ID
    @TableField(exist = false)
    private Long userId;
}
