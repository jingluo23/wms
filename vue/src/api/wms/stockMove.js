import request from '@/utils/request'

//分页查询移库单列表(条件: 单号/状态/仓库/商品关键词/时间段)
export function selectStockMoveList(query) {
  return request({
    url: '/wms/stockMove/selectStockMoveList',
    method: 'get',
    params: query
  })
}

//根据移库单ID查询移库单详情(联表带出名称编码)
export function selectStockMoveByMoveId(moveId) {
  return request({
    url: '/wms/stockMove/selectStockMoveByMoveId/' + moveId,
    method: 'get'
  })
}

//新增移库单(保存为待移库, 单号后端生成)
export function insertStockMove(data) {
  return request({
    url: '/wms/stockMove/insertStockMove',
    method: 'post',
    data: data
  })
}

//修改移库单(仅待移库状态)
export function updateStockMove(data) {
  return request({
    url: '/wms/stockMove/updateStockMove',
    method: 'put',
    data: data
  })
}

//删除移库单(仅待移库状态)
export function deleteStockMoveByMoveIds(moveIds) {
  return request({
    url: '/wms/stockMove/deleteStockMoveByMoveIds/' + moveIds,
    method: 'delete'
  })
}

//执行移库(待移库→已完成, 源库位扣减、目标库位累加, 同事务写两条库存流水)
export function executeMove(moveId) {
  return request({
    url: '/wms/stockMove/executeMove/' + moveId,
    method: 'put'
  })
}

//取消(待移库→已取消)
export function cancelMove(moveId) {
  return request({
    url: '/wms/stockMove/cancelMove/' + moveId,
    method: 'put'
  })
}
