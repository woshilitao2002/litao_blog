<template>
  <div class="message-component" :class="type">
    <!-- 消息按钮 + 未读角标 -->
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="message-badge">
      <el-button
        circle
        size="small"
        class="message-btn"
        @click="showMessageDialog"
        :class="{ connected: isConnected }"
      >
        <i class="iconfont icon-xiaoxi"></i>
      </el-button>
    </el-badge>

    <!-- 消息列表弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      title="消息中心"
      width="420px"
      :append-to-body="true"
      @open="markAllRead"
    >
      <div class="message-list" v-if="messages.length > 0">
        <div
          v-for="(msg, index) in messages"
          :key="msg.id || index"
          class="message-item"
          :class="{ unread: !msg.read }"
        >
          <div class="message-type-tag" :class="tagClass(msg.type)">
            {{ typeLabel(msg.type) }}
          </div>
          <div class="message-body" @click="handleMessageClick(msg)">
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
          <div class="message-actions">
            <el-icon class="delete-btn" @click.stop="handleDelete(msg, index)" title="删除消息">
              <i-ep-delete />
            </el-icon>
          </div>
        </div>
      </div>
      <div v-else class="no-messages">
        <i class="iconfont icon-xiaoxi"></i>
        <p>暂无消息</p>
        <span class="status-text">{{ isConnected ? '已连接' : '连接中...' }}</span>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

import { useSSE, markMessageRead } from '@/composables/useSse'
import { useUserStore } from '@/stores/user'
const props = defineProps({
  type: {
    type: String,
    default: 'pc' // pc or mobile
  }
})

const userStore = useUserStore()
const router = useRouter()
const dialogVisible = ref(false)
const messages = ref([])
const isConnected = ref(false)

// 最大保存的消息条数
const MAX_MESSAGES = 50

/** 反转 HTML 实体（兼容旧数据） */
const unescapeHtml = (str) => {
  if (!str) return str
  return str.replace(/&quot;/g, '"')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&')
    .replace(/&#39;/g, "'")
}

// ========== SSE 连接 ==========
const { connect, disconnect, autoConnect, isConnected: sseConnected } = useSSE({
  onConnected: () => {


    isConnected.value = true
       console.log("SSE 已连接,1111111111",isConnected.value);
  },
  onError: () => {
    console.log("连接失败");

    isConnected.value = false
  },
  onMessage: (eventType, data) => {
    addMessage(eventType, data)
  }
})

// 监听连接状态变化（响应式同步）
onMounted(() => {
  // 自动连接：根据 token 判断游客/已登录
  autoConnect()

  // 监听 token 变化（登录/登出/切换账号），重新连接
let lastToken = userStore.token || null
const unwatch = userStore.$subscribe((mutation, state) => {
  const newToken = state.token || null
  if (newToken !== lastToken) {
    console.log(`[SSE] 登录状态变化: ${lastToken ? '已登录' : '游客'} → ${newToken ? '已登录' : '游客'}, 重新连接`)
    lastToken = newToken
    messages.value = []
    disconnect()
    setTimeout(() => autoConnect(), 300)
  }
})

  onUnmounted(() => {
    unwatch()
    disconnect()
  })
})


/**
 * 新增一条消息
 * 其他类型为纯文本
 */
const addMessage = (type, rawContent) => {
  const now = new Date()
  const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`

  // 尝试解析 JSON 消息
  let content = rawContent
  let articleId = null
  if (type === 'GROUP_CHAT' || type === 'GROUP_OFFLINE') {
    // 先尝试直接解析，失败则 unescape HTML 实体后再解析（兼容旧数据）
    for (const data of [rawContent, unescapeHtml(rawContent)]) {
      try {
        const parsed = JSON.parse(data)
        if (parsed.articleId) {
          articleId = parsed.articleId
          content = `新增了一篇「${parsed.title || '未知文章'}」的文章`
        }
        break // 解析成功即退出
      } catch (e) {
        // 继续下一次尝试
      }
    }
  }

  messages.value.unshift({
    id: Date.now(),
    type,
    content,
    articleId,
    time: timeStr,
    read: false,
  })

  // 限制最大条数
  if (messages.value.length > MAX_MESSAGES) {
    messages.value = messages.value.slice(0, MAX_MESSAGES)
  }
}

/** 打开弹窗时标记所有为已读（本地 + 后端 Redis） */
const markAllRead = async () => {
  messages.value.forEach(m => m.read = true)
  // 通知后端标记已读，防止刷新后重复推送
  const articleIds = [...new Set(messages.value.filter(m => m.articleId).map(m => m.articleId))]
  for (const id of articleIds) {
    await markMessageRead(id).catch(() => {})
  }
}

/**
 * 点击消息 - 根据类型跳转详情页 + 标记已读（写入 Redis 防止重复推送）
 */
const handleMessageClick = async (msg) => {
  console.log('[Message] 点击消息:', msg)

  // 标记本地已读
  msg.read = true

  // 有 articleId 时通知后端标记已读（防止刷新后重复推送）
  if (msg.articleId) {
    const result = await markMessageRead(msg.articleId)
    if (!result || result.code !== 200) {
      console.warn('[Message] 标记已读失败，刷新可能仍会显示此消息')
    }
  }

  dialogVisible.value = false

  switch (msg.type) {
    case 'GROUP_CHAT':
    case 'GROUP_OFFLINE':
      if (msg.articleId) {
        router.push({ path: '/article', query: { id: String(msg.articleId) } })
      } else {
        router.push('/article')
      }
      break
    default:
      break
  }
}

/**
 * 删除单条消息 + 标记已读（写入 Redis）
 */
const handleDelete = async (msg, index) => {
  console.log('[Message] 删除消息:', msg)

  // 有 articleId 时通知后端标记已读
  if (msg.articleId) {
    await markMessageRead(msg.articleId)
  }
  messages.value.splice(index, 1)
}

const showMessageDialog = () => {
  dialogVisible.value = true
}

// ========== 计算属性 ==========

const unreadCount = computed(() =>
  messages.value.filter(msg => !msg.read).length
)

/** 根据事件类型返回标签文字 */
const typeLabel = (type) => {
  const map = {
    GROUP_CHAT: '系统通知',
    PRIVATE_CHAT: '私信',
    GROUP_OFFLINE: '通知',
    PRIVATE_OFFLINE: '离线消息',
  }
  return map[type] || '消息'
}

/** 根据事件类型返回标签样式类 */
const tagClass = (type) => {
  const map = {
    GROUP_CHAT: 'tag-system',
    PRIVATE_CHAT: 'tag-private',
    GROUP_OFFLINE: 'tag-system',
    PRIVATE_OFFLINE: 'tag-offline',
  }
  return map[type] || 'tag-default'
}

// 暴露方法供外部调用
defineExpose({
  addMessage,
  clearMessages: () => { messages.value = [] }
})
</script>

<style scoped>
.message-component {
  display: inline-block;
}

.message-badge {
  cursor: pointer;
}

.message-btn {
  padding: 8px;
  font-size: 16px;
  position: relative;
  transition: all 0.3s;
}

.message-btn:hover {
  background: rgba(64, 158, 255, 0.1);
  transform: scale(1.05);
}

/* 连接状态指示 */
.message-btn.connected::after {
  content: '';
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #67c23a;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

/* ====== 消息列表 ====== */
.message-list {
  max-height: 450px;
  overflow-y: auto;
}

.no-messages {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.no-messages i {
  font-size: 40px;
  color: #ddd;
  margin-bottom: 10px;
  display: block;
}

.no-messages p {
  margin: 8px 0 4px;
  font-size: 14px;
}

.status-text {
  font-size: 12px;
  color: #bbb;
}

/* ====== 单条消息 ====== */
.message-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
  border-radius: 6px;
  margin-bottom: 4px;
}

.message-item:hover {
  background: #f9fafb;
}

.message-item.unread {
  background: #ecf5ff;
}

.message-item.unread .message-text {
  font-weight: 500;
}

/* 消息体 - 可点击 */
.message-body {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.message-body:hover .message-text {
  color: #409eff;
}

/* 类型标签 */
.message-type-tag {
  flex-shrink: 0;
  padding: 2px 8px;
  border-radius: 3px;
  font-size: 11px;
  color: #fff;
  line-height: 1.6;
  white-space: nowrap;
}

.tag-system   { background: #409eff; }
.tag-private  { background: #e6a23c; }
.tag-offline  { background: #909399; }
.tag-default  { background: #909399; }

.message-body {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.message-body:hover .message-text {
  color: #409eff;
}

.message-text {
  font-size: 13px;
  color: #333;
  line-height: 1.5;
  word-break: break-all;
}

.message-time {
  font-size: 11px;
  color: #aaa;
  margin-top: 4px;
}

/* 操作区 - 删除按钮 */
.message-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  padding-top: 2px;
  opacity: 0;
  transition: opacity 0.2s;
}

.message-item:hover .message-actions {
  opacity: 1;
}

.delete-btn {
  cursor: pointer;
  color: #c0c4cc;
  font-size: 14px;
  transition: color 0.2s;
}

.delete-btn:hover {
  color: #f56c6c;
}
</style>
