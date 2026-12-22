package com.jingluo.wms.domain;

import com.jingluo.wms.constants.BaseConstant;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 17:21
 * @Desc: 用户注册对象
 */
@Data
public class RegisterBody {

    //用户名
    @NotBlank(message = BaseConstant.USERNAME_BLANK_MSG)
    private String userName;

    //用户密码
    @NotBlank(message = BaseConstant.REGISTER_PASSWORD_BLANK_MSG)
    private String password;
}
