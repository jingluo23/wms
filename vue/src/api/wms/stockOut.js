import request from '@/utils/request'

//分页查询出库单列表(条件: 单号/类型/状态/仓库/时间段)
export function selectStockOutList(query) {
  return request({
    url: '/wms/stockOut/selectStockOutList',
    method: 'get',
    params: query
  })
}

//根据出库单ID查询出库单详情(主单+全部明细)
export function selectStockOutByStockOutId(stockOutId) {
  return request({
    url: '/wms/stockOut/selectStockOutByStockOutId/' + stockOutId,
    method: 'get'
  })
}

//新增出库单(保存为草稿, 单号后端生成)
export function insertStockOut(data) {
  return request({
    url: '/wms/stockOut/insertStockOut',
    method: 'post',
    data: data
  })
}

//修改出库单(仅草稿状态)
export function updateStockOut(data) {
  return request({
    url: '/wms/stockOut/updateStockOut',
    method: 'put',
    data: data
  })
}

//删除出库单(仅草稿状态)
export function deleteStockOutByStockOutIds(stockOutIds) {
  return request({
    url: '/wms/stockOut/deleteStockOutByStockOutIds/' + stockOutIds,
    method: 'delete'
  })
}

//提交审核(草稿→待审核)
export function submitStockOut(stockOutId) {
  return request({
    url: '/wms/stockOut/submitStockOut/' + stockOutId,
    method: 'put'
  })
}

//审核通过(待审核→已审核)
export function auditStockOut(stockOutId) {
  return request({
    url: '/wms/stockOut/auditStockOut/' + stockOutId,
    method: 'put'
  })
}

//驳回(待审核→草稿)
export function rejectStockOut(stockOutId) {
  return request({
    url: '/wms/stockOut/rejectStockOut/' + stockOutId,
    method: 'put'
  })
}

//取消(草稿/待审核→已取消)
export function cancelStockOut(stockOutId) {
  return request({
    url: '/wms/stockOut/cancelStockOut/' + stockOutId,
    method: 'put'
  })
}

//执行出库(已审核→已出库, 强校验并扣减库存、写库存流水)
export function executeStockOut(stockOutId) {
  return request({
    url: '/wms/stockOut/executeStockOut/' + stockOutId,
    method: 'put'
  })
}
