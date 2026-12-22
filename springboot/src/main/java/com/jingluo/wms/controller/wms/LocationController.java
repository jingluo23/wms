package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Location;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.ILocationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:57
 * @Desc: 库位信息
 */
@RestController
@RequestMapping(BaseConstant.LOCATION_CONTROLLER_PATH)
public class LocationController extends BaseController {

    @Resource
    private ILocationService locationService;

    /**
     * 分页查询库位列表(按所属库区过滤)
     */
    @GetMapping(BaseConstant.LOCATION_SELECT_LOCATION_LIST_PATH)
    public TableDataInfo selectLocationList(Location location) {
        Page<Location> page = startPage();
        page = locationService.selectLocationList(page, location);

        return getDataTable(page);
    }

    /**
     * 根据库位ID查询库位信息
     */
    @GetMapping(BaseConstant.LOCATION_SELECT_LOCATION_BY_LOCATION_ID_PATH)
    public AjaxResult selectLocationByLocationId(@PathVariable Long locationId) {
        return success(locationService.selectLocationByLocationId(locationId));
    }

    /**
     * 新增库位
     */
    @PostMapping(BaseConstant.LOCATION_INSERT_LOCATION_PATH)
    public AjaxResult insertLocation(@RequestBody Location location) {
        return toAjax(locationService.insertLocation(location));
    }

    /**
     * 修改库位
     */
    @PutMapping(BaseConstant.LOCATION_UPDATE_LOCATION_PATH)
    public AjaxResult updateLocation(@RequestBody Location location) {
        return toAjax(locationService.updateLocation(location));
    }

    /**
     * 删除库位
     */
    @DeleteMapping(BaseConstant.LOCATION_DELETE_LOCATION_BY_LOCATION_IDS_PATH)
    public AjaxResult deleteLocationByLocationIds(@PathVariable Long[] locationIds) {
        return toAjax(locationService.deleteLocationByLocationIds(locationIds));
    }
}

