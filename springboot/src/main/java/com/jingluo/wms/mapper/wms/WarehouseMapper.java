package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Warehouse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:32
 * @Desc: 仓库mapper
 */
@Mapper
public interface WarehouseMapper extends BaseMapper<Warehouse> {

    /**
     * 分页查询仓库列表
     *
     * @param page 分页对象
     * @param warehouse 查询参数
     * @return 分页结果
     */
    Page<Warehouse> selectWarehouseList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<Warehouse> page, @Param(BaseConstant.MAPPER_PARAM_WAREHOUSE) Warehouse warehouse);


    /**
     * 不分页查询列表
     *
     * @param warehouse 查询条件
     * @return 列表数据
     */
    List<Warehouse> selectWarehouseList(@Param(BaseConstant.MAPPER_PARAM_WAREHOUSE) Warehouse warehouse);
}
