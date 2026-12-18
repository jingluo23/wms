<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">仓库</label>
        <select v-model="query.warehouseId" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36 bg-white">
          <option value="">全部仓库</option>
          <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
        </select>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品</label>
        <input v-model="query.goodsKeyword" placeholder="编码 / 名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">库位编码</label>
        <input v-model="query.locationCode" placeholder="请输入库位编码" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">批次号</label>
        <input v-model="query.batchNo" placeholder="请输入批次号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36" @keyup.enter="handleQuery"/>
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
          <th class="px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">库位编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">规格型号</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">单位</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">批次号</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">在库数量</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">冻结数量</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">可用数量</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">最后变动时间</th>
          <th class="w-[80px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in inventoryList" :key="row.inventoryId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center">{{ row.warehouseName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.locationCode || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode || '-' }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.spec || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.unit || '-' }}</td>
          <!--无批次商品库存统一存空串, 展示为 --->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.batchNo || '-' }}</td>
          <td class="px-3 py-3 text-center font-medium">{{ row.qty }}</td>
          <td class="px-3 py-3 text-center" :class="row.frozenQty > 0 ? 'text-amber-600 font-medium' : 'text-gray-400'">{{ row.frozenQty }}</td>
          <td class="px-3 py-3 text-center font-medium" :class="row.availableQty <= 0 ? 'text-red-500' : 'text-green-600'">{{ row.availableQty }}</td>
          <td class="px-3 py-3 text-center text-gray-500 whitespace-nowrap">{{ row.updateTime }}</td>
          <td class="px-3 py-3 text-center">
            <button @click="handleShowLog(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm font-medium">流水</button>
          </td>
        </tr>
        <tr v-if="inventoryList.length === 0"><td colspan="12" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>
  </div>
</template>

<script setup>
import {onMounted, ref} from "vue";
import {useRouter} from "vue-router";
import {selectInventoryList} from "@/api/wms/inventory.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import Pagination from "@/components/Pagination/index.vue";

const router = useRouter()

const query = ref({ pageNum: 1, pageSize: 10, warehouseId: '', goodsKeyword: '', locationCode: '', batchNo: '', showZero: false })
const inventoryList = ref([])
const total = ref(0)
const loading = ref(false)

//仓库下拉(查询条件用, 不分页)
const warehouseOptions = ref([])

const handleQuery = () => { query.value.pageNum = 1; getList() }
const resetQuery = () => {
  query.value.warehouseId = ''
  query.value.goodsKeyword = ''
  query.value.locationCode = ''
  query.value.batchNo = ''
  query.value.showZero = false
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectInventoryList(query.value).then(res => {
    inventoryList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

/*
 * 一键穿透: 跳到库存流水页看该商品的全部变动记录
 * 带 goodsName 是为了流水页的关键词框能回显出过滤条件, 避免出现"看不见的过滤"
 */
const handleShowLog = (row) => {
  router.push({ path: '/inv/inventoryLog', query: { goodsId: row.goodsId, goodsName: row.goodsName } })
}

onMounted(() => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  getList()
})
</script>
