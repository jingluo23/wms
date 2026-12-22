package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Warehouse;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:57
 * @Desc: 仓库 服务接口
 */
public interface IWarehouseService {

    /**
     * 查询仓库列表(不分页, 树形组装/下拉全量时用)
     *
     * @param warehouse 查询参数
     * @return 仓库列表数据
     */
    List<Warehouse> selectWarehouseList(Warehouse warehouse);

    /**
     * 分页查询仓库列表
     *
     * @param page 分页对象
     * @param warehouse 查询参数
     * @return 分页结果
     */
    Page<Warehouse> selectWarehouseList(Page<Warehouse> page, Warehouse warehouse);

    /**
     * 查询全部仓库(下拉选择框数据源, 不分页不带条件)
     *
     * @return 全部仓库列表
     */
    List<Warehouse> selectWarehouseAll();

    /**
     * 查询仓库结构树(仓库→库区→库位三级, 一次查出三表全量后内存组装)
     *
     * @return 三级树结构的仓库列表
     */
    List<Warehouse> selectWarehouseTree();

    /**
     * 根据仓库ID查询仓库信息
     *
     * @param warehouseId 仓库ID
     * @return 仓库信息
     */
    Warehouse selectWarehouseByWarehouseId(Long warehouseId);

    /**
     * 新增仓库
     *
     * @param warehouse 表单参数
     * @return 是否新增成功
     */
    int insertWarehouse(Warehouse warehouse);

    /**
     * 修改仓库
     *
     * @param warehouse 表单参数
     * @return 是否修改成功
     */
    int updateWarehouse(Warehouse warehouse);

    /**
     * 删除仓库(删除前校验仓库下无库区)
     *
     * @param warehouseIds 仓库ID数组
     * @return 是否删除成功
     */
    int deleteWarehouseByWarehouseIds(Long[] warehouseIds);
}
