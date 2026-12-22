package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 17:23
 * @Desc: 角色菜单关联 role_menu
 */
@Data
@TableName(BaseConstant.ROLE_MENU_TABLE_NAME)
public class RoleMenu {

    //角色ID
    @TableField(BaseConstant.ROLE_ID_COLUMN)
    private Long roleId;

    //菜单ID
    @TableField(BaseConstant.MENU_ID_COLUMN)
    private Long menuId;
}
