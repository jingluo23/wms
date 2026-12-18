import request from '@/utils/request'

//分页查询入库单列表(条件: 单号/类型/状态/仓库/时间段)
export function selectStockInList(query) {
  return request({
    url: '/wms/stockIn/selectStockInList',
    method: 'get',
    params: query
  })
}

//根据入库单ID查询入库单详情(主单+全部明细)
export function selectStockInByStockInId(stockInId) {
  return request({
    url: '/wms/stockIn/selectStockInByStockInId/' + stockInId,
    method: 'get'
  })
}

//新增入库单(保存为草稿, 单号后端生成)
export function insertStockIn(data) {
  return request({
    url: '/wms/stockIn/insertStockIn',
    method: 'post',
    data: data
  })
}

//修改入库单(仅草稿状态)
export function updateStockIn(data) {
  return request({
    url: '/wms/stockIn/updateStockIn',
    method: 'put',
    data: data
  })
}

//删除入库单(仅草稿状态)
export function deleteStockInByStockInIds(stockInIds) {
  return request({
    url: '/wms/stockIn/deleteStockInByStockInIds/' + stockInIds,
    method: 'delete'
  })
}

//提交审核(草稿→待审核)
export function submitStockIn(stockInId) {
  return request({
    url: '/wms/stockIn/submitStockIn/' + stockInId,
    method: 'put'
  })
}

//审核通过(待审核→已审核)
export function auditStockIn(stockInId) {
  return request({
    url: '/wms/stockIn/auditStockIn/' + stockInId,
    method: 'put'
  })
}

//驳回(待审核→草稿)
export function rejectStockIn(stockInId) {
  return request({
    url: '/wms/stockIn/rejectStockIn/' + stockInId,
    method: 'put'
  })
}

//取消(草稿/待审核→已取消)
export function cancelStockIn(stockInId) {
  return request({
    url: '/wms/stockIn/cancelStockIn/' + stockInId,
    method: 'put'
  })
}

//执行入库(已审核→已入库, 累加库存并写流水)
export function executeStockIn(stockInId) {
  return request({
    url: '/wms/stockIn/executeStockIn/' + stockInId,
    method: 'put'
  })
}
