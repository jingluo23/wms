package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.Area;
import com.jingluo.wms.domain.Location;
import com.jingluo.wms.mapper.wms.AreaMapper;
import com.jingluo.wms.mapper.wms.LocationMapper;
import com.jingluo.wms.service.ILocationService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 16:25
 * @Desc: 库位 业务处理类
 */
@Service
public class LocationServiceImpl implements ILocationService {

    @Resource
    private LocationMapper locationMapper;

    //校验所属库区是否存在时使用
    @Resource
    private AreaMapper areaMapper;

    /**
     * 查询库位列表(不分页, 树形组装时用)
     *
     * @param location 查询参数
     * @return 库位列表数据
     */
    @Override
    public List<Location> selectLocationList(Location location) {
        return locationMapper.selectLocationList(location);
    }

    /**
     * 分页查询库位列表
     *
     * @param page 分页对象
     * @param location 查询参数
     * @return 分页结果
     */
    @Override
    public Page<Location> selectLocationList(Page<Location> page, Location location) {
        return locationMapper.selectLocationList(page, location);
    }

    /**
     * 根据库位ID查询库位信息
     *
     * @param locationId 库位ID
     * @return 库位信息
     */
    @Override
    public Location selectLocationByLocationId(Long locationId) {
        return locationMapper.selectById(locationId);
    }

    /**
     * 新增库位
     *
     * @param location 表单参数
     * @return 是否新增成功
     */
    @Override
    public int insertLocation(Location location) {
        //校验1: 所属库区必须存在(防止传入一个不存在的 area_id 变成孤儿数据)
        Area area = areaMapper.selectById(location.getAreaId());
        if (Objects.isNull(area)) {
            throw new RuntimeException(BaseConstant.AREA_NOT_EXIST_MSG);
        }

        /*
         * 校验2: 库位编码在"同一库区内"唯一
         * 规则: 唯一性限定在同级范围内, 不同库区下允许出现同编码库位
         * 对应 SQL: where area_id = ? and location_code = ?
         */
        Location exist = locationMapper.selectOne(new QueryWrapper<Location>()
                .eq(BaseConstant.AREA_ID_COLUMN, location.getAreaId())
                .eq(BaseConstant.LOCATION_CODE_COLUMN, location.getLocationCode()));
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.LOCATION_CODE_EXISTS_IN_AREA_MSG,
                    location.getLocationCode(), area.getAreaName()));
        }

        //执行插入(创建时间由数据库 DEFAULT CURRENT_TIMESTAMP 自动填充)
        return locationMapper.insert(location);
    }

    /**
     * 修改库位
     *
     * @param location 表单参数
     * @return 是否修改成功
     */
    @Override
    public int updateLocation(Location location) {
        //校验1: 所属库区必须存在(支持把库位调整到别的库区下)
        Area area = areaMapper.selectById(location.getAreaId());
        if (Objects.isNull(area)) {
            throw new RuntimeException(BaseConstant.AREA_NOT_EXIST_MSG);
        }

        /*
         * 校验2: 库位编码在"同一库区内"唯一(排除自己)
         * 对应 SQL: where area_id = ? and location_code = ? and location_id != ?
         */
        Location exist = locationMapper.selectOne(new QueryWrapper<Location>()
                .eq(BaseConstant.AREA_ID_COLUMN, location.getAreaId())
                .eq(BaseConstant.LOCATION_CODE_COLUMN, location.getLocationCode())
                .ne(BaseConstant.LOCATION_ID_COLUMN, location.getLocationId()));
        if (Objects.nonNull(exist)) {
            throw new RuntimeException(String.format(BaseConstant.LOCATION_CODE_EXISTS_IN_AREA_MSG,
                    location.getLocationCode(), area.getAreaName()));
        }

        return locationMapper.updateById(location);
    }

    /**
     * 删除库位(批量删除)
     *
     * @param locationIds 库位ID数组
     * @return 是否删除成功
     */
    @Override
    public int deleteLocationByLocationIds(Long[] locationIds) {
        return locationMapper.deleteBatchIds(Arrays.asList(locationIds));
    }
}
