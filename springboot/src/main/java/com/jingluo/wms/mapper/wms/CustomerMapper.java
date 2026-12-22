package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:14
 * @Desc: 客户 Mapper
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

    /**
     * 分页查询客户列表
     *
     * @param page 分页对象
     * @param customer 查询参数
     * @return 分页结果
     */
    Page<Customer> selectCustomerList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<Customer> page, @Param(BaseConstant.MAPPER_PARAM_CUSTOMER) Customer customer);


    /**
     * 不分页查询列表
     *
     * @param customer 查询条件
     * @return 列表数据
     */
    List<Customer> selectCustomerList(@Param(BaseConstant.MAPPER_PARAM_CUSTOMER) Customer customer);
}
