<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">入库单号</label>
        <input v-model="query.stockInNo" placeholder="请输入入库单号" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">入库类型</label>
        <select v-model="query.inType" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-36 bg-white">
          <option value="">全部类型</option>
          <option v-for="(label, value) in inTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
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
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增入库单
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
          <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">入库单号</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">入库类型</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">供应商/客户</th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">仓库</th>
          <th class="w-[80px] px-3 py-3 text-center font-medium text-gray-600">总数量</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">状态</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">制单人</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[250px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in stockInList" :key="row.stockInId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <td class="px-3 py-3 text-center text-gray-700 font-medium">{{ row.stockInNo }}</td>
          <td class="px-3 py-3 text-center">
            <span class="inline-block px-2 py-0.5 rounded text-xs" :class="row.inType === 1 ? 'bg-[var(--color-primary-bg)] text-[var(--color-primary)]' : 'bg-gray-100 text-gray-600'">{{ inTypeMap[row.inType] }}</span>
          </td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.bizName || '-' }}</td>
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
              <button @click="handleExecute(row)" class="text-green-600 hover:text-green-700 text-sm font-medium">执行入库</button>
            </template>
          </td>
        </tr>
        <tr v-if="stockInList.length === 0"><td colspan="9" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 录单/修改对话框 -->
    <Modal :title="title" v-model="open" width="960px">
      <!-- 主单信息区 -->
      <div class="grid grid-cols-2 gap-x-6 gap-y-4 mb-4">
        <div class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>入库类型</label>
          <select v-model.number="form.inType" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.inType ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'" @change="onTypeChange">
            <option v-for="(label, value) in inTypeMap" :key="value" :value="Number(value)">{{ label }}</option>
          </select>
        </div>
        <!-- 往来对象: 类型联动 —— 采购入库选供应商, 退货入库选客户, 调拨/其他不显示 -->
        <div v-if="form.inType === 1 || form.inType === 2" class="flex items-center gap-3">
          <label class="w-24 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>{{ form.inType === 1 ? '供应商' : '客户' }}</label>
          <select v-model="form.bizId" class="flex-1 h-9 px-3 rounded-lg border text-sm outline-none bg-white focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.bizId ? 'border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
            <option value="">请选择{{ form.inType === 1 ? '供应商' : '客户' }}</option>
            <option v-for="biz in (form.inType === 1 ? supplierOptions : customerOptions)" :key="biz.supplierId || biz.customerId" :value="biz.supplierId || biz.customerId">{{ biz.supplierName || biz.customerName }}</option>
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
        <table class="w-full text-sm min-w-[980px]">
          <thead class="bg-gray-50">
          <tr>
            <th class="w-[240px] px-2 py-2.5 text-center font-medium text-gray-600"><span class="text-red-500 mr-0.5">*</span>商品</th>
            <th class="w-[90px] px-2 py-2.5 text-center font-medium text-gray-600"><span class="text-red-500 mr-0.5">*</span>数量</th>
            <th class="w-[110px] px-2 py-2.5 text-center font-medium text-gray-600">单价</th>
            <th class="w-[130px] px-2 py-2.5 text-center font-medium text-gray-600">批次号</th>
            <th class="w-[150px] px-2 py-2.5 text-center font-medium text-gray-600">生产日期</th>
            <th class="w-[150px] px-2 py-2.5 text-center font-medium text-gray-600">失效日期</th>
            <th class="w-[150px] px-2 py-2.5 text-center font-medium text-gray-600"><span class="text-red-500 mr-0.5">*</span>上架库位</th>
            <th class="w-[50px] px-2 py-2.5 text-center font-medium text-gray-600">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, index) in form.itemList" :key="index" class="border-t border-gray-100" :class="errorRows.has(index) ? 'bg-red-50/60' : ''">
            <td class="px-2 py-2">
              <select v-model="row.goodsId" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none bg-white focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20">
                <option value="">选择商品</option>
                <option v-for="g in goodsOptions" :key="g.goodsId" :value="g.goodsId">{{ g.goodsCode }} {{ g.goodsName }}</option>
              </select>
            </td>
            <td class="px-2 py-2">
              <input v-model.number="row.qty" type="number" min="1" placeholder="数量" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
            </td>
            <td class="px-2 py-2">
              <input v-model.number="row.price" type="number" min="0" step="0.01" placeholder="选填" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
            </td>
            <td class="px-2 py-2">
              <input v-model="row.batchNo" placeholder="选填" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
            </td>
            <td class="px-2 py-2">
              <input v-model="row.productionDate" type="date" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
            </td>
            <td class="px-2 py-2">
              <input v-model="row.expireDate" type="date" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
            </td>
            <td class="px-2 py-2">
              <select v-model="row.locationId" class="w-full h-8 px-2 rounded-lg border border-gray-300 text-sm outline-none bg-white focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20" :disabled="!form.warehouseId">
                <option value="">{{ form.warehouseId ? '选择库位' : '先选仓库' }}</option>
                <option v-for="l in locationOptions" :key="l.locationId" :value="l.locationId">{{ l.locationCode }}</option>
              </select>
            </td>
            <td class="px-2 py-2 text-center">
              <button @click="removeItem(index)" class="text-red-500 hover:text-red-600 text-sm" title="删除本行">删除</button>
            </td>
          </tr>
          <tr v-if="form.itemList.length === 0"><td colspan="8" class="px-3 py-8 text-center text-gray-400">尚未添加明细, 点击下方按钮添加</td></tr>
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
    <Modal :title="viewTitle" v-model="viewOpen" width="900px">
      <template v-if="viewDetail">
        <!-- 主单摘要 -->
        <div class="grid grid-cols-3 gap-x-6 gap-y-2 text-sm bg-gray-50 rounded-lg p-4 mb-4">
          <div><span class="text-gray-500">入库单号：</span><span class="text-gray-700 font-medium">{{ viewDetail.stockInNo }}</span></div>
          <div><span class="text-gray-500">入库类型：</span><span class="text-gray-700">{{ inTypeMap[viewDetail.inType] }}</span></div>
          <div><span class="text-gray-500">{{ viewDetail.inType === 2 ? '客户' : '供应商' }}：</span><span class="text-gray-700">{{ viewDetail.bizName || '-' }}</span></div>
          <div><span class="text-gray-500">仓库：</span><span class="text-gray-700">{{ viewDetail.warehouseName }}</span></div>
          <div><span class="text-gray-500">总数量：</span><span class="text-gray-700">{{ viewDetail.totalQty }}</span></div>
          <div><span class="text-gray-500">状态：</span><span class="inline-block px-2 py-0.5 rounded text-xs" :class="statusTagClass(viewDetail.status)">{{ statusMap[viewDetail.status] }}</span></div>
          <div class="col-span-3"><span class="text-gray-500">备注：</span><span class="text-gray-700">{{ viewDetail.remark || '-' }}</span></div>
        </div>
        <!-- 明细表格(只读) -->
        <div class="border border-gray-200 rounded-lg overflow-x-auto">
          <table class="w-full text-sm min-w-[860px]">
            <thead class="bg-gray-50">
            <tr>
              <th class="px-3 py-2.5 text-center font-medium text-gray-600">商品编码</th>
              <th class="px-3 py-2.5 text-center font-medium text-gray-600">商品名称</th>
              <th class="px-3 py-2.5 text-center font-medium text-gray-600">规格型号</th>
              <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">单位</th>
              <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">数量</th>
              <th class="w-[90px] px-3 py-2.5 text-center font-medium text-gray-600">单价</th>
              <th class="w-[110px] px-3 py-2.5 text-center font-medium text-gray-600">批次号</th>
              <th class="w-[100px] px-3 py-2.5 text-center font-medium text-gray-600">生产日期</th>
              <th class="w-[100px] px-3 py-2.5 text-center font-medium text-gray-600">失效日期</th>
              <th class="w-[100px] px-3 py-2.5 text-center font-medium text-gray-600">上架库位</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="item in viewDetail.itemList" :key="item.itemId" class="border-t border-gray-100">
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.goodsCode }}</td>
              <td class="px-3 py-2.5 text-center">{{ item.goodsName }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.spec || '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.unit || '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-700 font-medium">{{ item.qty }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.price != null ? item.price : '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-600">{{ item.batchNo || '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-500">{{ item.productionDate || '-' }}</td>
              <td class="px-3 py-2.5 text-center text-gray-500">{{ item.expireDate || '-' }}</td>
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
    <Modal title="入库单打印预览" v-model="printOpen" width="900px">
      <template v-if="printDetail">
        <div ref="printArea" class="print-doc">
          <!-- 单头 -->
          <p class="print-doc-title">入 库 单</p>
          <div class="print-doc-no">
            <span>单号：{{ printDetail.stockInNo }}</span>
            <span>打印时间：{{ printTime }}</span>
          </div>
          <div class="print-doc-info">
            <div><span class="print-doc-label">入库类型：</span><span class="print-doc-value">{{ inTypeMap[printDetail.inType] }}</span></div>
            <div><span class="print-doc-label">{{ printDetail.inType === 2 ? '客户' : '供应商' }}：</span><span class="print-doc-value">{{ printDetail.bizName || '-' }}</span></div>
            <div><span class="print-doc-label">仓库：</span><span class="print-doc-value">{{ printDetail.warehouseName }}</span></div>
            <div><span class="print-doc-label">状态：</span><span class="print-doc-value">{{ statusMap[printDetail.status] }}</span></div>
            <div><span class="print-doc-label">制单人：</span><span class="print-doc-value">{{ printDetail.createBy || '-' }}</span></div>
            <div><span class="print-doc-label">创建时间：</span><span class="print-doc-value">{{ printDetail.createTime }}</span></div>
            <div><span class="print-doc-label">总数量：</span><span class="print-doc-value">{{ printDetail.totalQty }}</span></div>
            <div><span class="print-doc-label">备注：</span><span class="print-doc-value">{{ printDetail.remark || '-' }}</span></div>
          </div>
          <!-- 明细表格 -->
          <table class="print-doc-table">
            <thead>
            <tr>
              <th class="c-xs">序号</th>
              <th>商品编码</th>
              <th>商品名称</th>
              <th>规格型号</th>
              <th class="c-sm">单位</th>
              <th class="c-sm">数量</th>
              <th class="c-sm">单价</th>
              <th class="c-sm">金额</th>
              <th>批次号</th>
              <th class="c-md">生产日期</th>
              <th class="c-md">失效日期</th>
              <th class="c-sm">上架库位</th>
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
              <td>{{ item.price != null ? item.price : '-' }}</td>
              <td>{{ itemAmountText(item) }}</td>
              <td>{{ item.batchNo || '-' }}</td>
              <td>{{ item.productionDate || '-' }}</td>
              <td>{{ item.expireDate || '-' }}</td>
              <td>{{ item.locationCode }}</td>
            </tr>
            </tbody>
            <tfoot>
            <tr>
              <td colspan="5">合计</td>
              <td>{{ printDetail.totalQty }}</td>
              <td>-</td>
              <td>{{ totalAmount || '-' }}</td>
              <td colspan="4"></td>
            </tr>
            </tfoot>
          </table>
          <!-- 签字栏 -->
          <div class="print-doc-sign">
            <div class="print-doc-sign-item">制单人：<span class="print-doc-sign-line"></span></div>
            <div class="print-doc-sign-item">审核人：<span class="print-doc-sign-line"></span></div>
            <div class="print-doc-sign-item">仓管员：<span class="print-doc-sign-line"></span></div>
            <div class="print-doc-sign-item">送货人：<span class="print-doc-sign-line"></span></div>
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
import {computed, onMounted, ref, reactive, watch} from "vue";
import {auditStockIn, cancelStockIn, deleteStockInByStockInIds, executeStockIn, insertStockIn, rejectStockIn, selectStockInByStockInId, selectStockInList, submitStockIn, updateStockIn} from "@/api/wms/stockIn.js";
import {selectWarehouseAll} from "@/api/wms/warehouse.js";
import {selectGoodsList} from "@/api/wms/goods.js";
import {selectSupplierList} from "@/api/wms/supplier.js";
import {selectCustomerList} from "@/api/wms/customer.js";
import {selectLocationList} from "@/api/wms/location.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";
import {printElement} from "@/utils/print.js";

/*
 * ==================== 常量映射 ====================
 */
//入库类型(与后端 stock_in.in_type 对应)
const inTypeMap = {1: '采购入库', 2: '销售退货入库', 3: '调拨入库', 4: '其他入库'}
//单据状态(0草稿 1待审核 2已审核 3已入库 4已取消)
const statusMap = {0: '草稿', 1: '待审核', 2: '已审核', 3: '已入库', 4: '已取消'}
//状态 tag 配色: 草稿灰 / 待审核橙 / 已审核蓝 / 已入库绿 / 已取消红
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
//供应商下拉(采购入库)
const supplierOptions = ref([])
//客户下拉(退货入库)
const customerOptions = ref([])
//商品下拉(明细行)
const goodsOptions = ref([])
//库位下拉(明细行, 按主单仓库联动过滤)
const locationOptions = ref([])

const loadOptions = () => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
  //只列启用状态的供应商(停用的不可再用于新采购入库)
  selectSupplierList({pageNum: 1, pageSize: 100, status: 1}).then(res => { supplierOptions.value = res.rows || [] })
  selectCustomerList({pageNum: 1, pageSize: 100}).then(res => { customerOptions.value = res.rows || [] })
  selectGoodsList({pageNum: 1, pageSize: 200}).then(res => { goodsOptions.value = res.rows || [] })
}

/*
 * ==================== 录单/修改 ====================
 */
const title = ref('')
const open = ref(false)
const saving = ref(false)
const errors = reactive({ inType: '', bizId: '', warehouseId: '', main: '', items: '' })
//校验失败的明细行索引(整行标红提示)
const errorRows = reactive(new Set())

const form = reactive({ stockInId: null, inType: 1, bizId: '', warehouseId: '', remark: '', itemList: [] })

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

//用户手动切换仓库时(模板 @change 触发): 清空明细行已选库位, 旧仓库的库位不再属于新仓库
const onWarehouseChange = () => {
  form.itemList.forEach(row => { row.locationId = '' })
}

//新增空白明细行
const addItem = () => {
  form.itemList.push({goodsId: '', qty: null, price: null, batchNo: '', productionDate: '', expireDate: '', locationId: ''})
}

//删除明细行
const removeItem = (index) => {
  form.itemList.splice(index, 1)
  errorRows.clear()
}

//入库类型切换时清空往来对象(采购↔退货对应的对象不一样)
const onTypeChange = () => {
  form.bizId = ''
  errors.bizId = ''
}

const resetForm = () => {
  Object.assign(form, {stockInId: null, inType: 1, bizId: '', warehouseId: '', remark: '', itemList: []})
  errors.inType = ''; errors.bizId = ''; errors.warehouseId = ''; errors.main = ''; errors.items = ''
  errorRows.clear()
}

const handleInsert = () => {
  resetForm()
  addItem()
  open.value = true
  title.value = '新增入库单'
}

//修改(仅草稿): 先查详情回填主单与明细
const handleUpdate = (row) => {
  resetForm()
  selectStockInByStockInId(row.stockInId).then(res => {
    const data = res.data
    Object.assign(form, {
      stockInId: data.stockInId,
      inType: data.inType,
      bizId: data.bizId != null ? data.bizId : '',
      warehouseId: data.warehouseId,
      remark: data.remark || '',
      //明细只取编辑需要的字段(日期后端返回 yyyy-MM-dd, date 输入框可直接使用)
      itemList: (data.itemList || []).map(item => ({
        goodsId: item.goodsId,
        qty: item.qty,
        price: item.price,
        batchNo: item.batchNo || '',
        productionDate: item.productionDate || '',
        expireDate: item.expireDate || '',
        locationId: item.locationId
      }))
    })
    open.value = true
    title.value = '修改入库单 ' + data.stockInNo
  })
}

/*
 * 表单校验: 主单(类型/往来对象/仓库) + 明细逐行(商品/数量/单价/库位/日期)
 * 失败的明细行索引进 errorRows 整行标红, 同时弹出第一个错误信息
 */
const validateForm = () => {
  errors.inType = form.inType ? '' : '入库类型不能为空'
  errors.warehouseId = form.warehouseId ? '' : '仓库不能为空'
  errors.bizId = (form.inType === 1 || form.inType === 2) && !form.bizId
      ? (form.inType === 1 ? '采购入库必须选择供应商' : '销售退货入库必须选择客户') : ''
  errorRows.clear()

  if (!form.itemList.length) {
    errors.items = '请至少添加一条入库明细'
    ElMessage.warning(errors.items)
    return false
  }
  for (let i = 0; i < form.itemList.length; i++) {
    const row = form.itemList[i]
    const rowNo = '第' + (i + 1) + '行'
    if (!row.goodsId) { markRowError(i, rowNo + '请选择商品'); return false }
    if (row.qty === null || row.qty === '' || row.qty <= 0) { markRowError(i, rowNo + '入库数量必须大于0'); return false }
    if (row.price !== null && row.price !== '' && Number(row.price) < 0) { markRowError(i, rowNo + '单价不能为负数'); return false }
    if (!row.locationId) { markRowError(i, rowNo + '请选择上架库位'); return false }
    if (row.productionDate && row.expireDate && row.productionDate > row.expireDate) { markRowError(i, rowNo + '生产日期不能晚于失效日期'); return false }
  }
  errors.items = ''
  if (errors.inType || errors.bizId || errors.warehouseId) {
    ElMessage.warning(errors.inType || errors.bizId || errors.warehouseId)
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
  //组装提交数据: 日期空串转 null, 数值兜底, 调拨/其他入库不带往来对象
  const data = {
    stockInId: form.stockInId,
    inType: form.inType,
    bizId: (form.inType === 1 || form.inType === 2) ? form.bizId : null,
    warehouseId: form.warehouseId,
    remark: form.remark,
    itemList: form.itemList.map(row => ({
      goodsId: row.goodsId,
      qty: row.qty === '' ? null : Number(row.qty),
      price: (row.price === '' || row.price === null) ? null : Number(row.price),
      batchNo: row.batchNo,
      productionDate: row.productionDate || null,
      expireDate: row.expireDate || null,
      locationId: row.locationId
    }))
  }
  const request = data.stockInId != null ? updateStockIn(data) : insertStockIn(data)
  request.then(() => {
    ElMessage.success(data.stockInId != null ? '修改成功' : '新增成功, 入库单已保存为草稿')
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
  selectStockInByStockInId(row.stockInId).then(res => {
    viewDetail.value = res.data
    viewOpen.value = true
    viewTitle.value = '入库单明细 ' + res.data.stockInNo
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
  selectStockInByStockInId(row.stockInId).then(res => {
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

//明细金额显示: 数量 × 单价, 单价未填显示 '-'
const itemAmountText = (item) => item.price != null ? (item.qty * item.price).toFixed(2) : '-'

//金额合计(仅统计填了单价的明细, 全部未填则为 null)
const totalAmount = computed(() => {
  if (!printDetail.value) return null
  let sum = 0, hasPrice = false
  printDetail.value.itemList.forEach(item => {
    if (item.price != null) { sum += item.qty * item.price; hasPrice = true }
  })
  return hasPrice ? sum.toFixed(2) : null
})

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
    return api(row.stockInId)
  }).then(() => {
    ElMessage.success('操作成功')
    getList()
  }).catch(() => {})
}

const handleSubmit = (row) => changeStatus(row, "是否确认提交入库单 '" + row.stockInNo + "' 进行审核?", submitStockIn)

const handleAudit = (row) => changeStatus(row, "是否确认审核通过入库单 '" + row.stockInNo + "'? 审核通过后明细将锁定", auditStockIn)

const handleReject = (row) => changeStatus(row, "是否确认驳回入库单 '" + row.stockInNo + "'? 驳回后退回草稿可继续修改", rejectStockIn)

const handleCancel = (row) => changeStatus(row, "是否确认取消入库单 '" + row.stockInNo + "'? 取消后单据作废不可恢复", cancelStockIn)

const handleExecute = (row) => changeStatus(row, "是否确认执行入库 '" + row.stockInNo + "'? 执行后库存将增加且不可撤销", executeStockIn)

/*
 * ==================== 删除 ====================
 */
const handleDelete = (row) => {
  ElMessageBox.confirm("是否确认删除入库单 '" + row.stockInNo + "'?", '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    return deleteStockInByStockInIds(row.stockInId)
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

/*
 * ==================== 列表查询 ====================
 */
const query = ref({pageNum: 1, pageSize: 10, stockInNo: '', inType: '', status: '', warehouseId: '', beginTime: '', endTime: ''})
const stockInList = ref([])
const total = ref(0)
const loading = ref(false)

const handleQuery = () => { query.value.pageNum = 1; getList() }

const resetQuery = () => {
  query.value.stockInNo = ''; query.value.inType = ''; query.value.status = ''
  query.value.warehouseId = ''; query.value.beginTime = ''; query.value.endTime = ''
  handleQuery()
}

const getList = () => {
  loading.value = true
  selectStockInList(query.value).then(res => {
    stockInList.value = res.rows
    total.value = res.total
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); loadOptions() })
</script>
