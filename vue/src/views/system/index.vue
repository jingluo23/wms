<template>
  <div class="app-container">
    <!-- 标题 + 刷新 -->
    <div class="flex items-center justify-between mb-4">
      <h1 class="text-xl font-bold text-gray-800">数据看板</h1>
      <button @click="getStats" :disabled="loading" class="h-9 px-4 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary-border)] bg-[var(--color-primary-bg)] hover:bg-[var(--color-primary)]/10 transition-colors flex items-center gap-1.5" :class="{ 'opacity-60 cursor-not-allowed': loading }">
        <svg class="w-3.5 h-3.5" :class="{ 'animate-spin': loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>
        {{ loading ? '刷新中...' : '刷新' }}
      </button>
    </div>

    <!-- 库存概况 -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-4">
      <div class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm flex items-center gap-4">
        <div class="w-12 h-12 rounded-full flex items-center justify-center shrink-0 text-[var(--color-primary)] bg-[var(--color-primary-bg)]">
          <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/></svg>
        </div>
        <div>
          <div class="text-sm text-gray-500 mb-1">在库总数量</div>
          <div class="text-2xl font-bold text-gray-800">{{ showNum(stats?.totalQty) }}</div>
        </div>
      </div>
      <div class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm flex items-center gap-4">
        <div class="w-12 h-12 rounded-full flex items-center justify-center shrink-0 text-[var(--color-success)] bg-[var(--color-success)]/10">
          <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.83z"/><line x1="7" y1="7" x2="7.01" y2="7"/></svg>
        </div>
        <div>
          <div class="text-sm text-gray-500 mb-1">有库存 SKU 数</div>
          <div class="text-2xl font-bold text-gray-800">{{ showNum(stats?.skuCount) }}</div>
        </div>
      </div>
      <div class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm flex items-center gap-4">
        <div class="w-12 h-12 rounded-full flex items-center justify-center shrink-0 text-[var(--color-warning)] bg-[var(--color-warning)]/10">
          <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
        </div>
        <div>
          <div class="text-sm text-gray-500 mb-1">有存货库位数</div>
          <div class="text-2xl font-bold text-gray-800">{{ showNum(stats?.locationCount) }}</div>
        </div>
      </div>
    </div>

    <!-- 出入库概况 -->
    <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 mb-4">
      <div class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm">
        <div class="flex items-center gap-3 mb-4">
          <div class="w-10 h-10 rounded-full flex items-center justify-center text-[var(--color-success)] bg-[var(--color-success)]/10">
            <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
          </div>
          <div>
            <div class="font-semibold text-gray-800">入库概况</div>
            <div class="text-xs text-gray-400">已入库单据(按制单时间)</div>
          </div>
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div class="rounded-lg bg-gray-50 p-3">
            <div class="text-xs text-gray-500 mb-1">今日入库</div>
            <div class="text-lg font-bold text-gray-800">{{ showNum(stats?.todayInCount) }} 单</div>
            <div class="text-xs text-gray-500 mt-0.5">数量 {{ showNum(stats?.todayInQty) }}</div>
          </div>
          <div class="rounded-lg bg-gray-50 p-3">
            <div class="text-xs text-gray-500 mb-1">本月入库</div>
            <div class="text-lg font-bold text-gray-800">{{ showNum(stats?.monthInCount) }} 单</div>
            <div class="text-xs text-gray-500 mt-0.5">数量 {{ showNum(stats?.monthInQty) }}</div>
          </div>
        </div>
      </div>
      <div class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm">
        <div class="flex items-center gap-3 mb-4">
          <div class="w-10 h-10 rounded-full flex items-center justify-center text-[var(--color-warning)] bg-[var(--color-warning)]/10">
            <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
          </div>
          <div>
            <div class="font-semibold text-gray-800">出库概况</div>
            <div class="text-xs text-gray-400">已出库单据(按制单时间)</div>
          </div>
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div class="rounded-lg bg-gray-50 p-3">
            <div class="text-xs text-gray-500 mb-1">今日出库</div>
            <div class="text-lg font-bold text-gray-800">{{ showNum(stats?.todayOutCount) }} 单</div>
            <div class="text-xs text-gray-500 mt-0.5">数量 {{ showNum(stats?.todayOutQty) }}</div>
          </div>
          <div class="rounded-lg bg-gray-50 p-3">
            <div class="text-xs text-gray-500 mb-1">本月出库</div>
            <div class="text-lg font-bold text-gray-800">{{ showNum(stats?.monthOutCount) }} 单</div>
            <div class="text-xs text-gray-500 mt-0.5">数量 {{ showNum(stats?.monthOutQty) }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 出入库趋势: ECharts 折线图, 支持 数量/单量 与 近7天/近30天 切换 -->
    <div class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm mb-4">
      <div class="flex flex-wrap items-center justify-between gap-2 mb-2">
        <div>
          <div class="font-semibold text-gray-800">出入库趋势</div>
          <div class="text-xs text-gray-400 mt-0.5">已入库 / 已出库单据(按制单时间)</div>
        </div>
        <div class="flex items-center gap-2">
          <!--指标切换: 数据一次全取, 本地切换不重新请求-->
          <div class="flex rounded-lg overflow-hidden border border-gray-200 text-xs">
            <button v-for="m in trendModes" :key="m.value" @click="handleTrendModeChange(m.value)"
                    class="h-8 px-3 transition-colors"
                    :class="trendMode === m.value ? 'bg-[var(--color-primary)] text-white' : 'bg-white text-gray-600 hover:bg-gray-50'">
              {{ m.label }}
            </button>
          </div>
          <!--时间范围切换: 重新请求-->
          <div class="flex rounded-lg overflow-hidden border border-gray-200 text-xs">
            <button v-for="d in trendDayOptions" :key="d.value" @click="handleTrendDaysChange(d.value)"
                    :disabled="trendLoading"
                    class="h-8 px-3 transition-colors"
                    :class="trendDays === d.value ? 'bg-[var(--color-primary)] text-white' : 'bg-white text-gray-600 hover:bg-gray-50'">
              {{ d.label }}
            </button>
          </div>
        </div>
      </div>
      <div class="relative">
        <div v-if="trendLoading" class="absolute inset-0 bg-white/60 z-10 flex items-center justify-center rounded-lg">
          <svg class="w-6 h-6 animate-spin text-[var(--color-primary)]" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
        </div>
        <div ref="chartRef" class="w-full" style="height: 320px"></div>
      </div>
    </div>

    <!-- 待办单据: 点击跳转对应列表处理 -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <button v-for="item in todoCards" :key="item.key" @click="handleTodoClick(item)"
              class="bg-white border border-gray-200 rounded-xl p-5 shadow-sm text-left hover:border-[var(--color-primary-border)] hover:shadow-md transition-all flex items-center justify-between group">
        <div>
          <div class="text-sm text-gray-500 mb-1">{{ item.label }}</div>
          <div class="text-2xl font-bold" :class="(stats?.[item.key] || 0) > 0 ? 'text-[var(--color-warning)]' : 'text-gray-800'">{{ showNum(stats?.[item.key]) }}</div>
          <div class="text-xs mt-1" :class="(stats?.[item.key] || 0) > 0 ? 'text-[var(--color-warning)]' : 'text-gray-400'">
            {{ (stats?.[item.key] || 0) > 0 ? '有单据待处理' : '暂无待办' }}
          </div>
        </div>
        <svg class="w-5 h-5 text-gray-300 group-hover:text-[var(--color-primary)] transition-colors" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
      </button>
    </div>
  </div>
</template>

<script setup>
import {onBeforeUnmount, onMounted, nextTick, ref} from "vue";
import {useRouter} from "vue-router";
import * as echarts from "echarts";
import {selectDashboardStats, selectTrendList} from "@/api/wms/dashboard.js";

const router = useRouter()

const loading = ref(false)
const stats = ref(null)

//==== 出入库趋势图 ====
const trendDays = ref(7)      //时间范围: 7/30 天
const trendMode = ref('qty')  //指标: qty 数量 / count 单量(数据一次全取, 本地切换)
const trendLoading = ref(false)
const trendData = ref([])
const chartRef = ref(null)
let chart = null              //echarts 实例(非响应式, 避免代理开销)
let resizeObserver = null     //监听容器尺寸变化(含侧边栏展开收起), 比 window resize 更准

const trendModes = [
  {value: 'qty', label: '数量'},
  {value: 'count', label: '单量'}
]
const trendDayOptions = [
  {value: 7, label: '近7天'},
  {value: 30, label: '近30天'}
]

//待办卡片: 对应各单据列表页路由, 点击直达处理
const todoCards = [
  {key: 'pendingInCount', label: '待审核入库单', path: '/inbound/stockIn'},
  {key: 'pendingOutCount', label: '待审核出库单', path: '/outbound/stockOut'},
  {key: 'pendingAdjustCount', label: '待审核调整单', path: '/inventory/adjust'},
  {key: 'checkingCount', label: '进行中盘点单', path: '/check/stockCheck'}
]

//数据未加载完成时显示占位符
const showNum = (val) => val ?? '-'

const getStats = () => {
  loading.value = true
  selectDashboardStats().then(res => {
    stats.value = res.data
  }).finally(() => { loading.value = false })
}

const handleTodoClick = (item) => {
  router.push(item.path)
}

//==== 出入库趋势图 ====
const getTrend = () => {
  trendLoading.value = true
  selectTrendList(trendDays.value).then(res => {
    trendData.value = res.data || []
    //等 DOM 更新后再重绘, 兼容图表尚未初始化的时序(初始化完成后会兜底补绘)
    nextTick(() => renderChart())
  }).finally(() => { trendLoading.value = false })
}

//指标切换: 数据已在 trendData 里, 只重绘不请求
const handleTrendModeChange = (mode) => {
  if (trendMode.value === mode) return
  trendMode.value = mode
  renderChart()
}

//时间范围切换: 重新请求
const handleTrendDaysChange = (days) => {
  if (trendDays.value === days) return
  trendDays.value = days
  getTrend()
}

const renderChart = () => {
  if (!chart) return
  const isQty = trendMode.value === 'qty'
  const inName = isQty ? '入库数量' : '入库单量'
  const outName = isQty ? '出库数量' : '出库单量'
  chart.setOption({
    tooltip: {trigger: 'axis'},
    legend: {data: [inName, outName], top: 0, itemWidth: 16, itemHeight: 8},
    grid: {left: 8, right: 16, top: 36, bottom: 0, containLabel: true},
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trendData.value.map(t => t.date),
      //日期标签只展示 MM-dd, 长度不够时 echarts 自动抽稀
      axisLabel: {formatter: value => value.slice(5)}
    },
    //单量模式下保证刻度为整数
    yAxis: {type: 'value', minInterval: 1},
    series: [
      {
        name: inName, type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
        data: trendData.value.map(t => isQty ? t.inQty : t.inCount),
        itemStyle: {color: '#22c55e'}, lineStyle: {color: '#22c55e', width: 2},
        areaStyle: {color: 'rgba(34, 197, 94, 0.08)'}
      },
      {
        name: outName, type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
        data: trendData.value.map(t => isQty ? t.outQty : t.outCount),
        itemStyle: {color: '#f59e0b'}, lineStyle: {color: '#f59e0b', width: 2},
        areaStyle: {color: 'rgba(245, 158, 11, 0.08)'}
      }
    ]
  })
}

onMounted(() => {
  getStats()
  //图表初始化放在 nextTick, 确保 DOM 已渲染; 初始化后补绘一次, 兜底请求先返回的情况
  nextTick(() => {
    chart = echarts.init(chartRef.value)
    resizeObserver = new ResizeObserver(() => chart && chart.resize())
    resizeObserver.observe(chartRef.value)
    renderChart()
  })
  getTrend()
})

onBeforeUnmount(() => {
  if (resizeObserver) {
    resizeObserver.disconnect()
    resizeObserver = null
  }
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>
