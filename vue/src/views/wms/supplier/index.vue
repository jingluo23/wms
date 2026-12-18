<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">供应商编码</label>
        <input v-model="query.supplierCode" placeholder="请输入供应商编码" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">供应商名称</label>
        <input v-model="query.supplierName" placeholder="请输入供应商名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">联系人</label>
        <input v-model="query.contact" placeholder="请输入联系人" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">状态</label>
        <select v-model="query.status" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-32 bg-white">
          <option value="">全部</option>
          <option :value="1">启用</option>
          <option :value="0">停用</option>
        </select>
      </div>
      <div class="flex gap-2">
        <button @click="handleQuery" :disabled="loading" class="h-9 px-4 rounded-lg text-sm font-medium text-white transition-colors flex items-center gap-1" :class="loading ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">
          <svg v-if="!loading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <svg v-else class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
          {{ loading ? '查询中...' : '搜索' }}
        </button>
        <button @click="resetQuery" :disabled="loading" class="h-9 px-4 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors flex items-center gap-1" :class="{ 'opacity-50 cursor-not-allowed': loading }">
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>重置
        </button>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="flex gap-2 mb-2">
      <button @click="handleInsert" class="h-9 px-4 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors flex items-center gap-1">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增
      </button>
      <button :disabled="single" @click="handleUpdate()" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="single ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-green-600 border border-green-500 bg-white hover:bg-green-50'">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>修改
      </button>
      <button :disabled="multiple" @click="handleDelete()" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="multiple ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-red-500 border border-red-400 bg-white hover:bg-red-50'">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>删除
      </button>
      <button @click="handleExport" :disabled="downloadLoading" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="downloadLoading ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)]'">
        <svg v-if="!downloadLoading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
        <svg v-else class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
        {{ downloadLoading ? '导出中...' : '导出' }}
      </button>
      <button @click="handleImport" :disabled="importLoading" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="importLoading ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)]'">
        <svg v-if="!importLoading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
        <svg v-else class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
        {{ importLoading ? '导入中...' : '导入' }}
      </button>
      <button @click="handleImportTemplate" class="h-9 px-4 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors flex items-center gap-1">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>下载模板
      </button>
    </div>

    <!-- 隐藏的文件选择框: 点"导入"按钮时用 JS 唤醒它, 选中文件后立即上传 -->
    <input ref="importInput" type="file" accept=".xlsx, .xls" class="hidden" @change="handleFileChange"/>

    <!-- 数据表格 -->
    <div class="overflow-x-auto border border-gray-200 rounded-lg relative">
      <div v-if="loading" class="absolute inset-0 bg-white/60 z-10 flex items-center justify-center rounded-lg">
        <div class="flex flex-col items-center gap-2">
          <svg class="w-8 h-8 animate-spin text-[var(--color-primary)]" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
          <span class="text-sm text-gray-500">加载中...</span>
        </div>
      </div>
      <table class="w-full text-sm">
        <thead class="bg-gray-50">
        <tr>
          <th class="w-[55px] px-3 py-3 text-center"><input type="checkbox" :checked="isAllSelected" @change="toggleSelectAll" class="w-4 h-4 rounded accent-[var(--color-primary)]"/></th>
          <th class="w-[120px] px-3 py-3 text-center font-medium text-gray-600">供应商编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">供应商名称</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">联系人</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">联系电话</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">地址</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[200px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in supplierList" :key="row.supplierId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors" :class="{ 'bg-[var(--color-primary-bg)]/30': selectedIds.has(row.supplierId) }">
          <td class="px-3 py-3 text-center"><input type="checkbox" :checked="selectedIds.has(row.supplierId)" @change="toggleRow(row.supplierId)" class="w-4 h-4 rounded accent-[var(--color-primary)]"/></td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.supplierCode }}</td>
          <td class="px-3 py-3 text-center">{{ row.supplierName }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.contact || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.phone || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500 max-w-[220px] truncate" :title="row.address">{{ row.address || '-' }}</td>
          <td class="px-3 py-3 text-center">
            <span v-if="row.status === 1" class="inline-block px-2 py-0.5 rounded-full text-xs font-medium bg-green-50 text-green-600 border border-green-200">启用</span>
            <span v-else class="inline-block px-2 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-500 border border-gray-200">停用</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-500 max-w-[160px] truncate" :title="row.remark">{{ row.remark || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.createTime }}</td>
          <td class="px-3 py-3 text-center">
            <button @click="handleUpdate(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">修改</button>
            <button @click="handleChangeStatus(row)" class="text-sm mr-3 font-medium" :class="row.status === 1 ? 'text-orange-500 hover:text-orange-600' : 'text-green-600 hover:text-green-700'">{{ row.status === 1 ? '停用' : '启用' }}</button>
            <button @click="handleDelete(row)" class="text-red-500 hover:text-red-600 text-sm font-medium">删除</button>
          </td>
        </tr>
        <tr v-if="supplierList.length === 0"><td colspan="10" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 对话框 -->
    <Modal :title="title" v-model="open" width="560px">
      <form @submit.prevent="submitForm" class="space-y-4">
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>供应商编码</label>
          <div class="flex-1">
            <input v-model="form.supplierCode" placeholder="请输入供应商编码" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.supplierCode ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.supplierCode" class="text-xs text-red-500 mt-1">{{ errors.supplierCode }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>供应商名称</label>
          <div class="flex-1">
            <input v-model="form.supplierName" placeholder="请输入供应商名称" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.supplierName ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.supplierName" class="text-xs text-red-500 mt-1">{{ errors.supplierName }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">联系人</label>
          <div class="flex-1">
            <input v-model="form.contact" placeholder="请输入联系人" class="w-full h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">联系电话</label>
          <div class="flex-1">
            <input v-model="form.phone" placeholder="请输入联系电话" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.phone ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.phone" class="text-xs text-red-500 mt-1">{{ errors.phone }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">地址</label>
          <div class="flex-1">
            <input v-model="form.address" placeholder="请输入地址" class="w-full h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">状态</label>
          <div class="flex-1 flex items-center gap-4 pt-1.5">
            <label class="flex items-center gap-1.5 cursor-pointer">
              <input type="radio" :value="1" v-model="form.status" class="w-4 h-4 accent-[var(--color-primary)]"/>
              <span class="text-sm text-gray-600">启用</span>
            </label>
            <label class="flex items-center gap-1.5 cursor-pointer">
              <input type="radio" :value="0" v-model="form.status" class="w-4 h-4 accent-[var(--color-primary)]"/>
              <span class="text-sm text-gray-600">停用</span>
            </label>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <div class="flex-1">
            <textarea v-model="form.remark" placeholder="请输入备注" rows="3" class="w-full px-3 py-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 resize-none"/>
          </div>
        </div>
      </form>
      <template #footer>
        <button @click="submitForm" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">保存</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import {onMounted, ref, reactive, computed} from "vue";
import {deleteSupplierBySupplierIds, exportSupplier, importSupplier, importTemplate, insertSupplier, selectSupplierBySupplierId, selectSupplierList, updateSupplier} from "@/api/wms/supplier.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

const title = ref('')
const open = ref(false)
const errors = reactive({ supplierCode: '', supplierName: '', phone: '' })

const form = reactive({ supplierId: null, supplierCode: '', supplierName: '', contact: '', phone: '', address: '', status: 1, remark: '' })

const handleInsert = () => {
  resetForm()
  open.value = true
  title.value = '新增供应商'
}

const handleUpdate = (row) => {
  resetForm()
  const supplierId = row ? row.supplierId : ids.value[0]
  if (!supplierId) return
  selectSupplierBySupplierId(supplierId).then(res => {
    Object.assign(form, res.data)
    open.value = true
    title.value = '修改供应商'
  })
}

const handleChangeStatus = (row) => {
  const stop = row.status === 1
  const tip = stop
      ? '停用后该供应商将不能用于新的采购入库单, 是否确认停用?'
      : '启用后该供应商可重新用于新的采购入库单, 是否确认启用?'
  ElMessageBox.confirm('供应商【' + row.supplierName + '】' + tip, '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    //复用修改接口: 携带编码/名称满足后端必填校验, 只更新状态相关字段
    updateSupplier({ supplierId: row.supplierId, supplierCode: row.supplierCode, supplierName: row.supplierName, status: stop ? 0 : 1 }).then(() => {
      ElMessage.success(stop ? '停用成功' : '启用成功')
      getList()
    })
  }).catch(() => {})
}

const handleDelete = (row) => {
  const supplierIds = row ? [row.supplierId] : ids.value
  if (!supplierIds || supplierIds.length === 0) return
  ElMessageBox.confirm('是否确认删除选中的供应商?', '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    deleteSupplierBySupplierIds(supplierIds.join(',')).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  }).catch(() => {})
}

const resetForm = () => {
  Object.assign(form, { supplierId: null, supplierCode: '', supplierName: '', contact: '', phone: '', address: '', status: 1, remark: '' })
  errors.supplierCode = ''
  errors.supplierName = ''
  errors.phone = ''
}

//导出按钮的加载状态(导出中禁用按钮, 防止重复点击)
const downloadLoading = ref(false)

const handleExport = () => {
  downloadLoading.value = true
  /*
   * 调后端导出接口, 拿到的是二进制文件流(blob)
   * 查询条件直接传当前页面的 query, 页面上筛选什么就导出什么
   */
  exportSupplier(query.value).then(data => {
    //第一步: 把文件流包装成 Blob 并生成一个临时的下载地址(指向浏览器内存里的文件)
    const url = window.URL.createObjectURL(new Blob([data]))
    //第二步: 创建一个看不见的 <a> 标签, 设置下载地址和文件名
    const link = document.createElement('a')
    link.href = url
    link.download = '供应商数据_' + new Date().getTime() + '.xlsx'
    document.body.appendChild(link)
    //第三步: 程序触发点击, 浏览器开始下载, 下载后把 <a> 标签移除
    link.click()
    document.body.removeChild(link)
    //第四步: 释放那个临时地址占用的内存
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  }).finally(() => { downloadLoading.value = false })
}

/*
 * ==================== 导入相关 ====================
 */
//导入按钮的加载状态
const importLoading = ref(false)
//隐藏文件选择框的引用(用来在 JS 里主动触发它)
const importInput = ref(null)

//点"导入"按钮: 唤醒隐藏的文件选择框, 让用户挑 Excel 文件
const handleImport = () => { importInput.value.click() }

//选中文件后触发: 把文件装进 FormData 上传给后端
const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  importLoading.value = true
  //FormData 是上传文件的标准容器, append('file', ...) 的 "file" 与后端 MultipartFile 参数名对应
  const formData = new FormData()
  formData.append('file', file)
  importSupplier(formData).then(res => {
    //刷新列表, 让新导入的数据立刻显示出来
    getList()
    if (res.errors && res.errors.length > 0) {
      //有失败行: 弹窗逐条展示失败明细(传数组, 每行一条), 标题带统计
      ElMessageBox.alert(res.errors, res.msg, { confirmButtonText: '知道了', type: 'warning' })
    } else {
      //全部成功
      ElMessage.success(res.msg)
    }
  }).catch(() => {}).finally(() => {
    importLoading.value = false
    /*
     * 清空文件选择框的值: 否则下次选"同一个文件"时不会触发 change 事件
     * (浏览器认为值没变)
     */
    e.target.value = ''
  })
}

//下载导入模板(和导出同款四步下载, 文件名固定)
const handleImportTemplate = () => {
  importTemplate().then(data => {
    const url = window.URL.createObjectURL(new Blob([data]))
    const link = document.createElement('a')
    link.href = url
    link.download = '供应商导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  })
}

const validateForm = () => {
  errors.supplierCode = form.supplierCode.trim() ? '' : '供应商编码不能为空'
  errors.supplierName = form.supplierName.trim() ? '' : '供应商名称不能为空'
  if (form.phone && !/^[\d\-]{7,20}$/.test(form.phone.trim())) {
    errors.phone = '联系电话格式不正确'
  } else {
    errors.phone = ''
  }
  return !errors.supplierCode && !errors.supplierName && !errors.phone
}

const submitForm = () => {
  if (!validateForm()) return
  if (form.supplierId != null) {
    updateSupplier({...form}).then(() => {
      ElMessage.success('修改成功')
      open.value = false; getList()
    })
  } else {
    insertSupplier({...form}).then(() => {
      ElMessage.success('新增成功')
      open.value = false; getList()
    })
  }
}

const query = ref({ pageNum: 1, pageSize: 10, supplierCode: '', supplierName: '', contact: '', status: '' })
const supplierList = ref([])
const total = ref(0)
const ids = ref([])
const selectedIds = reactive(new Set())
const loading = ref(false)

const single = computed(() => ids.value.length !== 1)
const multiple = computed(() => ids.value.length === 0)
const isAllSelected = computed(() => supplierList.value.length > 0 && selectedIds.size === supplierList.value.length)

const syncSelected = () => { ids.value = [...selectedIds] }
const toggleRow = (id) => {
  if (selectedIds.has(id)) selectedIds.delete(id)
  else selectedIds.add(id)
  syncSelected()
}
const toggleSelectAll = () => {
  if (isAllSelected.value) supplierList.value.forEach(r => selectedIds.delete(r.supplierId))
  else supplierList.value.forEach(r => selectedIds.add(r.supplierId))
  syncSelected()
}

const handleQuery = () => { query.value.pageNum = 1; getList() }
const resetQuery = () => { query.value.supplierCode = ''; query.value.supplierName = ''; query.value.contact = ''; query.value.status = ''; handleQuery() }

const getList = () => {
  loading.value = true
  selectSupplierList(query.value).then(res => {
    supplierList.value = res.rows
    total.value = res.total
    selectedIds.clear()
    syncSelected()
  }).finally(() => { loading.value = false })
}

onMounted(() => getList())
</script>
