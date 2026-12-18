<template>
  <div class="app-container">
    <div class="flex gap-4 items-start">
      <!-- 左侧: 仓库结构三级树 -->
      <div class="w-80 flex-shrink-0 bg-white border border-gray-200 rounded-lg shadow-sm">
        <div class="p-4 pb-3 border-b border-gray-100">
          <div class="flex items-center justify-between mb-3">
            <h3 class="text-sm font-semibold text-gray-700">仓库结构</h3>
            <span class="text-xs text-gray-400">仓库 / 库区 / 库位</span>
          </div>
          <input v-model="filterText" placeholder="输入名称或编码过滤" class="w-full h-8 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
        </div>
        <div class="p-2 max-h-[660px] overflow-y-auto">
          <!-- 仓库节点 -->
          <div v-for="wh in filteredTree" :key="wh.warehouseId">
            <div class="flex items-center gap-1.5 px-2 py-2 rounded-lg cursor-pointer text-sm font-medium hover:bg-gray-50 transition-colors"
                 :class="isActiveWarehouse(wh) ? 'bg-[var(--color-primary-bg)] text-[var(--color-primary-dark)]' : 'text-gray-700'"
                 @click="clickWarehouse(wh)">
              <svg class="w-3 h-3 text-gray-400 flex-shrink-0 transition-transform duration-200" :class="{ 'rotate-90': isWarehouseOpen(wh) }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" @click.stop="toggleWarehouse(wh)"><polyline points="9 18 15 12 9 6"/></svg>
              <svg class="w-4 h-4 flex-shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 21V9l9-6 9 6v12"/><path d="M9 21v-8h6v8"/></svg>
              <span class="truncate">{{ wh.warehouseName }}</span>
              <span class="ml-auto text-xs text-gray-400 flex-shrink-0">{{ wh.children.length }}区</span>
              <button @click.stop="handleShowInventory({warehouseId: wh.warehouseId, title: wh.warehouseName})" title="查看库存" class="flex-shrink-0 w-6 h-6 flex items-center justify-center rounded text-gray-400 hover:text-[var(--color-primary)] hover:bg-[var(--color-primary-bg)] transition-colors">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 8v13H3V8"/><path d="M1 3h22v5H1z"/><path d="M10 12h4"/></svg>
              </button>
            </div>
            <!-- 库区节点 -->
            <div v-show="isWarehouseOpen(wh)" class="ml-4">
              <div v-for="area in wh.children" :key="area.areaId">
                <div class="flex items-center gap-1.5 px-2 py-1.5 rounded-lg cursor-pointer text-sm hover:bg-gray-50 transition-colors"
                     :class="selectedArea && selectedArea.areaId === area.areaId ? 'bg-[var(--color-primary-bg)] text-[var(--color-primary-dark)]' : 'text-gray-600'"
                     @click="clickArea(area, wh)">
                  <svg class="w-3 h-3 text-gray-400 flex-shrink-0 transition-transform duration-200" :class="{ 'rotate-90': isAreaOpen(area) }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" @click.stop="toggleArea(area)"><polyline points="9 18 15 12 9 6"/></svg>
                  <span class="w-1.5 h-1.5 rounded-full flex-shrink-0" :class="areaTypeMap[area.areaType] ? areaTypeMap[area.areaType].dot : 'bg-gray-300'"></span>
                  <span class="truncate">{{ area.areaName }}</span>
                  <span class="ml-auto text-xs text-gray-400 flex-shrink-0">{{ area.children.length }}位</span>
                  <button @click.stop="handleShowInventory({warehouseId: wh.warehouseId, areaId: area.areaId, title: wh.warehouseName + ' / ' + area.areaName})" title="查看库存" class="flex-shrink-0 w-6 h-6 flex items-center justify-center rounded text-gray-400 hover:text-[var(--color-primary)] hover:bg-[var(--color-primary-bg)] transition-colors">
                    <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 8v13H3V8"/><path d="M1 3h22v5H1z"/><path d="M10 12h4"/></svg>
                  </button>
                </div>
                <!-- 库位节点(点击等同选中其所属库区) -->
                <div v-show="isAreaOpen(area)" class="ml-6">
                  <div v-for="loc in area.children" :key="loc.locationId"
                       class="group px-2 py-1 rounded cursor-pointer text-xs text-gray-500 hover:text-[var(--color-primary)] hover:bg-gray-50 transition-colors"
                       @click="clickArea(area, wh)">
                    <span class="w-1 h-1 rounded-full bg-gray-300 mr-1.5 inline-block"></span>{{ loc.locationCode }}
                    <button @click.stop="handleShowInventory({warehouseId: wh.warehouseId, areaId: area.areaId, locationId: loc.locationId, title: wh.warehouseName + ' / ' + area.areaName + ' / ' + loc.locationCode})" title="查看库存" class="invisible group-hover:visible align-middle ml-1 p-0.5 rounded text-gray-400 hover:text-[var(--color-primary)] transition-colors">
                      <svg class="w-3 h-3 inline-block" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                    </button>
                  </div>
                  <div v-if="area.children.length === 0" class="px-2 py-1 text-xs text-gray-300">暂无库位</div>
                </div>
              </div>
              <div v-if="wh.children.length === 0" class="px-2 py-1.5 text-xs text-gray-300">暂无库区</div>
            </div>
          </div>
          <div v-if="filteredTree.length === 0" class="py-10 text-center text-sm text-gray-400">暂无数据</div>
        </div>
      </div>

      <!-- 右侧 -->
      <div class="flex-1 min-w-0 flex flex-col gap-4">
        <!-- 仓库管理卡片 -->
        <div class="bg-white border border-gray-200 rounded-lg shadow-sm">
          <div class="p-4 pb-3 border-b border-gray-100">
            <div class="flex flex-wrap items-end gap-3 mb-3">
              <h3 class="text-sm font-semibold text-gray-700 mr-auto">仓库管理</h3>
              <div class="flex items-center gap-2">
                <label class="text-sm text-gray-600">仓库编码</label>
                <input v-model="warehouseQuery.warehouseCode" placeholder="请输入仓库编码" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleWarehouseQuery"/>
              </div>
              <div class="flex items-center gap-2">
                <label class="text-sm text-gray-600">仓库名称</label>
                <input v-model="warehouseQuery.warehouseName" placeholder="请输入仓库名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-40" @keyup.enter="handleWarehouseQuery"/>
              </div>
              <div class="flex gap-2">
                <button @click="handleWarehouseQuery" :disabled="warehouseLoading" class="h-9 px-4 rounded-lg text-sm font-medium text-white transition-colors flex items-center gap-1" :class="warehouseLoading ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">
                  <svg v-if="!warehouseLoading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                  {{ warehouseLoading ? '查询中...' : '搜索' }}
                </button>
                <button @click="resetWarehouseQuery" class="h-9 px-4 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">重置</button>
              </div>
            </div>
            <div class="flex gap-2">
              <button @click="handleInsertWarehouse" class="h-9 px-4 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors flex items-center gap-1">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增
              </button>
              <button :disabled="warehouseSingle" @click="handleUpdateWarehouse()" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="warehouseSingle ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-green-600 border border-green-500 bg-white hover:bg-green-50'">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>修改
              </button>
              <button :disabled="warehouseMultiple" @click="handleDeleteWarehouse()" class="h-9 px-4 rounded-lg text-sm font-medium transition-colors flex items-center gap-1" :class="warehouseMultiple ? 'text-gray-400 border border-gray-200 bg-gray-50 cursor-not-allowed' : 'text-red-500 border border-red-400 bg-white hover:bg-red-50'">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>删除
              </button>
            </div>
          </div>
          <div class="overflow-x-auto relative">
            <div v-if="warehouseLoading" class="absolute inset-0 bg-white/60 z-10 flex items-center justify-center">
              <svg class="w-7 h-7 animate-spin text-[var(--color-primary)]" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
            </div>
            <table class="w-full text-sm">
              <thead class="bg-gray-50">
              <tr>
                <th class="w-[55px] px-3 py-3 text-center"><input type="checkbox" :checked="warehouseAllSelected" @change="toggleWarehouseSelectAll" class="w-4 h-4 rounded accent-[var(--color-primary)]"/></th>
                <th class="w-[120px] px-3 py-3 text-center font-medium text-gray-600">仓库编码</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">仓库名称</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">地址</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
                <th class="w-[160px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
                <th class="w-[150px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="row in warehouseList" :key="row.warehouseId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors" :class="{ 'bg-[var(--color-primary-bg)]/30': warehouseSelectedIds.has(row.warehouseId) }">
                <td class="px-3 py-3 text-center"><input type="checkbox" :checked="warehouseSelectedIds.has(row.warehouseId)" @change="toggleWarehouseRow(row.warehouseId)" class="w-4 h-4 rounded accent-[var(--color-primary)]"/></td>
                <td class="px-3 py-3 text-center text-gray-600">{{ row.warehouseCode }}</td>
                <td class="px-3 py-3 text-center">{{ row.warehouseName }}</td>
                <td class="px-3 py-3 text-center text-gray-500 max-w-[240px] truncate" :title="row.address">{{ row.address || '-' }}</td>
                <td class="px-3 py-3 text-center text-gray-500 max-w-[160px] truncate" :title="row.remark">{{ row.remark || '-' }}</td>
                <td class="px-3 py-3 text-center text-gray-500">{{ row.createTime }}</td>
                <td class="px-3 py-3 text-center whitespace-nowrap">
                  <button @click="handleShowInventory({warehouseId: row.warehouseId, title: row.warehouseName})" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm font-medium">库存</button>
                  <button @click="handleUpdateWarehouse(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm font-medium ml-3">修改</button>
                  <button @click="handleDeleteWarehouse(row)" class="text-red-500 hover:text-red-600 text-sm font-medium ml-3">删除</button>
                </td>
              </tr>
              <tr v-if="warehouseList.length === 0"><td colspan="7" class="px-3 py-10 text-center text-gray-400">暂无数据</td></tr>
              </tbody>
            </table>
          </div>
          <div class="p-3 border-t border-gray-100">
            <pagination :total="warehouseTotal" v-model:page="warehouseQuery.pageNum" v-model:limit="warehouseQuery.pageSize" @pagination="getWarehouseList"/>
          </div>
        </div>

        <!-- 库区管理卡片(选中仓库时显示) -->
        <div v-if="mode === 'area'" class="bg-white border border-gray-200 rounded-lg shadow-sm">
          <div class="p-4 pb-3 border-b border-gray-100 flex items-center justify-between">
            <h3 class="text-sm font-semibold text-gray-700">库区管理 <span class="text-gray-400 font-normal">- {{ selectedWarehouse.warehouseName }}</span></h3>
            <button @click="handleInsertArea" class="h-9 px-4 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors flex items-center gap-1">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增库区
            </button>
          </div>
          <div class="overflow-x-auto relative">
            <div v-if="areaLoading" class="absolute inset-0 bg-white/60 z-10 flex items-center justify-center">
              <svg class="w-7 h-7 animate-spin text-[var(--color-primary)]" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
            </div>
            <table class="w-full text-sm">
              <thead class="bg-gray-50">
              <tr>
                <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">库区编码</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">库区名称</th>
                <th class="w-[120px] px-3 py-3 text-center font-medium text-gray-600">库区类型</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
                <th class="w-[120px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="row in areaList" :key="row.areaId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
                <td class="px-3 py-3 text-center text-gray-600">{{ row.areaCode }}</td>
                <td class="px-3 py-3 text-center">{{ row.areaName }}</td>
                <td class="px-3 py-3 text-center">
                  <span class="inline-block px-2 py-0.5 rounded-full text-xs font-medium border" :class="areaTypeMap[row.areaType] ? areaTypeMap[row.areaType].cls : ''">{{ areaTypeMap[row.areaType] ? areaTypeMap[row.areaType].label : row.areaType }}</span>
                </td>
                <td class="px-3 py-3 text-center text-gray-500 max-w-[200px] truncate" :title="row.remark">{{ row.remark || '-' }}</td>
                <td class="px-3 py-3 text-center">
                  <button @click="handleUpdateArea(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm font-medium">修改</button>
                  <button @click="handleDeleteArea(row)" class="text-red-500 hover:text-red-600 text-sm font-medium ml-3">删除</button>
                </td>
              </tr>
              <tr v-if="areaList.length === 0"><td colspan="5" class="px-3 py-10 text-center text-gray-400">该仓库下暂无库区</td></tr>
              </tbody>
            </table>
          </div>
          <div class="p-3 border-t border-gray-100">
            <pagination :total="areaTotal" v-model:page="areaQuery.pageNum" v-model:limit="areaQuery.pageSize" @pagination="getAreaList"/>
          </div>
        </div>

        <!-- 库位管理卡片(选中库区时显示) -->
        <div v-else-if="mode === 'location'" class="bg-white border border-gray-200 rounded-lg shadow-sm">
          <div class="p-4 pb-3 border-b border-gray-100 flex items-center justify-between">
            <h3 class="text-sm font-semibold text-gray-700">库位管理 <span class="text-gray-400 font-normal">- {{ selectedWarehouse.warehouseName }} / {{ selectedArea.areaName }}</span></h3>
            <button @click="handleInsertLocation" class="h-9 px-4 rounded-lg text-sm font-medium text-[var(--color-primary)] border border-[var(--color-primary)] bg-white hover:bg-[var(--color-primary-bg)] transition-colors flex items-center gap-1">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>新增库位
            </button>
          </div>
          <div class="overflow-x-auto relative">
            <div v-if="locationLoading" class="absolute inset-0 bg-white/60 z-10 flex items-center justify-center">
              <svg class="w-7 h-7 animate-spin text-[var(--color-primary)]" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
            </div>
            <table class="w-full text-sm">
              <thead class="bg-gray-50">
              <tr>
                <th class="w-[130px] px-3 py-3 text-center font-medium text-gray-600">库位编码</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">所属库区</th>
                <th class="w-[110px] px-3 py-3 text-center font-medium text-gray-600">库位类型</th>
                <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
                <th class="w-[120px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="row in locationList" :key="row.locationId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
                <td class="px-3 py-3 text-center text-gray-600">{{ row.locationCode }}</td>
                <td class="px-3 py-3 text-center">{{ row.areaName || '-' }}</td>
                <td class="px-3 py-3 text-center">
                  <span class="inline-block px-2 py-0.5 rounded-full text-xs font-medium border" :class="locationTypeMap[row.locationType] ? locationTypeMap[row.locationType].cls : ''">{{ locationTypeMap[row.locationType] ? locationTypeMap[row.locationType].label : row.locationType }}</span>
                </td>
                <td class="px-3 py-3 text-center text-gray-500 max-w-[200px] truncate" :title="row.remark">{{ row.remark || '-' }}</td>
                <td class="px-3 py-3 text-center">
                  <button @click="handleUpdateLocation(row)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm font-medium">修改</button>
                  <button @click="handleDeleteLocation(row)" class="text-red-500 hover:text-red-600 text-sm font-medium ml-3">删除</button>
                </td>
              </tr>
              <tr v-if="locationList.length === 0"><td colspan="5" class="px-3 py-10 text-center text-gray-400">该库区下暂无库位</td></tr>
              </tbody>
            </table>
          </div>
          <div class="p-3 border-t border-gray-100">
            <pagination :total="locationTotal" v-model:page="locationQuery.pageNum" v-model:limit="locationQuery.pageSize" @pagination="getLocationList"/>
          </div>
        </div>

        <!-- 未选中时的空态提示 -->
        <div v-else class="bg-white border border-gray-200 rounded-lg shadow-sm py-16 flex flex-col items-center gap-3">
          <svg class="w-12 h-12 text-gray-200" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M3 21V9l9-6 9 6v12"/><path d="M9 21v-8h6v8"/></svg>
          <p class="text-sm text-gray-400">请在左侧选择仓库(管理库区)或库区(管理库位)</p>
        </div>
      </div>
    </div>

    <!-- 仓库表单对话框 -->
    <Modal :title="warehouseTitle" v-model="warehouseOpen" width="520px">
      <form @submit.prevent="submitWarehouseForm" class="space-y-4">
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>仓库编码</label>
          <div class="flex-1">
            <input v-model="warehouseForm.warehouseCode" placeholder="请输入仓库编码" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="warehouseErrors.warehouseCode ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="warehouseErrors.warehouseCode" class="text-xs text-red-500 mt-1">{{ warehouseErrors.warehouseCode }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>仓库名称</label>
          <div class="flex-1">
            <input v-model="warehouseForm.warehouseName" placeholder="请输入仓库名称" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="warehouseErrors.warehouseName ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="warehouseErrors.warehouseName" class="text-xs text-red-500 mt-1">{{ warehouseErrors.warehouseName }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">仓库地址</label>
          <div class="flex-1">
            <input v-model="warehouseForm.address" placeholder="请输入仓库地址" class="w-full h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <div class="flex-1">
            <textarea v-model="warehouseForm.remark" placeholder="请输入备注" rows="3" class="w-full px-3 py-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 resize-none"/>
          </div>
        </div>
      </form>
      <template #footer>
        <button @click="submitWarehouseForm" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">保存</button>
        <button @click="warehouseOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 库区表单对话框 -->
    <Modal :title="areaTitle" v-model="areaOpen" width="520px">
      <form @submit.prevent="submitAreaForm" class="space-y-4">
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>所属仓库</label>
          <div class="flex-1">
            <select v-model="areaForm.warehouseId" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20 bg-white" :class="areaErrors.warehouseId ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
              <option :value="null" disabled>请选择所属仓库</option>
              <option v-for="wh in warehouseOptions" :key="wh.warehouseId" :value="wh.warehouseId">{{ wh.warehouseName }}</option>
            </select>
            <p v-if="areaErrors.warehouseId" class="text-xs text-red-500 mt-1">{{ areaErrors.warehouseId }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库区编码</label>
          <div class="flex-1">
            <input v-model="areaForm.areaCode" placeholder="请输入库区编码(同一仓库内唯一)" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="areaErrors.areaCode ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="areaErrors.areaCode" class="text-xs text-red-500 mt-1">{{ areaErrors.areaCode }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库区名称</label>
          <div class="flex-1">
            <input v-model="areaForm.areaName" placeholder="请输入库区名称" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="areaErrors.areaName ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="areaErrors.areaName" class="text-xs text-red-500 mt-1">{{ areaErrors.areaName }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库区类型</label>
          <div class="flex-1">
            <select v-model="areaForm.areaType" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20 bg-white" :class="areaErrors.areaType ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
              <option :value="null" disabled>请选择库区类型</option>
              <option v-for="(item, key) in areaTypeMap" :key="key" :value="Number(key)">{{ item.label }}</option>
            </select>
            <p v-if="areaErrors.areaType" class="text-xs text-red-500 mt-1">{{ areaErrors.areaType }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <div class="flex-1">
            <textarea v-model="areaForm.remark" placeholder="请输入备注" rows="3" class="w-full px-3 py-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 resize-none"/>
          </div>
        </div>
      </form>
      <template #footer>
        <button @click="submitAreaForm" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">保存</button>
        <button @click="areaOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 库位表单对话框 -->
    <Modal :title="locationTitle" v-model="locationOpen" width="520px">
      <form @submit.prevent="submitLocationForm" class="space-y-4">
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>所属仓库</label>
          <div class="flex-1">
            <select v-model="formWarehouseId" @change="onFormWarehouseChange" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20 bg-white" :class="locationErrors.warehouseId ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
              <option :value="null" disabled>请选择所属仓库</option>
              <option v-for="wh in warehouseOptions" :key="wh.warehouseId" :value="wh.warehouseId">{{ wh.warehouseName }}</option>
            </select>
            <p v-if="locationErrors.warehouseId" class="text-xs text-red-500 mt-1">{{ locationErrors.warehouseId }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>所属库区</label>
          <div class="flex-1">
            <select v-model="locationForm.areaId" :disabled="!formWarehouseId" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20 bg-white disabled:bg-gray-50 disabled:text-gray-400" :class="locationErrors.areaId ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
              <option :value="null" disabled>{{ formWarehouseId ? '请选择所属库区' : '请先选择所属仓库' }}</option>
              <option v-for="area in areaOptions" :key="area.areaId" :value="area.areaId">{{ area.areaName }}({{ area.areaCode }})</option>
            </select>
            <p v-if="locationErrors.areaId" class="text-xs text-red-500 mt-1">{{ locationErrors.areaId }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库位编码</label>
          <div class="flex-1">
            <input v-model="locationForm.locationCode" placeholder="请输入库位编码(同一库区内唯一)" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="locationErrors.locationCode ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="locationErrors.locationCode" class="text-xs text-red-500 mt-1">{{ locationErrors.locationCode }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>库位类型</label>
          <div class="flex-1">
            <select v-model="locationForm.locationType" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20 bg-white" :class="locationErrors.locationType ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'">
              <option :value="null" disabled>请选择库位类型</option>
              <option v-for="(item, key) in locationTypeMap" :key="key" :value="Number(key)">{{ item.label }}</option>
            </select>
            <p v-if="locationErrors.locationType" class="text-xs text-red-500 mt-1">{{ locationErrors.locationType }}</p>
          </div>
        </div>
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">备注</label>
          <div class="flex-1">
            <textarea v-model="locationForm.remark" placeholder="请输入备注" rows="3" class="w-full px-3 py-2 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 resize-none"/>
          </div>
        </div>
      </form>
      <template #footer>
        <button @click="submitLocationForm" class="h-9 px-5 rounded-lg text-sm font-medium text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] transition-colors">保存</button>
        <button @click="locationOpen = false" class="h-9 px-5 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors">取消</button>
      </template>
    </Modal>

    <!-- 库存明细对话框(仓库/库区/库位维度穿透查看, 复用实时库存列表接口) -->
    <Modal :title="inventoryTitle" v-model="inventoryOpen" width="960px">
      <div class="flex items-center gap-2 mb-3">
        <label class="text-sm text-gray-600 flex-shrink-0">商品</label>
        <input v-model="inventoryQuery.goodsKeyword" placeholder="编码 / 名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-44" @keyup.enter="handleInventoryQuery"/>
        <button @click="handleInventoryQuery" :disabled="inventoryLoading" class="h-9 px-4 rounded-lg text-sm font-medium text-white transition-colors flex items-center gap-1 flex-shrink-0" :class="inventoryLoading ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">
          <svg v-if="!inventoryLoading" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          {{ inventoryLoading ? '查询中...' : '搜索' }}
        </button>
        <button @click="resetInventoryQuery" :disabled="inventoryLoading" class="h-9 px-4 rounded-lg text-sm font-medium text-gray-600 border border-gray-300 bg-white hover:bg-gray-50 transition-colors flex-shrink-0">重置</button>
      </div>
      <div class="overflow-x-auto border border-gray-200 rounded-lg relative">
        <div v-if="inventoryLoading" class="absolute inset-0 bg-white/60 z-10 flex items-center justify-center rounded-lg">
          <svg class="w-8 h-8 animate-spin text-[var(--color-primary)]" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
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
            <th class="w-[140px] px-3 py-3 text-center font-medium text-gray-600">最后变动时间</th>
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
          </tr>
          <tr v-if="inventoryList.length === 0"><td colspan="11" class="px-3 py-12 text-center text-gray-400">暂无数据</td></tr>
          </tbody>
        </table>
      </div>
      <pagination :total="inventoryTotal" v-model:page="inventoryQuery.pageNum" v-model:limit="inventoryQuery.pageSize" @pagination="getInventoryList"/>
    </Modal>
  </div>
</template>

<script setup>
import {onMounted, ref, reactive, computed} from "vue";
import {
  deleteWarehouseByWarehouseIds,
  insertWarehouse,
  selectWarehouseAll,
  selectWarehouseByWarehouseId,
  selectWarehouseList,
  selectWarehouseTree,
  updateWarehouse
} from "@/api/wms/warehouse.js";
import {deleteAreaByAreaIds, insertArea, selectAreaByAreaId, selectAreaByWarehouseId, selectAreaList, updateArea} from "@/api/wms/area.js";
import {
  deleteLocationByLocationIds,
  insertLocation,
  selectLocationByLocationId,
  selectLocationList,
  updateLocation
} from "@/api/wms/location.js";
import {selectInventoryList} from "@/api/wms/inventory.js";
import Pagination from "@/components/Pagination/index.vue";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

/*
 * ==================== 类型映射(页面内字典) ====================
 * 库区/库位类型存的是数字, 展示时翻译成中文彩色标签
 * dot 字段是左侧树库区节点前的小圆点颜色
 */
const areaTypeMap = {
  1: {label: '存储区', cls: 'bg-sky-50 text-sky-600 border-sky-200', dot: 'bg-sky-400'},
  2: {label: '拣货区', cls: 'bg-emerald-50 text-emerald-600 border-emerald-200', dot: 'bg-emerald-400'},
  3: {label: '暂存区', cls: 'bg-amber-50 text-amber-600 border-amber-200', dot: 'bg-amber-400'},
  4: {label: '不合格品区', cls: 'bg-rose-50 text-rose-600 border-rose-200', dot: 'bg-rose-400'},
  5: {label: '退货区', cls: 'bg-violet-50 text-violet-600 border-violet-200', dot: 'bg-violet-400'},
}
const locationTypeMap = {
  1: {label: '存储', cls: 'bg-sky-50 text-sky-600 border-sky-200'},
  2: {label: '拣货', cls: 'bg-emerald-50 text-emerald-600 border-emerald-200'},
  3: {label: '暂存', cls: 'bg-amber-50 text-amber-600 border-amber-200'},
  4: {label: '不合格', cls: 'bg-rose-50 text-rose-600 border-rose-200'},
}

/*
 * ==================== 左侧三级树 ====================
 */
//后端组装好的三级树数据(仓库→children库区→children库位)
const tree = ref([])
//关键字过滤框
const filterText = ref('')
//展开状态(记录展开的仓库ID/库区ID集合)
const expandedWarehouseIds = reactive(new Set())
const expandedAreaIds = reactive(new Set())
//当前选中: selectedArea 有值→库位管理模式; 否则 selectedWarehouse 有值→库区管理模式
const selectedWarehouse = ref(null)
const selectedArea = ref(null)

//右侧下卡片的展示模式
const mode = computed(() => {
  if (selectedArea.value) return 'location'
  if (selectedWarehouse.value) return 'area'
  return 'none'
})

//加载三级树
const getTree = () => {
  selectWarehouseTree().then(res => {
    tree.value = res.data || []
    //默认展开全部仓库一级(库区二级保持收起, 由用户点击展开)
    expandedWarehouseIds.clear()
    tree.value.forEach(wh => expandedWarehouseIds.add(wh.warehouseId))
  })
}

/*
 * 关键字过滤: 按名称/编码匹配, 命中的节点保留其完整路径
 * (子级命中→父级保留; 父级命中→其下子级全部保留)
 */
const filteredTree = computed(() => {
  const kw = filterText.value.trim().toLowerCase()
  if (!kw) return tree.value
  return tree.value.map(wh => {
    const whHit = (wh.warehouseName || '').toLowerCase().includes(kw) || (wh.warehouseCode || '').toLowerCase().includes(kw)
    const areas = (wh.children || []).map(area => {
      const areaHit = (area.areaName || '').toLowerCase().includes(kw) || (area.areaCode || '').toLowerCase().includes(kw)
      if (areaHit) return area
      const locs = (area.children || []).filter(loc => (loc.locationCode || '').toLowerCase().includes(kw))
      return locs.length > 0 ? {...area, children: locs} : null
    }).filter(Boolean)
    if (whHit) return wh
    return areas.length > 0 ? {...wh, children: areas} : null
  }).filter(Boolean)
})

//展开状态判断: 有关键字时强制全部展开, 方便浏览过滤结果
const isWarehouseOpen = (wh) => !!filterText.value.trim() || expandedWarehouseIds.has(wh.warehouseId)
const isAreaOpen = (area) => !!filterText.value.trim() || expandedAreaIds.has(area.areaId)
const toggleWarehouse = (wh) => {
  expandedWarehouseIds.has(wh.warehouseId) ? expandedWarehouseIds.delete(wh.warehouseId) : expandedWarehouseIds.add(wh.warehouseId)
}
const toggleArea = (area) => {
  expandedAreaIds.has(area.areaId) ? expandedAreaIds.delete(area.areaId) : expandedAreaIds.add(area.areaId)
}
//仓库节点高亮条件: 未选中库区 且 当前仓库被选中
const isActiveWarehouse = (wh) => !selectedArea.value && selectedWarehouse.value && selectedWarehouse.value.warehouseId === wh.warehouseId

//点击仓库节点: 切换到"库区管理"模式
const clickWarehouse = (wh) => {
  selectedArea.value = null
  selectedWarehouse.value = {warehouseId: wh.warehouseId, warehouseName: wh.warehouseName}
  expandedWarehouseIds.add(wh.warehouseId)
  //同步库区查询条件(否则 warehouseId 为空, getAreaList 会直接跳过请求)
  areaQuery.value.warehouseId = wh.warehouseId
  areaQuery.value.pageNum = 1
  getAreaList()
}

//点击库区/库位节点: 切换到"库位管理"模式(点击库位等同选中其所属库区)
const clickArea = (area, wh) => {
  selectedWarehouse.value = {warehouseId: wh.warehouseId, warehouseName: wh.warehouseName}
  selectedArea.value = {areaId: area.areaId, areaName: area.areaName}
  expandedWarehouseIds.add(wh.warehouseId)
  expandedAreaIds.add(area.areaId)
  //同步库位查询条件(否则 areaId 为空, getLocationList 会直接跳过请求)
  locationQuery.value.areaId = area.areaId
  locationQuery.value.pageNum = 1
  getLocationList()
}

/*
 * ==================== 仓库列表 ====================
 */
const warehouseQuery = ref({pageNum: 1, pageSize: 10, warehouseCode: '', warehouseName: ''})
const warehouseList = ref([])
const warehouseTotal = ref(0)
const warehouseLoading = ref(false)
const warehouseIds = ref([])
const warehouseSelectedIds = reactive(new Set())

const warehouseSingle = computed(() => warehouseIds.value.length !== 1)
const warehouseMultiple = computed(() => warehouseIds.value.length === 0)
const warehouseAllSelected = computed(() => warehouseList.value.length > 0 && warehouseSelectedIds.size === warehouseList.value.length)

const syncWarehouseSelected = () => { warehouseIds.value = [...warehouseSelectedIds] }
const toggleWarehouseRow = (id) => {
  warehouseSelectedIds.has(id) ? warehouseSelectedIds.delete(id) : warehouseSelectedIds.add(id)
  syncWarehouseSelected()
}
const toggleWarehouseSelectAll = () => {
  if (warehouseAllSelected.value) warehouseList.value.forEach(r => warehouseSelectedIds.delete(r.warehouseId))
  else warehouseList.value.forEach(r => warehouseSelectedIds.add(r.warehouseId))
  syncWarehouseSelected()
}

const handleWarehouseQuery = () => { warehouseQuery.value.pageNum = 1; getWarehouseList() }
const resetWarehouseQuery = () => { warehouseQuery.value.warehouseCode = ''; warehouseQuery.value.warehouseName = ''; handleWarehouseQuery() }

const getWarehouseList = () => {
  warehouseLoading.value = true
  selectWarehouseList(warehouseQuery.value).then(res => {
    warehouseList.value = res.rows
    warehouseTotal.value = res.total
    warehouseSelectedIds.clear()
    syncWarehouseSelected()
  }).finally(() => { warehouseLoading.value = false })
}

//仓库表单(新增/修改共用)
const warehouseOpen = ref(false)
const warehouseTitle = ref('')
const warehouseForm = reactive({warehouseId: null, warehouseCode: '', warehouseName: '', address: '', remark: ''})
const warehouseErrors = reactive({warehouseCode: '', warehouseName: ''})

const resetWarehouseForm = () => {
  Object.assign(warehouseForm, {warehouseId: null, warehouseCode: '', warehouseName: '', address: '', remark: ''})
  warehouseErrors.warehouseCode = ''
  warehouseErrors.warehouseName = ''
}

const handleInsertWarehouse = () => {
  resetWarehouseForm()
  warehouseOpen.value = true
  warehouseTitle.value = '新增仓库'
}

const handleUpdateWarehouse = (row) => {
  resetWarehouseForm()
  const warehouseId = row ? row.warehouseId : warehouseIds.value[0]
  if (!warehouseId) return
  selectWarehouseByWarehouseId(warehouseId).then(res => {
    Object.assign(warehouseForm, res.data)
    warehouseOpen.value = true
    warehouseTitle.value = '修改仓库'
  })
}

const handleDeleteWarehouse = (row) => {
  const ids = row ? [row.warehouseId] : warehouseIds.value
  if (!ids || ids.length === 0) return
  ElMessageBox.confirm('删除仓库前请确保其下无库区, 是否确认删除选中的仓库?', '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    deleteWarehouseByWarehouseIds(ids.join(',')).then(() => {
      ElMessage.success('删除成功')
      //若删除的仓库正在左侧选中, 一并清空选择回到空态
      if (selectedWarehouse.value && ids.includes(selectedWarehouse.value.warehouseId)) {
        selectedWarehouse.value = null
        selectedArea.value = null
      }
      getTree()
      getWarehouseList()
      loadWarehouseOptions()
    })
  }).catch(() => {})
}

const validateWarehouseForm = () => {
  warehouseErrors.warehouseCode = warehouseForm.warehouseCode.trim() ? '' : '仓库编码不能为空'
  warehouseErrors.warehouseName = warehouseForm.warehouseName.trim() ? '' : '仓库名称不能为空'
  return !warehouseErrors.warehouseCode && !warehouseErrors.warehouseName
}

const submitWarehouseForm = () => {
  if (!validateWarehouseForm()) return
  if (warehouseForm.warehouseId != null) {
    updateWarehouse({...warehouseForm}).then(() => {
      ElMessage.success('修改成功')
      warehouseOpen.value = false
      getTree()
      getWarehouseList()
      loadWarehouseOptions()
    })
  } else {
    insertWarehouse({...warehouseForm}).then(() => {
      ElMessage.success('新增成功')
      warehouseOpen.value = false
      getTree()
      getWarehouseList()
      loadWarehouseOptions()
    })
  }
}

/*
 * ==================== 库区列表 ====================
 */
const areaQuery = ref({pageNum: 1, pageSize: 10, warehouseId: null})
const areaList = ref([])
const areaTotal = ref(0)
const areaLoading = ref(false)

const getAreaList = () => {
  if (!areaQuery.value.warehouseId) return
  areaLoading.value = true
  selectAreaList(areaQuery.value).then(res => {
    areaList.value = res.rows
    areaTotal.value = res.total
  }).finally(() => { areaLoading.value = false })
}

//库区表单
const areaOpen = ref(false)
const areaTitle = ref('')
const areaForm = reactive({areaId: null, warehouseId: null, areaCode: '', areaName: '', areaType: null, remark: ''})
const areaErrors = reactive({warehouseId: '', areaCode: '', areaName: '', areaType: ''})
//"所属仓库"下拉的数据源(全量仓库)
const warehouseOptions = ref([])

const loadWarehouseOptions = () => {
  selectWarehouseAll().then(res => { warehouseOptions.value = res.data || [] })
}

const resetAreaForm = () => {
  Object.assign(areaForm, {areaId: null, warehouseId: null, areaCode: '', areaName: '', areaType: null, remark: ''})
  areaErrors.warehouseId = ''
  areaErrors.areaCode = ''
  areaErrors.areaName = ''
  areaErrors.areaType = ''
}

const handleInsertArea = () => {
  resetAreaForm()
  //新增库区时默认带上左侧当前选中的仓库
  if (selectedWarehouse.value) areaForm.warehouseId = selectedWarehouse.value.warehouseId
  areaOpen.value = true
  areaTitle.value = '新增库区'
}

const handleUpdateArea = (row) => {
  resetAreaForm()
  selectAreaByAreaId(row.areaId).then(res => {
    Object.assign(areaForm, res.data)
    areaOpen.value = true
    areaTitle.value = '修改库区'
  })
}

const handleDeleteArea = (row) => {
  ElMessageBox.confirm('删除库区前请确保其下无库位, 是否确认删除库区【' + row.areaName + '】?', '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    deleteAreaByAreaIds(row.areaId).then(() => {
      ElMessage.success('删除成功')
      //若删除的库区正在左侧选中, 退回该仓库的"库区管理"模式
      if (selectedArea.value && selectedArea.value.areaId === row.areaId) {
        selectedArea.value = null
      }
      getTree()
      getAreaList()
    })
  }).catch(() => {})
}

const validateAreaForm = () => {
  areaErrors.warehouseId = areaForm.warehouseId ? '' : '所属仓库不能为空'
  areaErrors.areaCode = areaForm.areaCode.trim() ? '' : '库区编码不能为空'
  areaErrors.areaName = areaForm.areaName.trim() ? '' : '库区名称不能为空'
  areaErrors.areaType = areaForm.areaType ? '' : '库区类型不能为空'
  return !areaErrors.warehouseId && !areaErrors.areaCode && !areaErrors.areaName && !areaErrors.areaType
}

const submitAreaForm = () => {
  if (!validateAreaForm()) return
  if (areaForm.areaId != null) {
    updateArea({...areaForm}).then(() => {
      ElMessage.success('修改成功')
      areaOpen.value = false
      getTree()
      getAreaList()
    })
  } else {
    insertArea({...areaForm}).then(() => {
      ElMessage.success('新增成功')
      areaOpen.value = false
      getTree()
      getAreaList()
    })
  }
}

/*
 * ==================== 库位列表 ====================
 */
const locationQuery = ref({pageNum: 1, pageSize: 10, areaId: null})
const locationList = ref([])
const locationTotal = ref(0)
const locationLoading = ref(false)

const getLocationList = () => {
  if (!locationQuery.value.areaId) return
  locationLoading.value = true
  selectLocationList(locationQuery.value).then(res => {
    locationList.value = res.rows
    locationTotal.value = res.total
  }).finally(() => { locationLoading.value = false })
}

//库位表单(所属库区通过"仓库→库区"级联下拉选择)
const locationOpen = ref(false)
const locationTitle = ref('')
const locationForm = reactive({locationId: null, areaId: null, locationCode: '', locationType: null, remark: ''})
const locationErrors = reactive({warehouseId: '', areaId: '', locationCode: '', locationType: ''})
//级联第一级: 表单里选中的仓库ID(不属于库位本身, 仅用于联动加载库区下拉)
const formWarehouseId = ref(null)
//级联第二级: 当前仓库下的库区下拉数据源
const areaOptions = ref([])

const resetLocationForm = () => {
  Object.assign(locationForm, {locationId: null, areaId: null, locationCode: '', locationType: null, remark: ''})
  locationErrors.warehouseId = ''
  locationErrors.areaId = ''
  locationErrors.locationCode = ''
  locationErrors.locationType = ''
  formWarehouseId.value = null
  areaOptions.value = []
}

const handleInsertLocation = () => {
  resetLocationForm()
  //新增库位时默认带上左侧当前选中的库区及其仓库
  if (selectedArea.value) {
    formWarehouseId.value = selectedWarehouse.value ? selectedWarehouse.value.warehouseId : null
    loadAreaOptions(formWarehouseId.value).then(() => {
      locationForm.areaId = selectedArea.value.areaId
    })
  }
  locationOpen.value = true
  locationTitle.value = '新增库位'
}

const handleUpdateLocation = (row) => {
  resetLocationForm()
  selectLocationByLocationId(row.locationId).then(res => {
    const data = res.data
    Object.assign(locationForm, {locationId: data.locationId, areaId: data.areaId, locationCode: data.locationCode, locationType: data.locationType, remark: data.remark})
    //回显级联第一级: 编辑接口联表带出库位所属仓库的 warehouseId
    formWarehouseId.value = data.warehouseId
    if (formWarehouseId.value) loadAreaOptions(formWarehouseId.value)
    locationOpen.value = true
    locationTitle.value = '修改库位'
  })
}

const handleDeleteLocation = (row) => {
  ElMessageBox.confirm('是否确认删除库位【' + row.locationCode + '】?', '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    deleteLocationByLocationIds(row.locationId).then(() => {
      ElMessage.success('删除成功')
      getTree()
      getLocationList()
    })
  }).catch(() => {})
}

//表单里切换仓库: 清空已选库区并联动加载新仓库的库区列表
const onFormWarehouseChange = () => {
  locationForm.areaId = null
  areaOptions.value = []
  if (formWarehouseId.value) loadAreaOptions(formWarehouseId.value)
}

const loadAreaOptions = (warehouseId) => {
  if (!warehouseId) return Promise.resolve()
  return selectAreaByWarehouseId(warehouseId).then(res => { areaOptions.value = res.data || [] })
}

const validateLocationForm = () => {
  locationErrors.warehouseId = formWarehouseId.value ? '' : '所属仓库不能为空'
  locationErrors.areaId = locationForm.areaId ? '' : '所属库区不能为空'
  locationErrors.locationCode = locationForm.locationCode.trim() ? '' : '库位编码不能为空'
  locationErrors.locationType = locationForm.locationType ? '' : '库位类型不能为空'
  return !locationErrors.warehouseId && !locationErrors.areaId && !locationErrors.locationCode && !locationErrors.locationType
}

const submitLocationForm = () => {
  if (!validateLocationForm()) return
  if (locationForm.locationId != null) {
    updateLocation({...locationForm}).then(() => {
      ElMessage.success('修改成功')
      locationOpen.value = false
      getTree()
      getLocationList()
    })
  } else {
    insertLocation({...locationForm}).then(() => {
      ElMessage.success('新增成功')
      locationOpen.value = false
      getTree()
      getLocationList()
    })
  }
}

/*
 * ==================== 库存明细弹窗 ====================
 * 从仓库列表/左侧树(仓库/库区/库位)穿透查看对应维度的实时库存, 复用实时库存列表接口
 */
const inventoryOpen = ref(false)
const inventoryTitle = ref('')
const inventoryLoading = ref(false)
const inventoryList = ref([])
const inventoryTotal = ref(0)
//过滤维度(warehouseId/areaId/locationId 至少一项有值, 打开弹窗时注入) + 商品关键词
const inventoryQuery = ref({pageNum: 1, pageSize: 10, warehouseId: null, areaId: null, locationId: null, goodsKeyword: ''})

const handleInventoryQuery = () => { inventoryQuery.value.pageNum = 1; getInventoryList() }
const resetInventoryQuery = () => { inventoryQuery.value.goodsKeyword = ''; handleInventoryQuery() }

const getInventoryList = () => {
  inventoryLoading.value = true
  selectInventoryList(inventoryQuery.value).then(res => {
    inventoryList.value = res.rows
    inventoryTotal.value = res.total
  }).finally(() => { inventoryLoading.value = false })
}

//打开库存弹窗: scope = {warehouseId, areaId, locationId, title}, 未传的维度置 null 表示不按该维度过滤
const handleShowInventory = (scope) => {
  inventoryQuery.value = {
    pageNum: 1,
    pageSize: 10,
    warehouseId: scope.warehouseId || null,
    areaId: scope.areaId || null,
    locationId: scope.locationId || null,
    goodsKeyword: ''
  }
  inventoryTitle.value = '库存明细 - ' + scope.title
  inventoryOpen.value = true
  getInventoryList()
}

/*
 * ==================== 初始化 ====================
 */
onMounted(() => {
  getTree()
  getWarehouseList()
  loadWarehouseOptions()
})
</script>
