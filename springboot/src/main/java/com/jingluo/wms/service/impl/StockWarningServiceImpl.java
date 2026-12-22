package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockWarning;
import com.jingluo.wms.mapper.wms.StockWarningMapper;
import com.jingluo.wms.service.IStockWarningService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:32
 * @Desc: 库存预警 业务实现
 */
@Service
public class StockWarningServiceImpl implements IStockWarningService {

    @Resource
    private StockWarningMapper stockWarningMapper;

    /**
     * 多条件分页查询库存预警列表
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 分页结果
     */
    @Override
    public Page<StockWarning> selectWarningList(Page<StockWarning> page, StockWarning query) {
        return stockWarningMapper.selectWarningList(page, query);
    }
}
