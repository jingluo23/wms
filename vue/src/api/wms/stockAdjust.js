import request from '@/utils/request'

//分页查询调整单列表(条件: 单号/类型/状态/仓库/商品关键词/时间段)
export function selectStockAdjustList(query) {
  return request({
    url: '/wms/stockAdjust/selectStockAdjustList',
    method: 'get',
    params: query
  })
}

//根据调整单ID查询调整单详情(联表带出名称编码)
export function selectStockAdjustByAdjustId(adjustId) {
  return request({
    url: '/wms/stockAdjust/selectStockAdjustByAdjustId/' + adjustId,
    method: 'get'
  })
}

//新增调整单(保存为草稿, 单号后端生成)
export function insertStockAdjust(data) {
  return request({
    url: '/wms/stockAdjust/insertStockAdjust',
    method: 'post',
    data: data
  })
}

//修改调整单(仅草稿状态)
export function updateStockAdjust(data) {
  return request({
    url: '/wms/stockAdjust/updateStockAdjust',
    method: 'put',
    data: data
  })
}

//删除调整单(仅草稿状态)
export function deleteStockAdjustByAdjustIds(adjustIds) {
  return request({
    url: '/wms/stockAdjust/deleteStockAdjustByAdjustIds/' + adjustIds,
    method: 'delete'
  })
}

//提交审核(草稿→待审核)
export function submitAdjust(adjustId) {
  return request({
    url: '/wms/stockAdjust/submitAdjust/' + adjustId,
    method: 'put'
  })
}

//审核通过(待审核→已审核)
export function auditAdjust(adjustId) {
  return request({
    url: '/wms/stockAdjust/auditAdjust/' + adjustId,
    method: 'put'
  })
}

//驳回(待审核→草稿)
export function rejectAdjust(adjustId) {
  return request({
    url: '/wms/stockAdjust/rejectAdjust/' + adjustId,
    method: 'put'
  })
}

//取消(草稿/待审核→已取消)
export function cancelAdjust(adjustId) {
  return request({
    url: '/wms/stockAdjust/cancelAdjust/' + adjustId,
    method: 'put'
  })
}

//执行调整(已审核→已执行, 调增累加/调减强校验并扣减库存、写库存流水)
export function executeAdjust(adjustId) {
  return request({
    url: '/wms/stockAdjust/executeAdjust/' + adjustId,
    method: 'put'
  })
}
