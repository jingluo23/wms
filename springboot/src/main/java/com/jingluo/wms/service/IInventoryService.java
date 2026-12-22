package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Inventory;
import com.jingluo.wms.domain.InventoryLog;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:46
 * @Desc: 实时库存 服务接口(供商品管理列表「库存」弹窗查询)
 */
public interface IInventoryService {

    /**
     * 查询某商品在各仓库/库位/批次的库存分布明细
     *
     * @param goodsId 商品ID
     * @return 库存分布列表
     */
    List<Inventory> selectInventoryListByGoodsId(Long goodsId);

    /**
     * 分页查询某商品的库存流水
     *
     * @param page 分页对象
     * @param goodsId 商品ID
     * @return 分页结果
     */
    Page<InventoryLog> selectLogListByGoodsId(Page<InventoryLog> page, Long goodsId);

    /**
     * 多条件分页查询库存列表(实时库存列表页: 仓库/商品关键词/库位编码/批次号, 默认过滤零库存)
     *
     * @param page 分页对象
     * @param inventory 查询条件
     * @return 分页结果
     */
    Page<Inventory> selectInventoryList(Page<Inventory> page, Inventory inventory);

    /**
     * 多条件分页查询库存流水(库存流水列表页: 业务类型/单号/商品关键词/仓库/库位/时间段)
     *
     * @param page 分页对象
     * @param inventoryLog 查询条件
     * @return 分页结果
     */
    Page<InventoryLog> selectLogList(Page<InventoryLog> page, InventoryLog inventoryLog);
}
