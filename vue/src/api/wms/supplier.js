import request from '@/utils/request'

//查询供应商列表
export function selectSupplierList(query) {
  return request({
    url: '/wms/supplier/selectSupplierList',
    method: 'get',
    params: query
  })
}

//根据供应商ID查询供应商信息
export function selectSupplierBySupplierId(supplierId) {
  return request({
    url: '/wms/supplier/selectSupplierBySupplierId/' + supplierId,
    method: 'get'
  })
}

//新增供应商
export function insertSupplier(data) {
  return request({
    url: '/wms/supplier/insertSupplier',
    method: 'post',
    data: data
  })
}

//修改供应商
export function updateSupplier(data) {
  return request({
    url: '/wms/supplier/updateSupplier',
    method: 'put',
    data: data
  })
}

//删除供应商
export function deleteSupplierBySupplierIds(supplierIds) {
  return request({
    url: '/wms/supplier/deleteSupplierBySupplierIds/' + supplierIds,
    method: 'delete'
  })
}

//导出供应商Excel表
export function exportSupplier(query) {
  return request({
    url: '/wms/supplier/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

//下载导入模板(响应类型为二进制文件流)
export function importTemplate() {
  return request({
    url: '/wms/supplier/importTemplate',
    method: 'get',
    responseType: 'blob'
  })
}

//上传导入供应商 Excel(FormData 文件上传, repeatSubmit:false 跳过重复提交检测)
export function importSupplier(data) {
  return request({
    url: '/wms/supplier/importData',
    method: 'post',
    data: data,
    headers: { repeatSubmit: false }
  })
}
