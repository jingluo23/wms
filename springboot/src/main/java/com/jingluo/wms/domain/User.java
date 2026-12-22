package com.jingluo.wms.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jingluo.wms.constants.BaseConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 15:59
 * @Desc: 用户对象 user
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(BaseConstant.USER_TABLE_NAME)
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = BaseConstant.SERIAL_VERSION_UID;

    //用户ID
    @TableId(value = BaseConstant.USER_ID_COLUMN, type = IdType.AUTO)
    private Long userId;

    //用户名
    @TableField(BaseConstant.USER_NAME_COLUMN)
    private String userName;

    //用户性别
    private Integer sex;

    //用户头像
    private String avatar;

    //密码
    private String password;

    //创建时间
    // @JsonFormat 可以控制JSON格式转换
    // pattern = "yyyy-MM-dd HH:mm:ss" 表示格式化为: xxxx-xx-xx xx:xx:xx
    // 作用: 当这个对象转为json返回给我们的前端时, 日期会按这个格式进行显示
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.USER_CREATE_TIME_COLUMN)
    private Date createTime;

    //角色ID
    @TableField(BaseConstant.USER_ROLE_ID_COLUMN)
    private Long roleId;

    //角色名称 (该字段用于关联查询，不存在于user表中)
    @TableField(exist = false)
    private String roleName;

}
