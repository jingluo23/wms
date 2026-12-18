import request from '@/utils/request'

//分页查询库位列表(按所属库区过滤)
export function selectLocationList(query) {
  return request({
    url: '/wms/location/selectLocationList',
    method: 'get',
    params: query
  })
}

//根据库位ID查询库位信息
export function selectLocationByLocationId(locationId) {
  return request({
    url: '/wms/location/selectLocationByLocationId/' + locationId,
    method: 'get'
  })
}

//新增库位
export function insertLocation(data) {
  return request({
    url: '/wms/location/insertLocation',
    method: 'post',
    data: data
  })
}

//修改库位
export function updateLocation(data) {
  return request({
    url: '/wms/location/updateLocation',
    method: 'put',
    data: data
  })
}

//删除库位
export function deleteLocationByLocationIds(locationIds) {
  return request({
    url: '/wms/location/deleteLocationByLocationIds/' + locationIds,
    method: 'delete'
  })
}
