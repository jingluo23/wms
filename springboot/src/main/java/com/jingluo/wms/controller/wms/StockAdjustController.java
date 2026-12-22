package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.StockAdjust;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockAdjustService;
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
 * @Date: 2026/12/21 17:59
 * @Desc: 库存调整单管理
 */
@RestController
@RequestMapping(BaseConstant.STOCK_ADJUST_CONTROLLER_PATH)
public class StockAdjustController extends BaseController {

    @Resource
    private IStockAdjustService stockAdjustService;

    /**
     * 分页查询调整单列表
     * 查询条件: 单号模糊/调整类型/状态/仓库/商品关键词/创建时间段(beginTime、endTime 格式 yyyy-MM-dd)
     */
    @GetMapping(BaseConstant.STOCK_ADJUST_SELECT_STOCK_ADJUST_LIST_PATH)
    public TableDataInfo selectStockAdjustList(StockAdjust stockAdjust) {
        Page<StockAdjust> page = startPage();
        page = stockAdjustService.selectStockAdjustList(page, stockAdjust);

        return getDataTable(page);
    }

    /**
     * 根据调整单ID查询调整单详情(联表带出名称编码)
     */
    @GetMapping(BaseConstant.STOCK_ADJUST_SELECT_STOCK_ADJUST_BY_ADJUST_ID_PATH)
    public AjaxResult selectStockAdjustByAdjustId(@PathVariable Long adjustId) {
        return success(stockAdjustService.selectStockAdjustByAdjustId(adjustId));
    }

    /**
     * 新增调整单(保存为草稿, 单号由后端生成)
     */
    @PostMapping(BaseConstant.STOCK_ADJUST_INSERT_STOCK_ADJUST_PATH)
    public AjaxResult insertStockAdjust(@RequestBody StockAdjust stockAdjust) {
        return toAjax(stockAdjustService.insertStockAdjust(stockAdjust));
    }

    /**
     * 修改调整单(仅草稿状态可改)
     */
    @PutMapping(BaseConstant.STOCK_ADJUST_UPDATE_STOCK_ADJUST_PATH)
    public AjaxResult updateStockAdjust(@RequestBody StockAdjust stockAdjust) {
        return toAjax(stockAdjustService.updateStockAdjust(stockAdjust));
    }

    /**
     * 删除调整单(仅草稿状态可删)
     */
    @DeleteMapping(BaseConstant.STOCK_ADJUST_DELETE_STOCK_ADJUST_BY_ADJUST_IDS_PATH)
    public AjaxResult deleteStockAdjustByAdjustIds(@PathVariable Long[] adjustIds) {
        return toAjax(stockAdjustService.deleteStockAdjustByAdjustIds(adjustIds));
    }

    /**
     * 提交审核(草稿 → 待审核)
     */
    @PutMapping(BaseConstant.STOCK_ADJUST_SUBMIT_ADJUST_PATH)
    public AjaxResult submitAdjust(@PathVariable Long adjustId) {
        return toAjax(stockAdjustService.submitAdjust(adjustId));
    }

    /**
     * 审核通过(待审核 → 已审核)
     */
    @PutMapping(BaseConstant.STOCK_ADJUST_AUDIT_ADJUST_PATH)
    public AjaxResult auditAdjust(@PathVariable Long adjustId) {
        return toAjax(stockAdjustService.auditAdjust(adjustId));
    }

    /**
     * 驳回(待审核 → 草稿)
     */
    @PutMapping(BaseConstant.STOCK_ADJUST_REJECT_ADJUST_PATH)
    public AjaxResult rejectAdjust(@PathVariable Long adjustId) {
        return toAjax(stockAdjustService.rejectAdjust(adjustId));
    }

    /**
     * 取消(草稿/待审核/已审核未执行 → 已取消)
     */
    @PutMapping(BaseConstant.STOCK_ADJUST_CANCEL_ADJUST_PATH)
    public AjaxResult cancelAdjust(@PathVariable Long adjustId) {
        return toAjax(stockAdjustService.cancelAdjust(adjustId));
    }

    /**
     * 执行调整(已审核 → 已执行, 调增累加/调减强校验并扣减库存、写库存流水)
     */
    @PutMapping(BaseConstant.STOCK_ADJUST_EXECUTE_ADJUST_PATH)
    public AjaxResult executeAdjust(@PathVariable Long adjustId) {
        return toAjax(stockAdjustService.executeAdjust(adjustId));
    }
}
