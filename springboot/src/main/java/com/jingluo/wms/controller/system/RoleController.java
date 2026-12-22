package com.jingluo.wms.controller.system;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.constants.RoleIdEnum;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Role;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.mapper.system.RoleMapper;
import com.jingluo.wms.service.IRoleService;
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
 * @Date: 2026/12/21 11:24
 * @Desc: 角色信息
 */
@RestController
@RequestMapping(BaseConstant.ROLE_CONTROLLER_PATH)
public class RoleController extends BaseController {

    @Resource
    private IRoleService roleService;

    @Resource
    private RoleMapper roleMapper;

    /**
     * 查询所有角色列表
     */
    @GetMapping(BaseConstant.ROLE_SELECT_ALL_PATH)
    public AjaxResult selectAllRole() {
        return success(roleService.selectRoleList(new Role()));
    }

    /**
     * 查询角色列表
     */
    @GetMapping(BaseConstant.ROLE_SELECT_LIST_PATH)
    public TableDataInfo selectRoleList(Role role) {
        Page<Role> page = startPage();
        page = roleService.selectRoleList(page, role);

        return getDataTable(page);
    }

    /**
     * 根据角色ID查询角色信息
     */
    @GetMapping(BaseConstant.ROLE_SELECT_BY_ID_PATH)
    public AjaxResult selectRoleByRoleId(@PathVariable Long roleId) {
        return success(roleMapper.selectById(roleId));
    }

    /**
     * 新增角色
     */
    @PostMapping(BaseConstant.ROLE_INSERT_PATH)
    public AjaxResult insertRole(@RequestBody Role role) {
        return toAjax(roleService.insertRole(role));
    }

    /**
     * 修改角色
     */
    @PutMapping(BaseConstant.ROLE_UPDATE_PATH)
    public AjaxResult updateRole(@RequestBody Role role) {
        return toAjax(roleService.updateRole(role));
    }

    /**
     * 删除角色
     */
    @DeleteMapping(BaseConstant.ROLE_DELETE_PATH)
    public AjaxResult deleteRoleByRoleIds(@PathVariable Long[] roleIds) {
        for (Long roleId : roleIds) {
            if (RoleIdEnum.ADMIN_ROLE_ID.getRoleId().equals(roleId)
                    || RoleIdEnum.WAREHOUSE_ADMIN_ROLE_ID.getRoleId().equals(roleId)
                    || RoleIdEnum.AUDITOR_ROLE_ID.getRoleId().equals(roleId)) {
                return error(BaseConstant.ROLE_DELETE_FORBIDDEN_MSG);
            }
        }

        return toAjax(roleService.deleteRoleByRoleIds(roleIds));
    }

}
