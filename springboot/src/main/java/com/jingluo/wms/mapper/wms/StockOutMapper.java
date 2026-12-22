package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockOut;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:30
 * @Desc: 出库单 Mapper
 */
@Mapper
public interface StockOutMapper extends BaseMapper<StockOut> {

    /**
     * 分页查询出库单列表(联表带出仓库名称与客户名称)
     *
     * @param page 分页对象
     * @param stockOut 查询参数(单号/类型/状态/仓库/时间段)
     * @return 分页结果
     */
    Page<StockOut> selectStockOutList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<StockOut> page, @Param(BaseConstant.MAPPER_PARAM_STOCK_OUT) StockOut stockOut);

    /**
     * 根据出库单ID查询出库单主单(联表带出名称, 详情接口用)
     *
     * @param stockOutId 出库单ID
     * @return 出库单主单
     */
    StockOut selectStockOutByStockOutId(@Param(BaseConstant.MAPPER_PARAM_STOCK_OUT_ID) Long stockOutId);

    /**
     * 查询单号前缀下的最大单号(单号生成用: CK+日期+4位流水, 取当天最大流水+1)
     *
     * @param prefix 单号前缀(如 CK20261030)
     * @return 当前最大单号, 没有则返回 null
     */
    String selectStockOutMaxNo(@Param(BaseConstant.MAPPER_PARAM_PREFIX) String prefix);
}
