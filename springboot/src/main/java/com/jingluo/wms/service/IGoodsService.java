package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Goods;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:45
 * @Desc: 商品 service接口
 */
public interface IGoodsService {

    /**
     * 分页查询商品列表
     *
     * @param page 分页对象
     * @param goods 查询参数
     * @return 分页结果
     */
    Page<Goods> selectGoodsList(Page<Goods> page, Goods goods);

    /**
     * 根据商品ID查询商品信息
     *
     * @param goodsId 商品ID
     * @return 商品信息
     */
    Goods selectGoodsByGoodsId(Long goodsId);

    /**
     * 新增商品
     *
     * @param goods 表单参数
     * @return 是否新增成功
     */
    int insertGoods(Goods goods);

    /**
     * 修改商品
     *
     * @param goods 表单参数
     * @return 是否修改成功
     */
    int updateGoods(Goods goods);

    /**
     * 删除商品
     *
     * @param goodsIds 商品ID数组
     * @return 是否删除成功
     */
    int deleteGoodsByGoodsIds(Long[] goodsIds);

    /**
     * 不分页查询列表
     */
    List<Goods> selectGoodsList(Goods goods);

    /**
     * 导入商品Excel
     *
     * @param list 从excel文件中读取到的商品列表
     * @return 是否导入成功, 如果失败就返回失败明细
     */
    AjaxResult importGoods(List<Goods> list);
}
