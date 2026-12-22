package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockAdjust;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:48
 * @Desc: 库存调整单 服务接口
 */
public interface IStockAdjustService {

    /**
     * 分页查询调整单列表
     *
     * @param page 分页对象
     * @param stockAdjust 查询参数(单号/类型/状态/仓库/商品关键词/时间段)
     * @return 分页结果
     */
    Page<StockAdjust> selectStockAdjustList(Page<StockAdjust> page, StockAdjust stockAdjust);

    /**
     * 根据调整单ID查询调整单详情
     *
     * @param adjustId 调整单ID
     * @return 调整单(联表带出名称编码)
     */
    StockAdjust selectStockAdjustByAdjustId(Long adjustId);

    /**
     * 新增调整单(草稿)
     *
     * @param stockAdjust 调整单
     * @return 是否新增成功
     */
    int insertStockAdjust(StockAdjust stockAdjust);

    /**
     * 修改调整单(仅草稿状态可改)
     *
     * @param stockAdjust 调整单
     * @return 是否修改成功
     */
    int updateStockAdjust(StockAdjust stockAdjust);

    /**
     * 删除调整单(仅草稿状态可删)
     *
     * @param adjustIds 调整单ID数组
     * @return 删除的行数
     */
    int deleteStockAdjustByAdjustIds(Long[] adjustIds);

    /**
     * 提交审核(草稿 0 → 待审核 1)
     *
     * @param adjustId 调整单ID
     * @return 是否提交成功
     */
    int submitAdjust(Long adjustId);

    /**
     * 审核通过(待审核 1 → 已审核 2)
     *
     * @param adjustId 调整单ID
     * @return 是否审核成功
     */
    int auditAdjust(Long adjustId);

    /**
     * 驳回(待审核 1 → 草稿 0)
     *
     * @param adjustId 调整单ID
     * @return 是否驳回成功
     */
    int rejectAdjust(Long adjustId);

    /**
     * 取消(草稿 0 / 待审核 1 / 已审核未执行 2 → 已取消 4)
     *
     * @param adjustId 调整单ID
     * @return 是否取消成功
     */
    int cancelAdjust(Long adjustId);

    /**
     * 执行调整(已审核 2 → 已执行 3): 调增累加库存、调减强校验可用库存后扣减, 同事务写库存流水
     *
     * @param adjustId 调整单ID
     * @return 是否执行成功
     */
    int executeAdjust(Long adjustId);
}
