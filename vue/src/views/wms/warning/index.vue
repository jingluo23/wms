<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品</label>
        <input v-model="query.goodsKeyword" placeholder="编码 / 名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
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
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">分类</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">规格型号</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">单位</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">在库合计</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">安全下限</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">库存上限</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">预警类型</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">缺口/超出数量</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in warningList" :key="row.goodsId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode || '-' }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.categoryName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.spec || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.unit || '-' }}</td>
          <td class="px-3 py-3 text-center font-medium">{{ row.totalQty }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.minStock ?? '-' }}</td>
          <!--未设上限的商品 maxStock 为 null, 展示为 --->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.maxStock ?? '-' }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs font-medium" :class="warningTagClass(row.warningType)">{{ row.warningType === 1 ? '低库存' : '超储' }}</span>
          </td>
          <!--低库存=缺口, 超储=超出, 数字加粗标色提醒-->
          <td class="px-3 py-3 text-center font-bold" :class="row.warningType === 1 ? 'text-red-500' : 'text-amber-600'">{{ row.diffQty }}</td>
        </tr>
        <tr v-if="warningList.length === 0"><td colspan="10" class="px-3 py-12 text-center text-gray-400">暂无预警, 库存均在安全范围内</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>
  </div>
</template>

<script setup>
import {onMounted, ref} from "vue";
import {selectWarningList} from "@/api/wms/warning.js";
import Pagination from "@/components/Pagination/index.vue";

const query = ref({ pageNum: 1, pageSize: 10, warningType: '', goodsKeyword: '' })
const warningList = ref([])
const total = ref(0)
const loading = ref(false)

//预警类型 tag 配色: 低库存红 / 超储橙
const warningTagClass = (type) => (type === 1 ? 'bg-red-50 text-red-500' : 'bg-amber-50 text-amber-600')

const handleQuery = () => { query.value.pageNum = 1; getList() }
const resetQuery = () => {
  query.value.warningType = ''
  query.value.goodsKeyword = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  query.value.warningType = '1'
  selectWarningList(query.value).then(res => {
    warningList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => {
  getList()
})
</script>
