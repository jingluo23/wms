import request from '@/utils/request'

//首页看板统计数据(库存概况/出入库概况/待办单据)
export function selectDashboardStats() {
  return request({
    url: '/wms/dashboard/selectDashboardStats',
    method: 'get'
  })
}

//出入库趋势(params: days=7或30, 近N天按天聚合的已入库/已出库数量与单量)
export function selectTrendList(days) {
  return request({
    url: '/wms/dashboard/selectTrendList',
    method: 'get',
    params: { days }
  })
}
