import request from '@/utils/request'

//多条件分页查询库存列表(params: 仓库/商品关键词/库位编码/批次号/是否显示零库存 + pageNum/pageSize)
export function selectInventoryList(query) {
  return request({
    url: '/wms/inventory/selectInventoryList',
    method: 'get',
    params: query
  })
}

//多条件分页查询库存流水(params: 业务类型/单号/商品关键词/仓库/库位编码/商品ID/时间段 + pageNum/pageSize)
export function selectLogList(query) {
  return request({
    url: '/wms/inventory/selectLogList',
    method: 'get',
    params: query
  })
}

//查询某商品在各仓库/库位/批次的库存分布明细
export function selectInventoryByGoodsId(goodsId) {
  return request({
    url: '/wms/inventory/selectInventoryByGoodsId/' + goodsId,
    method: 'get'
  })
}

//分页查询某商品的库存流水(params: goodsId + pageNum/pageSize)
export function selectLogByGoodsId(query) {
  return request({
    url: '/wms/inventory/selectLogByGoodsId',
    method: 'get',
    params: query
  })
}
