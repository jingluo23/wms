package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Supplier;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:32
 * @Desc: 供应商 Mapper
 */
@Mapper
public interface SupplierMapper extends BaseMapper<Supplier> {

    /**
     * 分页查询供应商列表
     *
     * @param page 分页对象
     * @param supplier 查询参数
     * @return 分页结果
     */
    Page<Supplier> selectSupplierList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<Supplier> page, @Param(BaseConstant.MAPPER_PARAM_SUPPLIER) Supplier supplier);


    /**
     * 不分页查询列表
     *
     * @param supplier 查询条件
     * @return 列表数据
     */
    List<Supplier> selectSupplierList(@Param(BaseConstant.MAPPER_PARAM_SUPPLIER) Supplier supplier);
}
