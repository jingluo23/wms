package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Location;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:20
 * @Desc: 库位mapper
 */
@Mapper
public interface LocationMapper extends BaseMapper<Location> {

    /**
     * 分页查询库位列表
     *
     * @param page 分页对象
     * @param location 查询参数
     * @return 分页结果
     */
    Page<Location> selectLocationList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<Location> page, @Param(BaseConstant.MAPPER_PARAM_LOCATION) Location location);


    /**
     * 不分页查询列表
     *
     * @param location 查询条件
     * @return 列表数据
     */
    List<Location> selectLocationList(@Param(BaseConstant.MAPPER_PARAM_LOCATION) Location location);
}
