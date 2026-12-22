package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.StockOut;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockOutService;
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
 * @Date: 2026/12/21 18:09
 * @Desc: 出库单管理
 */
@RestController
@RequestMapping(BaseConstant.STOCK_OUT_CONTROLLER_PATH)
public class StockOutController extends BaseController {

    @Resource
    private IStockOutService stockOutService;

    /**
     * 分页查询出库单列表
     * 查询条件: 单号模糊/出库类型/状态/仓库/创建时间段(beginTime、endTime 格式 yyyy-MM-dd)
     */
    @GetMapping(BaseConstant.STOCK_OUT_SELECT_STOCK_OUT_LIST_PATH)
    public TableDataInfo selectStockOutList(StockOut stockOut) {
        Page<StockOut> page = startPage();
        page = stockOutService.selectStockOutList(page, stockOut);

        return getDataTable(page);
    }

    /**
     * 根据出库单ID查询出库单详情(主单 + 全部明细)
     */
    @GetMapping(BaseConstant.STOCK_OUT_SELECT_STOCK_OUT_BY_STOCK_OUT_ID_PATH)
    public AjaxResult selectStockOutByStockOutId(@PathVariable Long stockOutId) {
        return success(stockOutService.selectStockOutByStockOutId(stockOutId));
    }

    /**
     * 新增出库单(保存为草稿, 单号由后端生成)
     */
    @PostMapping(BaseConstant.STOCK_OUT_INSERT_STOCK_OUT_PATH)
    public AjaxResult insertStockOut(@RequestBody StockOut stockOut) {
        return toAjax(stockOutService.insertStockOut(stockOut));
    }

    /**
     * 修改出库单(仅草稿状态可改)
     */
    @PutMapping(BaseConstant.STOCK_OUT_UPDATE_STOCK_OUT_PATH)
    public AjaxResult updateStockOut(@RequestBody StockOut stockOut) {
        return toAjax(stockOutService.updateStockOut(stockOut));
    }

    /**
     * 删除出库单(仅草稿状态可删)
     */
    @DeleteMapping(BaseConstant.STOCK_OUT_DELETE_STOCK_OUT_BY_STOCK_OUT_IDS_PATH)
    public AjaxResult deleteStockOutByStockOutIds(@PathVariable Long[] stockOutIds) {
        return toAjax(stockOutService.deleteStockOutByStockOutIds(stockOutIds));
    }

    /**
     * 提交审核(草稿 → 待审核)
     */
    @PutMapping(BaseConstant.STOCK_OUT_SUBMIT_STOCK_OUT_PATH)
    public AjaxResult submitStockOut(@PathVariable Long stockOutId) {
        return toAjax(stockOutService.submitStockOut(stockOutId));
    }

    /**
     * 审核通过(待审核 → 已审核)
     */
    @PutMapping(BaseConstant.STOCK_OUT_AUDIT_STOCK_OUT_PATH)
    public AjaxResult auditStockOut(@PathVariable Long stockOutId) {
        return toAjax(stockOutService.auditStockOut(stockOutId));
    }

    /**
     * 驳回(待审核 → 草稿)
     */
    @PutMapping(BaseConstant.STOCK_OUT_REJECT_STOCK_OUT_PATH)
    public AjaxResult rejectStockOut(@PathVariable Long stockOutId) {
        return toAjax(stockOutService.rejectStockOut(stockOutId));
    }

    /**
     * 取消(草稿/待审核 → 已取消)
     */
    @PutMapping(BaseConstant.STOCK_OUT_CANCEL_STOCK_OUT_PATH)
    public AjaxResult cancelStockOut(@PathVariable Long stockOutId) {
        return toAjax(stockOutService.cancelStockOut(stockOutId));
    }

    /**
     * 执行出库(已审核 → 已出库, 强校验并扣减库存、写库存流水)
     */
    @PutMapping(BaseConstant.STOCK_OUT_EXECUTE_STOCK_OUT_PATH)
    public AjaxResult executeStockOut(@PathVariable Long stockOutId) {
        return toAjax(stockOutService.executeStockOut(stockOutId));
    }
}
