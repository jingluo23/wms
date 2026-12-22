package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.Goods;
import com.jingluo.wms.domain.GoodsCategory;
import com.jingluo.wms.mapper.wms.GoodsCategoryMapper;
import com.jingluo.wms.mapper.wms.GoodsMapper;
import com.jingluo.wms.service.IGoodsCategoryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 16:08
 * @Desc: 商品分类 业务实现类
 */
@Service
public class GoodsCategoryServiceImpl implements IGoodsCategoryService {

    @Resource
    private GoodsCategoryMapper goodsCategoryMapper;

    @Resource
    private GoodsMapper goodsMapper;

    /**
     * 查询商品分类列表
     *
     * @param category 查询参数
     * @return 商品分类列表数据
     */
    @Override
    public List<GoodsCategory> selectCategoryList(GoodsCategory category) {
        return goodsCategoryMapper.selectCategoryList(category);
    }


    /**
     * 根据商品分类ID查询商品分类信息
     *
     * @param categoryId 商品分类ID
     * @return 商品分类信息
     */
    @Override
    public GoodsCategory selectCategoryByCategoryId(Long categoryId) {
        return goodsCategoryMapper.selectById(categoryId);
    }

    /**
     * 新增商品分类
     *
     * @param category 表单参数
     * @return 是否新增成功
     */
    @Override
    public int insertCategory(GoodsCategory category) {
        //如果前端没有传父分类ID, 那就兜底设置为0, 避免插入null导致树形组装错乱
        if (Objects.isNull(category.getParentId())) {
            category.setParentId(0L);
        }

        //校验在同一个父级下分类名称是否重复
        GoodsCategory exist = goodsCategoryMapper.selectOne(new QueryWrapper<GoodsCategory>()
                .eq(BaseConstant.GOODS_CATEGORY_PARENT_ID_COLUMN, category.getParentId())
                .eq(BaseConstant.GOODS_CATEGORY_NAME_COLUMN, category.getCategoryName()));
        //如果同一个父级下分类名称重复的话, 不允许新增
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.CATEGORY_NAME_EXISTS_MSG, category.getCategoryName()));
        }

        return goodsCategoryMapper.insert(category);
    }

    /**
     * 修改商品分类
     *
     * @param category 表单参数
     * @return 是否修改成功
     */
    @Override
    public int updateCategory(GoodsCategory category) {
        //如果前端没有传父分类ID, 那就兜底设置为0, 避免插入null导致树形组装错乱
        if (Objects.isNull(category.getParentId())) {
            category.setParentId(0L);
        }

        //校验上级分类不能选择自己
        if (category.getCategoryId().equals(category.getParentId())) {
            throw new RuntimeException(BaseConstant.CATEGORY_PARENT_SELF_MSG);
        }

        //校验上级分类不能是自己的子孙分类
        Set<Long> childrenIds = new HashSet<>();
        collectChildrenIds(category.getCategoryId(), childrenIds);
        if (childrenIds.contains(category.getParentId())) {
            throw new RuntimeException(BaseConstant.CATEGORY_PARENT_CHILD_MSG);
        }

        //校验在同一个父级下分类名称是否重复(排除自己)
        GoodsCategory exist = goodsCategoryMapper.selectOne(new QueryWrapper<GoodsCategory>()
                .eq(BaseConstant.GOODS_CATEGORY_PARENT_ID_COLUMN, category.getParentId())
                .eq(BaseConstant.GOODS_CATEGORY_NAME_COLUMN, category.getCategoryName())
                .ne(BaseConstant.GOODS_CATEGORY_ID_COLUMN, category.getCategoryId()));
        //如果同一个父级下分类名称重复的话, 不允许修改
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.CATEGORY_NAME_EXISTS_SAME_LEVEL_MSG,
                    category.getCategoryName()));
        }

        //执行更新
        return goodsCategoryMapper.updateById(category);
    }

    /**
     * 递归收集某个分类的全部子孙分类ID
     *
     * @param parentId 父分类ID
     * @param ids 收集到的子孙分类ID集合
     */
    private void collectChildrenIds(Long parentId, Set<Long> ids) {
        List<GoodsCategory> children = goodsCategoryMapper.selectList(new QueryWrapper<GoodsCategory>()
                .eq(BaseConstant.GOODS_CATEGORY_PARENT_ID_COLUMN, parentId));
        for (GoodsCategory child : children) {
            ids.add(child.getCategoryId());
            collectChildrenIds(child.getCategoryId(), ids);
        }
    }

    /**
     * 删除商品分类(如果存在子分类时禁止删除)
     *
     * @param categoryId 商品分类ID
     * @return 是否删除成功
     */
    @Override
    public int deleteCategoryByCategoryId(Long categoryId) {
        //校验分类下是否还有子分类
        Long childCount = goodsCategoryMapper.selectCount(new QueryWrapper<GoodsCategory>()
                .eq(BaseConstant.GOODS_CATEGORY_PARENT_ID_COLUMN, categoryId));
        if (Objects.nonNull(childCount) && childCount > BaseConstant.LONG_0) {
            throw new RuntimeException(BaseConstant.CATEGORY_HAS_CHILDREN_MSG);
        }

        //校验分类下是否有商品, 如果有, 不允许删除该分类
        Long goodsCount = goodsMapper.selectCount(new QueryWrapper<Goods>()
                .eq(BaseConstant.GOODS_CATEGORY_ID_COLUMN, categoryId));
        if (Objects.nonNull(goodsCount) && goodsCount > BaseConstant.LONG_0) {
            throw new RuntimeException(BaseConstant.CATEGORY_HAS_GOODS_MSG);
        }

        //执行删除
        return goodsCategoryMapper.deleteById(categoryId);
    }
}
