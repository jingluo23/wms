package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockIn;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:51
 * @Desc: 入库单 服务接口
 */
public interface IStockInService {

    /**
     * 分页查询入库单列表
     *
     * @param page 分页对象
     * @param stockIn 查询参数(单号/类型/状态/仓库/时间段)
     * @return 分页结果
     */
    Page<StockIn> selectStockInList(Page<StockIn> page, StockIn stockIn);

    /**
     * 根据入库单ID查询入库单详情(主单 + 全部明细)
     *
     * @param stockInId 入库单ID
     * @return 入库单(含 itemList)
     */
    StockIn selectStockInByStockInId(Long stockInId);

    /**
     * 新增入库单(草稿)
     *
     * @param stockIn 主单 + 明细列表
     * @return 是否新增成功
     */
    int insertStockIn(StockIn stockIn);

    /**
     * 修改入库单(仅草稿状态可改, 明细整体替换)
     *
     * @param stockIn 主单 + 明细列表
     * @return 是否修改成功
     */
    int updateStockIn(StockIn stockIn);

    /**
     * 删除入库单(仅草稿状态可删, 主子表同删)
     *
     * @param stockInIds 入库单ID数组
     * @return 删除的行数
     */
    int deleteStockInByStockInIds(Long[] stockInIds);

    /**
     * 提交审核(草稿 0 → 待审核 1)
     *
     * @param stockInId 入库单ID
     * @return 是否提交成功
     */
    int submitStockIn(Long stockInId);

    /**
     * 审核通过(待审核 1 → 已审核 2)
     *
     * @param stockInId 入库单ID
     * @return 是否审核成功
     */
    int auditStockIn(Long stockInId);

    /**
     * 驳回(待审核 1 → 草稿 0)
     *
     * @param stockInId 入库单ID
     * @return 是否驳回成功
     */
    int rejectStockIn(Long stockInId);

    /**
     * 取消(草稿/待审核 → 已取消 4)
     *
     * @param stockInId 入库单ID
     * @return 是否取消成功
     */
    int cancelStockIn(Long stockInId);

    /**
     * 执行入库(已审核 2 → 已入库 3): 逐明细累加库存并写库存流水
     *
     * @param stockInId 入库单ID
     * @return 是否执行成功
     */
    int executeStockIn(Long stockInId);
}
