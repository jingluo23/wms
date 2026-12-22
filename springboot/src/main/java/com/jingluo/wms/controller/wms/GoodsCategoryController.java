package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.GoodsCategory;
import com.jingluo.wms.service.IGoodsCategoryService;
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
 * @Date: 2026/12/21 17:49
 * @Desc: 商品分类信息
 */
@RestController
@RequestMapping(BaseConstant.GOODS_CATEGORY_CONTROLLER_PATH)
public class GoodsCategoryController extends BaseController {

    @Resource
    private IGoodsCategoryService goodsCategoryService;

    /**
     * 查询商品分类列表
     * 分类数据量小, 不分页, 一次性返回平铺列表由前端组装成树形结构(对齐菜单管理的处理方式)
     */
    @GetMapping(BaseConstant.GOODS_CATEGORY_SELECT_CATEGORY_LIST_PATH)
    public AjaxResult selectCategoryList(GoodsCategory category) {
        return success(goodsCategoryService.selectCategoryList(category));
    }

    /**
     * 根据分类ID查询商品分类信息
     */
    @GetMapping(BaseConstant.GOODS_CATEGORY_SELECT_CATEGORY_BY_CATEGORY_ID_PATH)
    public AjaxResult selectCategoryByCategoryId(@PathVariable Long categoryId) {
        return success(goodsCategoryService.selectCategoryByCategoryId(categoryId));
    }

    /**
     * 新增商品分类
     */
    @PostMapping(BaseConstant.GOODS_CATEGORY_INSERT_CATEGORY_PATH)
    public AjaxResult insertCategory(@RequestBody GoodsCategory category) {
        return toAjax(goodsCategoryService.insertCategory(category));
    }

    /**
     * 修改商品分类
     */
    @PutMapping(BaseConstant.GOODS_CATEGORY_UPDATE_CATEGORY_PATH)
    public AjaxResult updateCategory(@RequestBody GoodsCategory category) {
        return toAjax(goodsCategoryService.updateCategory(category));
    }

    /**
     * 删除商品分类
     */
    @DeleteMapping(BaseConstant.GOODS_CATEGORY_DELETE_CATEGORY_BY_CATEGORY_ID_PATH)
    public AjaxResult deleteCategoryByCategoryId(@PathVariable Long categoryId) {
        return toAjax(goodsCategoryService.deleteCategoryByCategoryId(categoryId));
    }
}
