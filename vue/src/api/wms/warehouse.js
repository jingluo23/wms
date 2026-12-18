import request from '@/utils/request'

//分页查询仓库列表
export function selectWarehouseList(query) {
  return request({
    url: '/wms/warehouse/selectWarehouseList',
    method: 'get',
    params: query
  })
}

//查询全部仓库(库区表单的"所属仓库"下拉数据源, 不分页)
export function selectWarehouseAll() {
  return request({
    url: '/wms/warehouse/selectWarehouseAll',
    method: 'get'
  })
}

//查询仓库结构树(仓库→库区→库位三级, 左侧树面板数据源)
export function selectWarehouseTree() {
  return request({
    url: '/wms/warehouse/selectWarehouseTree',
    method: 'get'
  })
}

//根据仓库ID查询仓库信息
export function selectWarehouseByWarehouseId(warehouseId) {
  return request({
    url: '/wms/warehouse/selectWarehouseByWarehouseId/' + warehouseId,
    method: 'get'
  })
}

//新增仓库
export function insertWarehouse(data) {
  return request({
    url: '/wms/warehouse/insertWarehouse',
    method: 'post',
    data: data
  })
}

//修改仓库
export function updateWarehouse(data) {
  return request({
    url: '/wms/warehouse/updateWarehouse',
    method: 'put',
    data: data
  })
}

//删除仓库(有库区挂靠时后端校验拦截)
export function deleteWarehouseByWarehouseIds(warehouseIds) {
  return request({
    url: '/wms/warehouse/deleteWarehouseByWarehouseIds/' + warehouseIds,
    method: 'delete'
  })
}
