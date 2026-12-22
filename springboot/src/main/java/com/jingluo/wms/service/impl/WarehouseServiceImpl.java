package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.Area;
import com.jingluo.wms.domain.Location;
import com.jingluo.wms.domain.Warehouse;
import com.jingluo.wms.mapper.wms.AreaMapper;
import com.jingluo.wms.mapper.wms.LocationMapper;
import com.jingluo.wms.mapper.wms.WarehouseMapper;
import com.jingluo.wms.service.IWarehouseService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:36
 * @Desc: 仓库 业务实现类
 */
@Service
public class WarehouseServiceImpl implements IWarehouseService {

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private AreaMapper areaMapper;

    @Resource
    private LocationMapper locationMapper;

    /**
     * 不分页查询列表
     *
     * @param warehouse 查询条件
     * @return 列表数据
     */
    @Override
    public List<Warehouse> selectWarehouseList(Warehouse warehouse) {
        return warehouseMapper.selectWarehouseList(warehouse);
    }

    /**
     * 分页查询仓库列表
     *
     * @param page 分页对象
     * @param warehouse 查询参数
     * @return 分页结果
     */
    @Override
    public Page<Warehouse> selectWarehouseList(Page<Warehouse> page, Warehouse warehouse) {
        return warehouseMapper.selectWarehouseList(page, warehouse);
    }

    /**
     * 查询全部仓库(下拉选择时使用, 不带查询条件)
     *
     * @return 全部的仓库列表信息
     */
    @Override
    public List<Warehouse> selectWarehouseAll() {
        //复用了不带分页的列表查询, 并且传了一个空条件对象代表查询全部信息
        return warehouseMapper.selectWarehouseList(new Warehouse());
    }

    /**
     * 查询仓库结构树(仓库→库区→库位三级, 一次查出三表全量后内存组装)
     *
     * @return 三级树结构的仓库列表
     */
    @Override
    public List<Warehouse> selectWarehouseTree() {
        //一次性查询三张表的全部数据
        List<Warehouse> warehouseList = warehouseMapper.selectWarehouseList(new Warehouse());
        List<Area> areaList = areaMapper.selectAreaList(new Area());
        List<Location> locationList = locationMapper.selectLocationList(new Location());

        //根据父ID把库区和库位进行分组
        Map<Long, List<Area>> areaMap = areaList.stream()
                .collect(Collectors.groupingBy(Area::getWarehouseId));
        Map<Long, List<Location>> locationMap = locationList.stream()
                .collect(Collectors.groupingBy(Location::getAreaId));

        //组装一下三级树: 仓库 - 库区 - 库位
        for (Warehouse warehouse : warehouseList) {
            List<Area> areas = areaMap.get(warehouse.getWarehouseId());
            if (!CollectionUtils.isEmpty(areas)) {
                warehouse.setChildren(areas);
                for (Area area : areas) {
                    List<Location> locations = locationMap.get(area.getAreaId());
                    if (!CollectionUtils.isEmpty(locations)) {
                        area.setChildren(locations);
                    }
                }
            }
        }

        return warehouseList;
    }


    /**
     * 根据仓库ID查询仓库信息
     *
     * @param warehouseId 仓库ID
     * @return 仓库信息
     */
    @Override
    public Warehouse selectWarehouseByWarehouseId(Long warehouseId) {
        return warehouseMapper.selectById(warehouseId);
    }

    /**
     * 新增仓库
     *
     * @param warehouse 表单参数
     * @return 是否新增成功
     */
    @Override
    public int insertWarehouse(Warehouse warehouse) {
        //校验仓库编码是否已存在
        Warehouse exist = warehouseMapper.selectOne(new QueryWrapper<Warehouse>()
                .eq(BaseConstant.WAREHOUSE_CODE_COLUMN, warehouse.getWarehouseCode()));
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.WAREHOUSE_CODE_EXISTS_MSG, warehouse.getWarehouseCode()));
        }

        //执行插入
        return warehouseMapper.insert(warehouse);
    }

    /**
     * 修改仓库
     *
     * @param warehouse 表单参数
     * @return 是否修改成功
     */
    @Override
    public int updateWarehouse(Warehouse warehouse) {
        //校验仓库编码是否已被别人占用
        Warehouse exist = warehouseMapper.selectOne(new QueryWrapper<Warehouse>()
                .eq(BaseConstant.WAREHOUSE_CODE_COLUMN, warehouse.getWarehouseCode())
                .ne(BaseConstant.WAREHOUSE_ID_COLUMN, warehouse.getWarehouseId()));
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.WAREHOUSE_CODE_EXISTS_MSG, warehouse.getWarehouseCode()));
        }

        return warehouseMapper.updateById(warehouse);
    }

    /**
     * 删除仓库
     *
     * @param warehouseIds 仓库ID数组
     * @return 是否删除成功
     */
    @Override
    public int deleteWarehouseByWarehouseIds(Long[] warehouseIds) {
        //如果仓库下面还有库区, 就拒绝删除
        for (Long warehouseId : warehouseIds) {
            Long count = areaMapper.selectCount(new QueryWrapper<Area>()
                    .eq(BaseConstant.WAREHOUSE_ID_COLUMN, warehouseId));
            if (count > 0) {
                Warehouse warehouse = warehouseMapper.selectById(warehouseId);
                String name = Objects.nonNull(warehouse) ? warehouse.getWarehouseName() : String.valueOf(warehouseId);
                throw new RuntimeException(String.format(BaseConstant.WAREHOUSE_HAS_AREA_MSG, name));
            }
        }

        return warehouseMapper.deleteBatchIds(Arrays.asList(warehouseIds));
    }
}
