package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.Area;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: xuht32
 * @Date: 2026/12/21 15:11
 * @Desc: 库区mapper
 */
@Mapper
public interface AreaMapper extends BaseMapper<Area> {

    /**
     * 分页查询库区列表
     *
     * @param page 分页对象
     * @param area 查询参数
     * @return 分页结果
     */
    Page<Area> selectAreaList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<Area> page, @Param(BaseConstant.MAPPER_PARAM_AREA) Area area);


    /**
     * 不分页查询列表
     *
     * @param area 查询条件
     * @return 列表数据
     */
    List<Area> selectAreaList(@Param(BaseConstant.MAPPER_PARAM_AREA) Area area);
}
