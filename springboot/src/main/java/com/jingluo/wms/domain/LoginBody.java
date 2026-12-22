package com.jingluo.wms.domain;

import com.jingluo.wms.constants.BaseConstant;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 17:19
 * @Desc: 用户登录对象
 */
@Data
public class LoginBody {

    //用户名
    @NotBlank(message = BaseConstant.USERNAME_BLANK_MSG)
    private String userName;

    //用户密码
    @NotBlank(message = BaseConstant.LOGIN_PASSWORD_BLANK_MSG)
    private String password;
}
