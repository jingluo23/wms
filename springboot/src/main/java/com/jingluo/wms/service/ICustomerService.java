package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Customer;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:43
 * @Desc: 客户 service接口
 */
public interface ICustomerService {

    /**
     * 分页查询客户列表
     *
     * @param page 分页对象
     * @param customer 查询参数
     * @return 分页结果
     */
    Page<Customer> selectCustomerList(Page<Customer> page, Customer customer);

    /**
     * 根据客户ID查询客户信息
     *
     * @param customerId 客户ID
     * @return 客户信息
     */
    Customer selectCustomerByCustomerId(Long customerId);

    /**
     * 新增客户
     *
     * @param customer 表单参数
     * @return 是否新增成功
     */
    int insertCustomer(Customer customer);

    /**
     * 修改客户
     *
     * @param customer 表单参数
     * @return 是否修改成功
     */
    int updateCustomer(Customer customer);

    /**
     * 删除客户
     *
     * @param customerIds 客户ID数组
     * @return 是否删除成功
     */
    int deleteCustomerByCustomerIds(Long[] customerIds);

    /**
     * 不分页查询列表
     */
    List<Customer> selectCustomerList(Customer customer);

    /**
     * 导入客户Excel
     *
     * @param list 从excel文件中读取到的客户列表
     * @return 是否导入成功, 如果失败就返回失败明细
     */
    AjaxResult importCustomer(List<Customer> list);
}
