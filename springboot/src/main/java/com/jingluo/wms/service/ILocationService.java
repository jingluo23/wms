package com.jingluo.wms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Location;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:47
 * @Desc: 库位 服务接口
 */
public interface ILocationService {

    /**
     * 查询库位列表(不分页, 树形组装时用)
     *
     * @param location 查询参数
     * @return 库位列表数据
     */
    List<Location> selectLocationList(Location location);

    /**
     * 分页查询库位列表
     *
     * @param page 分页对象
     * @param location 查询参数
     * @return 分页结果
     */
    Page<Location> selectLocationList(Page<Location> page, Location location);

    /**
     * 根据库位ID查询库位信息
     *
     * @param locationId 库位ID
     * @return 库位信息
     */
    Location selectLocationByLocationId(Long locationId);

    /**
     * 新增库位
     *
     * @param location 表单参数
     * @return 是否新增成功
     */
    int insertLocation(Location location);

    /**
     * 修改库位
     *
     * @param location 表单参数
     * @return 是否修改成功
     */
    int updateLocation(Location location);

    /**
     * 删除库位
     *
     * @param locationIds 库位ID数组
     * @return 是否删除成功
     */
    int deleteLocationByLocationIds(Long[] locationIds);
}
