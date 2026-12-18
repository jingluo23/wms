<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">冻结单号</label>
        <input v-model="query.freezeNo" placeholder="请输入冻结单号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">状态</label>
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
        <label class="text-sm text-gray-600 w-[70px]">冻结时间</label>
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
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增冻结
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
          <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">冻结单号</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">库位</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="w-[130px] px-3 py-3 text-center font-medium text-gray-600">批次号</th>
          <th class="w-[85px] px-3 py-3 text-center font-medium text-gray-600">冻结数量</th>
          <th class="w-[85px] px-3 py-3 text-center font-medium text-gray-600">已解冻</th>
          <th class="w-[85px] px-3 py-3 text-center font-medium text-gray-600">剩余冻结</th>
          <th class="w-[95px] px-3 py-3 text-center font-medium text-gray-600">冻结类型</th>
          <th class="w-[85px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">冻结人</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">冻结时间</th>
          <th class="w-[140px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in freezeList" :key="row.freezeId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-700 font-medium">{{ row.freezeNo }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.warehouseName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.locationCode || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode || '-' }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName || '-' }}</td>
          <!--无批次商品统一存空串, 展示为 --->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.batchNo || '-' }}</td>
          <td class="px-3 py-3 text-center font-medium text-[var(--color-primary-dark)]">{{ row.qty }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.unfreezeQty || 0 }}</td>
          <td class="px-3 py-3 text-center text-gray-700">{{ row.qty - (row.unfreezeQty || 0) }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ freezeTypeMap[row.freezeType] || '-' }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(row.status)">{{ statusMap[row.status] }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.createBy || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500 whitespace-nowrap">{{ row.createTime }}</td>
          <td class="px-3 py-3 text-center whitespace-nowrap">
            <button @click="handleView(row)" class="text-gray-600 hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">详情</button>
            <!--冻结中且还有剩余冻结量才可解冻-->
            <button v-if="row.status === 0" @click="handleUnfreeze(row)" class="text-green-600 hover:text-green-700 text-sm font-medium">解冻</button>
          </td>
        </tr>
        <tr v-if="freezeList.length === 0"><td colspan="14" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 登记冻结对话框(冻结即时生效, 冻结后不可修改只能解冻) -->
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
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>冻结库存</label>
          <!--冻结的对象必须是真实库存: 从该仓库该商品的库存分布中选择"库位+批次"维度, 选中自动带出-->
          <select v-model="form.invId" @change="onInvChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.goodsId" :class="errors.invId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">{{ form.goodsId ? '请选择要冻结的库存' : '先选商品' }}</option>
            <option v-for="inv in invOptions" :key="inv.inventoryId" :value="inv.inventoryId">{{ invLabel(inv) }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>冻结数量</label>
          <input v-model.number="form.qty" type="number" step="1" min="1" :placeholder="qtyPlaceholder" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.qty ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>冻结类型</label>
          <select v-model="form.freezeType" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.freezeType ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择冻结类型</option>
            <option v-for="(label, value) in freezeTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0">冻结原因</label>
          <input v-model="form.reason" placeholder="请输入冻结原因说明" class="flex-1 h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <input v-model="form.remark" placeholder="请输入备注" class="flex-1 h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
      </div>
      <div class="mt-3 text-xs text-gray-400 bg-gray-50 rounded-lg px-3 py-2">冻结即时生效: 冻结数量立即计入库存冻结量, 可用数量相应减少, 被冻结部分将无法出库/移库; 冻结后不可修改, 只能解冻。</div>
      <template #footer>
        <button @click="submitForm" :disabled="saving" class="h-9 px-5 rounded-lg text-sm font-medium text-white transition-colors" :class="saving ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">{{ saving ? '保存中...' : '确认冻结' }}</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 解冻对话框(支持多次部分解冻, 累计等于冻结数量时状态翻为已解冻) -->
    <Modal title="库存解冻" v-model="unfreezeOpen" width="560px">
      <template v-if="unfreezeRow">
        <div class="grid grid-cols-2 gap-x-6 gap-y-3 text-sm bg-gray-50 rounded-lg p-4 mb-4">
          <div><span class="text-gray-500">冻结单号：</span><span class="text-gray-700 font-medium">{{ unfreezeRow.freezeNo }}</span></div>
          <div><span class="text-gray-500">商品名称：</span><span class="text-gray-700">{{ unfreezeRow.goodsName || '-' }}</span></div>
          <div><span class="text-gray-500">仓库 / 库位：</span><span class="text-gray-700">{{ (unfreezeRow.warehouseName || '-') + ' / ' + (unfreezeRow.locationCode || '-') }}</span></div>
          <div><span class="text-gray-500">批次号：</span><span class="text-gray-700">{{ unfreezeRow.batchNo || '无批次' }}</span></div>
          <div><span class="text-gray-500">冻结数量：</span><span class="font-medium text-[var(--color-primary-dark)]">{{ unfreezeRow.qty }}</span></div>
          <div><span class="text-gray-500">已解冻 / 剩余：</span><span class="text-gray-700">{{ (unfreezeRow.unfreezeQty || 0) + ' / ' + remainOf(unfreezeRow) }}</span></div>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>本次解冻</label>
          <input v-model.number="unfreezeForm.thisUnfreezeQty" type="number" step="1" min="1" :placeholder="'最多可解冻' + remainOf(unfreezeRow)" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="unfreezeError ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
        </div>
      </template>
      <template #footer>
        <button @click="submitUnfreeze" :disabled="unfreezeSaving" class="h-9 px-5 rounded-lg text-sm font-medium text-white transition-colors" :class="unfreezeSaving ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">{{ unfreezeSaving ? '提交中...' : '确认解冻' }}</button>
        <button @click="unfreezeOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 查看详情对话框 -->
    <Modal :title="viewTitle" v-model="viewOpen" width="640px">
      <template v-if="viewDetail">
        <div class="grid grid-cols-2 gap-x-6 gap-y-3 text-sm bg-gray-50 rounded-lg p-4">
          <div><span class="text-gray-500">冻结单号：</span><span class="text-gray-700 font-medium">{{ viewDetail.freezeNo }}</span></div>
          <div><span class="text-gray-500">仓库：</span><span class="text-gray-700">{{ viewDetail.warehouseName || '-' }}</span></div>
          <div><span class="text-gray-500">库位：</span><span class="text-gray-700">{{ viewDetail.locationCode || '-' }}</span></div>
          <div><span class="text-gray-500">批次号：</span><span class="text-gray-700">{{ viewDetail.batchNo || '无批次' }}</span></div>
          <div><span class="text-gray-500">商品编码：</span><span class="text-gray-700">{{ viewDetail.goodsCode || '-' }}</span></div>
          <div><span class="text-gray-500">商品名称：</span><span class="text-gray-700">{{ viewDetail.goodsName || '-' }}</span></div>
          <div><span class="text-gray-500">冻结数量：</span><span class="font-medium text-[var(--color-primary-dark)]">{{ viewDetail.qty }}</span></div>
          <div><span class="text-gray-500">累计已解冻：</span><span class="text-gray-700">{{ viewDetail.unfreezeQty || 0 }}</span></div>
          <div><span class="text-gray-500">剩余冻结：</span><span class="text-gray-700">{{ viewDetail.qty - (viewDetail.unfreezeQty || 0) }}</span></div>
          <div><span class="text-gray-500">冻结类型：</span><span class="text-gray-700">{{ freezeTypeMap[viewDetail.freezeType] || '-' }}</span></div>
          <div><span class="text-gray-500">状态：</span><span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(viewDetail.status)">{{ statusMap[viewDetail.status] }}</span></div>
          <div><span class="text-gray-500">冻结人：</span><span class="text-gray-700">{{ viewDetail.createBy || '-' }}</span></div>
          <div><span class="text-gray-500">冻结时间：</span><span class="text-gray-700">{{ viewDetail.createTime }}</span></div>
          <div><span class="text-gray-500">解冻人：</span><span class="text-gray-700">{{ viewDetail.unfreezeBy || '-' }}</span></div>
          <div><span class="text-gray-500">解冻时间：</span><span class="text-gray-700">{{ viewDetail.unfreezeTime || '-' }}</span></div>
          <div class="col-span-2"><span class="text-gray-500">冻结原因：</span><span class="text-gray-700">{{ viewDetail.reason || '-' }}</span></div>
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
import {computed, onMounted, ref, reactive} from "vue";
import {insertStockFreeze, selectStockFreezeByFreezeId, selectStockFreezeList, unfreezeStockFreeze} from "@/api/wms/stockFreeze.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import {selectGoodsList} from "@/api/wms/goods.js";
import {selectInventoryByGoodsId} from "@/api/wms/inventory.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage} from "@/utils/toast.js";

/*
 * ==================== 常量映射 ====================
 */
//状态(0冻结中 1已解冻), 冻结即时生效, 无审核流
const statusMap = {0: '冻结中', 1: '已解冻'}
//状态 tag 配色: 冻结中橙 / 已解冻绿
const statusTagClass = (status) => ({
  0: 'bg-amber-50 text-amber-600',
  1: 'bg-green-50 text-green-600'
}[status])
//冻结类型(1质量存疑 2客诉 3待报废 4其他)
const freezeTypeMap = {1: '质量存疑', 2: '客诉', 3: '待报废', 4: '其他'}

/*
 * ==================== 下拉数据源 ====================
 */
//仓库下拉(列表筛选 + 登记冻结共用)
const warehouseOptions = ref([])
//商品下拉
const goodsOptions = ref([])
//所选商品的库存分布(全部仓库, 冻结库存下拉按当前仓库过滤)
const invList = ref([])

const loadOptions = () => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  selectGoodsList({pageNum: 1, pageSize: 200}).then(res => { goodsOptions.value = res.rows || [] })
}

/*
 * ==================== 登记冻结 ====================
 */
const title = ref('')
const open = ref(false)
const saving = ref(false)
const errors = reactive({ warehouseId: '', goodsId: '', invId: '', qty: '', freezeType: '' })

const form = reactive({ warehouseId: '', goodsId: '', invId: null, locationId: '', batchNo: '', qty: null, freezeType: '', reason: '', remark: '' })

//用户手动切换仓库时: 清空商品关联的冻结库存维度, 旧仓库的维度不再可用
const onWarehouseChange = () => {
  invList.value = []
  form.goodsId = ''
  form.invId = null
  form.locationId = ''
  form.batchNo = ''
  form.qty = null
  errors.goodsId = ''
  errors.invId = ''
  errors.qty = ''
}

//商品变化: 清空冻结库存维度并重新拉取库存分布(冻结库存下拉的数据源)
const onGoodsChange = () => {
  form.invId = null
  form.locationId = ''
  form.batchNo = ''
  form.qty = null
  errors.invId = ''
  errors.qty = ''
  loadInv()
}

//拉取商品全部库存分布
const loadInv = () => {
  invList.value = []
  if (!form.goodsId) return
  selectInventoryByGoodsId(form.goodsId).then(res => {
    invList.value = res.data || []
  })
}

//单条库存记录的可用数量(在库-已冻结)
const availableOf = (inv) => (inv.qty || 0) - (inv.frozenQty || 0)

/*
 * 冻结库存下拉选项: 该商品在当前仓库的全部库存维度(库位+批次), 只列可用量 > 0 的记录。
 * inventory 按四维度唯一, 选项不会重复。
 */
const invOptions = computed(() => {
  if (!form.goodsId || !form.warehouseId) return []
  return invList.value.filter(i => i.warehouseId === form.warehouseId
      && i.goodsId === form.goodsId && availableOf(i) > 0)
})

//冻结库存选项文案: 库位编码 · 批次(无批次) · 可用量
const invLabel = (inv) => inv.locationCode + ' · ' + (inv.batchNo || '无批次') + ' · 可用' + availableOf(inv)

//当前选中的库存记录(数量上限校验用)
const selectedInv = computed(() => invList.value.find(i => i.inventoryId === form.invId))

//数量输入提示: 选中维度后提示可用上限
const qtyPlaceholder = computed(() => selectedInv.value ? '可用' + availableOf(selectedInv.value) : '请先选择冻结库存')

//选中冻结库存维度: 自动带出库位与批次, 数量重填(换维度后旧数量可能超限)
const onInvChange = () => {
  const inv = invList.value.find(i => i.inventoryId === form.invId)
  form.locationId = inv ? inv.locationId : ''
  form.batchNo = inv ? (inv.batchNo || '') : ''
  form.qty = null
  errors.qty = ''
}

const resetForm = () => {
  Object.assign(form, {warehouseId: '', goodsId: '', invId: null, locationId: '', batchNo: '', qty: null, freezeType: '', reason: '', remark: ''})
  invList.value = []
  errors.warehouseId = ''; errors.goodsId = ''; errors.invId = ''
  errors.qty = ''; errors.freezeType = ''
}

const handleInsert = () => {
  resetForm()
  open.value = true
  title.value = '登记冻结'
}

/*
 * 表单校验(内联手动): 仓库/商品/冻结库存/冻结类型必选, 数量为正整数且不超过维度可用量
 * 失败时字段标红并弹出第一条错误
 */
const validateForm = () => {
  errors.warehouseId = form.warehouseId ? '' : '请选择仓库'
  errors.goodsId = form.goodsId ? '' : '请选择商品'
  errors.invId = form.invId ? (selectedInv.value ? '' : '请重新选择冻结库存') : (form.goodsId ? '该仓库此商品无可用库存' : '请选择冻结库存')
  errors.freezeType = form.freezeType ? '' : '请选择冻结类型'

  if (form.qty === null || form.qty === '' || isNaN(form.qty)) {
    errors.qty = '请输入冻结数量'
  } else if (!Number.isInteger(Number(form.qty)) || Number(form.qty) <= 0) {
    errors.qty = '冻结数量必须为大于0的整数'
  } else if (selectedInv.value && Number(form.qty) > availableOf(selectedInv.value)) {
    errors.qty = '冻结数量不能超过该库存可用量(可用' + availableOf(selectedInv.value) + ')'
  }

  const first = errors.warehouseId || errors.goodsId || errors.invId || errors.qty || errors.freezeType
  if (first) {
    ElMessage.warning(first)
    return false
  }
  return true
}

const submitForm = () => {
  if (!validateForm()) return
  saving.value = true
  //组装提交数据: 库位/批次取自所选库存维度, 批次空值统一空串(与库存表"无批次存空串"约定一致)
  const data = {
    warehouseId: form.warehouseId,
    goodsId: form.goodsId,
    locationId: form.locationId,
    batchNo: form.batchNo || '',
    qty: form.qty === '' ? null : Number(form.qty),
    freezeType: form.freezeType,
    reason: form.reason,
    remark: form.remark
  }
  insertStockFreeze(data).then(() => {
    ElMessage.success('冻结成功, 冻结数量已生效')
    open.value = false
    getList()
  }).finally(() => { saving.value = false })
}

/*
 * ==================== 解冻 ====================
 */
const unfreezeOpen = ref(false)
const unfreezeSaving = ref(false)
const unfreezeRow = ref(null)
const unfreezeError = ref('')
const unfreezeForm = reactive({ freezeId: null, thisUnfreezeQty: null })

//剩余冻结量 = 冻结数量 - 累计已解冻
const remainOf = (row) => row.qty - (row.unfreezeQty || 0)

const handleUnfreeze = (row) => {
  unfreezeRow.value = row
  unfreezeForm.freezeId = row.freezeId
  unfreezeForm.thisUnfreezeQty = null
  unfreezeError.value = ''
  unfreezeOpen.value = true
}

//解冻校验: 数量为正整数且不超过剩余冻结量
const submitUnfreeze = () => {
  const qty = unfreezeForm.thisUnfreezeQty
  const remain = remainOf(unfreezeRow.value)
  if (qty === null || qty === '' || isNaN(qty)) {
    unfreezeError.value = '请输入解冻数量'
  } else if (!Number.isInteger(Number(qty)) || Number(qty) <= 0) {
    unfreezeError.value = '解冻数量必须为大于0的整数'
  } else if (Number(qty) > remain) {
    unfreezeError.value = '解冻数量不能超过剩余冻结量(剩余' + remain + ')'
  }
  if (unfreezeError.value) {
    ElMessage.warning(unfreezeError.value)
    return
  }
  unfreezeSaving.value = true
  unfreezeStockFreeze({
    freezeId: unfreezeForm.freezeId,
    thisUnfreezeQty: Number(qty)
  }).then(() => {
    ElMessage.success('解冻成功, 可用库存已恢复')
    unfreezeOpen.value = false
    getList()
  }).finally(() => { unfreezeSaving.value = false })
}

/*
 * ==================== 查看详情 ====================
 */
const viewOpen = ref(false)
const viewTitle = ref('')
const viewDetail = ref(null)

const handleView = (row) => {
  selectStockFreezeByFreezeId(row.freezeId).then(res => {
    viewDetail.value = res.data
    viewOpen.value = true
    viewTitle.value = '冻结记录详情 ' + res.data.freezeNo
  })
}

/*
 * ==================== 列表查询 ====================
 */
const query = ref({pageNum: 1, pageSize: 10, freezeNo: '', status: '', warehouseId: '', goodsKeyword: '', beginTime: '', endTime: ''})
const freezeList = ref([])
const total = ref(0)
const loading = ref(false)

const handleQuery = () => { query.value.pageNum = 1; getList() }

const resetQuery = () => {
  query.value.freezeNo = ''; query.value.status = ''
  query.value.warehouseId = ''; query.value.goodsKeyword = ''; query.value.beginTime = ''; query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectStockFreezeList(query.value).then(res => {
    freezeList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); loadOptions() })
</script>
