<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">调整单号</label>
        <input v-model="query.adjustNo" placeholder="请输入调整单号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">调整类型</label>
        <select v-model="query.adjustType" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-32 bg-white">
          <option value="">全部类型</option>
          <option v-for="(label, value) in adjustTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
        </select>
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
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增调整单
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
          <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">调整单号</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">调整类型</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">库位编码</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="w-[130px] px-3 py-3 text-center font-medium text-gray-600">批次号</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">调整数量</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">调整原因</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">制单人</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[220px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in adjustList" :key="row.adjustId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-700 font-medium">{{ row.adjustNo }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="adjustTypeTagClass(row.adjustType)">{{ adjustTypeMap[row.adjustType] || '-' }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.warehouseName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.locationCode || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode || '-' }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName || '-' }}</td>
          <!--无批次商品统一存空串, 展示为 --->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.batchNo || '-' }}</td>
          <!--带符号展示: 调增(正)绿、调减(负)红, 方向一目了然-->
          <td class="px-3 py-3 text-center font-medium" :class="row.qty > 0 ? 'text-green-600' : 'text-red-500'">{{ row.qty > 0 ? '+' + row.qty : row.qty }}</td>
          <td class="px-3 py-3 text-center text-gray-600 max-w-[200px] truncate" :title="row.reason">{{ row.reason || '-' }}</td>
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
              <button @click="handleSubmit(row)" class="text-blue-600 hover:text-blue-700 text-sm mr-3 font-medium">提交</button>
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm font-medium">取消</button>
            </template>
            <template v-else-if="row.status === 1">
              <button @click="handleAudit(row)" class="text-green-600 hover:text-green-700 text-sm mr-3 font-medium">审核</button>
              <button @click="handleReject(row)" class="text-amber-500 hover:text-amber-600 text-sm mr-3 font-medium">驳回</button>
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm font-medium">取消</button>
            </template>
            <template v-else-if="row.status === 2">
              <button @click="handleExecute(row)" class="text-green-600 hover:text-green-700 text-sm mr-3 font-medium">执行调整</button>
              <!--已审核未执行也允许取消: 审核后发现录错内容(如批次/库位)时可作废重录-->
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm font-medium">取消</button>
            </template>
          </td>
        </tr>
        <tr v-if="adjustList.length === 0"><td colspan="13" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 录单/修改对话框(单表结构, 一单调一个库存维度) -->
    <Modal :title="title" v-model="open" width="640px">
      <div class="grid grid-cols-1 gap-y-4">
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>调整类型</label>
          <select v-model.number="form.adjustType" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.adjustType ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'" @change="onTypeChange">
            <option v-for="(label, value) in formTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
          </select>
        </div>
        <!-- 类型说明: 帮助录单人理解符号规则, 数量符号由后端按类型最终裁定 -->
        <p class="text-xs text-gray-400 ml-[108px] -mt-2">
          {{ typeTip }}
        </p>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>仓库</label>
          <select v-model="form.warehouseId" @change="onWarehouseChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.warehouseId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择仓库</option>
            <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库位</label>
          <select v-model="form.locationId" @change="onLocationChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.warehouseId" :class="errors.locationId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">{{ form.warehouseId ? '请选择库位' : '先选仓库' }}</option>
            <option v-for="l in locationOptions" :key="l.locationId" :value="l.locationId">{{ l.locationCode }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>商品</label>
          <select v-model="form.goodsId" @change="onGoodsChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.goodsId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择商品</option>
            <option v-for="g in goodsOptions" :key="g.goodsId" :value="g.goodsId">{{ g.goodsCode }} {{ g.goodsName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>批次号</label>
          <!--报损(调减)必须命中该库位真实存在的库存维度, 批次强制从已有批次下拉中选, 从源头杜绝漏填导致执行被拦截-->
          <select v-if="form.adjustType === 1"
                  :key="form.batchNo + '-' + batchSelectOptions.length"
                  :value="form.batchNo"
                  @change="form.batchNo = $event.target.value"
                  class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20"
                  :class="errors.batchNo ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="__none__" disabled>{{ batchSelectOptions.length ? '请选择批次' : '该库位无可报损的批次库存' }}</option>
            <option v-for="inv in batchSelectOptions" :key="inv.inventoryId" :value="inv.batchNo">{{ inv.batchNo + ' (可用' + availableOf(inv) + ')' }}</option>
          </select>
          <!--调增类(报溢/赠品/其他)允许自由输入新批次(必填), 已有批次给 datalist 建议-->
          <template v-else>
            <input v-model="form.batchNo" list="batchNoOptions" placeholder="请输入批次号, 已有批次可从建议中选" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.batchNo ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <datalist id="batchNoOptions">
              <option v-for="inv in batchSuggestions" :key="inv.inventoryId" :value="inv.batchNo">{{ '可用' + availableOf(inv) }}</option>
            </datalist>
          </template>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>调整数量</label>
          <input v-model.number="form.qty" type="number" step="1" :min="form.adjustType === 6 ? -999999 : 1" :placeholder="form.adjustType === 6 ? '正数调增 / 负数调减' : '请输入数量'" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.qty ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>调整原因</label>
          <input v-model="form.reason" placeholder="请输入调整原因(账实修正留痕)" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.reason ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <input v-model="form.remark" placeholder="请输入备注" class="flex-1 h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
      </div>
      <template #footer>
        <button @click="submitForm" :disabled="saving" class="h-9 px-5 rounded-lg text-sm font-medium text-white transition-colors" :class="saving ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">{{ saving ? '保存中...' : '保存草稿' }}</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 查看详情对话框 -->
    <Modal :title="viewTitle" v-model="viewOpen" width="640px">
      <template v-if="viewDetail">
        <div class="grid grid-cols-2 gap-x-6 gap-y-3 text-sm bg-gray-50 rounded-lg p-4">
          <div><span class="text-gray-500">调整单号：</span><span class="text-gray-700 font-medium">{{ viewDetail.adjustNo }}</span></div>
          <div><span class="text-gray-500">调整类型：</span><span class="text-gray-700">{{ adjustTypeMap[viewDetail.adjustType] }}</span></div>
          <div><span class="text-gray-500">仓库：</span><span class="text-gray-700">{{ viewDetail.warehouseName || '-' }}</span></div>
          <div><span class="text-gray-500">库位编码：</span><span class="text-gray-700">{{ viewDetail.locationCode || '-' }}</span></div>
          <div><span class="text-gray-500">商品编码：</span><span class="text-gray-700">{{ viewDetail.goodsCode || '-' }}</span></div>
          <div><span class="text-gray-500">商品名称：</span><span class="text-gray-700">{{ viewDetail.goodsName || '-' }}</span></div>
          <div><span class="text-gray-500">批次号：</span><span class="text-gray-700">{{ viewDetail.batchNo || '无批次' }}</span></div>
          <div><span class="text-gray-500">调整数量：</span><span class="font-medium" :class="viewDetail.qty > 0 ? 'text-green-600' : 'text-red-500'">{{ viewDetail.qty > 0 ? '+' + viewDetail.qty : viewDetail.qty }}</span></div>
          <div><span class="text-gray-500">状态：</span><span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(viewDetail.status)">{{ statusMap[viewDetail.status] }}</span></div>
          <div><span class="text-gray-500">制单人：</span><span class="text-gray-700">{{ viewDetail.createBy || '-' }}</span></div>
          <div><span class="text-gray-500">创建时间：</span><span class="text-gray-700">{{ viewDetail.createTime }}</span></div>
          <div class="col-span-2"><span class="text-gray-500">调整原因：</span><span class="text-gray-700">{{ viewDetail.reason || '-' }}</span></div>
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
import {auditAdjust, cancelAdjust, deleteStockAdjustByAdjustIds, executeAdjust, insertStockAdjust, rejectAdjust, selectStockAdjustByAdjustId, selectStockAdjustList, submitAdjust, updateStockAdjust} from "@/api/wms/stockAdjust.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import {selectGoodsList} from "@/api/wms/goods.js";
import {selectLocationList} from "@/api/wms/location.js";
import {selectInventoryByGoodsId} from "@/api/wms/inventory.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

/*
 * ==================== 常量映射 ====================
 */
//调整类型(与后端 stock_adjust.adjust_type 对应; 盘盈/盘亏为盘点模块预留, 仅列表展示用)
const adjustTypeMap = {1: '报损', 2: '报溢', 3: '赠品', 4: '盘盈', 5: '盘亏', 6: '其他'}
//录单表单可选类型(盘盈/盘亏由盘点模块生成, 不开放手工录入)
const formTypeMap = {1: '报损', 2: '报溢', 3: '赠品', 6: '其他'}
//调整类型 tag 配色: 调减类(报损/盘亏)红 / 调增类(报溢/盘盈)绿 / 赠品蓝 / 其他灰
const adjustTypeTagClass = (type) => ({
  1: 'bg-red-50 text-red-500',
  2: 'bg-green-50 text-green-600',
  3: 'bg-blue-50 text-blue-600',
  4: 'bg-green-50 text-green-600',
  5: 'bg-red-50 text-red-500',
  6: 'bg-gray-100 text-gray-600'
}[type])
//单据状态(0草稿 1待审核 2已审核 3已执行 4已取消)
const statusMap = {0: '草稿', 1: '待审核', 2: '已审核', 3: '已执行', 4: '已取消'}
//状态 tag 配色: 草稿灰 / 待审核橙 / 已审核蓝 / 已执行绿 / 已取消红
const statusTagClass = (status) => ({
  0: 'bg-gray-100 text-gray-600',
  1: 'bg-amber-50 text-amber-600',
  2: 'bg-blue-50 text-blue-600',
  3: 'bg-green-50 text-green-600',
  4: 'bg-red-50 text-red-500'
}[status])
//类型说明文案(随所选类型联动): 数量符号规则(后端按类型最终裁定符号, 前端只录正数, "其他"可正可负)
const typeTip = computed(() => ({
  1: '报损: 库存损耗调减, 执行时校验可用库存后扣减',
  2: '报溢: 账外物资入账调增, 执行时累加库存',
  3: '赠品: 赠品入库调增, 执行时累加库存',
  6: '其他: 正数调增 / 负数调减, 由录单人自行决定方向'
}[form.adjustType] || ''))

/*
 * ==================== 下拉数据源 ====================
 */
//仓库下拉(列表筛选 + 录单共用)
const warehouseOptions = ref([])
//库位下拉(按所选仓库过滤)
const locationOptions = ref([])
//商品下拉
const goodsOptions = ref([])
//所选商品的库存分布(供批次输入框的 datalist 建议: 提示该维度真实存在的批次与可用量)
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
const errors = reactive({ adjustType: '', warehouseId: '', locationId: '', goodsId: '', batchNo: '', qty: '', reason: '' })

const form = reactive({ adjustId: null, adjustType: 1, warehouseId: '', locationId: '', goodsId: '', batchNo: '', qty: null, reason: '', remark: '' })

/*
 * 所选仓库变化时按仓库重新拉库位下拉(后端按 warehouseId 过滤)
 * 编辑回填仓库时同样会触发本 watch, 已回填的库位编码在下拉数据到位后正常显示, 不做清空
 */
watch(() => form.warehouseId, (warehouseId) => {
  locationOptions.value = []
  if (warehouseId) {
    selectLocationList({pageNum: 1, pageSize: 500, warehouseId: warehouseId}).then(res => {
      locationOptions.value = res.rows || []
    })
  }
})

//用户手动切换仓库时(模板 @change 触发): 清空已选库位与批次, 旧仓库的库位不再属于新仓库
const onWarehouseChange = () => {
  form.locationId = ''
  form.batchNo = ''
  invList.value = []
  errors.locationId = ''
  errors.batchNo = ''
}

//商品变化: 清空批次并重新拉取库存分布(批次下拉/建议的数据源)
const onGoodsChange = () => {
  form.batchNo = ''
  errors.batchNo = ''
  loadInv()
}

//库位变化: 旧库位的批次不属于新库位, 清空批次让用户重选
const onLocationChange = () => {
  form.batchNo = ''
  errors.batchNo = ''
}

//拉取商品全部库存分布(编辑回填时同样需要, 供批次建议使用)
const loadInv = () => {
  invList.value = []
  if (!form.goodsId) return
  selectInventoryByGoodsId(form.goodsId).then(res => { invList.value = res.data || [] })
}

//单条库存记录的可用数量(在库-冻结)
const availableOf = (inv) => (inv.qty || 0) - (inv.frozenQty || 0)

/*
 * 该维度(仓库+库位+商品)的全部库存记录(含"无批次"维度), 报损批次下拉的数据源。
 * inventory 按四维度唯一, 同一维度下最多一条记录, 所以批次选项不会重复。
 */
const locationInvOptions = computed(() => {
  if (!form.goodsId || !form.warehouseId || !form.locationId) return []
  return invList.value.filter(i => i.warehouseId === form.warehouseId && i.locationId === form.locationId && i.goodsId === form.goodsId)
})

/*
 * 批次建议列表(仅调增类手填批次时用于 datalist 提示): 只提示有批次的记录。
 */
const batchSuggestions = computed(() => locationInvOptions.value.filter(i => i.batchNo))

/*
 * 报损可选批次: 只含有批次的库存记录(批次必填, "无批次"空串记录不可作为报损维度)。
 */
const batchSelectOptions = computed(() => locationInvOptions.value.filter(i => i.batchNo))

//类型切换时清空数量(避免符号语义残留)并更新类型说明
const onTypeChange = () => {
  form.qty = null
  errors.qty = ''
  errors.adjustType = ''
}

const resetForm = () => {
  Object.assign(form, {adjustId: null, adjustType: 1, warehouseId: '', locationId: '', goodsId: '', batchNo: '', qty: null, reason: '', remark: ''})
  invList.value = []
  errors.adjustType = ''; errors.warehouseId = ''; errors.locationId = ''
  errors.goodsId = ''; errors.batchNo = ''; errors.qty = ''; errors.reason = ''
}

const handleInsert = () => {
  resetForm()
  open.value = true
  title.value = '新增调整单'
}

//修改(仅草稿): 先查详情回填
const handleUpdate = (row) => {
  resetForm()
  selectStockAdjustByAdjustId(row.adjustId).then(res => {
    const data = res.data
    Object.assign(form, {
      adjustId: data.adjustId,
      adjustType: data.adjustType,
      warehouseId: data.warehouseId,
      locationId: data.locationId,
      goodsId: data.goodsId,
      batchNo: data.batchNo || '',
      //回填展示带符号数量, 供录单人核对(后端保存前仍会按类型重新裁定符号)
      qty: data.qty,
      reason: data.reason || '',
      remark: data.remark || ''
    })
    //回填的行不会触发 @change, 手动拉库存分布供批次建议使用
    loadInv()
    open.value = true
    title.value = '修改调整单 ' + data.adjustNo
  })
}

/*
 * 表单校验(内联手动): 类型/仓库/库位/商品必选, 数量按类型校验符号, 原因必填
 * 失败时字段标红并弹出第一条错误
 */
const validateForm = () => {
  errors.adjustType = form.adjustType ? '' : '请选择调整类型'
  errors.warehouseId = form.warehouseId ? '' : '请选择仓库'
  errors.locationId = form.locationId ? '' : '请选择库位'
  errors.goodsId = form.goodsId ? '' : '请选择商品'
  errors.reason = form.reason && form.reason.trim() ? '' : '请输入调整原因'

  if (form.qty === null || form.qty === '' || isNaN(form.qty)) {
    errors.qty = '请输入调整数量'
  } else if (form.adjustType === 6) {
    //"其他"类型可正可负, 但不允许为 0
    errors.qty = Number(form.qty) === 0 ? '调整数量不能为 0' : ''
  } else {
    errors.qty = Number(form.qty) <= 0 ? '请输入大于 0 的数量' : ''
  }

  //批次号必填: 报损必须从该库位已有批次中选择, 调增可自由输入新批次但不可留空
  if (form.adjustType === 1) {
    errors.batchNo = !batchSelectOptions.value.length ? '该库位无可报损的批次库存'
        : (batchSelectOptions.value.some(i => i.batchNo === form.batchNo) ? '' : '请选择要报损的批次')
  } else {
    errors.batchNo = form.batchNo && form.batchNo.trim() ? '' : '请输入批次号'
  }

  const first = errors.adjustType || errors.warehouseId || errors.locationId || errors.goodsId || errors.batchNo || errors.qty || errors.reason
  if (first) {
    ElMessage.warning(first)
    return false
  }
  return true
}

const submitForm = () => {
  if (!validateForm()) return
  saving.value = true
  //组装提交数据: 数值兜底, 批次空值统一空串(与库存表"无批次存空串"约定一致), 符号由后端按类型裁定
  const data = {
    adjustId: form.adjustId,
    adjustType: form.adjustType,
    warehouseId: form.warehouseId,
    locationId: form.locationId,
    goodsId: form.goodsId,
    batchNo: form.batchNo || '',
    qty: form.qty === '' ? null : Number(form.qty),
    reason: form.reason,
    remark: form.remark
  }
  const request = data.adjustId != null ? updateStockAdjust(data) : insertStockAdjust(data)
  request.then(() => {
    ElMessage.success(data.adjustId != null ? '修改成功' : '新增成功, 调整单已保存为草稿')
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
  selectStockAdjustByAdjustId(row.adjustId).then(res => {
    viewDetail.value = res.data
    viewOpen.value = true
    viewTitle.value = '调整单详情 ' + res.data.adjustNo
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
    return api(row.adjustId)
  }).then(() => {
    ElMessage.success('操作成功')
    getList()
  }).catch(() => {})
}

const handleSubmit = (row) => changeStatus(row, "是否确认提交调整单 '" + row.adjustNo + "' 进行审核?", submitAdjust)

const handleAudit = (row) => changeStatus(row, "是否确认审核通过调整单 '" + row.adjustNo + "'? 审核通过后单据将锁定", auditAdjust)

const handleReject = (row) => changeStatus(row, "是否确认驳回调整单 '" + row.adjustNo + "'? 驳回后退回草稿可继续修改", rejectAdjust)

const handleCancel = (row) => changeStatus(row, "是否确认取消调整单 '" + row.adjustNo + "'? 取消后单据作废不可恢复", cancelAdjust)

const handleExecute = (row) => changeStatus(row, "是否确认执行调整 '" + row.adjustNo + "'? 执行后将变更库存且不可撤销, 调减时可用库存不足将被拦截", executeAdjust)

/*
 * ==================== 删除 ====================
 */
const handleDelete = (row) => {
  ElMessageBox.confirm("是否确认删除调整单 '" + row.adjustNo + "'?", '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return deleteStockAdjustByAdjustIds(row.adjustId)
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

/*
 * ==================== 列表查询 ====================
 */
const query = ref({pageNum: 1, pageSize: 10, adjustNo: '', adjustType: '', status: '', warehouseId: '', goodsKeyword: '', beginTime: '', endTime: ''})
const adjustList = ref([])
const total = ref(0)
const loading = ref(false)

const handleQuery = () => { query.value.pageNum = 1; getList() }

const resetQuery = () => {
  query.value.adjustNo = ''; query.value.adjustType = ''; query.value.status = ''
  query.value.warehouseId = ''; query.value.goodsKeyword = ''; query.value.beginTime = ''; query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectStockAdjustList(query.value).then(res => {
    adjustList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); loadOptions() })
</script>
