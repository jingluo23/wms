package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingluo.wms.domain.GoodsCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:17
 * @Desc: 商品分类mapper
 */
@Mapper
public interface GoodsCategoryMapper extends BaseMapper<GoodsCategory> {

    /**
     * 查询商品分类列表(平铺全量数据, 不分页, 因为分类数据量小, 前端树展示)
     *
     * @param category 查询参数
     * @return 商品分类列表
     */
    List<GoodsCategory> selectCategoryList(@Param(BaseConstant.MAPPER_PARAM_CATEGORY) GoodsCategory category);
}
