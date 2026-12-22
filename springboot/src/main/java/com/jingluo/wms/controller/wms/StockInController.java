package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.StockIn;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockInService;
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
 * @Date: 2026/12/21 18:07
 * @Desc: 入库单管理
 */
@RestController
@RequestMapping(BaseConstant.STOCK_IN_CONTROLLER_PATH)
public class StockInController extends BaseController {

    @Resource
    private IStockInService stockInService;

    /**
     * 分页查询入库单列表
     * 查询条件: 单号模糊/入库类型/状态/仓库/创建时间段(beginTime、endTime 格式 yyyy-MM-dd)
     */
    @GetMapping(BaseConstant.STOCK_IN_SELECT_STOCK_IN_LIST_PATH)
    public TableDataInfo selectStockInList(StockIn stockIn) {
        Page<StockIn> page = startPage();
        page = stockInService.selectStockInList(page, stockIn);

        return getDataTable(page);
    }

    /**
     * 根据入库单ID查询入库单详情(主单 + 全部明细)
     */
    @GetMapping(BaseConstant.STOCK_IN_SELECT_STOCK_IN_BY_STOCK_IN_ID_PATH)
    public AjaxResult selectStockInByStockInId(@PathVariable Long stockInId) {
        return success(stockInService.selectStockInByStockInId(stockInId));
    }

    /**
     * 新增入库单(保存为草稿, 单号由后端生成)
     */
    @PostMapping(BaseConstant.STOCK_IN_INSERT_STOCK_IN_PATH)
    public AjaxResult insertStockIn(@RequestBody StockIn stockIn) {
        return toAjax(stockInService.insertStockIn(stockIn));
    }

    /**
     * 修改入库单(仅草稿状态可改)
     */
    @PutMapping(BaseConstant.STOCK_IN_UPDATE_STOCK_IN_PATH)
    public AjaxResult updateStockIn(@RequestBody StockIn stockIn) {
        return toAjax(stockInService.updateStockIn(stockIn));
    }

    /**
     * 删除入库单(仅草稿状态可删)
     */
    @DeleteMapping(BaseConstant.STOCK_IN_DELETE_STOCK_IN_BY_STOCK_IN_IDS_PATH)
    public AjaxResult deleteStockInByStockInIds(@PathVariable Long[] stockInIds) {
        return toAjax(stockInService.deleteStockInByStockInIds(stockInIds));
    }

    /**
     * 提交审核(草稿 → 待审核)
     */
    @PutMapping(BaseConstant.STOCK_IN_SUBMIT_STOCK_IN_PATH)
    public AjaxResult submitStockIn(@PathVariable Long stockInId) {
        return toAjax(stockInService.submitStockIn(stockInId));
    }

    /**
     * 审核通过(待审核 → 已审核)
     */
    @PutMapping(BaseConstant.STOCK_IN_AUDIT_STOCK_IN_PATH)
    public AjaxResult auditStockIn(@PathVariable Long stockInId) {
        return toAjax(stockInService.auditStockIn(stockInId));
    }

    /**
     * 驳回(待审核 → 草稿)
     */
    @PutMapping(BaseConstant.STOCK_IN_REJECT_STOCK_IN_PATH)
    public AjaxResult rejectStockIn(@PathVariable Long stockInId) {
        return toAjax(stockInService.rejectStockIn(stockInId));
    }

    /**
     * 取消(草稿/待审核 → 已取消)
     */
    @PutMapping(BaseConstant.STOCK_IN_CANCEL_STOCK_IN_PATH)
    public AjaxResult cancelStockIn(@PathVariable Long stockInId) {
        return toAjax(stockInService.cancelStockIn(stockInId));
    }

    /**
     * 执行入库(已审核 → 已入库, 累加库存并写库存流水)
     */
    @PutMapping(BaseConstant.STOCK_IN_EXECUTE_STOCK_IN_PATH)
    public AjaxResult executeStockIn(@PathVariable Long stockInId) {
        return toAjax(stockInService.executeStockIn(stockInId));
    }
}
