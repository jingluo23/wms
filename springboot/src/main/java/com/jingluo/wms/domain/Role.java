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
 * @Date: 2026/12/18 17:22
 * @Desc: 角色对象 role
 */
@Data
@TableName(BaseConstant.ROLE_TABLE_NAME)
public class Role {

    //角色ID
    @TableId(value = BaseConstant.ROLE_ID_COLUMN, type = IdType.AUTO)
    private Long roleId;

    //角色名称
    @TableField(BaseConstant.ROLE_NAME_COLUMN)
    private String roleName;

    //显示顺序
    @TableField(BaseConstant.ROLE_SORT_COLUMN)
    private Integer roleSort;

    //备注
    @TableField(BaseConstant.ROLE_REMARK_COLUMN)
    private String remark;

    //创建时间
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.ROLE_CREATE_TIME_COLUMN)
    private Date createTime;

    //菜单组
    @TableField(exist = false)
    private Long[] menuIds;
}
