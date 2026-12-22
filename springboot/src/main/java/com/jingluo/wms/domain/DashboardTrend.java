package com.jingluo.wms.domain;

import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 9:05
 * @Desc: 出入库趋势对象(非表映射, 按天聚合结果 DTO)
 * @Note: 近 N 天每天一行: 日期 + 已入库/已出库的数量与单量, 无单据的天由 SQL 补 0。
 */
@Data
@SuppressWarnings("unused")
public class DashboardTrend {

    //日期(yyyy-MM-dd)
    private String date;

    //当日入库数量(已入库 status=3, 按 create_time 口径)
    private Long inQty;

    //当日入库单量
    private Long inCount;

    //当日出库数量(已出库 status=3)
    private Long outQty;

    //当日出库单量
    private Long outCount;
}
