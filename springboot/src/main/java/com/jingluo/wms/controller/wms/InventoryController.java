package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Inventory;
import com.jingluo.wms.domain.InventoryLog;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IInventoryService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:52
 * @Desc: 实时库存查询
 * @Note: 库存的展示挂在商品管理列表(库存列 + 「库存」弹窗), 这里只提供两个查询接口:
 * @Note: 库存分布明细 + 该商品的库存流水分页
 */
@RestController
@RequestMapping(BaseConstant.INVENTORY_CONTROLLER_PATH)
public class InventoryController extends BaseController {

    @Resource
    private IInventoryService inventoryService;

    /**
     * 查询某商品在各仓库/库位/批次的库存分布明细
     */
    @GetMapping(BaseConstant.INVENTORY_SELECT_INVENTORY_BY_GOODS_ID_PATH)
    public AjaxResult selectInventoryByGoodsId(@PathVariable Long goodsId) {
        return success(inventoryService.selectInventoryListByGoodsId(goodsId));
    }

    /**
     * 分页查询某商品的库存流水(最新在前)
     */
    @GetMapping(BaseConstant.INVENTORY_SELECT_LOG_BY_GOODS_ID_PATH)
    public TableDataInfo selectLogByGoodsId(Long goodsId) {
        Page<InventoryLog> page = startPage();
        page = inventoryService.selectLogListByGoodsId(page, goodsId);

        return getDataTable(page);
    }

    /**
     * 多条件分页查询库存列表
     */
    @GetMapping(BaseConstant.INVENTORY_SELECT_INVENTORY_LIST_PATH)
    public TableDataInfo selectInventoryList(Inventory inventory) {
        Page<Inventory> page = startPage();
        page = inventoryService.selectInventoryList(page, inventory);

        return getDataTable(page);
    }

    /**
     * 多条件分页查询库存流水
     */
    @GetMapping(BaseConstant.INVENTORY_SELECT_LOG_LIST_PATH)
    public TableDataInfo selectLogList(InventoryLog inventoryLog) {
        Page<InventoryLog> page = startPage();
        page = inventoryService.selectLogList(page, inventoryLog);

        return getDataTable(page);
    }
}
