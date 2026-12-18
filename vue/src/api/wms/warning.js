import request from '@/utils/request'

//多条件分页查询库存预警列表(params: 预警类型1低库存/2超储(空=全部)/商品关键词 + pageNum/pageSize)
export function selectWarningList(query) {
  return request({
    url: '/wms/warning/selectWarningList',
    method: 'get',
    params: query
  })
}
