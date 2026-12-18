import request from '@/utils/request'

//分页查询盘点单列表(条件: 单号/状态/仓库/时间段)
export function selectStockCheckList(query) {
  return request({
    url: '/wms/stockCheck/selectStockCheckList',
    method: 'get',
    params: query
  })
}

//根据盘点单ID查询盘点单详情(主单联表带出名称 + 全部明细)
export function selectStockCheckByCheckId(checkId) {
  return request({
    url: '/wms/stockCheck/selectStockCheckByCheckId/' + checkId,
    method: 'get'
  })
}

//新增盘点单(按范围生成账面快照, 单号后端生成)
export function insertStockCheck(data) {
  return request({
    url: '/wms/stockCheck/insertStockCheck',
    method: 'post',
    data: data
  })
}

//开始盘点(待盘点→盘点中)
export function startCheck(checkId) {
  return request({
    url: '/wms/stockCheck/startCheck/' + checkId,
    method: 'put'
  })
}

//保存实盘录入(盘点中可多次保存进度)
export function saveCheckItems(data) {
  return request({
    url: '/wms/stockCheck/saveCheckItems',
    method: 'put',
    data: data
  })
}

//提交盘点(盘点中→待审核, 校验全部已录并计算差异)
export function submitCheck(checkId) {
  return request({
    url: '/wms/stockCheck/submitCheck/' + checkId,
    method: 'put'
  })
}

//审核通过(待审核→已完成, 差异自动调账并写库存流水)
export function auditCheck(checkId) {
  return request({
    url: '/wms/stockCheck/auditCheck/' + checkId,
    method: 'put'
  })
}

//驳回(待审核→盘点中, 退回修正实盘数量)
export function rejectCheck(checkId) {
  return request({
    url: '/wms/stockCheck/rejectCheck/' + checkId,
    method: 'put'
  })
}

//取消(待盘点/盘点中/待审核→已取消)
export function cancelCheck(checkId) {
  return request({
    url: '/wms/stockCheck/cancelCheck/' + checkId,
    method: 'put'
  })
}

//删除盘点单(仅待盘点状态)
export function deleteStockCheckByCheckIds(checkIds) {
  return request({
    url: '/wms/stockCheck/deleteStockCheckByCheckIds/' + checkIds,
    method: 'delete'
  })
}
