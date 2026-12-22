package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Area;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IAreaService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:46
 * @Desc: 库区信息
 */
@RestController
@RequestMapping(BaseConstant.AREA_CONTROLLER_PATH)
public class AreaController extends BaseController {

    @Resource
    private IAreaService areaService;

    /**
     * 分页查询库区列表(按所属仓库过滤)
     */
    @GetMapping(BaseConstant.AREA_SELECT_AREA_LIST_PATH)
    public TableDataInfo selectAreaList(Area area) {
        Page<Area> page = startPage();
        page = areaService.selectAreaList(page, area);

        return getDataTable(page);
    }

    /**
     * 根据仓库ID查询其下属库区列表(不分页, 库位表单的"所属库区"级联下拉数据源)
     */
    @GetMapping(BaseConstant.AREA_SELECT_AREA_BY_WAREHOUSE_ID_PATH)
    public AjaxResult selectAreaByWarehouseId(@PathVariable Long warehouseId) {
        List<Area> list = areaService.selectAreaByWarehouseId(warehouseId);

        return success(list);
    }

    /**
     * 根据库区ID查询库区信息
     */
    @GetMapping(BaseConstant.AREA_SELECT_AREA_BY_AREA_ID_PATH)
    public AjaxResult selectAreaByAreaId(@PathVariable Long areaId) {
        return success(areaService.selectAreaByAreaId(areaId));
    }

    /**
     * 新增库区
     */
    @PostMapping(BaseConstant.AREA_INSERT_AREA_PATH)
    public AjaxResult insertArea(@RequestBody Area area) {
        return toAjax(areaService.insertArea(area));
    }

    /**
     * 修改库区
     */
    @PutMapping(BaseConstant.AREA_UPDATE_AREA_PATH)
    public AjaxResult updateArea(@RequestBody Area area) {
        return toAjax(areaService.updateArea(area));
    }

    /**
     * 删除库区(有库位挂靠时后端校验拦截)
     */
    @DeleteMapping(BaseConstant.AREA_DELETE_AREA_BY_AREA_IDS_PATH)
    public AjaxResult deleteAreaByAreaIds(@PathVariable Long[] areaIds) {
        return toAjax(areaService.deleteAreaByAreaIds(areaIds));
    }
}
