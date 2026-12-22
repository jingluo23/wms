package com.jingluo.wms.service;

import com.jingluo.wms.domain.GoodsCategory;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:45
 * @Desc: 商品分类 service接口
 */
public interface IGoodsCategoryService {

    /**
     * 查询商品分类列表
     *
     * @param category 查询参数
     * @return 分页结果
     */
    List<GoodsCategory> selectCategoryList(GoodsCategory category);

    /**
     * 根据商品分类ID查询商品分类信息
     *
     * @param categoryId 商品分类ID
     * @return 商品分类信息
     */
    GoodsCategory selectCategoryByCategoryId(Long categoryId);

    /**
     * 新增商品分类
     *
     * @param category 表单参数
     * @return 是否新增成功
     */
    int insertCategory(GoodsCategory category);

    /**
     * 修改商品分类
     *
     * @param category 表单参数
     * @return 是否修改成功
     */
    int updateCategory(GoodsCategory category);

    /**
     * 删除商品分类(如果存在子分类时禁止删除)
     *
     * @param categoryId 商品分类ID
     * @return 是否删除成功
     */
    int deleteCategoryByCategoryId(Long categoryId);
}
