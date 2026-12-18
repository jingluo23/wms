<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">移库单号</label>
        <input v-model="query.moveNo" placeholder="请输入移库单号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">单据状态</label>
        <select v-model="query.status" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-32 bg-white">
          <option value="">全部状态</option>
          <option v-for="(label, value) in statusMap" :key="value" :value="Number(value)">{{ label }}</option>
        </select>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">仓库</label>
        <select v-model="query.warehouseId" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36 bg-white">
          <option value="">全部仓库</option>
          <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
        </select>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品</label>
        <input v-model="query.goodsKeyword" placeholder="编码 / 名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">创建时间</label>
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

    <!-- 操作按钮 -->
    <div class="flex gap-2 mb-2">
      <button @click="handleInsert" class="h-9 px-4 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors flex items-center gap-1">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增移库单
      </button>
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
          <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">移库单号</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">源库位</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">目标库位</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="w-[130px] px-3 py-3 text-center font-medium text-gray-600">批次号</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">移库数量</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">制单人</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[220px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in moveList" :key="row.moveId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-700 font-medium">{{ row.moveNo }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.warehouseName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.fromLocationCode || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">
            {{ row.toLocationCode || '-' }}
            <!--源→目标方向示意-->
            <svg v-if="row.fromLocationCode && row.toLocationCode" class="w-3.5 h-3.5 inline-block ml-1 text-gray-400 align-[-2px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode || '-' }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName || '-' }}</td>
          <!--无批次商品统一存空串, 展示为 --->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.batchNo || '-' }}</td>
          <td class="px-3 py-3 text-center font-medium text-[var(--color-primary-dark)]">{{ row.qty }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(row.status)">{{ statusMap[row.status] }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.createBy || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500 whitespace-nowrap">{{ row.createTime }}</td>
          <td class="px-3 py-3 text-center whitespace-nowrap">
            <button @click="handleView(row)" class="text-gray-600 hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">详情</button>
            <template v-if="row.status === 0">
              <button @click="handleUpdate(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">修改</button>
              <button @click="handleDelete(row)" class="text-red-500 hover:text-red-600 text-sm mr-3 font-medium">删除</button>
              <button @click="handleExecute(row)" class="text-green-600 hover:text-green-700 text-sm mr-3 font-medium">执行移库</button>
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm font-medium">取消</button>
            </template>
          </td>
        </tr>
        <tr v-if="moveList.length === 0"><td colspan="12" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 录单/修改对话框(单表结构, 一单调一个库存维度) -->
    <Modal :title="title" v-model="open" width="640px">
      <div class="grid grid-cols-1 gap-y-4">
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>仓库</label>
          <select v-model="form.warehouseId" @change="onWarehouseChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.warehouseId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择仓库</option>
            <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>商品</label>
          <select v-model="form.goodsId" @change="onGoodsChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.warehouseId" :class="errors.goodsId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">{{ form.warehouseId ? '请选择商品' : '先选仓库' }}</option>
            <option v-for="g in goodsOptions" :key="g.goodsId" :value="g.goodsId">{{ g.goodsCode }} {{ g.goodsName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>源库存</label>
          <!--移库的源头必须是真实库存: 从该仓库该商品的库存分布中选择"库位+批次"维度, 选中自动带出-->
          <select v-model="form.sourceInvId" @change="onSourceChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.goodsId" :class="errors.sourceInvId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">{{ form.goodsId ? '请选择要移出的库存' : '先选商品' }}</option>
            <option v-for="inv in sourceInvOptions" :key="inv.inventoryId" :value="inv.inventoryId">{{ sourceInvLabel(inv) }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>移库数量</label>
          <input v-model.number="form.qty" type="number" step="1" min="1" :placeholder="qtyPlaceholder" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.qty ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>目标库位</label>
          <select v-model="form.toLocationId" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.warehouseId" :class="errors.toLocationId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">{{ form.warehouseId ? '请选择目标库位' : '先选仓库' }}</option>
            <option v-for="l in toLocationOptions" :key="l.locationId" :value="l.locationId">{{ l.locationCode }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <input v-model="form.remark" placeholder="请输入备注" class="flex-1 h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
      </div>
      <template #footer>
        <button @click="submitForm" :disabled="saving" class="h-9 px-5 rounded-lg text-sm font-medium text-white transition-colors" :class="saving ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">{{ saving ? '保存中...' : '保存' }}</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 查看详情对话框 -->
    <Modal :title="viewTitle" v-model="viewOpen" width="640px">
      <template v-if="viewDetail">
        <div class="grid grid-cols-2 gap-x-6 gap-y-3 text-sm bg-gray-50 rounded-lg p-4">
          <div><span class="text-gray-500">移库单号：</span><span class="text-gray-700 font-medium">{{ viewDetail.moveNo }}</span></div>
          <div><span class="text-gray-500">仓库：</span><span class="text-gray-700">{{ viewDetail.warehouseName || '-' }}</span></div>
          <div><span class="text-gray-500">商品编码：</span><span class="text-gray-700">{{ viewDetail.goodsCode || '-' }}</span></div>
          <div><span class="text-gray-500">商品名称：</span><span class="text-gray-700">{{ viewDetail.goodsName || '-' }}</span></div>
          <div><span class="text-gray-500">源库位：</span><span class="text-gray-700">{{ viewDetail.fromLocationCode || '-' }}</span></div>
          <div><span class="text-gray-500">目标库位：</span><span class="text-gray-700">{{ viewDetail.toLocationCode || '-' }}</span></div>
          <div><span class="text-gray-500">批次号：</span><span class="text-gray-700">{{ viewDetail.batchNo || '无批次' }}</span></div>
          <div><span class="text-gray-500">移库数量：</span><span class="font-medium text-[var(--color-primary-dark)]">{{ viewDetail.qty }}</span></div>
          <div><span class="text-gray-500">状态：</span><span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(viewDetail.status)">{{ statusMap[viewDetail.status] }}</span></div>
          <div><span class="text-gray-500">制单人：</span><span class="text-gray-700">{{ viewDetail.createBy || '-' }}</span></div>
          <div><span class="text-gray-500">创建时间：</span><span class="text-gray-700">{{ viewDetail.createTime }}</span></div>
          <div class="col-span-2"><span class="text-gray-500">备注：</span><span class="text-gray-700">{{ viewDetail.remark || '-' }}</span></div>
        </div>
      </template>
      <template #footer>
        <button @click="viewOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">关闭</button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import {computed, onMounted, ref, reactive, watch} from "vue";
import {cancelMove, deleteStockMoveByMoveIds, executeMove, insertStockMove, selectStockMoveByMoveId, selectStockMoveList, updateStockMove} from "@/api/wms/stockMove.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import {selectGoodsList} from "@/api/wms/goods.js";
import {selectLocationList} from "@/api/wms/location.js";
import {selectInventoryByGoodsId} from "@/api/wms/inventory.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

/*
 * ==================== 常量映射 ====================
 */
//单据状态(0待移库 1已完成 2已取消), 无审核流: 录单后一步执行
const statusMap = {0: '待移库', 1: '已完成', 2: '已取消'}
//状态 tag 配色: 待移库橙 / 已完成绿 / 已取消灰
const statusTagClass = (status) => ({
  0: 'bg-amber-50 text-amber-600',
  1: 'bg-green-50 text-green-600',
  2: 'bg-gray-100 text-gray-500'
}[status])

/*
 * ==================== 下拉数据源 ====================
 */
//仓库下拉(列表筛选 + 录单共用)
const warehouseOptions = ref([])
//库位下拉(按所选仓库过滤, 目标库位用)
const locationOptions = ref([])
//商品下拉
const goodsOptions = ref([])
//所选商品的库存分布(全部仓库, 源库存下拉按当前仓库过滤)
const invList = ref([])

const loadOptions = () => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  selectGoodsList({pageNum: 1, pageSize: 200}).then(res => { goodsOptions.value = res.rows || [] })
}

/*
 * ==================== 录单/修改 ====================
 */
const title = ref('')
const open = ref(false)
const saving = ref(false)
const errors = reactive({ warehouseId: '', goodsId: '', sourceInvId: '', qty: '', toLocationId: '' })

const form = reactive({ moveId: null, warehouseId: '', goodsId: '', sourceInvId: null, fromLocationId: '', batchNo: '', qty: null, toLocationId: '', remark: '' })

/*
 * 所选仓库变化时按仓库重新拉库位下拉(后端按 warehouseId 过滤)
 * 编辑回填仓库时同样会触发本 watch, 已回填的目标库位在下拉数据到位后正常显示, 不做清空
 */
watch(() => form.warehouseId, (warehouseId) => {
  locationOptions.value = []
  if (warehouseId) {
    selectLocationList({pageNum: 1, pageSize: 500, warehouseId: warehouseId}).then(res => {
      locationOptions.value = res.rows || []
    })
  }
})

//用户手动切换仓库时(模板 @change 触发): 清空商品关联的源库存与目标库位, 旧仓库的维度不再可用
const onWarehouseChange = () => {
  invList.value = []
  form.goodsId = ''
  form.sourceInvId = null
  form.fromLocationId = ''
  form.batchNo = ''
  form.qty = null
  form.toLocationId = ''
  errors.goodsId = ''
  errors.sourceInvId = ''
  errors.qty = ''
  errors.toLocationId = ''
}

//商品变化: 清空源库存维度并重新拉取库存分布(源库存下拉的数据源)
const onGoodsChange = () => {
  form.sourceInvId = null
  form.fromLocationId = ''
  form.batchNo = ''
  form.qty = null
  form.toLocationId = ''
  errors.sourceInvId = ''
  errors.qty = ''
  errors.toLocationId = ''
  loadInv()
}

//拉取商品全部库存分布; 编辑回填场景(已带 fromLocationId/batchNo)在数据到位后反查 sourceInvId 供下拉回显
const loadInv = () => {
  invList.value = []
  if (!form.goodsId) return
  selectInventoryByGoodsId(form.goodsId).then(res => {
    invList.value = res.data || []
    if (form.fromLocationId) {
      const match = invList.value.find(i => i.warehouseId === form.warehouseId
          && i.locationId === form.fromLocationId && i.batchNo === (form.batchNo || ''))
      form.sourceInvId = match ? match.inventoryId : null
    }
  })
}

//单条库存记录的可用数量(在库-冻结)
const availableOf = (inv) => (inv.qty || 0) - (inv.frozenQty || 0)

/*
 * 源库存下拉选项: 该商品在当前仓库的全部库存维度(库位+批次), 只列可用量 > 0 的记录。
 * inventory 按四维度唯一, 选项不会重复。
 */
const sourceInvOptions = computed(() => {
  if (!form.goodsId || !form.warehouseId) return []
  return invList.value.filter(i => i.warehouseId === form.warehouseId
      && i.goodsId === form.goodsId && availableOf(i) > 0)
})

//源库存选项文案: 库位编码 · 批次(无批次) · 可用量
const sourceInvLabel = (inv) => inv.locationCode + ' · ' + (inv.batchNo || '无批次') + ' · 可用' + availableOf(inv)

//当前选中的源库存记录(数量上限校验用)
const selectedInv = computed(() => invList.value.find(i => i.inventoryId === form.sourceInvId))

//目标库位下拉: 当前仓库全部库位, 排除已选的源库位(同库位自转无意义)
const toLocationOptions = computed(() => locationOptions.value.filter(l => l.locationId !== form.fromLocationId))

//数量输入提示: 选中源维度后提示可用上限
const qtyPlaceholder = computed(() => selectedInv.value ? '可用' + availableOf(selectedInv.value) : '请先选择源库存')

//选中源库存维度: 自动带出源库位与批次, 数量重填(换维度后旧数量可能超限)
const onSourceChange = () => {
  const inv = invList.value.find(i => i.inventoryId === form.sourceInvId)
  form.fromLocationId = inv ? inv.locationId : ''
  form.batchNo = inv ? (inv.batchNo || '') : ''
  form.qty = null
  //若已选目标库位与新的源库位相同, 一并清空
  if (inv && form.toLocationId === inv.locationId) {
    form.toLocationId = ''
  }
  errors.qty = ''
  errors.toLocationId = ''
}

const resetForm = () => {
  Object.assign(form, {moveId: null, warehouseId: '', goodsId: '', sourceInvId: null, fromLocationId: '', batchNo: '', qty: null, toLocationId: '', remark: ''})
  invList.value = []
  errors.warehouseId = ''; errors.goodsId = ''; errors.sourceInvId = ''
  errors.qty = ''; errors.toLocationId = ''
}

const handleInsert = () => {
  resetForm()
  open.value = true
  title.value = '新增移库单'
}

//修改(仅待移库): 先查详情回填
const handleUpdate = (row) => {
  resetForm()
  selectStockMoveByMoveId(row.moveId).then(res => {
    const data = res.data
    Object.assign(form, {
      moveId: data.moveId,
      warehouseId: data.warehouseId,
      goodsId: data.goodsId,
      sourceInvId: null,
      fromLocationId: data.fromLocationId,
      batchNo: data.batchNo || '',
      qty: data.qty,
      toLocationId: data.toLocationId,
      remark: data.remark || ''
    })
    //回填的行不会触发 @change, 手动拉库存分布并在到位后反查 sourceInvId 回显下拉
    loadInv()
    open.value = true
    title.value = '修改移库单 ' + data.moveNo
  })
}

/*
 * 表单校验(内联手动): 仓库/商品/源库存/目标库位必选, 数量为正整数且不超过源维度可用量
 * 失败时字段标红并弹出第一条错误
 */
const validateForm = () => {
  errors.warehouseId = form.warehouseId ? '' : '请选择仓库'
  errors.goodsId = form.goodsId ? '' : '请选择商品'
  errors.sourceInvId = form.sourceInvId ? (selectedInv.value ? '' : '请重新选择源库存') : (form.goodsId ? '该仓库此商品无可用库存' : '请选择源库存')
  errors.toLocationId = form.toLocationId ? '' : '请选择目标库位'

  if (form.qty === null || form.qty === '' || isNaN(form.qty)) {
    errors.qty = '请输入移库数量'
  } else if (!Number.isInteger(Number(form.qty)) || Number(form.qty) <= 0) {
    errors.qty = '移库数量必须为大于0的整数'
  } else if (selectedInv.value && Number(form.qty) > availableOf(selectedInv.value)) {
    errors.qty = '移库数量不能超过源库存可用量(可用' + availableOf(selectedInv.value) + ')'
  }

  const first = errors.warehouseId || errors.goodsId || errors.sourceInvId || errors.qty || errors.toLocationId
  if (first) {
    ElMessage.warning(first)
    return false
  }
  return true
}

const submitForm = () => {
  if (!validateForm()) return
  saving.value = true
  //组装提交数据: 源库位/批次取自所选库存维度, 批次空值统一空串(与库存表"无批次存空串"约定一致)
  const data = {
    moveId: form.moveId,
    warehouseId: form.warehouseId,
    goodsId: form.goodsId,
    batchNo: form.batchNo || '',
    fromLocationId: form.fromLocationId,
    toLocationId: form.toLocationId,
    qty: form.qty === '' ? null : Number(form.qty),
    remark: form.remark
  }
  const request = data.moveId != null ? updateStockMove(data) : insertStockMove(data)
  request.then(() => {
    ElMessage.success(data.moveId != null ? '修改成功' : '新增成功, 移库单待执行')
    open.value = false
    getList()
  }).finally(() => { saving.value = false })
}

/*
 * ==================== 查看详情 ====================
 */
const viewOpen = ref(false)
const viewTitle = ref('')
const viewDetail = ref(null)

const handleView = (row) => {
  selectStockMoveByMoveId(row.moveId).then(res => {
    viewDetail.value = res.data
    viewOpen.value = true
    viewTitle.value = '移库单详情 ' + res.data.moveNo
  })
}

/*
 * ==================== 状态流转 ====================
 */
//统一的状态流转入口: 确认弹窗 → 调接口 → 刷新列表
const changeStatus = (row, message, api) => {
  ElMessageBox.confirm(message, '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return api(row.moveId)
  }).then(() => {
    ElMessage.success('操作成功')
    getList()
  }).catch(() => {})
}

const handleExecute = (row) => changeStatus(row, "是否确认执行移库 '" + row.moveNo + "'? 执行后库存将从源库位移至目标库位且不可撤销, 可用库存不足将被拦截", executeMove)

const handleCancel = (row) => changeStatus(row, "是否确认取消移库单 '" + row.moveNo + "'? 取消后单据作废不可恢复", cancelMove)

/*
 * ==================== 删除 ====================
 */
const handleDelete = (row) => {
  ElMessageBox.confirm("是否确认删除移库单 '" + row.moveNo + "'?", '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return deleteStockMoveByMoveIds(row.moveId)
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

/*
 * ==================== 列表查询 ====================
 */
const query = ref({pageNum: 1, pageSize: 10, moveNo: '', status: '', warehouseId: '', goodsKeyword: '', beginTime: '', endTime: ''})
const moveList = ref([])
const total = ref(0)
const loading = ref(false)

const handleQuery = () => { query.value.pageNum = 1; getList() }

const resetQuery = () => {
  query.value.moveNo = ''; query.value.status = ''
  query.value.warehouseId = ''; query.value.goodsKeyword = ''; query.value.beginTime = ''; query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectStockMoveList(query.value).then(res => {
    moveList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); loadOptions() })
</script>
