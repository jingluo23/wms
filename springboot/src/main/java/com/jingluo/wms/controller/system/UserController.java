package com.jingluo.wms.controller.system;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.domain.User;
import com.jingluo.wms.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 11:23
 * @Desc: 用户信息
 */
@RestController
@RequestMapping(BaseConstant.USER_CONTROLLER_PATH)
public class UserController extends BaseController {

    @Resource
    private IUserService userService;

    /**
     * 查询用户列表
     */
    @GetMapping(BaseConstant.USER_SELECT_LIST_PATH)
    public TableDataInfo selectUserList(User user) {
        // 启动 MyBatis Plus 分页
        Page<User> page = startPage();
        // 分页查询用户列表
        page = userService.selectUserList(page, user);

        return getDataTable(page);
    }

    /**
     * 根据用户ID查询用户信息
     */
    @GetMapping(BaseConstant.USER_SELECT_BY_ID_PATH)
    public AjaxResult selectUserByUserId(@PathVariable Long userId) {
        User user = userService.selectUserByUserId(userId);

        return success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping(BaseConstant.USER_INSERT_PATH)
    public AjaxResult insertUser(@RequestBody User user) {
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
    @PutMapping(BaseConstant.USER_UPDATE_PATH)
    public AjaxResult updateUser(@RequestBody User user) {
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @DeleteMapping(BaseConstant.USER_DELETE_PATH)
    public AjaxResult deleteUserByUserIds(@PathVariable Long[] userIds) {
        return toAjax(userService.deleteUserByUserIds(userIds));
    }
}
