package com.jingluo.wms.controller.system;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Menu;
import com.jingluo.wms.domain.vo.RouterVo;
import com.jingluo.wms.mapper.system.MenuMapper;
import com.jingluo.wms.service.IMenuService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 11:32
 * @Desc: 菜单信息
 */
@RestController
@RequestMapping(BaseConstant.MENU_CONTROLLER_PATH)
public class MenuController extends BaseController {

    @Resource
    private IMenuService menuService;

    @Resource
    private MenuMapper menuMapper;

    /**
     * 查询菜单列表
     */
    @GetMapping(BaseConstant.MENU_SELECT_LIST_PATH)
    public AjaxResult selectMenuList(Menu menu) {
        List<Menu> list = menuService.selectMenuList(menu, SecurityUtils.getUserId());
        return success(list);
    }

    /**
     * 新增菜单
     */
    @PostMapping(BaseConstant.MENU_INSERT_PATH)
    public AjaxResult insertMenu(@RequestBody Menu menu) {
        return toAjax(menuService.insertMenu(menu));
    }

    /**
     * 根据菜单ID查询菜单信息
     */
    @GetMapping(BaseConstant.MENU_SELECT_BY_ID_PATH)
    public AjaxResult selectMenuByMenuId(@PathVariable Long menuId) {
        return success(menuMapper.selectById(menuId));
    }

    /**
     * 修改菜单
     */
    @PutMapping(BaseConstant.MENU_UPDATE_PATH)
    public AjaxResult updateMenu(@RequestBody Menu menu) {
        //上级菜单不能选择自己, 例如: 将用户管理的上级菜单选择为用户管理
        if (menu.getMenuId().equals(menu.getParentId())) {
            return error(BaseConstant.MENU_PARENT_SELF_ERROR_MSG);
        }

        return toAjax(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单
     */
    @DeleteMapping(BaseConstant.MENU_DELETE_BY_ID_PATH)
    public AjaxResult deleteMenuByMenuId(@PathVariable Long menuId) {
        return toAjax(menuMapper.deleteById(menuId));
    }

    /**
     * 根据角色ID查询对应菜单树
     */
    @GetMapping(BaseConstant.MENU_ROLE_TREE_PATH)
    public AjaxResult selectRoleMenuTree(@PathVariable Long roleId) {
        List<Menu> menus = menuService.selectMenuList(new Menu(), SecurityUtils.getUserId());
        AjaxResult ajax = AjaxResult.success();
        //根据角色ID查询菜单树信息
        ajax.put(BaseConstant.RESULT_CHECKED_KEYS_KEY, menuService.selectMenuListByRoleId(roleId));
        //构建前端所需要的下拉树结构
        ajax.put(BaseConstant.RESULT_MENUS_KEY, menuService.buildMenuTreeSelect(menus));

        return ajax;
    }

    /**
     * 查询前端所需要的菜单下拉树结构
     */
    @GetMapping(BaseConstant.MENU_ROLE_TREES_PATH)
    public AjaxResult selectRoleMenusTree() {
        List<Menu> menus = menuService.selectMenuList(new Menu(), SecurityUtils.getUserId());

        //构建前端所需要的下拉树结构
        return success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 获取路由信息(菜单权限)
     * 功能: 获取当前用户的菜单权限, 用于前端动态生成路由
     */
    @GetMapping(BaseConstant.MENU_ROUTERS_PATH)
    public AjaxResult getRouters() {
        //获取当前用户的ID
        Long userId = SecurityUtils.getUserId();
        //根据用户ID查询该用户的菜单树并且构建成前端需要的路由格式
        List<RouterVo> routers = menuService.selectMenuTreeRouterByUserId(userId);

        return success(routers);
    }

}
