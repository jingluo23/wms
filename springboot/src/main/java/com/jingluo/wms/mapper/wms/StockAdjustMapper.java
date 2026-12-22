package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockAdjust;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:22
 * @Desc: 库存调整单 Mapper
 */
@Mapper
public interface StockAdjustMapper extends BaseMapper<StockAdjust> {

    /**
     * 分页查询调整单列表(联表带出仓库名称、库位编码与商品编码名称)
     *
     * @param page 分页对象
     * @param stockAdjust 查询参数(单号/类型/状态/仓库/商品关键词/时间段)
     * @return 分页结果
     */
    Page<StockAdjust> selectStockAdjustList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<StockAdjust> page, @Param(BaseConstant.MAPPER_PARAM_STOCK_ADJUST) StockAdjust stockAdjust);

    /**
     * 根据调整单ID查询调整单(联表带出名称, 详情接口用)
     *
     * @param adjustId 调整单ID
     * @return 调整单
     */
    StockAdjust selectStockAdjustByAdjustId(@Param(BaseConstant.MAPPER_PARAM_ADJUST_ID) Long adjustId);

    /**
     * 查询单号前缀下的最大单号(单号生成用: TZ+日期+4位流水, 取当天最大流水+1)
     *
     * @param prefix 单号前缀(如 TZ20261030)
     * @return 当前最大单号, 没有则返回 null
     */
    String selectStockAdjustMaxNo(@Param(BaseConstant.MAPPER_PARAM_PREFIX) String prefix);
}
