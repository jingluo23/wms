package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.service.IDashboardService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:48
 * @Desc: 首页看板
 */
@RestController
@RequestMapping(BaseConstant.DASHBOARD_CONTROLLER_PATH)
public class DashboardController extends BaseController {

    @Resource
    private IDashboardService dashboardService;

    /**
     * 看板统计数据(库存概况/出入库概况/待办数据, 一次性返回全部)
     */
    @GetMapping(BaseConstant.DASHBOARD_SELECT_DASHBOARD_STATS_PATH)
    public AjaxResult selectDashboardStats() {
        return success(dashboardService.selectDashboardStats());
    }

    /**
     * 出入库趋势
     */
    @GetMapping(BaseConstant.DASHBOARD_SELECT_TREND_LIST_PATH)
    public AjaxResult selectTrendList(Integer days) {
        return success(dashboardService.selectTrendList(days));
    }
}
