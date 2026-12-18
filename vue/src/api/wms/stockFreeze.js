import request from '@/utils/request'

//分页查询冻结记录列表(条件: 单号/状态/仓库/商品关键词/时间段)
export function selectStockFreezeList(query) {
  return request({
    url: '/wms/stockFreeze/selectStockFreezeList',
    method: 'get',
    params: query
  })
}

//根据冻结单ID查询冻结记录详情(联表带出名称编码)
export function selectStockFreezeByFreezeId(freezeId) {
  return request({
    url: '/wms/stockFreeze/selectStockFreezeByFreezeId/' + freezeId,
    method: 'get'
  })
}

//登记冻结(即时生效, 立即累加库存冻结数量, 单号后端生成)
export function insertStockFreeze(data) {
  return request({
    url: '/wms/stockFreeze/insertStockFreeze',
    method: 'post',
    data: data
  })
}

//解冻(支持多次部分解冻, 累计解冻等于冻结数量时状态翻为已解冻)
export function unfreezeStockFreeze(data) {
  return request({
    url: '/wms/stockFreeze/unfreezeStockFreeze',
    method: 'put',
    data: data
  })
}
