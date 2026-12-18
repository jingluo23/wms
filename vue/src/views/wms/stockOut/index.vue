<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">出库单号</label>
        <input v-model="query.stockOutNo" placeholder="请输入出库单号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">出库类型</label>
        <select v-model="query.outType" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36 bg-white">
          <option value="">全部类型</option>
          <option v-for="(label, value) in outTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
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
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增出库单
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
          <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">出库单号</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">出库类型</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">客户</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="w-[80px] px-3 py-3 text-center font-medium text-gray-600">总数量</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">制单人</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[250px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in stockOutList" :key="row.stockOutId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-700 font-medium">{{ row.stockOutNo }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="row.outType === 1 ? 'bg-[var(--color-primary-bg)] text-[var(--color-primary)]' : 'bg-gray-100 text-gray-600'">{{ outTypeMap[row.outType] }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.customerName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.warehouseName }}</td>
          <td class="px-3 py-3 text-center text-gray-700">{{ row.totalQty }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(row.status)">{{ statusMap[row.status] }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.createBy || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.createTime }}</td>
          <td class="px-3 py-3 text-center whitespace-nowrap">
            <button @click="handleView(row)" class="text-gray-600 hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">明细</button>
            <button @click="handlePrint(row)" class="text-gray-600 hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">打印</button>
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
              <button @click="handleExecute(row)" class="text-green-600 hover:text-green-700 text-sm font-medium">执行出库</button>
            </template>
          </td>
        </tr>
        <tr v-if="stockOutList.length === 0"><td colspan="9" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 录单/修改对话框 -->
    <Modal :title="title" v-model="open" width="860px">
      <!-- 主单信息区 -->
      <div class="grid grid-cols-2 gap-x-6 gap-y-4 mb-4">
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>出库类型</label>
          <select v-model.number="form.outType" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.outType ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'" @change="onTypeChange">
            <option v-for="(label, value) in outTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
          </select>
        </div>
        <!-- 客户: 仅销售出库显示, 其余类型没有往来对象 -->
        <div v-if="form.outType === 1" class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>客户</label>
          <select v-model="form.customerId" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.customerId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择客户</option>
            <option v-for="c in customerOptions" :key="c.customerId" :value="c.customerId">{{ c.customerName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>仓库</label>
          <select v-model="form.warehouseId" @change="onWarehouseChange" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.warehouseId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择仓库</option>
            <option v-for="w in warehouseOptions" :key="w.warehouseId" :value="w.warehouseId">{{ w.warehouseName }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <input v-model="form.remark" placeholder="请输入备注" class="flex-1 h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
      </div>
      <p v-if="errors.main" class="text-xs text-red-500 mb-2 ml-[108px]">{{ errors.main }}</p>

      <!-- 明细区 -->
      <div class="border border-gray-200 rounded-lg overflow-x-auto">
        <table class="w-full text-sm min-w-[780px]">
          <thead class="bg-gray-50">
          <tr>
            <th class="w-[240px] px-2 py-2.5 text-center font-medium text-gray-600"><span class="text-red-500 mr-0.5">*</span>商品</th>
            <th class="w-[100px] px-2 py-2.5 text-center font-medium text-gray-600"><span class="text-red-500 mr-0.5">*</span>数量</th>
            <th class="w-[190px] px-2 py-2.5 text-center font-medium text-gray-600">批次号</th>
            <th class="w-[200px] px-2 py-2.5 text-center font-medium text-gray-600"><span class="text-red-500 mr-0.5">*</span>拣货库位</th>
            <th class="w-[50px] px-2 py-2.5 text-center font-medium text-gray-600">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, index) in form.itemList" :key="index" class="border-t border-gray-100" :class="errorRows.has(index) ? 'bg-red-50/60' : ''">
            <td class="px-2 py-2">
              <select v-model="row.goodsId" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none bg-white focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20" @change="onGoodsChange(row)">
                <option value="">选择商品</option>
                <option v-for="g in goodsOptions" :key="g.goodsId" :value="g.goodsId">{{ g.goodsCode }} {{ g.goodsName }}</option>
              </select>
            </td>
            <td class="px-2 py-2">
              <input v-model.number="row.qty" type="number" min="1" placeholder="数量" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
            </td>
            <!-- 批次下拉: 选定商品+库位后联动出该维度真实有货的批次(与库存表的批次维度一致);
                 默认选项即"无批次"(空串), 该库位不存在空串维度库存时禁用, 避免选到必然出库失败的维度 -->
            <td class="px-2 py-2">
              <select v-model="row.batchNo" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none bg-white focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!row.locationId">
                <option value="" :disabled="row.locationId && !hasEmptyBatch(row)">{{ row.locationId ? '无批次' : '先选库位' }}</option>
                <option v-for="inv in batchOptionsFor(row).filter(i => i.batchNo)" :key="inv.inventoryId" :value="inv.batchNo">{{ inv.batchNo }} (可用{{ availableOf(inv) }})</option>
              </select>
            </td>
            <!-- 库位下拉: 选定商品后只显示该商品在本仓库有库存的库位并展示可用量, 引导选到真实有货维度 -->
            <td class="px-2 py-2">
              <select v-model="row.locationId" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none bg-white focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.warehouseId" @change="onRowLocationChange(row)">
                <option value="">{{ locationPlaceholder(row) }}</option>
                <option v-for="l in locationOptionsFor(row)" :key="l.locationId" :value="l.locationId">{{ l.locationCode }}{{ l.avail != null ? ' (可用' + l.avail + ')' : '' }}</option>
              </select>
            </td>
            <td class="px-2 py-2 text-center">
              <button @click="removeItem(index)" class="text-red-500 hover:text-red-600 text-sm" title="删除本行">删除</button>
            </td>
          </tr>
          <tr v-if="form.itemList.length === 0"><td colspan="5" class="px-3 py-8 text-center text-gray-400">尚未添加明细, 点击下方按钮添加</td></tr>
          </tbody>
        </table>
      </div>
      <button @click="addItem" class="mt-2 h-8 px-3 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-dashed border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors">
        + 添加明细
      </button>
      <p v-if="errors.items" class="text-xs text-red-500 mt-2">{{ errors.items }}</p>

      <template #footer>
        <button @click="submitForm" :disabled="saving" class="h-9 px-5 rounded-lg text-sm font-medium text-white transition-colors" :class="saving ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">{{ saving ? '保存中...' : '保存草稿' }}</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 查看明细对话框 -->
    <Modal :title="viewTitle" v-model="viewOpen" width="820px">
      <template v-if="viewDetail">
        <!-- 主单摘要 -->
        <div class="grid grid-cols-3 gap-x-6 gap-y-2 text-sm bg-gray-50 rounded-lg p-4 mb-4">
          <div><span class="text-gray-500">出库单号：</span><span class="text-gray-700 font-medium">{{ viewDetail.stockOutNo }}</span></div>
          <div><span class="text-gray-500">出库类型：</span><span class="text-gray-700">{{ outTypeMap[viewDetail.outType] }}</span></div>
          <div><span class="text-gray-500">客户：</span><span class="text-gray-700">{{ viewDetail.customerName || '-' }}</span></div>
          <div><span class="text-gray-500">仓库：</span><span class="text-gray-700">{{ viewDetail.warehouseName }}</span></div>
          <div><span class="text-gray-500">总数量：</span><span class="text-gray-700">{{ viewDetail.totalQty }}</span></div>
          <div><span class="text-gray-500">状态：</span><span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(viewDetail.status)">{{ statusMap[viewDetail.status] }}</span></div>
          <div class="col-span-3"><span class="text-gray-500">备注：</span><span class="text-gray-700">{{ viewDetail.remark || '-' }}</span></div>
        </div>
        <!-- 明细表格(只读) -->
        <div class="border border-gray-200 rounded-lg overflow-x-auto">
          <table class="w-full text-sm min-w-[720px]">
            <thead class="bg-gray-50">
            <tr>
              <th class="px-3 py-2.5 text-center font-medium text-gray-600">商品编码</th>
              <th class="px-3 py-2.5 text-center font-medium text-gray-600">商品名称</th>
              <th class="px-3 py-2.5 text-center font-medium text-gray-600">规格型号</th>
              <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">单位</th>
              <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">数量</th>
              <th class="w-[130px] px-3 py-2.5 text-center font-medium text-gray-600">批次号</th>
              <th class="w-[110px] px-3 py-2.5 text-center font-medium text-gray-600">拣货库位</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="item in viewDetail.itemList" :key="item.itemId" class="border-t border-gray-100">
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.goodsCode }}</td>
              <td class="px-3 py-2.5 text-center">{{ item.goodsName }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.spec || '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.unit || '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-700 font-medium">{{ item.qty }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.batchNo || '无批次' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.locationCode }}</td>
            </tr>
            </tbody>
          </table>
        </div>
      </template>
      <template #footer>
        <button @click="handlePrintFromView" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">打印</button>
        <button @click="viewOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">关闭</button>
      </template>
    </Modal>

    <!-- 打印预览对话框: 展示仿纸质单据(单头+明细+合计+签字栏), 确认后调起浏览器打印 -->
    <Modal title="出库单打印预览" v-model="printOpen" width="860px">
      <template v-if="printDetail">
        <div ref="printArea" class="print-doc">
          <!-- 单头 -->
          <p class="print-doc-title">出 库 单</p>
          <div class="print-doc-no">
            <span>单号：{{ printDetail.stockOutNo }}</span>
            <span>打印时间：{{ printTime }}</span>
          </div>
          <div class="print-doc-info">
            <div><span class="print-doc-label">出库类型：</span><span class="print-doc-value">{{ outTypeMap[printDetail.outType] }}</span></div>
            <div><span class="print-doc-label">客户：</span><span class="print-doc-value">{{ printDetail.customerName || '-' }}</span></div>
            <div><span class="print-doc-label">仓库：</span><span class="print-doc-value">{{ printDetail.warehouseName }}</span></div>
            <div><span class="print-doc-label">状态：</span><span class="print-doc-value">{{ statusMap[printDetail.status] }}</span></div>
            <div><span class="print-doc-label">制单人：</span><span class="print-doc-value">{{ printDetail.createBy || '-' }}</span></div>
            <div><span class="print-doc-label">创建时间：</span><span class="print-doc-value">{{ printDetail.createTime }}</span></div>
            <div><span class="print-doc-label">总数量：</span><span class="print-doc-value">{{ printDetail.totalQty }}</span></div>
            <div><span class="print-doc-label">备注：</span><span class="print-doc-value">{{ printDetail.remark || '-' }}</span></div>
          </div>
          <!-- 明细表格(出库明细无单价/效期字段) -->
          <table class="print-doc-table">
            <thead>
            <tr>
              <th class="c-xs">序号</th>
              <th>商品编码</th>
              <th>商品名称</th>
              <th>规格型号</th>
              <th class="c-sm">单位</th>
              <th class="c-sm">数量</th>
              <th>批次号</th>
              <th class="c-sm">拣货库位</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="(item, index) in printDetail.itemList" :key="item.itemId">
              <td>{{ index + 1 }}</td>
              <td>{{ item.goodsCode }}</td>
              <td class="left">{{ item.goodsName }}</td>
              <td>{{ item.spec || '-' }}</td>
              <td>{{ item.unit || '-' }}</td>
              <td>{{ item.qty }}</td>
              <td>{{ item.batchNo || '无批次' }}</td>
              <td>{{ item.locationCode }}</td>
            </tr>
            </tbody>
            <tfoot>
            <tr>
              <td colspan="5">合计</td>
              <td>{{ printDetail.totalQty }}</td>
              <td colspan="2"></td>
            </tr>
            </tfoot>
          </table>
          <!-- 签字栏 -->
          <div class="print-doc-sign">
            <div class="print-doc-sign-item">制单人：<span class="print-doc-sign-line"></span></div>
            <div class="print-doc-sign-item">审核人：<span class="print-doc-sign-line"></span></div>
            <div class="print-doc-sign-item">仓管员：<span class="print-doc-sign-line"></span></div>
            <div class="print-doc-sign-item">提货人：<span class="print-doc-sign-line"></span></div>
          </div>
        </div>
      </template>
      <template #footer>
        <button @click="doPrint" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">打印</button>
        <button @click="printOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">关闭</button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import {onMounted, ref, reactive, watch} from "vue";
import {auditStockOut, cancelStockOut, deleteStockOutByStockOutIds, executeStockOut, insertStockOut, rejectStockOut, selectStockOutByStockOutId, selectStockOutList, submitStockOut, updateStockOut} from "@/api/wms/stockOut.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import {selectGoodsList} from "@/api/wms/goods.js";
import {selectCustomerList} from "@/api/wms/customer.js";
import {selectLocationList} from "@/api/wms/location.js";
import {selectInventoryByGoodsId} from "@/api/wms/inventory.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";
import {printElement} from "@/utils/print.js";

/*
 * ==================== 常量映射 ====================
 */
//出库类型(与后端 stock_out.out_type 对应)
const outTypeMap = {1: '销售出库', 2: '调拨出库', 3: '报废出库', 4: '其他出库'}
//单据状态(0草稿 1待审核 2已审核 3已出库 4已取消)
const statusMap = {0: '草稿', 1: '待审核', 2: '已审核', 3: '已出库', 4: '已取消'}
//状态 tag 配色: 草稿灰 / 待审核橙 / 已审核蓝 / 已出库绿 / 已取消红
const statusTagClass = (status) => ({
  0: 'bg-gray-100 text-gray-600',
  1: 'bg-amber-50 text-amber-600',
  2: 'bg-blue-50 text-blue-600',
  3: 'bg-green-50 text-green-600',
  4: 'bg-red-50 text-red-500'
}[status])

/*
 * ==================== 下拉数据源 ====================
 */
//仓库下拉(列表筛选 + 录单主单共用)
const warehouseOptions = ref([])
//客户下拉(销售出库, customer 表无启停概念列全部)
const customerOptions = ref([])
//商品下拉(明细行)
const goodsOptions = ref([])
//库位下拉(明细行兜底数据: 未选商品时按主单仓库列出全部库位)
const locationOptions = ref([])

const loadOptions = () => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  selectCustomerList({pageNum: 1, pageSize: 100}).then(res => { customerOptions.value = res.rows || [] })
  selectGoodsList({pageNum: 1, pageSize: 200}).then(res => { goodsOptions.value = res.rows || [] })
}

/*
 * ==================== 录单/修改 ====================
 */
const title = ref('')
const open = ref(false)
const saving = ref(false)
const errors = reactive({ outType: '', customerId: '', warehouseId: '', main: '', items: '' })
//校验失败的明细行索引(整行标红提示)
const errorRows = reactive(new Set())

const form = reactive({ stockOutId: null, outType: 1, customerId: '', warehouseId: '', remark: '', itemList: [] })

/*
 * 主单仓库变化时按仓库重新拉库位下拉(后端按 warehouseId 过滤)
 * 注意: 这里只负责拉库位, 不清空明细行已选库位 ——
 * 编辑回填仓库时同样会触发本 watch, 清空会把已回填的明细库位抹掉;
 * 用户手动切换仓库的清空动作放在模板 @change 里单独处理
 */
watch(() => form.warehouseId, (warehouseId) => {
  locationOptions.value = []
  if (warehouseId) {
    selectLocationList({pageNum: 1, pageSize: 500, warehouseId: warehouseId}).then(res => {
      locationOptions.value = res.rows || []
    })
  }
})

//用户手动切换仓库时(模板 @change 触发): 清空明细行已选库位与批次, 旧仓库的库位不再属于新仓库
const onWarehouseChange = () => {
  form.itemList.forEach(row => { row.locationId = ''; row.batchNo = '' })
}

//新增空白明细行(_inv 缓存该商品的库存分布, 供库位/批次联动下拉使用)
const addItem = () => {
  form.itemList.push({goodsId: '', qty: null, batchNo: '', locationId: '', _inv: null})
}

//删除明细行
const removeItem = (index) => {
  form.itemList.splice(index, 1)
  errorRows.clear()
}

//出库类型切换时清空客户(仅销售出库有客户)
const onTypeChange = () => {
  form.customerId = ''
  errors.customerId = ''
}

/*
 * ==================== 明细行库存联动 ====================
 * 出库与入库最大的交互差异: 录单时就引导用户选到"真实有货"的库存维度。
 * 选商品 → 拉取该商品全部库存分布缓存到 row._inv;
 * 库位下拉按"主单仓库"过滤 _inv, 只显示有库存的库位并展示可用量(= qty - frozenQty);
 * 批次下拉按"主单仓库 + 已选库位"过滤 _inv, 只显示该维度真实存在的批次。
 * 库存可能在录单到执行之间变化, 执行出库时后端仍做强校验兜底。
 */
//商品变化: 清空该行库位/批次选择并拉取库存分布
const onGoodsChange = (row) => {
  row.locationId = ''
  row.batchNo = ''
  row._inv = null
  loadRowInv(row)
}

//拉取明细行商品的库存分布(编辑回填时也逐行调用)
const loadRowInv = (row) => {
  if (!row.goodsId) return
  selectInventoryByGoodsId(row.goodsId).then(res => { row._inv = res.data || [] })
}

//换库位后批次重选
const onRowLocationChange = (row) => {
  row.batchNo = ''
}

//单条库存记录的可用数量
const availableOf = (inv) => (inv.qty || 0) - (inv.frozenQty || 0)

/*
 * 库位下拉选项:
 * 未选商品(或库存分布未加载完) → 兜底显示主单仓库全部库位(同入库行为);
 * 选了商品 → 按 _inv 过滤主单仓库, 按库位合并各批次可用量, 只显示有货库位
 */
const locationOptionsFor = (row) => {
  if (!row.goodsId || !row._inv) return locationOptions.value
  const map = new Map()
  row._inv.filter(i => i.warehouseId === form.warehouseId).forEach(i => {
    const prev = map.get(i.locationId)
    if (prev) {
      prev.avail += availableOf(i)
    } else {
      map.set(i.locationId, {locationId: i.locationId, locationCode: i.locationCode, avail: availableOf(i)})
    }
  })
  return Array.from(map.values())
}

//库位下拉的占位文案: 引导用户先选仓库/商品, 明确提示"无库存"
const locationPlaceholder = (row) => {
  if (!form.warehouseId) return '先选仓库'
  if (row.goodsId && row._inv && locationOptionsFor(row).length === 0) return '该商品在本仓库无库存'
  return row.goodsId ? '选择有库存的库位' : '选择库位'
}

/*
 * 批次下拉选项: 主单仓库 + 已选库位下的全部批次库存记录
 * (inventory 按"仓库+库位+商品+批次"唯一, 每条记录就是一个可出库的批次维度)
 */
const batchOptionsFor = (row) => {
  if (!row._inv) return []
  return row._inv.filter(i => i.warehouseId === form.warehouseId && i.locationId === row.locationId)
}

//该库位是否存在"无批次"(空串)维度的库存, 决定批次下拉是否提供"无批次"选项
const hasEmptyBatch = (row) => batchOptionsFor(row).some(i => !i.batchNo)

const resetForm = () => {
  Object.assign(form, {stockOutId: null, outType: 1, customerId: '', warehouseId: '', remark: '', itemList: []})
  errors.outType = ''; errors.customerId = ''; errors.warehouseId = ''; errors.main = ''; errors.items = ''
  errorRows.clear()
}

const handleInsert = () => {
  resetForm()
  addItem()
  open.value = true
  title.value = '新增出库单'
}

//修改(仅草稿): 先查详情回填主单与明细, 逐行拉库存分布供联动下拉
const handleUpdate = (row) => {
  resetForm()
  selectStockOutByStockOutId(row.stockOutId).then(res => {
    const data = res.data
    Object.assign(form, {
      stockOutId: data.stockOutId,
      outType: data.outType,
      customerId: data.customerId != null ? data.customerId : '',
      warehouseId: data.warehouseId,
      remark: data.remark || '',
      itemList: (data.itemList || []).map(item => ({
        goodsId: item.goodsId,
        qty: item.qty,
        batchNo: item.batchNo || '',
        locationId: item.locationId,
        _inv: null
      }))
    })
    //回填的行不会触发 @change, 手动逐行拉库存分布
    form.itemList.forEach(r => loadRowInv(r))
    open.value = true
    title.value = '修改出库单 ' + data.stockOutNo
  })
}

/*
 * 表单校验: 主单(类型/客户/仓库) + 明细逐行(商品/数量/库位)
 * 失败的明细行索引进 errorRows 整行标红, 同时弹出第一个错误信息
 */
const validateForm = () => {
  errors.outType = form.outType ? '' : '出库类型不能为空'
  errors.warehouseId = form.warehouseId ? '' : '仓库不能为空'
  errors.customerId = form.outType === 1 && !form.customerId ? '销售出库必须选择客户' : ''
  errorRows.clear()

  if (!form.itemList.length) {
    errors.items = '请至少添加一条出库明细'
    ElMessage.warning(errors.items)
    return false
  }
  for (let i = 0; i < form.itemList.length; i++) {
    const row = form.itemList[i]
    const rowNo = '第' + (i + 1) + '行'
    if (!row.goodsId) { markRowError(i, rowNo + '请选择商品'); return false }
    if (row.qty === null || row.qty === '' || row.qty <= 0) { markRowError(i, rowNo + '出库数量必须大于0'); return false }
    if (!row.locationId) { markRowError(i, rowNo + '请选择拣货库位'); return false }
  }
  errors.items = ''
  if (errors.outType || errors.customerId || errors.warehouseId) {
    ElMessage.warning(errors.outType || errors.customerId || errors.warehouseId)
    return false
  }
  return true
}

const markRowError = (index, message) => {
  errorRows.clear()
  errorRows.add(index)
  errors.items = message
  ElMessage.warning(message)
}

const submitForm = () => {
  if (!validateForm()) return
  saving.value = true
  //组装提交数据: 数值兜底, 批次空值统一空串(与库存表"无批次存空串"约定一致), 不带 _inv 缓存
  const data = {
    stockOutId: form.stockOutId,
    outType: form.outType,
    customerId: form.outType === 1 ? form.customerId : null,
    warehouseId: form.warehouseId,
    remark: form.remark,
    itemList: form.itemList.map(row => ({
      goodsId: row.goodsId,
      qty: row.qty === '' ? null : Number(row.qty),
      batchNo: row.batchNo || '',
      locationId: row.locationId
    }))
  }
  const request = data.stockOutId != null ? updateStockOut(data) : insertStockOut(data)
  request.then(() => {
    ElMessage.success(data.stockOutId != null ? '修改成功' : '新增成功, 出库单已保存为草稿')
    open.value = false
    getList()
  }).finally(() => { saving.value = false })
}

/*
 * ==================== 查看明细 ====================
 */
const viewOpen = ref(false)
const viewTitle = ref('')
const viewDetail = ref(null)

const handleView = (row) => {
  selectStockOutByStockOutId(row.stockOutId).then(res => {
    viewDetail.value = res.data
    viewOpen.value = true
    viewTitle.value = '出库单明细 ' + res.data.stockOutNo
  })
}

/*
 * ==================== 打印 ====================
 */
const printOpen = ref(false)
const printDetail = ref(null)
//打印区域根节点(printElement 只打印该节点, 弹窗按钮/遮罩不会进入打印页)
const printArea = ref(null)
//打印时间(打开预览时生成, 展示在单据上)
const printTime = ref('')

//列表入口: 拉详情后打开打印预览
const handlePrint = (row) => {
  selectStockOutByStockOutId(row.stockOutId).then(res => {
    openPrintPreview(res.data)
  })
}

//查看明细对话框入口: 直接复用已加载的明细数据, 无需再次请求
const handlePrintFromView = () => { openPrintPreview(viewDetail.value) }

//填充打印数据并打开预览
const openPrintPreview = (detail) => {
  printDetail.value = detail
  printTime.value = formatPrintTime()
  printOpen.value = true
}

//当前时间格式化 yyyy-MM-dd HH:mm:ss
const formatPrintTime = () => {
  const now = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
      + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds())
}

//调起浏览器打印(隐藏 iframe 方式, 见 utils/print.js)
const doPrint = () => printElement(printArea.value)

/*
 * ==================== 状态流转 ====================
 */
//统一的状态流转入口: 确认弹窗 → 调接口 → 刷新列表
const changeStatus = (row, message, api) => {
  ElMessageBox.confirm(message, '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return api(row.stockOutId)
  }).then(() => {
    ElMessage.success('操作成功')
    getList()
  }).catch(() => {})
}

const handleSubmit = (row) => changeStatus(row, "是否确认提交出库单 '" + row.stockOutNo + "' 进行审核?", submitStockOut)

const handleAudit = (row) => changeStatus(row, "是否确认审核通过出库单 '" + row.stockOutNo + "'? 审核通过后明细将锁定", auditStockOut)

const handleReject = (row) => changeStatus(row, "是否确认驳回出库单 '" + row.stockOutNo + "'? 驳回后退回草稿可继续修改", rejectStockOut)

const handleCancel = (row) => changeStatus(row, "是否确认取消出库单 '" + row.stockOutNo + "'? 取消后单据作废不可恢复", cancelStockOut)

const handleExecute = (row) => changeStatus(row, "是否确认执行出库 '" + row.stockOutNo + "'? 执行后将扣减库存且不可撤销, 可用库存不足将被拦截", executeStockOut)

/*
 * ==================== 删除 ====================
 */
const handleDelete = (row) => {
  ElMessageBox.confirm("是否确认删除出库单 '" + row.stockOutNo + "'?", '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return deleteStockOutByStockOutIds(row.stockOutId)
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

/*
 * ==================== 列表查询 ====================
 */
const query = ref({pageNum: 1, pageSize: 10, stockOutNo: '', outType: '', status: '', warehouseId: '', beginTime: '', endTime: ''})
const stockOutList = ref([])
const total = ref(0)
const loading = ref(false)

const handleQuery = () => { query.value.pageNum = 1; getList() }

const resetQuery = () => {
  query.value.stockOutNo = ''; query.value.outType = ''; query.value.status = ''
  query.value.warehouseId = ''; query.value.beginTime = ''; query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectStockOutList(query.value).then(res => {
    stockOutList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); loadOptions() })
</script>
