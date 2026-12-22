package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.domain.Warehouse;
import com.jingluo.wms.service.IWarehouseService;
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
 * @Date: 2026/12/22 9:13
 * @Desc: 仓库信息
 */
@RestController
@RequestMapping(BaseConstant.WAREHOUSE_CONTROLLER_PATH)
public class WarehouseController extends BaseController {

    @Resource
    private IWarehouseService warehouseService;

    /**
     * 分页查询仓库列表
     */
    @GetMapping(BaseConstant.WAREHOUSE_SELECT_WAREHOUSE_LIST_PATH)
    public TableDataInfo selectWarehouseList(Warehouse warehouse) {
        Page<Warehouse> page = startPage();
        page = warehouseService.selectWarehouseList(page, warehouse);

        return getDataTable(page);
    }

    /**
     * 查询全部仓库(不分页, 库区表单的"所属仓库"下拉数据源)
     */
    @GetMapping(BaseConstant.WAREHOUSE_SELECT_WAREHOUSE_ALL_PATH)
    public AjaxResult selectWarehouseAll() {
        return success(warehouseService.selectWarehouseAll());
    }

    /**
     * 查询仓库结构树(仓库→库区→库位三级, 左侧树面板数据源)
     */
    @GetMapping(BaseConstant.WAREHOUSE_SELECT_WAREHOUSE_TREE_PATH)
    public AjaxResult selectWarehouseTree() {
        return success(warehouseService.selectWarehouseTree());
    }

    /**
     * 根据仓库ID查询仓库信息
     */
    @GetMapping(BaseConstant.WAREHOUSE_SELECT_WAREHOUSE_BY_WAREHOUSE_ID_PATH)
    public AjaxResult selectWarehouseByWarehouseId(@PathVariable Long warehouseId) {
        return success(warehouseService.selectWarehouseByWarehouseId(warehouseId));
    }

    /**
     * 新增仓库
     */
    @PostMapping(BaseConstant.WAREHOUSE_INSERT_WAREHOUSE_PATH)
    public AjaxResult insertWarehouse(@RequestBody Warehouse warehouse) {
        return toAjax(warehouseService.insertWarehouse(warehouse));
    }

    /**
     * 修改仓库
     */
    @PutMapping(BaseConstant.WAREHOUSE_UPDATE_WAREHOUSE_PATH)
    public AjaxResult updateWarehouse(@RequestBody Warehouse warehouse) {
        return toAjax(warehouseService.updateWarehouse(warehouse));
    }

    /**
     * 删除仓库(有库区挂靠时后端校验拦截)
     */
    @DeleteMapping(BaseConstant.WAREHOUSE_DELETE_WAREHOUSE_BY_WAREHOUSE_IDS_PATH)
    public AjaxResult deleteWarehouseByWarehouseIds(@PathVariable Long[] warehouseIds) {
        return toAjax(warehouseService.deleteWarehouseByWarehouseIds(warehouseIds));
    }
}
