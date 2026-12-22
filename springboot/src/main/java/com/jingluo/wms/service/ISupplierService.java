package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Supplier;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:56
 * @Desc: 供应商 service接口
 */
public interface ISupplierService {

    /**
     * 分页查询供应商列表
     *
     * @param page 分页对象
     * @param supplier 查询参数
     * @return 分页结果
     */
    Page<Supplier> selectSupplierList(Page<Supplier> page, Supplier supplier);

    /**
     * 根据供应商ID查询供应商信息
     *
     * @param supplierId 供应商ID
     * @return 供应商信息
     */
    Supplier selectSupplierBySupplierId(Long supplierId);

    /**
     * 新增供应商
     *
     * @param supplier 表单参数
     * @return 是否新增成功
     */
    int insertSupplier(Supplier supplier);

    /**
     * 修改供应商
     *
     * @param supplier 表单参数
     * @return 是否修改成功
     */
    int updateSupplier(Supplier supplier);

    /**
     * 删除供应商
     *
     * @param supplierIds 供应商ID数组
     * @return 是否删除成功
     */
    int deleteSupplierBySupplierIds(Long[] supplierIds);

    /**
     * 不分页查询列表
     */
    List<Supplier> selectSupplierList(Supplier supplier);

    /**
     * 导入供应商Excel
     * @param list 从excel文件中读取到的供应商列表
     * @return 是否导入成功, 如果失败就返回失败明细
     */
    AjaxResult importSupplier(List<Supplier> list);
}
