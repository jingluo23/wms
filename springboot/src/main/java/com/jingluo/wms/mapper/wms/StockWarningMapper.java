package com.jingluo.wms.mapper.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.domain.StockWarning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:31
 * @Desc: 库存预警 mapper
 */
@Mapper
public interface StockWarningMapper {

    /**
     * 多条件分页查询库存预警列表
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 分页结果
     */
    Page<StockWarning> selectWarningList(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<StockWarning> page, @Param(BaseConstant.MAPPER_PARAM_QUERY) StockWarning query);
}
