package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.StockFreeze;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockFreezeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 18:06
 * @Desc: 库存冻结管理
 */
@RestController
@RequestMapping(BaseConstant.STOCK_FREEZE_CONTROLLER_PATH)
public class StockFreezeController extends BaseController {

    @Resource
    private IStockFreezeService stockFreezeService;

    /**
     * 分页查询冻结记录列表
     * 查询条件: 单号模糊/状态/仓库/商品关键词/冻结时间段(beginTime、endTime 格式 yyyy-MM-dd)
     */
    @GetMapping(BaseConstant.STOCK_FREEZE_SELECT_STOCK_FREEZE_LIST_PATH)
    public TableDataInfo selectStockFreezeList(StockFreeze stockFreeze) {
        Page<StockFreeze> page = startPage();
        page = stockFreezeService.selectStockFreezeList(page, stockFreeze);

        return getDataTable(page);
    }

    /**
     * 根据冻结单ID查询冻结记录详情(联表带出名称编码)
     */
    @GetMapping(BaseConstant.STOCK_FREEZE_SELECT_STOCK_FREEZE_BY_FREEZE_ID_PATH)
    public AjaxResult selectStockFreezeByFreezeId(@PathVariable Long freezeId) {
        return success(stockFreezeService.selectStockFreezeByFreezeId(freezeId));
    }

    /**
     * 登记冻结(即时生效, 立即累加库存冻结数量, 单号由后端生成)
     */
    @PostMapping(BaseConstant.STOCK_FREEZE_INSERT_STOCK_FREEZE_PATH)
    public AjaxResult insertStockFreeze(@RequestBody StockFreeze stockFreeze) {
        return toAjax(stockFreezeService.insertStockFreeze(stockFreeze));
    }

    /**
     * 解冻(支持多次部分解冻, 累计解冻等于冻结数量时状态翻为已解冻)
     */
    @PutMapping(BaseConstant.STOCK_FREEZE_UNFREEZE_STOCK_FREEZE_PATH)
    public AjaxResult unfreezeStockFreeze(@RequestBody StockFreeze stockFreeze) {
        return toAjax(stockFreezeService.unfreezeStockFreeze(stockFreeze.getFreezeId(), stockFreeze.getThisUnfreezeQty()));
    }
}
