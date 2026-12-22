package com.jingluo.wms.domain;

import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.Collections;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 15:58
 * @Desc: 登录用户身份类
 * @Note: 作用: 封装登录用户的信息,
 * @Note: 相当于系统内部的"用户身份证"
 */
@Data
@NoArgsConstructor
public class LoginUser implements UserDetails {

    @Serial
    private static final long serialVersionUID = BaseConstant.SERIAL_VERSION_UID;

    //用户ID:唯一标识
    private Long userId;

    //登录时间: 用户登录的时间戳 (毫秒)
    private Long loginTime;

    //过期时间: token的过期时间戳
    private Long expireTime;

    //用户信息: 关联的User实体信息
    private User user;

    //带参数的构造方法
    public LoginUser(Long userId, User user) {
        this.userId = userId;
        this.user = user;
    }

    /**
     * 获取用户的权限集合
     * @return 空权限集合
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    /**
     * 获取用户的密码
     * @return 用户的密码
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * 获取用户的用户名
     * @return 用户的用户名
     */
    @Override
    public String getUsername() {
        return user.getUserName();
    }
}
