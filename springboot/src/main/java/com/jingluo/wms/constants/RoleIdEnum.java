package com.jingluo.wms.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 11:06
 * @Desc: 角色ID枚举
 */
@AllArgsConstructor
@Getter
public enum RoleIdEnum {

    ADMIN_ROLE_ID(1L, BaseConstant.ADMIN_ROLE_DESC),

    USER_ROLE_ID(2L, BaseConstant.USER_ROLE_DESC),

    WAREHOUSE_ADMIN_ROLE_ID(3L, BaseConstant.WAREHOUSE_ADMIN_ROLE_DESC),

    AUDITOR_ROLE_ID(4L, BaseConstant.AUDITOR_ROLE_DESC);

    private final Long roleId;

    private final String desc;
}
