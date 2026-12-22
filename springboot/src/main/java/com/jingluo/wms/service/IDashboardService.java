package com.jingluo.wms.service;

import com.jingluo.wms.domain.DashboardStats;
import com.jingluo.wms.domain.DashboardTrend;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:44
 * @Desc: 首页看板统计 服务接口
 */
public interface IDashboardService {

    /**
     * 汇总看板统计数据
     */
    DashboardStats selectDashboardStats();

    /**
     * 出入库趋势
     */
    List<DashboardTrend> selectTrendList(Integer days);
}
