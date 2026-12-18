<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">盘点单号</label>
        <input v-model="query.checkNo" placeholder="请输入盘点单号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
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
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增盘点单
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
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">盘点单号</th>
          <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">盘点范围</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">明细条数</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">制单人</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
          <th class="w-[230px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in checkList" :key="row.checkId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-700 font-medium">{{ row.checkNo }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="scopeTagClass(row.scope)" :title="scopeText(row)">{{ scopeText(row) }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.warehouseName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.totalItems }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(row.status)">{{ statusMap[row.status] }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.createBy || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500 whitespace-nowrap">{{ row.createTime }}</td>
          <td class="px-3 py-3 text-center text-gray-600 max-w-[200px] truncate" :title="row.remark">{{ row.remark || '-' }}</td>
          <td class="px-3 py-3 text-center whitespace-nowrap">
            <button @click="handleView(row)" class="text-gray-600 hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">详情</button>
            <template v-if="row.status === 0">
              <button @click="handleStart(row)" class="text-blue-600 hover:text-blue-700 text-sm mr-3 font-medium">开始盘点</button>
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm mr-3 font-medium">取消</button>
              <button @click="handleDelete(row)" class="text-red-500 hover:text-red-600 text-sm font-medium">删除</button>
            </template>
            <template v-else-if="row.status === 1">
              <button @click="handleEntry(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">盘点录入</button>
              <button @click="handleSubmit(row)" class="text-green-600 hover:text-green-700 text-sm mr-3 font-medium">提交</button>
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm font-medium">取消</button>
            </template>
            <template v-else-if="row.status === 2">
              <button @click="handleAudit(row)" class="text-green-600 hover:text-green-700 text-sm mr-3 font-medium">审核</button>
              <button @click="handleReject(row)" class="text-amber-500 hover:text-amber-600 text-sm mr-3 font-medium">驳回</button>
              <button @click="handleCancel(row)" class="text-gray-400 hover:text-gray-600 text-sm font-medium">取消</button>
            </template>
          </td>
        </tr>
        <tr v-if="checkList.length === 0"><td colspan="9" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 新增盘点单对话框: 选仓库 + 盘点范围, 后端按范围对当前库存生成账面快照 -->
    <Modal :title="title" v-model="open" width="720px">
      <div class="grid grid-cols-1 gap-y-4">
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>仓库</label>
          <select v-model="form.warehouseId" @change="onWarehouseChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.warehouseId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择仓库</option>
            <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>盘点范围</label>
          <div class="flex-1 flex gap-4">
            <label v-for="(label, value) in scopeMap" :key="value" class="flex items-center gap-1.5 text-sm text-gray-700 cursor-pointer">
              <input type="radio" name="scope" :value="Number(value)" v-model="form.scope" @change="onScopeChange" class="accent-[var(--color-primary)]"/>{{ label }}
            </label>
          </div>
        </div>
        <!-- 范围联动: 按库区出库区下拉(按所选仓库过滤) -->
        <div v-if="form.scope === 2" class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库区</label>
          <select v-model="form.areaId" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.areaId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">{{ form.warehouseId ? '请选择库区' : '先选仓库' }}</option>
            <option v-for="a in areaOptions" :key="a.areaId" :value="a.areaId">{{ a.areaCode }} {{ a.areaName }}</option>
          </select>
        </div>
        <!-- 范围联动: 按分类出分类下拉(树形缩进, 含子分类) -->
        <div v-if="form.scope === 3" class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>商品分类</label>
          <select v-model="form.categoryId" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.categoryId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择分类(含其子分类)</option>
            <option v-for="c in categoryFlatOptions" :key="c.categoryId" :value="c.categoryId">{{ c.label }}</option>
          </select>
        </div>
        <!-- 范围联动: 按指定商品出多选清单 -->
        <div v-if="form.scope === 4" class="flex items-start gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0 pt-1.5"><span class="text-red-500 mr-0.5">*</span>选择商品</label>
          <div class="flex-1 rounded-lg border p-3" :class="errors.goodsIds ? 'border-red-400' : 'border-gray-300'">
            <p class="text-xs text-gray-400 mb-2">已选 {{ form.goodsIds.length }} 个商品, 仅对所选商品的在库库存生成盘点明细</p>
            <div class="grid grid-cols-2 gap-y-1.5 gap-x-4 max-h-48 overflow-y-auto">
              <label v-for="g in goodsOptions" :key="g.goodsId" class="flex items-center gap-1.5 text-sm text-gray-700 cursor-pointer truncate">
                <input type="checkbox" :value="g.goodsId" v-model="form.goodsIds" class="accent-[var(--color-primary)]"/>
                <span class="truncate" :title="g.goodsCode + ' ' + g.goodsName">{{ g.goodsCode }} {{ g.goodsName }}</span>
              </label>
            </div>
          </div>
        </div>
        <!-- 范围说明: 帮助录单人理解快照口径 -->
        <p class="text-xs text-gray-400 ml-[108px]" :class="form.scope === 4 ? '-mt-0' : '-mt-2'">{{ scopeTip }}</p>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <input v-model="form.remark" placeholder="请输入备注" class="flex-1 h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
      </div>
      <template #footer>
        <button @click="submitForm" :disabled="saving" class="h-9 px-5 rounded-lg text-sm font-medium text-white transition-colors" :class="saving ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">{{ saving ? '创建中...' : '创建盘点单' }}</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 盘点录入对话框: 逐条录入实盘数量, 可多次保存进度, 全部录入后才能提交 -->
    <Modal :title="entryTitle" v-model="entryOpen" width="960px">
      <template v-if="entryCheck">
        <div class="grid grid-cols-3 gap-x-6 gap-y-2 text-sm bg-gray-50 rounded-lg p-3 mb-3">
          <div><span class="text-gray-500">盘点单号：</span><span class="text-gray-700 font-medium">{{ entryCheck.checkNo }}</span></div>
          <div><span class="text-gray-500">盘点范围：</span><span class="text-gray-700">{{ scopeText(entryCheck) }}</span></div>
          <div><span class="text-gray-500">录入进度：</span><span :class="enteredCount === entryItems.length ? 'text-green-600 font-medium' : 'text-amber-600 font-medium'">{{ enteredCount }} / {{ entryItems.length }}</span></div>
        </div>
        <div class="border border-gray-200 rounded-lg overflow-y-auto max-h-[55vh]">
          <table class="w-full text-sm">
            <thead class="bg-gray-50 sticky top-0 z-10">
            <tr>
              <th class="w-[50px] px-2 py-2.5 text-center font-medium text-gray-600">#</th>
              <th class="w-[100px] px-2 py-2.5 text-center font-medium text-gray-600">库位编码</th>
              <th class="w-[100px] px-2 py-2.5 text-center font-medium text-gray-600">商品编码</th>
              <th class="px-2 py-2.5 text-center font-medium text-gray-600">商品名称</th>
              <th class="w-[120px] px-2 py-2.5 text-center font-medium text-gray-600">批次号</th>
              <th class="w-[90px] px-2 py-2.5 text-center font-medium text-gray-600">账面数量</th>
              <th class="w-[130px] px-2 py-2.5 text-center font-medium text-gray-600">实盘数量</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="(item, index) in entryItems" :key="item.itemId" class="border-t border-gray-100">
              <td class="px-2 py-2 text-center text-gray-400">{{ index + 1 }}</td>
              <td class="px-2 py-2 text-center text-gray-600">{{ item.locationCode || '-' }}</td>
              <td class="px-2 py-2 text-center text-gray-600">{{ item.goodsCode || '-' }}</td>
              <td class="px-2 py-2 text-center">{{ item.goodsName || '-' }}</td>
              <!--无批次商品统一存空串, 展示为 无批次-->
              <td class="px-2 py-2 text-center text-gray-600">{{ item.batchNo || '无批次' }}</td>
              <td class="px-2 py-2 text-center text-gray-700 font-medium">{{ item.bookQty }}</td>
              <td class="px-2 py-2 text-center">
                <input v-model.number="item.actualQty" type="number" min="0" step="1" placeholder="未录入" class="w-24 h-8 px-2 rounded-lg border text-sm text-center outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="item.actualQty === null || item.actualQty === '' || item.actualQty === undefined ? 'border-gray-300 focus:border-[var(--color-primary)]' : (item.actualQty < 0 ? 'border-red-400' : 'border-green-300 focus:border-[var(--color-primary)]')"/>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </template>
      <template #footer>
        <button @click="saveEntry(true)" :disabled="entrySaving" class="h-9 px-5 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors mr-2" :class="{ 'opacity-50 cursor-not-allowed': entrySaving }">{{ entrySaving ? '保存中...' : '保存进度' }}</button>
        <button @click="submitEntry" :disabled="entrySaving" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-green-600 hover:bg-green-700 transition-colors mr-2" :class="{ 'opacity-50 cursor-not-allowed': entrySaving }">完成提交</button>
        <button @click="entryOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">关闭</button>
      </template>
    </Modal>

    <!-- 查看详情对话框: 主单信息 + 明细(实盘列状态≥1显示, 差异列状态≥2显示) -->
    <Modal :title="viewTitle" v-model="viewOpen" width="960px">
      <template v-if="viewDetail">
        <div class="grid grid-cols-3 gap-x-6 gap-y-3 text-sm bg-gray-50 rounded-lg p-4 mb-3">
          <div><span class="text-gray-500">盘点单号：</span><span class="text-gray-700 font-medium">{{ viewDetail.checkNo }}</span></div>
          <div><span class="text-gray-500">盘点范围：</span><span class="text-gray-700">{{ scopeText(viewDetail) }}</span></div>
          <div><span class="text-gray-500">仓库：</span><span class="text-gray-700">{{ viewDetail.warehouseName || '-' }}</span></div>
          <div>
            <span class="text-gray-500">状态：</span><span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(viewDetail.status)">{{ statusMap[viewDetail.status] }}</span>
          </div>
          <div><span class="text-gray-500">明细条数：</span><span class="text-gray-700">{{ viewDetail.totalItems }}</span></div>
          <div><span class="text-gray-500">制单人：</span><span class="text-gray-700">{{ viewDetail.createBy || '-' }}</span></div>
          <div><span class="text-gray-500">创建时间：</span><span class="text-gray-700">{{ viewDetail.createTime }}</span></div>
          <div class="col-span-2"><span class="text-gray-500">备注：</span><span class="text-gray-700">{{ viewDetail.remark || '-' }}</span></div>
        </div>
        <div class="border border-gray-200 rounded-lg overflow-y-auto max-h-[50vh]">
          <table class="w-full text-sm">
            <thead class="bg-gray-50 sticky top-0 z-10">
            <tr>
              <th class="w-[50px] px-2 py-2.5 text-center font-medium text-gray-600">#</th>
              <th class="w-[100px] px-2 py-2.5 text-center font-medium text-gray-600">库位编码</th>
              <th class="w-[100px] px-2 py-2.5 text-center font-medium text-gray-600">商品编码</th>
              <th class="px-2 py-2.5 text-center font-medium text-gray-600">商品名称</th>
              <th class="w-[120px] px-2 py-2.5 text-center font-medium text-gray-600">批次号</th>
              <th class="w-[90px] px-2 py-2.5 text-center font-medium text-gray-600">账面数量</th>
              <th v-if="viewDetail.status >= 1" class="w-[90px] px-2 py-2.5 text-center font-medium text-gray-600">实盘数量</th>
              <th v-if="viewDetail.status >= 2" class="w-[100px] px-2 py-2.5 text-center font-medium text-gray-600">差异数量</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="(item, index) in (viewDetail.itemList || [])" :key="item.itemId" class="border-t border-gray-100">
              <td class="px-2 py-2 text-center text-gray-400">{{ index + 1 }}</td>
              <td class="px-2 py-2 text-center text-gray-600">{{ item.locationCode || '-' }}</td>
              <td class="px-2 py-2 text-center text-gray-600">{{ item.goodsCode || '-' }}</td>
              <td class="px-2 py-2 text-center">{{ item.goodsName || '-' }}</td>
              <td class="px-2 py-2 text-center text-gray-600">{{ item.batchNo || '无批次' }}</td>
              <td class="px-2 py-2 text-center text-gray-700 font-medium">{{ item.bookQty }}</td>
              <td v-if="viewDetail.status >= 1" class="px-2 py-2 text-center text-gray-700">{{ item.actualQty ?? '-' }}</td>
              <td v-if="viewDetail.status >= 2" class="px-2 py-2 text-center font-medium" :class="diffClass(item.diffQty)">{{ diffText(item.diffQty) }}</td>
            </tr>
            </tbody>
          </table>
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
import {auditCheck, cancelCheck, deleteStockCheckByCheckIds, insertStockCheck, rejectCheck, saveCheckItems, selectStockCheckByCheckId, selectStockCheckList, startCheck, submitCheck} from "@/api/wms/stockCheck.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import {selectAreaByWarehouseId} from "@/api/wms/area.js";
import {selectCategoryList} from "@/api/wms/category.js";
import {selectGoodsList} from "@/api/wms/goods.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

/*
 * ==================== 常量映射 ====================
 */
//盘点范围(与后端 stock_check.scope 对应)
const scopeMap = {1: '全仓', 2: '按库区', 3: '按分类', 4: '指定商品'}
//盘点范围 tag 配色: 全仓蓝 / 库区青 / 分类紫 / 指定商品橙
const scopeTagClass = (scope) => ({
  1: 'bg-blue-50 text-blue-600',
  2: 'bg-cyan-50 text-cyan-600',
  3: 'bg-purple-50 text-purple-600',
  4: 'bg-orange-50 text-orange-600'
}[scope])
//单据状态(0待盘点 1盘点中 2待审核 3已完成 4已取消)
const statusMap = {0: '待盘点', 1: '盘点中', 2: '待审核', 3: '已完成', 4: '已取消'}
//状态 tag 配色: 待盘点灰 / 盘点中橙 / 待审核蓝 / 已完成绿 / 已取消红
const statusTagClass = (status) => ({
  0: 'bg-gray-100 text-gray-600',
  1: 'bg-amber-50 text-amber-600',
  2: 'bg-blue-50 text-blue-600',
  3: 'bg-green-50 text-green-600',
  4: 'bg-red-50 text-red-500'
}[status])
//列表/详情的范围描述(库区/分类联表带出名称直接拼接)
const scopeText = (row) => {
  if (row.scope === 1) return '全仓'
  if (row.scope === 2) return row.areaName ? '库区·' + row.areaName : '按库区'
  if (row.scope === 3) return row.categoryName ? '分类·' + row.categoryName : '按分类'
  return '指定商品'
}
//范围说明文案(随所选范围联动): 提示快照口径, 账外物资走库存调整报溢
const scopeTip = computed(() => ({
  1: '对所选仓库全部在库库存(数量大于0)生成盘点明细, 创建时固化账面快照',
  2: '仅对所选库区下各库位的在库库存生成盘点明细',
  3: '对所选分类及其全部子分类下商品的在库库存生成盘点明细',
  4: '仅对所选商品的在库库存生成盘点明细; 账外物资请走库存调整「报溢」处理'
}[form.scope] || ''))
//差异展示: 盘盈绿 / 盘亏红 / 一致灰
const diffClass = (diff) => diff > 0 ? 'text-green-600' : (diff < 0 ? 'text-red-500' : 'text-gray-400')
const diffText = (diff) => diff > 0 ? '+' + diff : (diff ?? '-')

/*
 * ==================== 下拉数据源 ====================
 */
//仓库下拉(列表筛选 + 新增共用)
const warehouseOptions = ref([])
//库区下拉(按所选仓库过滤, 范围=按库区时)
const areaOptions = ref([])
//分类下拉(平铺组树后拍平带缩进, 范围=按分类时)
const categoryFlatOptions = ref([])
//商品多选清单(范围=指定商品时)
const goodsOptions = ref([])

const loadOptions = () => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  selectGoodsList({pageNum: 1, pageSize: 200}).then(res => { goodsOptions.value = res.rows || [] })
  //分类: 平铺数据 → 组树 → 深度优先拍平(子分类加缩进)
  selectCategoryList({}).then(res => {
    const tree = buildTree(res.rows || [], 0)
    const flat = []
    flattenTree(tree, 0, flat)
    categoryFlatOptions.value = flat
  })
}

//平铺分类组树(parentId=0 为顶级)
const buildTree = (list, parentId) => {
  const children = []
  for (const c of list) {
    if (c.parentId === parentId) {
      children.push({...c, children: buildTree(list, c.categoryId)})
    }
  }
  return children
}

//树深度优先拍平, 每层缩进一个全角空格
const flattenTree = (tree, depth, flat) => {
  for (const node of tree) {
    flat.push({categoryId: node.categoryId, label: '\u3000'.repeat(depth) + node.categoryName})
    if (node.children && node.children.length) {
      flattenTree(node.children, depth + 1, flat)
    }
  }
}

/*
 * ==================== 新增盘点单 ====================
 */
const title = ref('')
const open = ref(false)
const saving = ref(false)
const errors = reactive({warehouseId: '', areaId: '', categoryId: '', goodsIds: ''})

const form = reactive({warehouseId: '', scope: 1, areaId: '', categoryId: '', goodsIds: [], remark: ''})

//仓库变化: 范围=按库区时重新拉库区下拉并清空已选库区
const onWarehouseChange = () => {
  form.areaId = ''
  errors.areaId = ''
  areaOptions.value = []
  if (form.warehouseId && form.scope === 2) {
    selectAreaByWarehouseId(form.warehouseId).then(res => { areaOptions.value = res.data || [] })
  }
}

//范围切换: 清空旧范围字段(库存快照口径随范围变化), 按需预载库区下拉
const onScopeChange = () => {
  form.areaId = ''
  form.categoryId = ''
  form.goodsIds = []
  errors.areaId = ''; errors.categoryId = ''; errors.goodsIds = ''
  if (form.scope === 2 && form.warehouseId && !areaOptions.value.length) {
    selectAreaByWarehouseId(form.warehouseId).then(res => { areaOptions.value = res.data || [] })
  }
}

const resetForm = () => {
  Object.assign(form, {warehouseId: '', scope: 1, areaId: '', categoryId: '', goodsIds: [], remark: ''})
  areaOptions.value = []
  errors.warehouseId = ''; errors.areaId = ''; errors.categoryId = ''; errors.goodsIds = ''
}

const handleInsert = () => {
  resetForm()
  open.value = true
  title.value = '新增盘点单'
}

/*
 * 表单校验(内联手动): 仓库必选, 范围字段按所选范围必填
 * 失败时字段标红并弹出第一条错误
 */
const validateForm = () => {
  errors.warehouseId = form.warehouseId ? '' : '请选择仓库'
  errors.areaId = form.scope === 2 && !form.areaId ? '请选择库区' : ''
  errors.categoryId = form.scope === 3 && !form.categoryId ? '请选择商品分类' : ''
  errors.goodsIds = form.scope === 4 && !form.goodsIds.length ? '请至少选择一个商品' : ''

  const first = errors.warehouseId || errors.areaId || errors.categoryId || errors.goodsIds
  if (first) {
    ElMessage.warning(first)
    return false
  }
  return true
}

const submitForm = () => {
  if (!validateForm()) return
  saving.value = true
  //组装提交数据: 指定商品ID集合序列化为逗号分隔字符串(后端解析去重)
  const data = {
    warehouseId: form.warehouseId,
    scope: form.scope,
    areaId: form.scope === 2 ? form.areaId : null,
    categoryId: form.scope === 3 ? form.categoryId : null,
    goodsIds: form.scope === 4 ? form.goodsIds.join(',') : null,
    remark: form.remark
  }
  insertStockCheck(data).then(() => {
    ElMessage.success('创建成功, 已按范围生成账面快照')
    open.value = false
    getList()
  }).finally(() => { saving.value = false })
}

/*
 * ==================== 盘点录入 ====================
 */
const entryOpen = ref(false)
const entryTitle = ref('')
const entrySaving = ref(false)
//主单概要(录入框顶部展示)
const entryCheck = ref(null)
//录入中的明细(含 actualQty 输入值)
const entryItems = ref([])

//已录入条数(实盘数非空即视为已录入)
const enteredCount = computed(() => {
  let count = 0
  for (const item of entryItems.value) {
    if (item.actualQty !== null && item.actualQty !== '' && item.actualQty !== undefined) {
      count++
    }
  }
  return count
})

//打开录入框: 拉详情回填明细(已录的实盘数原样带出, 支持中断续盘)
const handleEntry = (row) => {
  selectStockCheckByCheckId(row.checkId).then(res => {
    entryCheck.value = res.data
    entryItems.value = res.data.itemList || []
    entryOpen.value = true
    entryTitle.value = '盘点录入 ' + res.data.checkNo
  })
}

/*
 * 保存实盘进度: 空输入统一传 null(未录入), 允许部分保存
 * 提交前本地校验负数, 后端仍会兜底校验
 */
const saveEntry = (tip) => {
  const itemList = []
  for (const item of entryItems.value) {
    const actual = (item.actualQty === '' || item.actualQty === undefined) ? null : item.actualQty
    if (actual !== null && (isNaN(actual) || actual < 0)) {
      ElMessage.warning("商品'" + item.goodsName + "'的实盘数量不能为负数")
      return
    }
    itemList.push({itemId: item.itemId, actualQty: actual})
  }
  entrySaving.value = true
  saveCheckItems({checkId: entryCheck.value.checkId, itemList: itemList}).then(() => {
    if (tip) ElMessage.success('进度已保存, 可随时回来继续录入')
  }).finally(() => { entrySaving.value = false })
}

//完成提交: 先保存最新录入 → 本地校验全部已录 → 确认弹窗(带盘盈盘亏统计) → 提交
const submitEntry = () => {
  if (enteredCount.value < entryItems.value.length) {
    ElMessage.warning('还有 ' + (entryItems.value.length - enteredCount.value) + ' 条明细未录入实盘数量, 全部录入后才能提交')
    return
  }
  //现场统计差异, 确认弹窗让审核人/盘点人心里有数
  let gain = 0, loss = 0
  for (const item of entryItems.value) {
    const diff = (item.actualQty || 0) - item.bookQty
    if (diff > 0) gain++
    else if (diff < 0) loss++
  }
  ElMessageBox.confirm("已录入 " + entryItems.value.length + " 条明细, 其中盘盈 " + gain + " 条、盘亏 " + loss + " 条、账实一致 " + (entryItems.value.length - gain - loss) + " 条。是否确认提交审核?", '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return saveCheckItems({checkId: entryCheck.value.checkId, itemList: buildSaveList()})
  }).then(() => {
    return submitCheck(entryCheck.value.checkId)
  }).then(() => {
    ElMessage.success('提交成功, 差异清单已生成, 待审核确认')
    entryOpen.value = false
    getList()
  }).catch(() => {})
}

//把录入区的明细整理为保存接口需要的 itemId + actualQty 列表
const buildSaveList = () => {
  const itemList = []
  for (const item of entryItems.value) {
    const actual = (item.actualQty === '' || item.actualQty === undefined) ? null : item.actualQty
    itemList.push({itemId: item.itemId, actualQty: actual})
  }
  return itemList
}

/*
 * ==================== 查看详情 ====================
 */
const viewOpen = ref(false)
const viewTitle = ref('')
const viewDetail = ref(null)

const handleView = (row) => {
  selectStockCheckByCheckId(row.checkId).then(res => {
    viewDetail.value = res.data
    viewOpen.value = true
    viewTitle.value = '盘点单详情 ' + res.data.checkNo
  })
}

/*
 * ==================== 状态流转 ====================
 */
//统一的状态流转入口: 确认弹窗 → 调接口 → 刷新列表
const changeStatus = (row, message, api, successMsg) => {
  ElMessageBox.confirm(message, '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return api(row.checkId)
  }).then(() => {
    ElMessage.success(successMsg || '操作成功')
    getList()
  }).catch(() => {})
}

const handleStart = (row) => changeStatus(row, "是否确认开始盘点 '" + row.checkNo + "'? 开始后进入盘点中状态, 可录入实盘数量", startCheck, '已开始盘点')

const handleSubmit = (row) => changeStatus(row, "是否确认提交盘点单 '" + row.checkNo + "'? 提交前请确保全部明细已录入实盘数量", submitCheck, '提交成功, 待审核确认')

//审核确认前先拉详情统计差异, 让审核人对调账规模心中有数
const handleAudit = (row) => {
  selectStockCheckByCheckId(row.checkId).then(res => {
    const items = res.data.itemList || []
    let gain = 0, loss = 0
    for (const item of items) {
      if (item.diffQty > 0) gain++
      else if (item.diffQty < 0) loss++
    }
    return ElMessageBox.confirm("盘点单 '" + row.checkNo + "' 共 " + items.length + " 条明细, 其中盘盈 " + gain + " 条、盘亏 " + loss + " 条、账实一致 " + (items.length - gain - loss) + " 条。是否确认审核通过? 审核后差异将自动调整库存并写入流水, 不可撤销", '系统提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
  }).then(() => {
    return auditCheck(row.checkId)
  }).then(() => {
    ElMessage.success('审核通过, 差异已自动调账并写入库存流水')
    getList()
  }).catch(() => {})
}

const handleReject = (row) => changeStatus(row, "是否确认驳回盘点单 '" + row.checkNo + "'? 驳回后退回盘点中, 可修正实盘数量后重新提交", rejectCheck, '已驳回, 退回盘点中')

const handleCancel = (row) => changeStatus(row, "是否确认取消盘点单 '" + row.checkNo + "'? 取消后单据作废不可恢复(审核前取消不影响库存)", cancelCheck, '已取消')

/*
 * ==================== 删除 ====================
 */
const handleDelete = (row) => {
  ElMessageBox.confirm("是否确认删除盘点单 '" + row.checkNo + "'? 仅待盘点状态可删除", '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return deleteStockCheckByCheckIds(row.checkId)
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

/*
 * ==================== 列表查询 ====================
 */
const query = ref({pageNum: 1, pageSize: 10, checkNo: '', status: '', warehouseId: '', beginTime: '', endTime: ''})
const checkList = ref([])
const total = ref(0)
const loading = ref(false)

const handleQuery = () => { query.value.pageNum = 1; getList() }

const resetQuery = () => {
  query.value.checkNo = ''; query.value.status = ''
  query.value.warehouseId = ''; query.value.beginTime = ''; query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectStockCheckList(query.value).then(res => {
    checkList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); loadOptions() })
</script>
