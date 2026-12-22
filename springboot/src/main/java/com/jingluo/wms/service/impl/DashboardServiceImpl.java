package com.jingluo.wms.service.impl;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.DashboardStats;
import com.jingluo.wms.domain.DashboardTrend;
import com.jingluo.wms.mapper.wms.DashboardMapper;
import com.jingluo.wms.service.IDashboardService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 16:07
 * @Desc: 首页看板统计 业务处理
 */
@Service
public class DashboardServiceImpl implements IDashboardService {

    @Resource
    private DashboardMapper dashboardMapper;

    /**
     * 汇总看板统计数据
     *
     * @return 看板统计数据
     */
    @Override
    public DashboardStats selectDashboardStats() {
        DashboardStats stats = dashboardMapper.selectInventoryStats();
        DashboardStats inStats = dashboardMapper.selectStockInStats();
        DashboardStats outStats = dashboardMapper.selectStockOutStats();
        DashboardStats todoStats = dashboardMapper.selectTodoStats();
        stats.setTodayInCount(inStats.getTodayInCount());
        stats.setTodayInQty(inStats.getTodayInQty());
        stats.setMonthInCount(inStats.getMonthInCount());
        stats.setMonthInQty(inStats.getMonthInQty());
        stats.setPendingInCount(inStats.getPendingInCount());
        stats.setTodayOutCount(outStats.getTodayOutCount());
        stats.setTodayOutQty(outStats.getTodayOutQty());
        stats.setMonthOutCount(outStats.getMonthOutCount());
        stats.setMonthOutQty(outStats.getMonthOutQty());
        stats.setPendingOutCount(outStats.getPendingOutCount());
        stats.setPendingAdjustCount(todoStats.getPendingAdjustCount());
        stats.setCheckingCount(todoStats.getCheckingCount());

        return stats;
    }

    /**
     * 查询近N天的出入库趋势
     *
     * @param days 统计天数, 为空时默认取最近7天
     * @return 按日期排列的出入库趋势列表
     */
    @Override
    public List<DashboardTrend> selectTrendList(Integer days) {
        int trendDays = days == null ? BaseConstant.DASHBOARD_TREND_DEFAULT_DAYS : days;
        //近N天并且包含今天: 今天 - (days-1) = 起始日
        String startDate = LocalDate.now().minusDays(trendDays - 1).toString();
        return dashboardMapper.selectTrendList(startDate);
    }
}
