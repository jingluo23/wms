<template>
  <!-- 仓储多Agent 聊天页: 左会话栏 + 右聊天主区, 整体撑满可视高度(顶栏60+面包屑38+AppMain边距20) -->
  <div class="flex gap-4 h-[calc(100vh-118px)]">

    <!-- ==================== 左栏: 会话列表 ==================== -->
    <div class="w-64 flex-shrink-0 flex flex-col bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
      <!-- 新会话按钮 -->
      <div class="p-3 pb-2">
        <button @click="newSession" :disabled="sending" class="w-full h-9 rounded-lg text-sm font-medium text-white flex items-center justify-center gap-1.5 transition-colors"
                :class="sending ? 'bg-[var(--color-primary)]/50 cursor-not-allowed' : 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]'">
          <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          新会话
        </button>
      </div>

      <!-- 会话列表 -->
      <div class="flex-1 overflow-y-auto px-3 pb-3 space-y-1">
        <div v-for="s in sessions" :key="s.sessionId"
             @click="openSession(s)"
             class="group relative rounded-lg px-3 py-2.5 cursor-pointer border border-transparent transition-colors"
             :class="s.sessionId === currentSessionId ? 'bg-[var(--color-primary-bg)] border-[var(--color-primary-border)]' : 'hover:bg-gray-50'">
          <div class="pr-6">
            <div class="text-sm truncate" :class="s.sessionId === currentSessionId ? 'text-[var(--color-primary-dark)] font-medium' : 'text-gray-700'">{{ s.title }}</div>
            <div class="text-xs text-gray-400 mt-0.5">{{ (s.updateTime || '').slice(5, 16) }} · {{ s.msgCount }}条</div>
          </div>
          <!-- 删除按钮: 悬停浮现 -->
          <button @click.stop="removeSession(s)" title="删除会话"
                  class="absolute right-2 top-1/2 -translate-y-1/2 w-6 h-6 rounded-md flex items-center justify-center text-gray-400 hover:text-red-500 hover:bg-red-50 opacity-0 group-hover:opacity-100 transition-all">
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
          </button>
        </div>
        <div v-if="sessions.length === 0" class="text-center text-xs text-gray-300 py-8">暂无历史会话</div>
      </div>
    </div>

    <!-- ==================== 右侧: 聊天主区 ==================== -->
    <div class="flex-1 min-w-0 flex flex-col bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">

      <!-- 头部: 标题 + Agent 团队徽章 -->
      <div class="px-5 py-3 border-b border-gray-100 flex items-center flex-wrap gap-x-4 gap-y-2">
        <div class="flex items-center gap-2">
          <svg-icon icon-class="仓储多Agent" class="w-6 h-6"/>
          <span class="text-base font-semibold text-gray-800">仓储多Agent</span>
        </div>
        <!-- 团队徽章: 圆点色 + 中文名, 悬停显示职责 -->
        <div class="flex items-center gap-1.5 flex-wrap">
          <span v-for="a in agents" :key="a.name" class="relative group">
            <span class="flex items-center gap-1 px-2 py-0.5 rounded-full text-xs cursor-default border"
                  :class="a.name === 'main_agent' ? 'border-gray-300 bg-gray-50 text-gray-700' : 'border-gray-200 bg-white text-gray-600'">
              <span class="w-1.5 h-1.5 rounded-full" :class="badgeDot(a.name)"></span>{{ a.label }}
            </span>
            <!-- 职责提示气泡 -->
            <span class="absolute bottom-full left-1/2 -translate-x-1/2 mb-1.5 hidden group-hover:block whitespace-nowrap text-xs text-white bg-gray-800 rounded-md px-2.5 py-1 z-20 shadow-lg">{{ a.desc }}</span>
          </span>
        </div>
      </div>

      <!-- 实时状态条: 展示最新进行中的步骤 -->
      <div v-if="sending && runningStep" class="px-5 py-1.5 bg-[var(--color-primary-bg)]/60 border-b border-[var(--color-primary-border)]/40 flex items-center gap-2 text-xs text-[var(--color-primary-dark)]">
        <svg class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
        <span class="font-medium">{{ runningStep.label }}</span>
        <span class="text-[var(--color-primary)]">{{ runningStep.text }}…</span>
      </div>

      <!-- 消息区 -->
      <div ref="scrollRef" class="flex-1 overflow-y-auto px-5 py-4">
        <!-- 空状态: 欢迎语 + 团队介绍 + 快捷提问 -->
        <div v-if="messages.length === 0" class="h-full flex flex-col items-center justify-center text-center px-6">
          <div class="hero-icon"><svg-icon icon-class="仓储多Agent" class="w-16 h-16 block mx-auto mb-4 drop-shadow-sm"/></div>
          <div class="text-lg font-semibold text-gray-800">您好, 我是仓储多Agent智能助手</div>
          <div class="text-sm text-gray-400 mt-1.5">由调度主管协同 4 位专家为您服务, 数据实时来自仓储系统</div>
          <!-- 团队介绍卡片 -->
          <div class="grid grid-cols-5 gap-2.5 mt-7 w-full max-w-3xl">
            <div v-for="a in agents" :key="a.name" class="border border-gray-200 rounded-lg p-3 hover:shadow-md hover:-translate-y-0.5 transition-all">
              <div class="flex items-center justify-center gap-1.5">
                <span class="w-2 h-2 rounded-full flex-shrink-0" :class="badgeDot(a.name)"></span>
                <span class="text-xs font-medium text-gray-700 truncate">{{ a.label }}</span>
              </div>
              <div class="text-[11px] leading-snug text-gray-400 mt-1.5">{{ a.desc }}</div>
            </div>
          </div>
          <!-- 快捷提问 chips -->
          <div class="flex flex-wrap justify-center gap-2.5 mt-7">
            <button v-for="q in QUICK_ASKS" :key="q" @click="sendMessage(q)"
                    class="px-4 py-2 rounded-full text-xs border border-[var(--color-primary-border)] text-[var(--color-primary-dark)] bg-[var(--color-primary-bg)]/50 hover:bg-[var(--color-primary-bg)] hover:-translate-y-0.5 hover:shadow-md transition-all">
              {{ q }}
            </button>
          </div>
        </div>

        <!-- 消息列表 -->
        <div v-else class="space-y-5">
          <div v-for="(msg, i) in messages" :key="i" class="animate-[fade-in_0.25s_ease-out]">

            <!-- 用户气泡: 居右蓝底 -->
            <div v-if="msg.role === 'user'" class="flex justify-end">
              <div class="max-w-[75%] px-4 py-2.5 rounded-2xl rounded-tr-md bg-[var(--color-primary)] text-white text-sm leading-relaxed whitespace-pre-wrap break-words">{{ msg.content }}</div>
            </div>

            <!-- AI 气泡: 居左, 头像 + 时间线 + markdown 内容 -->
            <div v-else class="flex gap-3">
              <svg-icon icon-class="仓储多Agent" class="w-8 h-8 flex-shrink-0 mt-0.5"/>
              <div class="max-w-[85%] min-w-0">

                <!-- 执行步骤时间线 -->
                <div v-if="msg.steps && msg.steps.length" class="mb-2.5">
                  <!-- 折叠统计条: 完成后默认折叠, 点击切换 -->
                  <button @click="msg.collapsed = !msg.collapsed"
                          class="w-full flex items-center gap-2 px-3 py-1.5 rounded-lg bg-gray-50 border border-gray-100 text-xs text-gray-500 hover:bg-gray-100 transition-colors">
                    <svg class="w-3 h-3 transition-transform duration-200" :class="{ 'rotate-90': !msg.collapsed }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="9 18 15 12 9 6"/></svg>
                    <span v-if="!msg.streaming" class="truncate">已协同 {{ stepStat(msg).agents.length }} 位专家 · {{ stepStat(msg).toolCalls }} 次工具调用<template v-if="stepStat(msg).duration != null"> · {{ stepStat(msg).duration }}s</template></span>
                    <span v-else class="text-[var(--color-primary-dark)]">正在协同处理中…</span>
                    <span class="ml-auto text-gray-300 flex-shrink-0">{{ msg.collapsed ? '展开' : '收起' }}</span>
                  </button>

                  <!-- 步骤条目: 状态图标 + 竖线 + 徽章 + 描述 + 结果摘要 + 耗时 -->
                  <div v-show="!msg.collapsed" class="mt-2 ml-1 space-y-0">
                    <div v-for="step in msg.steps" :key="step.seq"
                         class="step-item relative flex gap-2.5 py-1.5 pr-2 rounded-md"
                         :class="step.status === 'running' ? 'bg-[var(--color-primary-bg)]/50' : ''">
                      <!-- 状态图标 -->
                      <span class="w-4 h-4 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5 z-10" :class="stepIconBg(step)">
                        <svg v-if="step.status === 'running'" class="w-3 h-3 animate-spin text-[var(--color-primary)] bg-white rounded-full" viewBox="0 0 24 24" fill="none"><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="4" stroke-linecap="round"/></svg>
                        <svg v-else-if="step.status === 'done'" class="w-2.5 h-2.5 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="4"><polyline points="20 6 9 17 4 12"/></svg>
                        <svg v-else class="w-2.5 h-2.5 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="4"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                      </span>
                      <!-- 步骤主体 -->
                      <div class="flex-1 min-w-0">
                        <div class="flex items-center gap-1.5 flex-wrap">
                          <span class="px-1.5 py-0.5 rounded text-[11px] font-medium text-white flex-shrink-0" :class="badgeBg(step.agent)">{{ step.label }}</span>
                          <span class="text-xs text-gray-600">{{ step.text }}</span>
                          <span v-if="step.duration != null" class="text-[11px] text-gray-300 flex-shrink-0">{{ step.duration }}s</span>
                        </div>
                        <!-- 工具结果摘要: 灰色小字单行截断 -->
                        <div v-if="step.result" class="text-[11px] text-gray-400 mt-0.5 truncate" :title="step.result">{{ step.result }}</div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- markdown 回答内容 + 流式光标 -->
                <div class="md-body text-sm text-gray-800" v-html="renderMd(msg.content)"></div>
                <span v-if="msg.streaming && msg.content" class="inline-block w-[2px] h-4 align-text-bottom bg-[var(--color-primary)] animate-pulse -ml-0.5"></span>
                <!-- 占位: 尚无内容且无步骤时显示思考中 -->
                <div v-if="msg.streaming && !msg.content && !(msg.steps && msg.steps.length)" class="flex items-center gap-2 text-xs text-gray-400 py-1">
                  <svg class="w-3.5 h-3.5 animate-spin" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round" class="opacity-25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
                  主管思考中…
                </div>

                <!-- 消息时间 -->
                <div v-if="msg.createTime && !msg.streaming" class="text-[11px] text-gray-300 mt-1.5">{{ msg.createTime }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="border-t border-gray-100 p-4">
        <div class="flex items-end gap-3">
          <textarea v-model="inputText" rows="3" :disabled="sending" placeholder="请输入您的问题, Enter 发送, Shift+Enter 换行…"
                    @keydown.enter.exact.prevent="sendMessage()"
                    class="flex-1 resize-none px-3.5 py-2.5 rounded-lg border border-gray-300 text-sm outline-none transition-colors bg-white leading-relaxed"
                    :class="sending ? 'bg-gray-50 text-gray-400' : 'focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary)]/20'"></textarea>
          <!-- 发送 / 停止按钮 -->
          <button v-if="!sending" @click="sendMessage()" :disabled="!inputText.trim()"
                  class="h-[46px] px-5 rounded-lg text-sm font-medium text-white flex items-center gap-1.5 transition-colors flex-shrink-0"
                  :class="inputText.trim() ? 'bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)]' : 'bg-[var(--color-primary)]/50 cursor-not-allowed'">
            <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/></svg>
            发送
          </button>
          <button v-else @click="handleStop"
                  class="h-[46px] px-5 rounded-lg text-sm font-medium text-red-500 border border-red-200 bg-red-50 hover:bg-red-100 flex items-center gap-1.5 transition-colors flex-shrink-0">
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="6" width="12" height="12" rx="2"/></svg>
            停止生成
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import MarkdownIt from 'markdown-it'
import { ElMessage, ElMessageBox } from '@/utils/toast.js'
import { chatStream, deleteSession, getAgents, getMessages, getSessions } from '@/api/agent/agent.js'

// markdown 实例: 默认配置 html:false(转义输出), 消息内容安全
const md = new MarkdownIt()
const renderMd = (content) => md.render(content || '')

// ==================== 状态 ====================
const agents = ref([])              // Agent 团队清单
const sessions = ref([])            // 会话列表
const currentSessionId = ref('')    // 当前会话ID
const messages = ref([])            // 当前会话消息 [{role, content, agent, steps, createTime, collapsed, streaming, stat}]
const inputText = ref('')           // 输入框内容
const sending = ref(false)          // 是否正在生成回答
const scrollRef = ref(null)         // 消息区滚动容器
let abortController = null          // 中止控制器(非响应式)

// 快捷提问(空状态展示)
const QUICK_ASKS = ['查询库存低于安全线的商品', '统计近30天出入库趋势', '帮我创建一笔出库单草稿']

// Agent 徽章配色: 主管深色 + 四专家各一色
const AGENT_BADGE = {
  main_agent: 'bg-gray-700',
  inventory_agent: 'bg-[#409EFF]',
  order_agent: 'bg-teal-500',
  analysis_agent: 'bg-amber-500',
  stats_agent: 'bg-violet-500',
}
const badgeBg = (name) => AGENT_BADGE[name] || 'bg-gray-500'
const badgeDot = (name) => AGENT_BADGE[name] || 'bg-gray-400'

// 步骤状态图标底色: 完成绿 / 失败红 / 进行中白底蓝圈
const stepIconBg = (step) => step.status === 'done' ? 'bg-emerald-500' : step.status === 'error' ? 'bg-red-500' : 'bg-white border border-[var(--color-primary-border)]'

// ==================== 计算 ====================
// 最新进行中的步骤(实时状态条展示)
const runningStep = computed(() => {
  const msg = messages.value[messages.value.length - 1]
  if (!msg || !msg.streaming || !msg.steps) return null
  return [...msg.steps].reverse().find(s => s.status === 'running')
})

// 消息统计(折叠条文案): 流式消息优先用 done 事件统计, 历史消息从 steps 计算
const stepStat = (msg) => {
  if (msg.stat) return msg.stat
  const steps = msg.steps || []
  return {
    agents: [...new Set(steps.filter(s => s.type === 'agent_start').map(s => s.agent))],
    toolCalls: steps.filter(s => s.type === 'tool').length,
    duration: null,
  }
}

// ==================== 会话管理 ====================
// 加载会话列表
const loadSessions = () => {
  getSessions().then(res => { sessions.value = res.data || [] })
}

// 打开会话: 加载历史消息并还原时间线
const openSession = (s) => {
  if (s.sessionId === currentSessionId.value) return
  if (sending.value) { ElMessage.warning('AI 正在回答, 请等待完成或先停止'); return }
  currentSessionId.value = s.sessionId
  getMessages(s.sessionId).then(res => {
    messages.value = (res.data || []).map(m => ({
      ...m,
      steps: m.steps || [],
      collapsed: m.role === 'assistant',  // 历史时间线默认折叠
      streaming: false,
    }))
    scrollToBottom()
  })
}

// 新会话: 生成 UUID 并清空消息区
const newSession = () => {
  if (sending.value) return
  currentSessionId.value = crypto.randomUUID()
  messages.value = []
}

// 删除会话: 确认弹窗 -> 删除接口 -> 刷新(删的是当前会话则开新会话)
const removeSession = (s) => {
  ElMessageBox.confirm(`确定删除会话「${s.title}」吗? 删除后聊天记录不可恢复`, '系统提示', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning'
  }).then(() => deleteSession(s.sessionId)).then(() => {
    ElMessage.success('删除成功')
    if (s.sessionId === currentSessionId.value) newSession()
    loadSessions()
  }).catch(() => {})
}

// ==================== 流式对话 ====================
// 结束态兜底: 整轮结束/中断时, 漏收 done 帧的步骤不能继续转圈(后端同 seq 覆盖之外的最后防线)
const settleRunningSteps = (aiMsg, status = 'done') => {
  (aiMsg.steps || []).forEach(s => { if (s.status === 'running') s.status = status })
}

// 发送消息: 追加用户气泡 + AI 占位气泡 -> chatStream 逐帧驱动 UI
const sendMessage = (text) => {
  const content = (text ?? inputText.value).trim()
  if (!content || sending.value) return
  if (!currentSessionId.value) currentSessionId.value = crypto.randomUUID()
  inputText.value = ''
  // 用户气泡
  messages.value.push({ role: 'user', content, createTime: '' })
  // AI 占位气泡(取 reactive 代理引用, 回调里修改才能触发视图更新)
  messages.value.push({ role: 'assistant', content: '', agent: 'main_agent', steps: [], createTime: '', collapsed: false, streaming: true })
  const aiMsg = messages.value[messages.value.length - 1]

  sending.value = true
  abortController = new AbortController()
  chatStream({
    sessionId: currentSessionId.value,
    message: content,
    signal: abortController.signal,
    // 步骤事件: 同 seq 覆盖更新(running -> done), 新 seq 追加
    onStep: (step) => {
      const exist = aiMsg.steps.find(s => s.seq === step.seq)
      if (exist) Object.assign(exist, step)
      else aiMsg.steps.push(step)
      scrollToBottom()
    },
    // 文本增量: 打字机追加
    onToken: (t) => {
      aiMsg.content += t
      scrollToBottom()
    },
    // 整轮结束: 记录统计并折叠时间线
    onDone: (stat) => {
      settleRunningSteps(aiMsg)  // 兜底: 未被 done 帧覆盖的 running 步骤统一收敛为完成
      aiMsg.stat = stat
      aiMsg.streaming = false
      aiMsg.collapsed = true
      sending.value = false
      loadSessions()  // 刷新会话列表(标题/时间/条数已更新)
    },
    // 出错: 提示并恢复输入态(占位气泡无内容则移除)
    onError: (msg) => {
      ElMessage.error(msg)
      settleRunningSteps(aiMsg, 'error')  // 兜底: 出错轮次残留的 running 步骤标为失败(红叉)
      aiMsg.streaming = false
      if (!aiMsg.content && aiMsg.steps.length === 0) {
        messages.value.splice(messages.value.indexOf(aiMsg), 1)
      }
      sending.value = false
    },
  })
  scrollToBottom()
}

// 停止生成: 中断 SSE 连接, 本轮已生成内容保留
const handleStop = () => {
  abortController?.abort()
  const aiMsg = messages.value[messages.value.length - 1]
  if (aiMsg?.streaming) {
    settleRunningSteps(aiMsg, 'error')  // 兜底: 用户中断时残留的 running 步骤标为失败(红叉)
    aiMsg.streaming = false
    aiMsg.collapsed = true
  }
  sending.value = false
  ElMessage.info('已停止生成')
}

// 消息区滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    const el = scrollRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

// ==================== 初始化 ====================
onMounted(() => {
  getAgents().then(res => { agents.value = res.data || [] })
  loadSessions()
  newSession()  // 进入页面默认开一个新会话
})
</script>

<style scoped>
/* 空状态大图标: SvgIcon 组件 scoped 样式(font-size:25px)优先级高于工具类, 需深度覆盖放大 */
.hero-icon :deep(.scg-icon) { font-size: 60px; }

/* markdown 内容样式: 表格/代码块/段落间距(v-html 内容需 :deep) */
.md-body :deep(p) { margin: 6px 0; line-height: 1.75; }
.md-body :deep(p:first-child) { margin-top: 0; }
.md-body :deep(p:last-child) { margin-bottom: 0; }
.md-body :deep(table) { border-collapse: collapse; margin: 10px 0; width: 100%; font-size: 13px; }
.md-body :deep(th), .md-body :deep(td) { border: 1px solid #e5e7eb; padding: 6px 12px; text-align: left; }
.md-body :deep(th) { background: #f9fafb; font-weight: 600; white-space: nowrap; }
.md-body :deep(tr:hover td) { background: #fafbfc; }
.md-body :deep(code) { background: #f3f4f6; padding: 2px 6px; border-radius: 4px; font-size: 12.5px; color: #d63384; }
.md-body :deep(pre) { background: #f6f8fa; padding: 12px 14px; border-radius: 8px; overflow-x: auto; margin: 10px 0; }
.md-body :deep(pre code) { background: none; padding: 0; color: #24292f; }
.md-body :deep(ul), .md-body :deep(ol) { padding-left: 22px; margin: 6px 0; line-height: 1.75; }
.md-body :deep(li) { margin: 3px 0; }
.md-body :deep(blockquote) { border-left: 3px solid var(--color-primary-border); background: #f8fafc; padding: 8px 14px; margin: 8px 0; color: #64748b; border-radius: 0 6px 6px 0; }
.md-body :deep(a) { color: var(--color-primary); text-decoration: none; }
.md-body :deep(a:hover) { text-decoration: underline; }
.md-body :deep(h1), .md-body :deep(h2), .md-body :deep(h3), .md-body :deep(h4) { font-weight: 600; margin: 14px 0 8px; line-height: 1.4; }
.md-body :deep(h1) { font-size: 18px; }
.md-body :deep(h2) { font-size: 16px; }
.md-body :deep(h3) { font-size: 15px; }
.md-body :deep(h4) { font-size: 14px; }
.md-body :deep(hr) { border: none; border-top: 1px solid #e5e7eb; margin: 12px 0; }
.md-body :deep(strong) { font-weight: 600; }

/* 时间线竖线与图标对齐: 图标中心压在 border-l 竖线上 */
.step-item::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 28px;
  bottom: -6px;
  width: 2px;
  background: #f0f1f3;
}
.step-item:last-child::before { display: none; }
</style>
