import request from '@/utils/request'

//查询商品列表
export function selectGoodsList(query) {
  return request({
    url: '/wms/goods/selectGoodsList',
    method: 'get',
    params: query
  })
}

//导出商品 Excel(响应类型为二进制文件流, 不是 JSON)
export function exportGoods(query) {
  return request({
    url: '/wms/goods/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

//下载导入模板(响应类型为二进制文件流)
export function importTemplate() {
  return request({
    url: '/wms/goods/importTemplate',
    method: 'get',
    responseType: 'blob'
  })
}

//上传导入商品 Excel(FormData 文件上传, repeatSubmit:false 跳过重复提交检测)
export function importGoods(data) {
  return request({
    url: '/wms/goods/importData',
    method: 'post',
    data: data,
    headers: { repeatSubmit: false }
  })
}

//根据商品ID查询商品信息
export function selectGoodsByGoodsId(goodsId) {
  return request({
    url: '/wms/goods/selectGoodsByGoodsId/' + goodsId,
    method: 'get'
  })
}

//新增商品
export function insertGoods(data) {
  return request({
    url: '/wms/goods/insertGoods',
    method: 'post',
    data: data
  })
}

//修改商品
export function updateGoods(data) {
  return request({
    url: '/wms/goods/updateGoods',
    method: 'put',
    data: data
  })
}

//删除商品
export function deleteGoodsByGoodsIds(goodsIds) {
  return request({
    url: '/wms/goods/deleteGoodsByGoodsIds/' + goodsIds,
    method: 'delete'
  })
}
