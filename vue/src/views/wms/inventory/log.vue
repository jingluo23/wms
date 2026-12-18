<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">业务类型</label>
        <select v-model="query.bizType" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-32 bg-white">
          <option value="">全部类型</option>
          <option v-for="(label, value) in bizTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
        </select>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">业务单号</label>
        <input v-model="query.bizNo" placeholder="如 RK202610300002" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品</label>
        <input v-model="query.goodsKeyword" placeholder="编码 / 名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @input="query.goodsId = null" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">仓库</label>
        <select v-model="query.warehouseId" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36 bg-white">
          <option value="">全部仓库</option>
          <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
        </select>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">库位编码</label>
        <input v-model="query.locationCode" placeholder="请输入库位编码" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">操作时间</label>
        <input v-model="query.beginTime" type="date" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36"/>
        <span class="text-gray-400">至</span>
        <input v-model="query.endTime" type="date" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36"/>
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
          <th class="px-3 py-3 text-center font-medium text-gray-600">业务单号</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">业务类型</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">库位编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">批次号</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">变动前</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">变动数量</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">变动后</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">操作时间</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in logList" :key="row.logId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-600 whitespace-nowrap">{{ row.bizNo }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="bizTypeTagClass(row.bizType)">{{ bizTypeMap[row.bizType] || '-' }}</span>
          </td>
          <td class="px-3 py-3 text-center">{{ row.warehouseName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.locationCode || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode || '-' }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName || '-' }}</td>
          <!--无批次商品统一存空串, 展示为 --->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.batchNo || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.beforeQty }}</td>
          <!--入库为正(绿)、出库为负(红), 正数补 + 号让方向一目了然-->
          <td class="px-3 py-3 text-center font-medium" :class="row.changeQty > 0 ? 'text-green-600' : (row.changeQty < 0 ? 'text-red-500' : 'text-gray-500')">{{ row.changeQty > 0 ? '+' + row.changeQty : row.changeQty }}</td>
          <td class="px-3 py-3 text-center font-medium">{{ row.afterQty }}</td>
          <td class="px-3 py-3 text-center text-gray-500 whitespace-nowrap">{{ row.createTime }}</td>
        </tr>
        <tr v-if="logList.length === 0"><td colspan="11" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>
  </div>
</template>

<script setup>
import {onMounted, ref} from "vue";
import {useRoute} from "vue-router";
import {selectLogList} from "@/api/wms/inventory.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import Pagination from "@/components/Pagination/index.vue";

const route = useRoute()

//业务类型(3调整/4移库/5盘点 为后续模块预留, 流水写入时统一用这套编码)
const bizTypeMap = {1: '入库', 2: '出库', 3: '调整', 4: '移库', 5: '盘点'}
//业务类型 tag 配色: 入库绿 / 出库红 / 调整蓝 / 移库紫 / 盘点橙
const bizTypeTagClass = (bizType) => ({
  1: 'bg-green-50 text-green-600',
  2: 'bg-red-50 text-red-500',
  3: 'bg-blue-50 text-blue-600',
  4: 'bg-purple-50 text-purple-600',
  5: 'bg-amber-50 text-amber-600'
}[bizType] || 'bg-gray-100 text-gray-600')

const query = ref({ pageNum: 1, pageSize: 10, bizType: '', bizNo: '', goodsId: null, goodsKeyword: '', warehouseId: '', locationCode: '', beginTime: '', endTime: '' })
const logList = ref([])
const total = ref(0)
const loading = ref(false)

//仓库下拉(查询条件用, 不分页)
const warehouseOptions = ref([])

const handleQuery = () => { query.value.pageNum = 1; getList() }
const resetQuery = () => {
  query.value.bizType = ''
  query.value.bizNo = ''
  query.value.goodsId = null
  query.value.goodsKeyword = ''
  query.value.warehouseId = ''
  query.value.locationCode = ''
  query.value.beginTime = ''
  query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectLogList(query.value).then(res => {
    logList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  /*
   * 实时库存列表「流水」按钮穿透进来: 路由带 goodsId(精确过滤) + goodsName(关键词框回显),
   * 用户手动改动关键词框时 @input 会清掉 goodsId, 保证过滤条件始终可见
   */
  if (route.query.goodsId) {
    query.value.goodsId = route.query.goodsId
    query.value.goodsKeyword = route.query.goodsName || ''
  }
  getList()
})
</script>
