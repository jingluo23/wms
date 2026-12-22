package com.jingluo.wms.domain;

import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 17:24
 * @Desc: 修改个人密码时的对象
 */
@Data
public class SubmitPwdBody {

    //原密码
    private String oldPassword;

    //新密码
    private String newPassword;

    //确认新密码
    private String confirmPassword;
}
