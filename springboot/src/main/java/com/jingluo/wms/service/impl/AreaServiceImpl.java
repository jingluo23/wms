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
import com.jingluo.wms.service.IAreaService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:59
 * @Desc: 库区 业务处理类
 */
@Service
public class AreaServiceImpl implements IAreaService {

    @Resource
    private AreaMapper areaMapper;

    //校验所属仓库是否存在、删除前校验库位引用时使用
    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private LocationMapper locationMapper;

    /**
     * 查询库区列表(不分页, 树形组装时用)
     *
     * @param area 查询参数
     * @return 库区列表数据
     */
    @Override
    public List<Area> selectAreaList(Area area) {
        return areaMapper.selectAreaList(area);
    }

    /**
     * 分页查询库区列表
     *
     * @param page 分页对象
     * @param area 查询参数
     * @return 分页结果
     */
    @Override
    public Page<Area> selectAreaList(Page<Area> page, Area area) {
        return areaMapper.selectAreaList(page, area);
    }

    /**
     * 根据仓库ID查询其下属库区列表(下拉选择框数据源, 不分页)
     *
     * @param warehouseId 仓库ID
     * @return 该仓库下的全部库区
     */
    @Override
    public List<Area> selectAreaByWarehouseId(Long warehouseId) {
        //构造只带仓库ID条件的查询对象, 复用不带分页的列表查询
        Area query = new Area();
        query.setWarehouseId(warehouseId);

        return areaMapper.selectAreaList(query);
    }

    /**
     * 根据库区ID查询库区信息
     *
     * @param areaId 库区ID
     * @return 库区信息
     */
    @Override
    public Area selectAreaByAreaId(Long areaId) {
        return areaMapper.selectById(areaId);
    }

    /**
     * 新增库区
     *
     * @param area 表单参数
     * @return 是否新增成功
     */
    @Override
    public int insertArea(Area area) {
        //校验1: 所属仓库必须存在(防止传入一个不存在的 warehouse_id 变成孤儿数据)
        Warehouse warehouse = warehouseMapper.selectById(area.getWarehouseId());
        if (Objects.isNull(warehouse)) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_NOT_EXIST_MSG);
        }

        /*
         * 校验2: 库区编码在"同一仓库内"唯一
         * 规则: 唯一性限定在同级范围内, 不同仓库下允许出现同编码库区
         * 对应 SQL: where warehouse_id = ? and area_code = ?
         */
        Area exist = areaMapper.selectOne(new QueryWrapper<Area>()
                .eq(BaseConstant.WAREHOUSE_ID_COLUMN, area.getWarehouseId())
                .eq(BaseConstant.AREA_CODE_COLUMN, area.getAreaCode()));
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.AREA_CODE_EXISTS_IN_WAREHOUSE_MSG,
                    area.getAreaCode(), warehouse.getWarehouseName()));
        }

        //执行插入(创建时间由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
        return areaMapper.insert(area);
    }

    /**
     * 修改库区
     *
     * @param area 表单参数
     * @return 是否修改成功
     */
    @Override
    public int updateArea(Area area) {
        //校验1: 所属仓库必须存在(支持把库区调整到别的仓库下)
        Warehouse warehouse = warehouseMapper.selectById(area.getWarehouseId());
        if (Objects.isNull(warehouse)) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_NOT_EXIST_MSG);
        }

        /*
         * 校验2: 库区编码在"同一仓库内"唯一(排除自己)
         * 对应 SQL: where warehouse_id = ? and area_code = ? and area_id != ?
         */
        Area exist = areaMapper.selectOne(new QueryWrapper<Area>()
                .eq(BaseConstant.WAREHOUSE_ID_COLUMN, area.getWarehouseId())
                .eq(BaseConstant.AREA_CODE_COLUMN, area.getAreaCode())
                .ne(BaseConstant.AREA_ID_COLUMN, area.getAreaId()));
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.AREA_CODE_EXISTS_IN_WAREHOUSE_MSG,
                    area.getAreaCode(), warehouse.getWarehouseName()));
        }

        return areaMapper.updateById(area);
    }

    /**
     * 删除库区(删除前校验库区下无库位)
     *
     * @param areaIds 库区ID数组
     * @return 是否删除成功
     */
    @Override
    public int deleteAreaByAreaIds(Long[] areaIds) {
        /*
         * 逐个校验: 只要有一个库区下还挂着库位, 就整批拒绝删除
         * 防止删掉库区后库位变成"孤儿数据"(area_id 指向不存在的库区)
         */
        for (Long areaId : areaIds) {
            Long count = locationMapper.selectCount(new QueryWrapper<Location>()
                    .eq(BaseConstant.AREA_ID_COLUMN, areaId));
            if (count > 0) {
                Area area = areaMapper.selectById(areaId);
                String name = Objects.nonNull(area) ? area.getAreaName() : String.valueOf(areaId);
                throw new RuntimeException(String.format(BaseConstant.AREA_HAS_LOCATION_MSG, name));
            }
        }

        return areaMapper.deleteBatchIds(Arrays.asList(areaIds));
    }
}
