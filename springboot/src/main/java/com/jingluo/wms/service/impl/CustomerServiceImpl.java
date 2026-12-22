package com.jingluo.wms.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Customer;
import com.jingluo.wms.mapper.wms.CustomerMapper;
import com.jingluo.wms.service.ICustomerService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 16:03
 * @Desc: 客户 业务实现类
 */
@Service
public class CustomerServiceImpl implements ICustomerService {

    @Resource
    private CustomerMapper customerMapper;

    /**
     * 分页查询客户列表
     *
     * @param page 分页对象
     * @param customer 查询参数
     * @return 分页结果
     */
    @Override
    public Page<Customer> selectCustomerList(Page<Customer> page, Customer customer) {
        return customerMapper.selectCustomerList(page, customer);
    }

    /**
     * 根据客户ID查询客户信息
     *
     * @param customerId 客户ID
     * @return 客户信息
     */
    @Override
    public Customer selectCustomerByCustomerId(Long customerId) {
        return customerMapper.selectById(customerId);
    }

    /**
     * 新增客户
     *
     * @param customer 表单参数
     * @return 是否新增成功
     */
    @Override
    public int insertCustomer(Customer customer) {
        //记录一下是谁创建的这条数据
        customer.setCreateBy(SecurityUtils.getLoginUser().getUsername());

        //执行插入
        return customerMapper.insert(customer);
    }

    /**
     * 修改客户
     *
     * @param customer 表单参数
     * @return 是否修改成功
     */
    @Override
    public int updateCustomer(Customer customer) {
        return customerMapper.updateById(customer);
    }

    /**
     * 删除客户
     *
     * @param customerIds 客户ID数组
     * @return 是否删除成功
     */
    @Override
    public int deleteCustomerByCustomerIds(Long[] customerIds) {
        return customerMapper.deleteBatchIds(Arrays.asList(customerIds));
    }

    /**
     * 不分页查询列表
     *
     * @param customer 查询条件
     * @return 列表数据
     */
    @Override
    public List<Customer> selectCustomerList(Customer customer) {
        return customerMapper.selectCustomerList(customer);
    }

    /**
     * 导入客户Excel
     *
     * @param list 从excel文件中读取到的客户列表
     * @return 是否导入成功, 如果失败就返回失败明细
     */
    @Override
    public AjaxResult importCustomer(List<Customer> list) {
        //如果在表中没有数据, 就直接告诉用户模板是空的
        if (CollectionUtils.isEmpty(list)) {
            throw new RuntimeException(BaseConstant.EXCEL_IMPORT_NO_DATA_MSG);
        }

        //存放每一行的失败原因(比如: 第3行: 客户名称不能为空), 最后一起返回给前端显示
        ArrayList<String> errors = new ArrayList<>();

        //成功插入的条数
        int success = 0;

        for (int i = 0; i < list.size(); i++) {
            Customer customer = list.get(i);
            //excel 行号 = i + 2(第一行是表头, 数据是从第二行开始的, i从0数所以加2)
            int row = i + 2;

            //客户名称必须填
            if (StringUtils.isBlank(customer.getCustomerName())) {
                errors.add(String.format(BaseConstant.EXCEL_CUSTOMER_IMPORT_NAME_BLANK_MSG, row));
                continue; //这一行跳过, 继续看下一行
            }

            //校验通过: 清理一下名称前后的空格, 并且记录创建人(当前登录的用户), 插入进数据库中
            customer.setCustomerName(customer.getCustomerName().trim());
            customer.setCreateBy(SecurityUtils.getLoginUser().getUsername());
            customerMapper.insert(customer);
            success++;
        }

        //封装一下返回结果: msg是统计信息, errors是失败明细(前端展示)
        AjaxResult ajax = AjaxResult.success(String.format(BaseConstant.EXCEL_IMPORT_RESULT_MSG, success, errors.size()));
        ajax.put(BaseConstant.RESULT_ERRORS_KEY, errors);

        return ajax;
    }

}

