package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockMove;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:53
 * @Desc: 移库单 服务接口
 */
public interface IStockMoveService {

    /**
     * 分页查询移库单列表
     *
     * @param page 分页对象
     * @param stockMove 查询参数(单号/状态/仓库/商品关键词/时间段)
     * @return 分页结果
     */
    Page<StockMove> selectStockMoveList(Page<StockMove> page, StockMove stockMove);

    /**
     * 根据移库单ID查询移库单详情
     *
     * @param moveId 移库单ID
     * @return 移库单(联表带出名称编码)
     */
    StockMove selectStockMoveByMoveId(Long moveId);

    /**
     * 新增移库单(待移库, 单号由后端生成)
     *
     * @param stockMove 移库单
     * @return 是否新增成功
     */
    int insertStockMove(StockMove stockMove);

    /**
     * 修改移库单(仅待移库状态可改)
     *
     * @param stockMove 移库单
     * @return 是否修改成功
     */
    int updateStockMove(StockMove stockMove);

    /**
     * 删除移库单(仅待移库状态可删)
     *
     * @param moveIds 移库单ID数组
     * @return 删除的行数
     */
    int deleteStockMoveByMoveIds(Long[] moveIds);

    /**
     * 执行移库(待移库 0 → 已完成 1): 源库位扣减、目标库位累加, 同事务写两条库存流水
     *
     * @param moveId 移库单ID
     * @return 是否执行成功
     */
    int executeMove(Long moveId);

    /**
     * 取消(待移库 0 → 已取消 2)
     *
     * @param moveId 移库单ID
     * @return 是否取消成功
     */
    int cancelMove(Long moveId);
}
