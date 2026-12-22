package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockFreeze;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:50
 * @Desc: 库存冻结记录 服务接口
 */
public interface IStockFreezeService {

    /**
     * 分页查询冻结记录列表
     *
     * @param page 分页对象
     * @param stockFreeze 查询参数(单号/状态/仓库/商品关键词/时间段)
     * @return 分页结果
     */
    Page<StockFreeze> selectStockFreezeList(Page<StockFreeze> page, StockFreeze stockFreeze);

    /**
     * 根据冻结单ID查询冻结记录详情
     *
     * @param freezeId 冻结单ID
     * @return 冻结记录(联表带出名称编码)
     */
    StockFreeze selectStockFreezeByFreezeId(Long freezeId);

    /**
     * 登记冻结(即时生效): 校验维度库存与可用量后, 同事务插入冻结记录并累加 inventory.frozen_qty
     *
     * @param stockFreeze 冻结记录(单号由后端生成)
     * @return 是否冻结成功
     */
    int insertStockFreeze(StockFreeze stockFreeze);

    /**
     * 解冻(可多次部分解冻): 校验剩余冻结量后, 同事务扣减 inventory.frozen_qty 并累计 unfreeze_qty,
     * 累计解冻等于冻结数量时状态翻为已解冻
     *
     * @param freezeId 冻结单ID
     * @param thisUnfreezeQty 本次解冻数量
     * @return 是否解冻成功
     */
    int unfreezeStockFreeze(Long freezeId, Integer thisUnfreezeQty);
}
