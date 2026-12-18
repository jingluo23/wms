<template>
  <nav class="w-full h-[60px] flex items-center gap-1">
    <template v-for="(item, index) in topMenuItems" :key="item.path + index">
      <app-link :to="getTopMenuPath(item)">
        <div
          class="h-10 flex items-center px-4 mx-0.5 rounded-lg text-sm font-medium cursor-pointer transition-colors duration-200"
          :class="activeIndex === index
            ? 'text-white bg-gradient-to-r from-[var(--color-primary)] to-[var(--color-primary-light)] shadow-[0_4px_12px_rgba(64,158,255,0.35)] font-semibold'
            : 'text-gray-600 hover:text-[var(--color-primary)] hover:bg-[var(--color-primary-bg)]'"
        >
          <svg-icon :icon-class="item.displayIcon" class="w-4 h-4 mr-1.5 transition-transform duration-200" :class="{ 'scale-110': activeIndex === index }"/>
          <span>{{ item.displayTitle }}</span>
        </div>
      </app-link>
    </template>
  </nav>
</template>

<script setup>
import {computed} from "vue";
import {useRoute, useRouter} from "vue-router";
import AppLink from "@/views/layout/components/Sidebar/AppLink.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import useRouteStore from "@/stores/modules/routeStore.js";

const route = useRoute()
const router = useRouter()
const routeStore = useRouteStore()

const topMenuItems = computed(() => {
  return routeStore.sidebarRouters
    .filter(r => !r.hidden)
    .map(item => {
      let displayTitle = item.meta?.title
      let displayIcon = item.meta?.icon
      if (!displayTitle) {
        const firstChild = (item.children || []).find(c => !c.hidden)
        if (firstChild?.meta) {
          displayTitle = firstChild.meta.title
          displayIcon = firstChild.meta.icon
        }
      }
      return { ...item, displayTitle, displayIcon }
    })
})

const getTopMenuPath = (item) => {
  const visibleChildren = (item.children || []).filter(c => !c.hidden)
  if (visibleChildren.length === 0) return item.path
  const findLeaf = (node) => {
    const children = (node.children || []).filter(c => !c.hidden)
    if (children.length === 0) return node.path
    return findLeaf(children[0])
  }
  const leafPath = findLeaf(visibleChildren[0])
  const base = item.path === '/' ? '' : item.path
  return (base + '/' + leafPath).replace(/\/\//g, '/')
}

//顶部菜单的匹配路径: 后端 buildMenus 会把一级 C 菜单(首页/仓储多Agent)的 path 统一转成 '/',
//此时多个菜单的 item.path 相同, 不能直接拿 item.path 比较, 需用点击后真正跳转的路径来区分
const getMatchPath = (item) => {
  //根路径菜单取第一个叶子子菜单的完整路径
  if (item.path === '/') return getTopMenuPath(item)
  return item.path
}

//当前高亮的顶部菜单下标(用下标而不是路径比较, 避免多个根路径菜单同时点亮)
const activeIndex = computed(() => {
  const path = route.path
  const items = topMenuItems.value
  let best = -1
  let bestLen = 0
  items.forEach((item, index) => {
    const target = getMatchPath(item)
    //根路径 '/' 视为首页
    const matches = path === target || path.startsWith(target + '/') || (target === '/index' && path === '/')
    //保留最长匹配, 防止父级目录抢占子级路径
    if (matches && target.length > bestLen) { best = index; bestLen = target.length }
  })
  //当只有一个顶部菜单时，直接选中它
  if (best === -1 && items.length === 1) return 0
  return best
})
</script>