package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:18
 * @Desc: 商品 Mapper
 */
@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {

    /**
     * 分页查询商品列表
     *
     * @param page 分页对象
     * @param goods 查询参数
     * @return 分页结果
     */
    Page<Goods> selectGoodsList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<Goods> page, @Param(BaseConstant.MAPPER_PARAM_GOODS) Goods goods);


    /**
     * 不分页查询列表
     *
     * @param goods 查询条件
     * @return 列表数据
     */
    List<Goods> selectGoodsList(@Param(BaseConstant.MAPPER_PARAM_GOODS) Goods goods);
}
