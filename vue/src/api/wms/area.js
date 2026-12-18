import request from '@/utils/request'

//分页查询库区列表(按所属仓库过滤)
export function selectAreaList(query) {
  return request({
    url: '/wms/area/selectAreaList',
    method: 'get',
    params: query
  })
}

//根据仓库ID查询其下属库区列表(库位表单的"所属库区"级联下拉数据源, 不分页)
export function selectAreaByWarehouseId(warehouseId) {
  return request({
    url: '/wms/area/selectAreaByWarehouseId/' + warehouseId,
    method: 'get'
  })
}

//根据库区ID查询库区信息
export function selectAreaByAreaId(areaId) {
  return request({
    url: '/wms/area/selectAreaByAreaId/' + areaId,
    method: 'get'
  })
}

//新增库区
export function insertArea(data) {
  return request({
    url: '/wms/area/insertArea',
    method: 'post',
    data: data
  })
}

//修改库区
export function updateArea(data) {
  return request({
    url: '/wms/area/updateArea',
    method: 'put',
    data: data
  })
}

//删除库区(有库位挂靠时后端校验拦截)
export function deleteAreaByAreaIds(areaIds) {
  return request({
    url: '/wms/area/deleteAreaByAreaIds/' + areaIds,
    method: 'delete'
  })
}
