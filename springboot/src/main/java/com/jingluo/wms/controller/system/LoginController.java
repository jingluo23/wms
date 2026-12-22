package com.jingluo.wms.controller.system;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.configure.TokenService;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.LoginBody;
import com.jingluo.wms.domain.LoginUser;
import com.jingluo.wms.domain.User;
import com.jingluo.wms.service.IUserService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 11:15
 * @Desc: 登录验证
 */
@RestController
public class LoginController extends BaseController {

    @Resource
    private IUserService userService;

    @Resource
    private TokenService tokenService;

    /**
     * 登录接口
     */
    @PostMapping(BaseConstant.LOGIN_URL)
    public AjaxResult login(@RequestBody @Valid LoginBody loginBody) {
        //步骤2: 验证用户是否存在
        User user = userService.selectUserByUserName(loginBody.getUserName());
        if (Objects.isNull(user)) {
            throw new RuntimeException(BaseConstant.LOGIN_USERNAME_ERROR_MSG);
        }

        //步骤3: 验证密码是否正确
        if (!loginBody.getPassword().equals(user.getPassword())) {
            throw new RuntimeException(BaseConstant.LOGIN_PASSWORD_ERROR_MSG);
        }

        //步骤4: 创建登录用户对象
        LoginUser loginUser = new LoginUser(user.getUserId(), user);

        //步骤5: 生成JWT令牌
        String token = tokenService.createToken(loginUser);

        //步骤6: 返回成功结果, 并且包含token
        return success().put(BaseConstant.LOGIN_TOKEN_KEY, token);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping(BaseConstant.GET_INFO_URL)
    public AjaxResult getInfo() {
        //步骤1: 获取当前登录用户的用户ID
        Long userId = SecurityUtils.getUserId();
        //步骤2: 根据用户ID查询用户信息
        User user = userService.selectUserByUserId(userId);

        //步骤3: 返回用户信息
        return success(user);
    }

}
