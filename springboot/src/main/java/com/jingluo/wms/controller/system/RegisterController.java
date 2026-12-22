package com.jingluo.wms.controller.system;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.RegisterBody;
import com.jingluo.wms.domain.User;
import com.jingluo.wms.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 10:31
 * @Desc: 用户注册
 */
@RestController
public class RegisterController extends BaseController {

    @Resource
    private IUserService userService;

    /**
     * 注册
     */
    @PostMapping(BaseConstant.REGISTER_URL)
    public AjaxResult register(@RequestBody @Valid RegisterBody registerBody) {
        String userName = registerBody.getUserName();
        String password = registerBody.getPassword();

        //创建用户对象
        User newUser = new User();
        newUser.setUserName(userName);
        newUser.setPassword(password);

        //执行注册逻辑
        boolean regFlag = userService.registerUser(newUser);
        if (!regFlag) {
            return error(BaseConstant.REGISTER_FAIL_MSG);
        }

        return success();
    }

}
