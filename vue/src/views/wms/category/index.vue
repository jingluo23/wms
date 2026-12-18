<template>
  <div class="app-container">
    <!-- 顶部查询 -->
    <div class="flex flex-wrap items-end gap-3 mb-4">
      <div class="flex items-center gap-2">
        <label class="text-sm text-gray-600 w-[70px]">分类名称</label>
        <input v-model="query.categoryName" placeholder="请输入分类名称" class="h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20 w-52" @keyup.enter="handleQuery"/>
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
    </div>

    <!-- 树形表格: 数据已拍平成 flatRows, 普通循环渲染即可, 缩进+箭头表达层级 -->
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
          <th class="px-3 py-3 text-center font-medium text-gray-600">分类名称</th>
          <th class="w-[100px] px-3 py-3 text-center font-medium text-gray-600">排序</th>
          <th class="px-3 py-3 text-center font-medium text-gray-600">备注</th>
          <th class="w-[200px] px-3 py-3 text-center font-medium text-gray-600">创建时间</th>
          <th class="w-[240px] px-3 py-3 text-center font-medium text-gray-600">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="fr in flatRows" :key="fr.node.categoryId" class="border-t border-gray-100 hover:bg-gray-50/50 transition-colors">
          <!-- 分类名称: 按层级深度缩进, 有子分类的行前面显示展开/折叠箭头 -->
          <td class="px-3 py-3" :style="{ paddingLeft: (fr.depth * 24 + 12) + 'px' }">
            <div class="flex items-center gap-1.5">
                <span v-if="fr.hasChildren" @click="toggleExpand(fr.node.categoryId)" class="cursor-pointer w-4 h-4 flex items-center justify-center">
                  <svg class="w-3 h-3 text-gray-400 transition-transform duration-200" :class="{ 'rotate-90': expandedKeys.has(fr.node.categoryId) }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="9 18 15 12 9 6"/></svg>
                </span>
              <span v-else class="w-4 h-4"></span>
              {{ fr.node.categoryName }}
            </div>
          </td>
          <td class="px-3 py-3 text-center">{{ fr.node.sort }}</td>
          <td class="px-3 py-3 text-center text-gray-500 max-w-[220px] truncate" :title="fr.node.remark">{{ fr.node.remark || '-' }}</td>
          <td class="px-3 py-3 text-center text-gray-500">{{ fr.node.createTime }}</td>
          <td class="px-3 py-3 text-center">
            <button @click="handleSubInsert(fr.node)" class="text-green-600 hover:text-green-700 text-sm mr-3 font-medium">新增子分类</button>
            <button @click="handleUpdate(fr.node)" class="text-[var(--color-primary)] hover:text-[var(--color-primary-dark)] text-sm mr-3 font-medium">修改</button>
            <button @click="handleDelete(fr.node)" class="text-red-500 hover:text-red-600 text-sm font-medium">删除</button>
          </td>
        </tr>
        <tr v-if="flatRows.length === 0">
          <td colspan="5" class="px-3 py-12 text-center text-gray-400">暂无数据</td>
        </tr>
        </tbody>
      </table>
    </div>

    <!-- 对话框 -->
    <Modal :title="title" v-model="open" width="560px">
      <form @submit.prevent="submitForm" class="space-y-4">
        <!-- 上级分类: 下拉里把分类树拍平展示, 缩进表达层级 -->
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">上级分类</label>
          <div class="flex-1 relative" ref="treeSelectRef">
            <div @click="treeSelectOpen = !treeSelectOpen" class="h-9 px-3 rounded-lg border border-gray-300 text-sm flex items-center justify-between cursor-pointer bg-white hover:border-gray-400 transition-colors">
              <span :class="selectedParentName ? 'text-gray-700' : 'text-gray-400'">{{ selectedParentName || '选择上级分类' }}</span>
              <svg class="w-3.5 h-3.5 text-gray-400 transition-transform duration-200" :class="{ 'rotate-180': treeSelectOpen }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
            </div>
            <div v-if="treeSelectOpen" class="absolute top-full left-0 mt-1 w-full bg-white border border-gray-200 rounded-lg shadow-lg z-50 max-h-[240px] overflow-y-auto py-1">
              <div @click="selectParent(0)" class="px-3 py-1.5 text-sm hover:bg-gray-50 cursor-pointer" :class="{ 'text-[var(--color-primary)] bg-[var(--color-primary-bg)]': form.parentId === 0 }">顶级分类</div>
              <div v-for="opt in flatOptions" :key="opt.node.categoryId" @click="selectParent(opt.node.categoryId)" class="py-1.5 text-sm hover:bg-gray-50 cursor-pointer" :class="{ 'text-[var(--color-primary)] bg-[var(--color-primary-bg)]': form.parentId === opt.node.categoryId }" :style="{ paddingLeft: (opt.depth * 16 + 12) + 'px' }">
                {{ opt.node.categoryName }}
              </div>
            </div>
          </div>
        </div>

        <!-- 分类名称 -->
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0"><span class="text-red-500 mr-0.5">*</span>分类名称</label>
          <div class="flex-1">
            <input v-model="form.categoryName" placeholder="请输入分类名称" class="w-full h-9 px-3 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-[var(--color-primary)]/20" :class="errors.categoryName ? 'border-red-400 focus:border-red-400' : 'border-gray-300 focus:border-[var(--color-primary)]'"/>
            <p v-if="errors.categoryName" class="text-xs text-red-500 mt-1">{{ errors.categoryName }}</p>
          </div>
        </div>

        <!-- 显示排序 -->
        <div class="flex items-start gap-3">
          <label class="w-20 pt-2 text-sm text-gray-600 text-right flex-shrink-0">显示排序</label>
          <div class="flex-1">
            <input v-model.number="form.sort" type="number" min="0" class="w-full h-9 px-3 rounded-lg border border-gray-300 text-sm outline-none focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20"/>
          </div>
        </div>

        <!-- 备注 -->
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
  </div>
</template>

<script setup>
import {onMounted, ref, reactive, computed} from "vue";
import {deleteCategoryByCategoryId, insertCategory, selectCategoryByCategoryId, selectCategoryList, updateCategory} from "@/api/wms/category.js";
import {ElMessage, ElMessageBox} from "@/utils/toast.js";

const title = ref('')
const open = ref(false)
const errors = reactive({ categoryName: '' })

const form = reactive({ categoryId: null, parentId: 0, categoryName: '', sort: 0, remark: '' })

//上级分类下拉的展开状态 / 树选项 / 编辑时不可选的分类ID(自己+子孙)
const treeSelectOpen = ref(false)
const treeSelectRef = ref(null)
const categoryOptions = ref([])
const excludeIds = ref([])

//点击页面其他地方时收起上级分类下拉
onMounted(() => {
  document.addEventListener('click', (e) => {
    if (treeSelectRef.value && !treeSelectRef.value.contains(e.target)) treeSelectOpen.value = false
  })
})

/*
 * ==================== 树形表格 ====================
 */
const categoryList = ref([])
const query = ref({ categoryName: '' })
const loading = ref(false)
//展开的分类ID集合(默认全部展开, 点击箭头切换)
const expandedKeys = reactive(new Set())

/*
 * 树拍平成表格行: 递归遍历树, 只输出"位于展开路径上"的行
 * 每行带上 depth(层级深度, 控制缩进) 和 hasChildren(控制箭头显隐)
 * 父节点未展开时不往下走, 子孙行自然不出现 —— 无需递归组件
 */
const flatRows = computed(() => {
  const rows = []
  const walk = (nodes, depth) => {
    for (const node of nodes) {
      const hasChildren = node.children && node.children.length > 0
      rows.push({ node, depth, hasChildren })
      if (hasChildren && expandedKeys.has(node.categoryId)) walk(node.children, depth + 1)
    }
  }
  walk(categoryList.value, 0)
  return rows
})

//切换某行的展开/折叠状态
const toggleExpand = (id) => {
  expandedKeys.has(id) ? expandedKeys.delete(id) : expandedKeys.add(id)
}

//收集树里所有"有子分类"的节点ID, 用来初始化默认全部展开
const collectExpandIds = (nodes, set) => {
  for (const n of nodes) {
    if (n.children && n.children.length > 0) {
      set.add(n.categoryId)
      collectExpandIds(n.children, set)
    }
  }
}

/*
 * ==================== 上级分类下拉 ====================
 */
//下拉选项同样拍平: 缩进表达层级
//被排除的节点(编辑时 = 自己+全部子孙)整棵子树跳过: continue 后不再递归它的孩子, 从源头避免选到非法父级
const flatOptions = computed(() => {
  const rows = []
  const walk = (nodes, depth) => {
    for (const node of nodes) {
      if (excludeIds.value.includes(node.categoryId)) continue
      rows.push({ node, depth })
      if (node.children && node.children.length > 0) walk(node.children, depth + 1)
    }
  }
  walk(categoryOptions.value, 0)
  return rows
})

//下拉框里显示的上级分类名称(0=顶级分类, 否则去树里递归找名称)
const selectedParentName = computed(() => {
  if (form.parentId === 0 || form.parentId === '0') return '顶级分类'
  return findNodeName(categoryOptions.value, form.parentId)
})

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

//在下拉里选中某个分类作为上级分类
const selectParent = (categoryId) => {
  form.parentId = categoryId
  treeSelectOpen.value = false
}

/*
 * ==================== 增删改 ====================
 */
//新增分类(上级默认顶级, 可通过下拉改挂任意分类下)
const handleInsert = () => {
  resetForm()
  if (categoryOptions.value.length === 0) getTreeSelect()
  open.value = true
  title.value = '新增商品分类'
}

//行内"新增子分类": 打开新增弹窗并预填上级分类为当前行
const handleSubInsert = (row) => {
  resetForm()
  if (categoryOptions.value.length === 0) getTreeSelect()
  form.parentId = row.categoryId
  open.value = true
  title.value = '新增子分类'
}

//修改分类: 先回显数据, 再计算不可选的父级(自己+全部子孙, 选了会形成环)
const handleUpdate = (row) => {
  resetForm()
  if (categoryOptions.value.length === 0) getTreeSelect()
  selectCategoryByCategoryId(row.categoryId).then(res => {
    Object.assign(form, res.data)
    //收集"自己+子孙"的ID数组, 传给下拉做排除
    const ids = [form.categoryId]
    const self = findNode(categoryOptions.value, form.categoryId)
    if (self) collectIds(self.children || [], ids)
    excludeIds.value = ids
    open.value = true
    title.value = '修改商品分类'
  })
}

const handleDelete = (row) => {
  const categoryId = row.categoryId
  ElMessageBox.confirm('是否确认删除分类【' + row.categoryName + '】?', '系统提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    deleteCategoryByCategoryId(categoryId).then(() => {
      ElMessage.success('删除成功')
      getList()
      getTreeSelect()
    })
  }).catch(() => {})
}

const resetForm = () => {
  Object.assign(form, { categoryId: null, parentId: 0, categoryName: '', sort: 0, remark: '' })
  errors.categoryName = ''
  treeSelectOpen.value = false
  excludeIds.value = []
}

//表单校验: 只校验分类名称必填(排序/备注选填, 上级分类有默认值)
const validateForm = () => {
  errors.categoryName = form.categoryName.trim() ? '' : '分类名称不能为空'
  return !errors.categoryName
}

const submitForm = () => {
  if (!validateForm()) return
  if (form.categoryId != null) {
    updateCategory({...form}).then(() => {
      ElMessage.success('修改成功')
      open.value = false; getList(); getTreeSelect()
    })
  } else {
    insertCategory({...form}).then(() => {
      ElMessage.success('新增成功')
      open.value = false; getList(); getTreeSelect()
    })
  }
}

/*
 * ==================== 数据加载 ====================
 */
const handleQuery = () => { getList() }
const resetQuery = () => { query.value.categoryName = ''; handleQuery() }

/*
 * 查询列表: 后端返回平铺数据
 * 1. 无查询条件时: 前端按 parentId 递归组树, 树形展示(默认全部展开)
 * 2. 按名称搜索时: 直接平铺展示命中的行(父子可能被拆散, 平铺更直观)
 */
const getList = () => {
  loading.value = true
  selectCategoryList(query.value).then(res => {
    categoryList.value = query.value.categoryName ? res.data : buildTree(res.data, 0)
    //重新组树后默认展开全部
    expandedKeys.clear()
    collectExpandIds(categoryList.value, expandedKeys)
  }).finally(() => { loading.value = false })
}

//加载上级分类下拉的树选项(全量无过滤查询后组树)
const getTreeSelect = () => {
  selectCategoryList({}).then(res => {
    categoryOptions.value = buildTree(res.data, 0)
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

//在树里按ID找节点(递归)
const findNode = (nodes, id) => {
  for (const n of nodes) {
    if (n.categoryId === id) return n
    if (n.children && n.children.length) {
      const found = findNode(n.children, id)
      if (found) return found
    }
  }
  return null
}

//递归收集节点及其全部子孙的ID(编辑时用来排除非法父级)
const collectIds = (nodes, ids) => {
  for (const n of nodes) {
    ids.push(n.categoryId)
    if (n.children && n.children.length) collectIds(n.children, ids)
  }
}

onMounted(() => { getList(); getTreeSelect() })
</script>
