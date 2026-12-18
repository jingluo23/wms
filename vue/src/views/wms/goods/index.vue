<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品编码</label>
        <input v-model="query.goodsCode" placeholder="请输入商品编码" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品名称</label>
        <input v-model="query.goodsName" placeholder="请输入商品名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleQuery"/>
      </div>
      <!-- 商品分类: 下拉里把分类树拍平展示, 全角空格缩进表达层级 -->
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">商品分类</label>
        <select v-model="query.categoryId" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44 bg-white">
          <option value="">全部分类</option>
          <option v-for="opt in flatCategories" :key="opt.categoryId" :value="opt.categoryId">{{ opt.label }}</option>
        </select>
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
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增
      </button>
      <button :disabled="single" @click="handleUpdate()" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="single ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-green-600 border border-green-500 bg-white hover:bg-green-50'">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>修改
      </button>
      <button :disabled="multiple" @click="handleDelete()" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="multiple ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-red-500 border border-red-400 bg-white hover:bg-red-50'">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>删除
      </button>
      <button @click="handleExport" :disabled="downloadLoading" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="downloadLoading ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)]'">
        <svg v-if="!downloadLoading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
        <svg v-else class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
        {{ downloadLoading ? '导出中...' : '导出' }}
      </button>
      <button @click="handleImport" :disabled="importLoading" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="importLoading ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)]'">
        <svg v-if="!importLoading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
        <svg v-else class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
        {{ importLoading ? '导入中...' : '导入' }}
      </button>
      <button @click="handleImportTemplate" class="h-9 px-4 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors flex items-center gap-1">
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>下载模板
      </button>
    </div>

    <!-- 隐藏的文件选择框: 点"导入"按钮时用 JS 唤醒它, 选中文件后立即上传 -->
    <input ref="importInput" type="file" accept=".xlsx, .xls" class="hidden" @change="handleFileChange"/>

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
          <th class="w-[55px] px-3 py-3 text-center"><input type="checkbox" :checked="isAllSelected" @change="toggleSelectAll" class="w-4 h-4 rounded accent-[var(--color-primary)]"/></th>
          <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">商品编码</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品名称</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">商品分类</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">规格型号</th>
          <th class="w-[80px] px-3 py-3 text-center font-medium text-gray-600">单位</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">当前库存</th>
          <th class="w-[90px] px-3 py-3 text-center font-medium text-gray-600">可用库存</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">安全库存</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">库存上限</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
          <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[170px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in goodsList" :key="row.goodsId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors" :class="{ 'bg-[var(--color-primary-bg)]/30': selectedIds.has(row.goodsId) }">
          <td class="px-3 py-3 text-center"><input type="checkbox" :checked="selectedIds.has(row.goodsId)" @change="toggleRow(row.goodsId)" class="w-4 h-4 rounded accent-[var(--color-primary)]"/></td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.goodsCode }}</td>
          <td class="px-3 py-3 text-center">{{ row.goodsName }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.categoryName || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600 max-w-[180px] truncate" :title="row.spec">{{ row.spec || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.unit || '-' }}</td>
          <!-- 当前库存: 低于安全库存标红 / 超过库存上限标橙(轻量预警); 后端无库存记录时返回 0 -->
          <td class="px-3 py-3 text-center font-medium" :class="stockClass(row)">{{ row.totalQty != null ? row.totalQty : 0 }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.availableQty != null ? row.availableQty : 0 }}</td>
          <td class="px-3 py-3 text-center text-gray-600">{{ row.minStock }}</td>
          <!-- 库存上限为空(null)表示不设上限 -->
          <td class="px-3 py-3 text-center text-gray-600">{{ row.maxStock != null ? row.maxStock : '不设上限' }}</td>
          <td class="px-3 py-3 text-center text-gray-500 max-w-[160px] truncate" :title="row.remark">{{ row.remark || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ row.createTime }}</td>
          <td class="px-3 py-3 text-center whitespace-nowrap">
            <button @click="handleStock(row)" class="text-blue-600 hover:text-blue-700 text-sm mr-3 font-medium">库存</button>
            <button @click="handleUpdate(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">修改</button>
            <button @click="handleDelete(row)" class="text-red-500 hover:text-red-600 text-sm font-medium">删除</button>
          </td>
        </tr>
        <tr v-if="goodsList.length === 0"><td colspan="13" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
        </tbody>
      </table>
    </div>

    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="getList"/>

    <!-- 对话框 -->
    <Modal :title="title" v-model="open" width="560px">
      <form @submit.prevent="submitForm" class="space-y-4">
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>商品编码</label>
          <div class="flex-1">
            <input v-model="form.goodsCode" placeholder="请输入商品编码" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.goodsCode ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.goodsCode" class="text-xs text-red-500 mt-1">{{ errors.goodsCode }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>商品名称</label>
          <div class="flex-1">
            <input v-model="form.goodsName" placeholder="请输入商品名称" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.goodsName ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.goodsName" class="text-xs text-red-500 mt-1">{{ errors.goodsName }}</p>
          </div>
        </div>
        <!-- 商品分类: 下拉里把分类树拍平展示, 缩进表达层级(对齐商品分类页面的上级分类下拉) -->
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>商品分类</label>
          <div class="flex-1">
            <div class="relative" ref="categorySelectRef">
              <div @click="categorySelectOpen = !categorySelectOpen" class="h-9 px-3 rounded-lg border text-sm flex items-center justify-between cursor-pointer bg-white transition-colors hover:border-gray-400" :class="errors.categoryId ? 'border-red-400' : 'border-gray-300'">
                <span :class="selectedCategoryName ? 'text-gray-700' : 'text-gray-400'">{{ selectedCategoryName || '选择商品分类' }}</span>
                <svg class="w-3.5 h-3.5 text-gray-400 transition-transform duration-200" :class="{ 'rotate-180': categorySelectOpen }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
              </div>
              <div v-if="categorySelectOpen" class="absolute top-full left-0 mt-1 w-full bg-white border border-gray-200 rounded-lg shadow-lg z-50 max-h-[240px] overflow-y-auto py-1">
                <div v-for="opt in flatCategories" :key="opt.categoryId" @click="selectCategory(opt.categoryId)" class="py-1.5 text-sm hover:bg-gray-50 cursor-pointer" :class="{ 'text-[var(--color-primary)] bg-[var(--color-primary-bg)]': form.categoryId === opt.categoryId }" :style="{ paddingLeft: (opt.depth * 16 + 12) + 'px' }">
                  {{ opt.categoryName }}
                </div>
              </div>
            </div>
            <p v-if="errors.categoryId" class="text-xs text-red-500 mt-1">{{ errors.categoryId }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">规格型号</label>
          <div class="flex-1">
            <input v-model="form.spec" placeholder="请输入规格型号" class="w-full h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>基本单位</label>
          <div class="flex-1">
            <input v-model="form.unit" placeholder="请输入基本单位(个/条/盒/米...)" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.unit ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.unit" class="text-xs text-red-500 mt-1">{{ errors.unit }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">安全库存下限</label>
          <div class="flex-1">
            <input v-model.number="form.minStock" type="number" min="0" placeholder="低于该数量触发低库存预警" class="w-full h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">库存上限</label>
          <div class="flex-1">
            <input v-model.number="form.maxStock" type="number" min="0" placeholder="留空表示不设上限" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.maxStock ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.maxStock" class="text-xs text-red-500 mt-1">{{ errors.maxStock }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <div class="flex-1">
            <textarea v-model="form.remark" placeholder="请输入备注" rows="3" class="w-full px-3 py-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 resize-none"/>
          </div>
        </div>
      </form>
      <template #footer>
        <button @click="submitForm" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">保存</button>
        <button @click="open = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 库存详情对话框: 上半部分按仓库/库位/批次的库存分布, 下半部分该商品的库存流水(可翻页) -->
    <Modal :title="stockTitle" v-model="stockOpen" width="900px">
      <div class="text-sm font-medium text-gray-700 mb-2">库存分布（仓库 / 库位 / 批次）</div>
      <div class="border border-gray-200 rounded-lg overflow-x-auto mb-5">
        <table class="w-full text-sm">
          <thead class="bg-gray-50">
          <tr>
            <th class="px-3 py-2.5 text-center font-medium text-gray-600">仓库</th>
            <th class="px-3 py-2.5 text-center font-medium text-gray-600">库位</th>
            <th class="w-[140px] px-3 py-2.5 text-center font-medium text-gray-600">批次号</th>
            <th class="w-[90px] px-3 py-2.5 text-center font-medium text-gray-600">在库数量</th>
            <th class="w-[90px] px-3 py-2.5 text-center font-medium text-gray-600">冻结数量</th>
            <th class="w-[90px] px-3 py-2.5 text-center font-medium text-gray-600">可用数量</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="inv in stockList" :key="inv.inventoryId" class="border-t border-gray-100">
            <td class="px-3 py-2.5 text-center text-gray-600">{{ inv.warehouseName }}</td>
            <td class="px-3 py-2.5 text-center text-gray-600">{{ inv.locationCode }}</td>
            <td class="px-3 py-2.5 text-center text-gray-600">{{ inv.batchNo || '-' }}</td>
            <td class="px-3 py-2.5 text-center font-medium">{{ inv.qty }}</td>
            <td class="px-3 py-2.5 text-center text-gray-500">{{ inv.frozenQty }}</td>
            <td class="px-3 py-2.5 text-center text-gray-700">{{ inv.qty - inv.frozenQty }}</td>
          </tr>
          <tr v-if="stockList.length === 0"><td colspan="6" class="px-3 py-8 text-center text-gray-400">该商品暂无库存</td></tr>
          </tbody>
        </table>
      </div>

      <div class="text-sm font-medium text-gray-700 mb-2">库存流水（最新在前）</div>
      <div class="border border-gray-200 rounded-lg overflow-x-auto">
        <table class="w-full text-sm min-w-[780px]">
          <thead class="bg-gray-50">
          <tr>
            <th class="w-[150px] px-3 py-2.5 text-center font-medium text-gray-600">时间</th>
            <th class="w-[70px] px-3 py-2.5 text-center font-medium text-gray-600">类型</th>
            <th class="w-[140px] px-3 py-2.5 text-center font-medium text-gray-600">业务单号</th>
            <th class="px-3 py-2.5 text-center font-medium text-gray-600">仓库</th>
            <th class="px-3 py-2.5 text-center font-medium text-gray-600">库位</th>
            <th class="w-[110px] px-3 py-2.5 text-center font-medium text-gray-600">批次号</th>
            <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">变动前</th>
            <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">变动数量</th>
            <th class="w-[80px] px-3 py-2.5 text-center font-medium text-gray-600">变动后</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="log in logList" :key="log.logId" class="border-t border-gray-100">
            <td class="px-3 py-2.5 text-center text-gray-500">{{ log.createTime }}</td>
            <td class="px-3 py-2.5 text-center">
              <span class="inline-block px-2 py-0.5 rounded text-xs" :class="log.bizType === 1 ? 'bg-green-50 text-green-600' : 'bg-gray-100 text-gray-600'">{{ bizTypeMap[log.bizType] }}</span>
            </td>
            <td class="px-3 py-2.5 text-center text-gray-600">{{ log.bizNo }}</td>
            <td class="px-3 py-2.5 text-center text-gray-600">{{ log.warehouseName }}</td>
            <td class="px-3 py-2.5 text-center text-gray-600">{{ log.locationCode }}</td>
            <td class="px-3 py-2.5 text-center text-gray-600">{{ log.batchNo || '-' }}</td>
            <td class="px-3 py-2.5 text-center text-gray-500">{{ log.beforeQty }}</td>
            <!-- 变动数量: 入库为正显示绿色, 出库为负显示红色 -->
            <td class="px-3 py-2.5 text-center font-medium" :class="log.changeQty >= 0 ? 'text-green-600' : 'text-red-500'">{{ log.changeQty >= 0 ? '+' + log.changeQty : log.changeQty }}</td>
            <td class="px-3 py-2.5 text-center text-gray-700">{{ log.afterQty }}</td>
          </tr>
          <tr v-if="logList.length === 0"><td colspan="9" class="px-3 py-8 text-center text-gray-400">暂无流水记录</td></tr>
          </tbody>
        </table>
      </div>

      <pagination :total="logTotal" v-model:page="logQuery.pageNum" v-model:limit="logQuery.pageSize" @pagination="getLogList"/>

      <template #footer>
        <button @click="stockOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">关闭</button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import {onMounted, ref, reactive, computed} from "vue";
import {deleteGoodsByGoodsIds, exportGoods, importGoods, importTemplate, insertGoods, selectGoodsByGoodsId, selectGoodsList, updateGoods} from "@/api/wms/goods.js";
import {selectCategoryList} from "@/api/wms/category.js";
import {selectInventoryByGoodsId, selectLogByGoodsId} from "@/api/wms/inventory.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

const title = ref('')
const open = ref(false)
const errors = reactive({ goodsCode: '', goodsName: '', categoryId: '', unit: '', maxStock: '' })

const form = reactive({ goodsId: null, goodsCode: '', goodsName: '', categoryId: null, spec: '', unit: '', minStock: 0, maxStock: null, remark: '' })

/*
 * ==================== 商品分类下拉 ====================
 */
//分类树(供表单下拉按名称反显用) / 拍平后的分类选项(查询下拉和表单下拉共用)
const categoryOptions = ref([])
const flatCategories = ref([])
//表单分类下拉的展开状态 / 容器引用
const categorySelectOpen = ref(false)
const categorySelectRef = ref(null)

//点击页面其他地方时收起表单分类下拉
onMounted(() => {
  document.addEventListener('click', (e) => {
    if (categorySelectRef.value && !categorySelectRef.value.contains(e.target)) categorySelectOpen.value = false
  })
})

//加载分类数据: 后端返回平铺列表 → 组树 → 再拍平(带 depth 缩进信息)
const getCategoryOptions = () => {
  selectCategoryList({}).then(res => {
    //先按 parentId 递归组树
    const tree = buildTree(res.data, 0)
    categoryOptions.value = tree
    //再把树拍平: depth 用于表单下拉的 padding 缩进, label(全角空格前缀)用于查询下拉的层级显示
    const flat = []
    const walk = (nodes, depth) => {
      for (const n of nodes) {
        flat.push({ categoryId: n.categoryId, categoryName: n.categoryName, depth, label: '　'.repeat(depth) + n.categoryName })
        if (n.children && n.children.length) walk(n.children, depth + 1)
      }
    }
    walk(tree, 0)
    flatCategories.value = flat
  })
}

//把平铺列表组装成树: 找出所有 parentId 等于指定值的记录, 再对每条递归找它的孩子
const buildTree = (data, parentId) => {
  const result = []
  for (const item of data) {
    if (item.parentId === parentId) {
      const children = buildTree(data, item.categoryId)
      if (children.length > 0) item.children = children
      result.push(item)
    }
  }
  return result
}

//在树里按ID递归找分类名称(表单下拉回显当前选中的分类)
const findNodeName = (nodes, id) => {
  for (const n of nodes) {
    if (n.categoryId === id) return n.categoryName
    if (n.children && n.children.length) {
      const found = findNodeName(n.children, id)
      if (found) return found
    }
  }
  return ''
}

//表单下拉里显示的当前分类名称(选中后回显)
const selectedCategoryName = computed(() => {
  return form.categoryId ? findNodeName(categoryOptions.value, form.categoryId) : ''
})

//在下拉里选中某个分类
const selectCategory = (categoryId) => {
  form.categoryId = categoryId
  //选中后立即清除该项的错误提示, 体验更友好
  errors.categoryId = ''
  categorySelectOpen.value = false
}

/*
 * ==================== 增删改 ====================
 */
const handleInsert = () => {
  resetForm()
  if (flatCategories.value.length === 0) getCategoryOptions()
  open.value = true
  title.value = '新增商品'
}

const handleUpdate = (row) => {
  resetForm()
  if (flatCategories.value.length === 0) getCategoryOptions()
  selectGoodsByGoodsId(row.goodsId).then(res => {
    Object.assign(form, res.data)
    //库存上限为空(null)时保持 null, 输入框显示为空(留空=不设上限)
    form.maxStock = res.data.maxStock != null ? res.data.maxStock : null
    open.value = true
    title.value = '修改商品'
  })
}

const handleDelete = (row) => {
  const goodsIds = row ? [row.goodsId] : ids.value
  if (!goodsIds || goodsIds.length === 0) return
  ElMessageBox.confirm('是否确认删除选中的商品?', '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    deleteGoodsByGoodsIds(goodsIds.join(',')).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  }).catch(() => {})
}

const resetForm = () => {
  Object.assign(form, { goodsId: null, goodsCode: '', goodsName: '', categoryId: null, spec: '', unit: '', minStock: 0, maxStock: null, remark: '' })
  errors.goodsCode = ''
  errors.goodsName = ''
  errors.categoryId = ''
  errors.unit = ''
  errors.maxStock = ''
  categorySelectOpen.value = false
}

//表单校验: 编码/名称/分类/单位必填, 库存上限不填时不限, 填了则不能小于安全库存下限
const validateForm = () => {
  errors.goodsCode = form.goodsCode.trim() ? '' : '商品编码不能为空'
  errors.goodsName = form.goodsName.trim() ? '' : '商品名称不能为空'
  errors.categoryId = form.categoryId ? '' : '商品分类不能为空'
  errors.unit = form.unit.trim() ? '' : '基本单位不能为空'
  if (form.maxStock !== null && form.maxStock !== '' && Number(form.maxStock) < Number(form.minStock)) {
    errors.maxStock = '库存上限不能小于安全库存下限'
  } else {
    errors.maxStock = ''
  }
  return !errors.goodsCode && !errors.goodsName && !errors.categoryId && !errors.unit && !errors.maxStock
}

const submitForm = () => {
  if (!validateForm()) return
  //拷贝一份提交: 文本字段去空格, 数量字段兜底(minStock 空→0, maxStock 空→null 表示不设上限)
  const data = {
    ...form,
    goodsCode: form.goodsCode.trim(),
    goodsName: form.goodsName.trim(),
    unit: form.unit.trim(),
    minStock: (form.minStock === '' || form.minStock === null) ? 0 : form.minStock,
    maxStock: (form.maxStock === '' || form.maxStock === undefined) ? null : form.maxStock
  }
  if (data.goodsId != null) {
    updateGoods(data).then(() => {
      ElMessage.success('修改成功')
      open.value = false; getList()
    })
  } else {
    insertGoods(data).then(() => {
      ElMessage.success('新增成功')
      open.value = false; getList()
    })
  }
}

/*
 * ==================== 导出 ====================
 */
//导出按钮的加载状态(导出中禁用按钮, 防止重复点击)
const downloadLoading = ref(false)

const handleExport = () => {
  downloadLoading.value = true
  /*
   * 调后端导出接口, 拿到的是二进制文件流(blob)
   * 查询条件直接传当前页面的 query, 页面上筛选什么就导出什么
   */
  exportGoods(query.value).then(data => {
    //第一步: 把文件流包装成 Blob 并生成一个临时的下载地址(指向浏览器内存里的文件)
    const url = window.URL.createObjectURL(new Blob([data]))
    //第二步: 创建一个看不见的 <a> 标签, 设置下载地址和文件名
    const link = document.createElement('a')
    link.href = url
    link.download = '商品数据_' + new Date().getTime() + '.xlsx'
    document.body.appendChild(link)
    //第三步: 程序触发点击, 浏览器开始下载, 下载后把 <a> 标签移除
    link.click()
    document.body.removeChild(link)
    //第四步: 释放那个临时地址占用的内存
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  }).finally(() => { downloadLoading.value = false })
}

/*
 * ==================== 导入相关 ====================
 */
//导入按钮的加载状态
const importLoading = ref(false)
//隐藏文件选择框的引用(用来在 JS 里主动触发它)
const importInput = ref(null)

//点"导入"按钮: 唤醒隐藏的文件选择框, 让用户挑 Excel 文件
const handleImport = () => { importInput.value.click() }

//选中文件后触发: 把文件装进 FormData 上传给后端
const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  importLoading.value = true
  //FormData 是上传文件的标准容器, append('file', ...) 的 "file" 与后端 MultipartFile 参数名对应
  const formData = new FormData()
  formData.append('file', file)
  importGoods(formData).then(res => {
    //刷新列表, 让新导入的数据立刻显示出来
    getList()
    if (res.errors && res.errors.length > 0) {
      //有失败行: 弹窗逐条展示失败明细, 标题带统计
      ElMessageBox.alert(res.errors.join('<br>'), res.msg, {
        dangerouslyUseHTMLString: true, confirmButtonText: '知道了', type: 'warning'
      })
    } else {
      //全部成功
      ElMessage.success(res.msg)
    }
  }).finally(() => {
    importLoading.value = false
    /*
     * 清空文件选择框的值: 否则下次选"同一个文件"时不会触发 change 事件
     * (浏览器认为值没变)
     */
    e.target.value = ''
  })
}

//下载导入模板(和导出同款四步下载, 文件名固定)
const handleImportTemplate = () => {
  importTemplate().then(data => {
    const url = window.URL.createObjectURL(new Blob([data]))
    const link = document.createElement('a')
    link.href = url
    link.download = '商品导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  })
}

/*
 * ==================== 库存详情(分布 + 流水穿透) ====================
 */
//流水业务类型映射(与后端 inventory_log.biz_type 对应)
const bizTypeMap = {1: '入库', 2: '出库', 3: '调整', 4: '移库', 5: '盘点'}
const stockOpen = ref(false)
const stockTitle = ref('')
//当前查看库存的商品(记下它, 流水翻页时还要用它的 goodsId)
const stockGoods = ref(null)
const stockList = ref([])
const logList = ref([])
const logTotal = ref(0)
const logQuery = ref({pageNum: 1, pageSize: 5, goodsId: null})

//当前库存列的预警配色: 低于安全库存标红, 超过库存上限标橙(轻量预警), 正常深灰
const stockClass = (row) => {
  const qty = row.totalQty != null ? row.totalQty : 0
  if (qty < row.minStock) return 'text-red-500'
  if (row.maxStock != null && qty > row.maxStock) return 'text-amber-500'
  return 'text-gray-700'
}

//打开库存弹窗: 同时加载库存分布与流水第一页
const handleStock = (row) => {
  stockGoods.value = row
  stockTitle.value = row.goodsName + ' - 库存详情'
  logQuery.value = {pageNum: 1, pageSize: 5, goodsId: row.goodsId}
  stockOpen.value = true
  getStockList()
  getLogList()
}

const getStockList = () => {
  selectInventoryByGoodsId(stockGoods.value.goodsId).then(res => {
    stockList.value = res.data || []
  })
}

const getLogList = () => {
  selectLogByGoodsId(logQuery.value).then(res => {
    logList.value = res.rows
    logTotal.value = res.total
  })
}

/*
 * ==================== 数据加载 ====================
 */
const query = ref({ pageNum: 1, pageSize: 10, goodsCode: '', goodsName: '', categoryId: '' })
const goodsList = ref([])
const total = ref(0)
const ids = ref([])
const selectedIds = reactive(new Set())
const loading = ref(false)

const single = computed(() => ids.value.length !== 1)
const multiple = computed(() => ids.value.length === 0)
const isAllSelected = computed(() => goodsList.value.length > 0 && selectedIds.size === goodsList.value.length)

const syncSelected = () => { ids.value = [...selectedIds] }
const toggleRow = (id) => {
  if (selectedIds.has(id)) selectedIds.delete(id)
  else selectedIds.add(id)
  syncSelected()
}
const toggleSelectAll = () => {
  if (isAllSelected.value) goodsList.value.forEach(r => selectedIds.delete(r.goodsId))
  else goodsList.value.forEach(r => selectedIds.add(r.goodsId))
  syncSelected()
}

const handleQuery = () => { query.value.pageNum = 1; getList() }
const resetQuery = () => { query.value.goodsCode = ''; query.value.goodsName = ''; query.value.categoryId = ''; handleQuery() }

const getList = () => {
  loading.value = true
  selectGoodsList(query.value).then(res => {
    goodsList.value = res.rows
    total.value = res.total
    selectedIds.clear()
    syncSelected()
  }).finally(() => { loading.value = false })
}

onMounted(() => { getList(); getCategoryOptions() })
</script>
