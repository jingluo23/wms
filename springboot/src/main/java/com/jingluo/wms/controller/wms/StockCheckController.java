package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.StockCheck;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockCheckService;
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
 * @Date: 2026/12/21 18:05
 * @Desc: 盘点单管理
 */
@RestController
@RequestMapping(BaseConstant.STOCK_CHECK_CONTROLLER_PATH)
public class StockCheckController extends BaseController {

    @Resource
    private IStockCheckService stockCheckService;

    /**
     * 分页查询盘点单列表
     * 查询条件: 单号模糊/状态/仓库/创建时间段(beginTime、endTime 格式 yyyy-MM-dd)
     */
    @GetMapping(BaseConstant.STOCK_CHECK_SELECT_STOCK_CHECK_LIST_PATH)
    public TableDataInfo selectStockCheckList(StockCheck stockCheck) {
        Page<StockCheck> page = startPage();
        page = stockCheckService.selectStockCheckList(page, stockCheck);

        return getDataTable(page);
    }

    /**
     * 根据盘点单ID查询盘点单详情(主单联表带出名称 + 全部明细)
     */
    @GetMapping(BaseConstant.STOCK_CHECK_SELECT_STOCK_CHECK_BY_CHECK_ID_PATH)
    public AjaxResult selectStockCheckByCheckId(@PathVariable Long checkId) {
        return success(stockCheckService.selectStockCheckByCheckId(checkId));
    }

    /**
     * 新增盘点单(按范围对当前库存生成账面快照, 单号由后端生成)
     */
    @PostMapping(BaseConstant.STOCK_CHECK_INSERT_STOCK_CHECK_PATH)
    public AjaxResult insertStockCheck(@RequestBody StockCheck stockCheck) {
        return toAjax(stockCheckService.insertStockCheck(stockCheck));
    }

    /**
     * 开始盘点(待盘点 → 盘点中)
     */
    @PutMapping(BaseConstant.STOCK_CHECK_START_CHECK_PATH)
    public AjaxResult startCheck(@PathVariable Long checkId) {
        return toAjax(stockCheckService.startCheck(checkId));
    }

    /**
     * 保存实盘录入(盘点中可多次保存进度)
     */
    @PutMapping(BaseConstant.STOCK_CHECK_SAVE_CHECK_ITEMS_PATH)
    public AjaxResult saveCheckItems(@RequestBody StockCheck stockCheck) {
        return toAjax(stockCheckService.saveCheckItems(stockCheck));
    }

    /**
     * 提交盘点(盘点中 → 待审核, 校验全部明细已录入并计算差异)
     */
    @PutMapping(BaseConstant.STOCK_CHECK_SUBMIT_CHECK_PATH)
    public AjaxResult submitCheck(@PathVariable Long checkId) {
        return toAjax(stockCheckService.submitCheck(checkId));
    }

    /**
     * 审核通过(待审核 → 已完成, 差异自动调账并写库存流水)
     */
    @PutMapping(BaseConstant.STOCK_CHECK_AUDIT_CHECK_PATH)
    public AjaxResult auditCheck(@PathVariable Long checkId) {
        return toAjax(stockCheckService.auditCheck(checkId));
    }

    /**
     * 驳回(待审核 → 盘点中, 退回修正实盘数量)
     */
    @PutMapping(BaseConstant.STOCK_CHECK_REJECT_CHECK_PATH)
    public AjaxResult rejectCheck(@PathVariable Long checkId) {
        return toAjax(stockCheckService.rejectCheck(checkId));
    }

    /**
     * 取消(待盘点/盘点中/待审核 → 已取消)
     */
    @PutMapping(BaseConstant.STOCK_CHECK_CANCEL_CHECK_PATH)
    public AjaxResult cancelCheck(@PathVariable Long checkId) {
        return toAjax(stockCheckService.cancelCheck(checkId));
    }

    /**
     * 删除盘点单(仅待盘点状态)
     */
    @DeleteMapping(BaseConstant.STOCK_CHECK_DELETE_STOCK_CHECK_BY_CHECK_IDS_PATH)
    public AjaxResult deleteStockCheckByCheckIds(@PathVariable Long[] checkIds) {
        return toAjax(stockCheckService.deleteStockCheckByCheckIds(checkIds));
    }
}
