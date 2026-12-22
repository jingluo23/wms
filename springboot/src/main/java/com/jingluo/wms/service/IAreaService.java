package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Area;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:42
 * @Desc: 库区 服务接口
 */
public interface IAreaService {

    /**
     * 查询库区列表(不分页, 树形组装时用)
     *
     * @param area 查询参数
     * @return 库区列表数据
     */
    List<Area> selectAreaList(Area area);

    /**
     * 分页查询库区列表
     *
     * @param page 分页对象
     * @param area 查询参数
     * @return 分页结果
     */
    Page<Area> selectAreaList(Page<Area> page, Area area);

    /**
     * 根据仓库ID查询其下属库区列表(下拉选择框数据源, 不分页)
     *
     * @param warehouseId 仓库ID
     * @return 该仓库下的全部库区
     */
    List<Area> selectAreaByWarehouseId(Long warehouseId);

    /**
     * 根据库区ID查询库区信息
     *
     * @param areaId 库区ID
     * @return 库区信息
     */
    Area selectAreaByAreaId(Long areaId);

    /**
     * 新增库区
     *
     * @param area 表单参数
     * @return 是否新增成功
     */
    int insertArea(Area area);

    /**
     * 修改库区
     *
     * @param area 表单参数
     * @return 是否修改成功
     */
    int updateArea(Area area);

    /**
     * 删除库区(删除前校验库区下无库位)
     *
     * @param areaIds 库区ID数组
     * @return 是否删除成功
     */
    int deleteAreaByAreaIds(Long[] areaIds);
}
