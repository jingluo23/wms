package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.StockWarning;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockWarningService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/22 8:55
 * @Desc: 库存预警
 * @Note: 按商品维度全仓汇总库存与安全库存下限/库存上限实时比较, 提供低库存/超储两类预警的多条件分页查询(库存预警列表页)
 */
@RestController
@RequestMapping(BaseConstant.STOCK_WARNING_CONTROLLER_PATH)
public class StockWarningController extends BaseController {

    @Resource
    private IStockWarningService stockWarningService;

    /**
     * 分页查询库存预警列表(库存预警列表页)
     * 查询条件: 预警类型(1低库存/2超储, 空=全部)/商品关键词(编码或名称模糊)
     */
    @GetMapping(BaseConstant.STOCK_WARNING_SELECT_WARNING_LIST_PATH)
    public TableDataInfo selectWarningList(StockWarning stockWarning) {
        Page<StockWarning> page = startPage();
        page = stockWarningService.selectWarningList(page, stockWarning);

        return getDataTable(page);
    }
}
