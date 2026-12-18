import request from '@/utils/request'

//查询客户列表
export function selectCustomerList(query) {
  return request({
    url: '/wms/customer/selectCustomerList',
    method: 'get',
    params: query
  })
}

//导出客户 Excel(响应类型为二进制文件流, 不是 JSON)
export function exportCustomer(query) {
  return request({
    url: '/wms/customer/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

//下载导入模板(响应类型为二进制文件流)
export function importTemplate() {
  return request({
    url: '/wms/customer/importTemplate',
    method: 'get',
    responseType: 'blob'
  })
}

//上传导入客户 Excel(FormData 文件上传, repeatSubmit:false 跳过重复提交检测)
export function importCustomer(data) {
  return request({
    url: '/wms/customer/importData',
    method: 'post',
    data: data,
    headers: { repeatSubmit: false }
  })
}

//根据客户ID查询客户信息
export function selectCustomerByCustomerId(customerId) {
  return request({
    url: '/wms/customer/selectCustomerByCustomerId/' + customerId,
    method: 'get'
  })
}

//新增客户
export function insertCustomer(data) {
  return request({
    url: '/wms/customer/insertCustomer',
    method: 'post',
    data: data
  })
}

//修改客户
export function updateCustomer(data) {
  return request({
    url: '/wms/customer/updateCustomer',
    method: 'put',
    data: data
  })
}

//删除客户
export function deleteCustomerByCustomerIds(customerIds) {
  return request({
    url: '/wms/customer/deleteCustomerByCustomerIds/' + customerIds,
    method: 'delete'
  })
}
