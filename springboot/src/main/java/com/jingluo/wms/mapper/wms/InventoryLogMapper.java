package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.InventoryLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:19
 * @Desc: 库存流水 Mapper
 */
@Mapper
public interface InventoryLogMapper extends BaseMapper<InventoryLog> {

    /**
     * 分页查询某商品的库存流水(联表带出仓库名称与库位编码, 商品列表「库存」弹窗穿透查询用)
     *
     * @param page 分页对象
     * @param goodsId 商品ID
     * @return 分页结果
     */
    Page<InventoryLog> selectLogListByGoodsId(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<InventoryLog> page, @Param(BaseConstant.MAPPER_PARAM_GOODS_ID) Long goodsId);

    /**
     * 多条件分页查询库存流水
     *
     * @param page 分页对象
     * @param inventoryLog 查询条件
     * @return 分页结果
     */
    Page<InventoryLog> selectLogList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<InventoryLog> page, @Param(BaseConstant.MAPPER_PARAM_INVENTORY_LOG)  InventoryLog inventoryLog);
}

