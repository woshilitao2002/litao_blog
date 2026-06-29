<template>
  <!-- 浮动按钮 -->
  <button v-if="!panelOpen && userStore.isLogin" class="chat-fab" @click="openPanel">
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
    <span class="cf-dot" v-if="onlineCount"></span>
    <span class="cf-badge" v-if="unreadCount" v-text="unreadCount"></span>
  </button>

  <!-- 聊天面板 -->
  <Teleport to="body">
    <Transition name="panel">
      <div v-if="panelOpen && userStore.isLogin" class="chat-panel">
        <!-- 头部 -->
        <div class="cp-header">
          <div class="cph-left">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
            <div>
              <h3 v-text="chatTitle"></h3>
              <span class="cph-online" @click="showUserList = !showUserList">{{ onlineCount }} 人在线</span>
            </div>
          </div>
          <div class="cph-right">
            <button v-if="chatMode === 'private'" class="cph-back" @click="backToPublic">返回</button>
            <button class="cph-btn" @click="showUserList = !showUserList" title="在线用户">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
            </button>
            <button class="cph-close" @click="panelOpen = false">&times;</button>
          </div>
        </div>

        <!-- 用户列表 -->
        <div v-if="showUserList" class="cp-users">
          <div class="cpu-tip">在线用户 · 点击私聊</div>
          <template v-for="u in onlineUsers" :key="u.senderId">
            <div v-if="u.senderId !== userId" class="cpu-item" @click="openPrivate(u)">
              <span class="cpu-av" :style="{ background: userColor(u.senderName) }" v-text="(u.senderName||'?')[0]"></span>
              <span class="cpu-name" v-text="u.senderName"></span>
              <span class="cpu-dot"></span>
            </div>
          </template>
        </div>

        <!-- 消息区 -->
        <div v-else class="cp-body" ref="bodyRef" @scroll="onBodyScroll">
          <div v-if="loadingHistory" class="cp-sys">加载中...</div>
          <div v-else-if="hasMoreHistory" class="cp-more" @click="loadMore">加载更多</div>
          <div class="cp-sys">—— {{ chatMode === 'private' ? '与 ' + privateTarget?.senderName + ' 的私聊' : '欢迎来到聊天室' }} ——</div>
          <div v-for="m in messages" :key="m.id"
            class="cp-msg"
            :class="{ mine: m.senderId === userId }"
          >
            <span class="cp-msg-av" :style="{ background: userColor(m.senderName) }" v-text="(m.senderName||'?')[0]"></span>
            <div>
              <div class="cp-msg-nm" v-text="m.senderId === userId ? '我' : m.senderName"></div>
              <div class="cp-msg-bub">
                <img v-if="m.contentType === 2" :src="getMinioResourceUrl(m.content)" class="cp-msg-img" @click="previewImage(m.content)" />
                <span v-else v-html="renderFaces(m.content)"></span>
              </div>
              <div class="cp-msg-tm" v-text="fmtTime(m.createdAt)"></div>
            </div>
          </div>
        </div>

        <!-- 表情 -->
        <div v-if="showEmoji && !showUserList" class="cp-emoji">
          <span v-for="(svg, key) in faceSvgs" :key="key" class="cp-emoji-i" v-html="svg" @click="insertFace(key)"></span>
        </div>

        <!-- 输入 -->
        <div class="cp-foot">
          <button class="cpf-btn" @click="showEmoji = !showEmoji" title="表情">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/><line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/></svg>
          </button>
          <button class="cpf-btn cpf-up" title="图片">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
            <input type="file" accept="image/*" @change="uploadImage" />
          </button>
          <input class="cpf-inp" v-model="inputText" placeholder="输入消息..." maxlength="500" @keyup.enter="sendMsg" />
          <button class="cpf-send" @click="sendMsg" :disabled="!inputText.trim()">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/></svg>
          </button>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { ref, computed, watch, nextTick, onBeforeUnmount } from 'vue'
import { useUserStore } from '@/stores/user'
import { getMinioResourceUrl } from '@/utils/tool'
import http from '@/utils/api'

const userStore = useUserStore()
const userId = computed(() => userStore.userInfo?.id)
const token = computed(() => userStore.token)

const panelOpen = ref(false)
const showUserList = ref(false)
const showEmoji = ref(false)
const chatMode = ref('public')
const chatTitle = ref('聊天室')
const inputText = ref('')
const messages = ref([])
const onlineUsers = ref([])
const otherUsers = computed(() => onlineUsers.value.filter(u => u.senderId !== userId.value))
const onlineCount = computed(() => onlineUsers.value.length)
const unreadCount = ref(0)
const privateTarget = ref(null)
const bodyRef = ref(null)
const loadingHistory = ref(false)
const historyPage = ref(1)
const hasMoreHistory = ref(true)

let ws = null
let wsTimer = null

// ====== 颜色映射 ======
const userColor = (name) => {
  const colors = ['linear-gradient(300deg,#74ebd5,#9face6)','linear-gradient(135deg,#f093fb,#f5576c)','linear-gradient(135deg,#fbbf24,#f59e0b)','linear-gradient(135deg,#60a5fa,#3b82f6)','linear-gradient(135deg,#34d399,#10b981)','linear-gradient(135deg,#a78bfa,#7c3aed)']
  let hash = 0
  for (let i = 0; i < name.length; i++) hash = name.charCodeAt(i) + ((hash << 5) - hash)
  return colors[Math.abs(hash) % colors.length]
}

const fmtTime = (t) => {
  if (!t) return ''
  const d = new Date(t), now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (d.toDateString() === now.toDateString()) return ('0'+d.getHours()).slice(-2)+':'+('0'+d.getMinutes()).slice(-2)
  return d.toLocaleDateString()
}

// ====== WebSocket ======
const connectWS = () => {
  if (!token.value) return
  const baseUrl = import.meta.env.VITE_WS_URL || 'ws://localhost:8080'
  ws = new WebSocket(`${baseUrl}/ws/chat?token=${token.value}`)
  ws.onopen = () => { loadHistory(); startHeartbeat() }
  ws.onmessage = (e) => {
    try {
      const data = JSON.parse(e.data)
      if (data.type === 0) {
        onlineUsers.value = data.onlineUsers || []
      } else {
        // 过滤当前模式的消息
        if (chatMode.value === 'public' && data.type === 1) {
          messages.value.push(data)
          if (!panelOpen.value) unreadCount.value++
          scrollBottom()
        } else if (data.type === 2) {
          const myId = Number(userId.value)
          if (Number(data.senderId) === myId || Number(data.receiverId) === myId) {
            messages.value.push(data); if (!panelOpen.value) unreadCount.value++; scrollBottom()
            if (Number(data.senderId) !== myId) {
              const body = data.contentType === 2 ? '[图片]' : data.content
              ElNotification({ title: data.senderName, message: body, type: 'info', duration: 5000, customClass: 'chat-notify' })
            }
          }
        }
      }
    } catch (ex) {}
  }
}

const startHeartbeat = () => {
  wsTimer = setInterval(() => { if (ws?.readyState === 1) ws.send(JSON.stringify({ ping: true })) }, 30000)
}

// ====== 历史消息 ======
const loadHistory = async () => {
  loadingHistory.value = true
  try {
    const res = await http.get('/chat/public/history', { params: { page: 1, pageSize: 30 } })
    if (res?.code === 200) {
      messages.value = (res.data?.records || []).reverse()
      hasMoreHistory.value = (res.data?.total || 0) > 30
    }
  } finally { loadingHistory.value = false }
}

const loadMore = async () => {
  historyPage.value++
  try {
    const res = await http.get('/chat/public/history', { params: { page: historyPage.value, pageSize: 30 } })
    if (res?.code === 200) {
      const old = (res.data?.records || []).reverse()
      messages.value = [...old, ...messages.value]
      hasMoreHistory.value = old.length >= 30
    }
  } catch (e) { historyPage.value-- }
}

// ====== 发送 ======
const sendMsg = () => {
  const text = inputText.value.trim()
  if (!text || !ws || ws.readyState !== 1) return
  ws.send(JSON.stringify({
    chatType: chatMode.value === 'public' ? 1 : 2,
    contentType: 1,
    content: text,
    receiverId: chatMode.value === 'private' ? privateTarget.value?.senderId : null
  }))
  inputText.value = ''
  showEmoji.value = false
}

const uploadImage = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  const fd = new FormData()
  fd.append('file', file)
  try {
    const res = await http.post('/upload/image', fd)
    if (res?.code === 200 && res.data?.filePath) {
      ws.send(JSON.stringify({
        chatType: chatMode.value === 'public' ? 1 : 2,
        contentType: 2,
        content: res.data.filePath,
        receiverId: chatMode.value === 'private' ? privateTarget.value?.senderId : null
      }))
    }
  } catch (e) { ElMessage.error('图片上传失败') }
  e.target.value = ''
}

// ====== 私聊 ======
const openPrivate = (user) => {
  chatMode.value = 'private'
  privateTarget.value = user
  chatTitle.value = user.senderName
  showUserList.value = false
  messages.value = []
  loadPrivateHistory(user.senderId)
}

const backToPublic = () => {
  chatMode.value = 'public'
  privateTarget.value = null
  chatTitle.value = '聊天室'
  messages.value = []
  loadHistory()
}

const loadPrivateHistory = async (targetId) => {
  try {
    const res = await http.get('/chat/private/history', { params: { targetUserId: targetId, page: 1, pageSize: 50 } })
    if (res?.code === 200) {
      messages.value = (res.data?.records || []).reverse()
    }
  } catch (e) {}
}

// ====== 表情 ======
const faceSvgs = {
  smile: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><circle cx="14" cy="16" r="2" fill="#333"/><circle cx="26" cy="16" r="2" fill="#333"/><path d="M13 24 Q20 31 27 24" stroke="#333" stroke-width="2" fill="none"/></svg>',
  laugh: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><ellipse cx="20" cy="26" rx="8" ry="5" fill="#333"/><ellipse cx="20" cy="24" rx="6" ry="2" fill="#ff6b6b"/></svg>',
  love: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><path d="M20 32 L11 22 Q8 18 13 15 Q17 13 20 18 Q23 13 27 15 Q32 18 29 22 Z" fill="#ff6b6b"/></svg>',
  cool: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><rect x="9" y="14" width="7" height="5" rx="2" fill="#333"/><rect x="24" y="14" width="7" height="5" rx="2" fill="#333"/></svg>',
  wink: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><circle cx="14" cy="16" r="2" fill="#333"/><path d="M24 14 Q28 14 28 18" stroke="#333" stroke-width="2" fill="none"/></svg>',
  cry: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><circle cx="14" cy="16" r="2" fill="#333"/><circle cx="26" cy="16" r="2" fill="#333"/><path d="M12 20 Q16 14 20 19" stroke="#4d96ff" stroke-width="2" fill="none"/></svg>',
  angry: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ff6b6b"/><circle cx="14" cy="16" r="2" fill="#333"/><circle cx="26" cy="16" r="2" fill="#333"/><path d="M14 28 Q20 24 26 28" stroke="#333" stroke-width="2" fill="none"/></svg>',
  thumbsup: '<svg width="22" height="22" viewBox="0 0 40 40"><circle cx="20" cy="20" r="18" fill="#ffd93d"/><path d="M26 24 L26 30 Q26 32 24 32 L16 32 L11 26 L11 16 L20 13 Q22 13 22 15 L20 20 L26 20 Q29 20 28 23 L26 24 Z" fill="#fff" stroke="#333" stroke-width="1.5"/></svg>',
}
const faceKeys = Object.keys(faceSvgs)
const insertFace = (key) => { inputText.value += '[face:' + key + ']' }
const renderFaces = (text) => {
  if (!text) return ''
  return text.replace(/\[face:(\w+)\]/g, (_, k) => faceSvgs[k] ? `<span class="cp-face">${faceSvgs[k]}</span>` : '')
}

// ====== 面板 ======
const openPanel = () => {
  panelOpen.value = true
  unreadCount.value = 0
  if (!ws || ws.readyState !== 1) { connectWS() }
  else if (chatMode.value === 'public' && messages.value.length === 0) { loadHistory() }
}

const scrollBottom = () => {
  nextTick(() => {
    const el = bodyRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

const onBodyScroll = () => {
  const el = bodyRef.value
  if (el && el.scrollTop === 0 && hasMoreHistory.value && chatMode.value === 'public') loadMore()
}

const previewImage = (url) => window.open(getMinioResourceUrl(url), '_blank')

// 初始化
if (userStore.isLogin) connectWS()

watch(() => userStore.token, (v) => { if (v && !ws) connectWS() })

onBeforeUnmount(() => {
  if (ws) { ws.close(); ws = null }
  if (wsTimer) clearInterval(wsTimer)
})
</script>

<style scoped>
.chat-fab {
  position: fixed; bottom: 28px; right: 28px; z-index: 10100;
  width: 56px; height: 56px; border-radius: 50%; border: none;
  background: var(--btn-grad, linear-gradient(300deg, #74ebd5, #9face6));
  color: #fff; cursor: pointer;
  box-shadow: var(--card-box-shadow, 0 3px 6px 3px rgba(7,17,27,.06));
  display: flex; align-items: center; justify-content: center;
  transition: transform .25s;
}
.chat-fab:hover { transform: scale(1.08); }
.cf-dot { position: absolute; top: 6px; right: 6px; width: 12px; height: 12px; border-radius: 50%; background: #52c41a; border: 2px solid #fff; }
.cf-badge { position: absolute; top: -4px; right: -4px; min-width: 20px; height: 20px; border-radius: 10px; background: #f56c6c; color: #fff; font-size: 11px; display: flex; align-items: center; justify-content: center; padding: 0 6px; }

/* 面板 */
.chat-panel {
  position: fixed; bottom: 100px; right: 28px; z-index: 10099;
  width: 400px; height: 540px; background: #fff; border-radius: 12px;
  box-shadow: var(--card-box-shadow, 0 3px 6px 3px rgba(7,17,27,.06));
  display: flex; flex-direction: column; overflow: hidden;
}
.panel-enter-active { transition: all .25s ease; }
.panel-leave-active { transition: all .2s ease; }
.panel-enter-from, .panel-leave-to { opacity: 0; transform: translateY(20px) scale(.95); }

.cp-header { padding: 14px 20px; background: var(--btn-grad, linear-gradient(300deg,#74ebd5,#9face6)); color: #fff; display: flex; align-items: center; justify-content: space-between; }
.cp-header h3 { font-size: 16px; font-weight: 600; margin: 0; }
.cph-online { font-size: 12px; opacity: .85; cursor: pointer; }
.cph-left { display: flex; align-items: center; gap: 10px; }
.cph-right { display: flex; align-items: center; gap: 6px; }
.cph-btn { background: none; border: none; color: #fff; cursor: pointer; opacity: .8; padding: 4px; border-radius: 50%; display: flex; align-items: center; }
.cph-btn:hover { opacity: 1; background: rgba(255,255,255,.15); }
.cph-back { background: none; border: none; color: #fff; cursor: pointer; opacity: .8; font-size: 13px; }
.cph-close { background: none; border: none; color: #fff; font-size: 18px; cursor: pointer; }

.cp-body { flex: 1; overflow-y: auto; padding: 16px; background: #f8f9fb; display: flex; flex-direction: column; gap: 14px; }
.cp-body::-webkit-scrollbar { width: 4px; }
.cp-body::-webkit-scrollbar-thumb { background: #d4d4d4; border-radius: 2px; }

.cp-sys { text-align: center; font-size: 12px; color: #bbb; }
.cp-more { text-align: center; font-size: 13px; color: var(--primary, #49b1f5); cursor: pointer; padding: 8px 0; }

.cp-msg { display: flex; gap: 8px; align-items: flex-start; max-width: 82%; }
.cp-msg.mine { align-self: flex-end; flex-direction: row-reverse; }
.cp-msg-av { width: 34px; height: 34px; border-radius: 50%; flex-shrink: 0; display: flex; align-items: center; justify-content: center; font-size: 13px; font-weight: 600; color: #fff; }
.cp-msg-bub { padding: 10px 14px; border-radius: 14px; font-size: 14px; line-height: 1.5; word-break: break-word; }
.cp-msg.other .cp-msg-bub { background: #fff; color: #4b4948; border-bottom-left-radius: 4px; box-shadow: 0 1px 2px rgba(0,0,0,.04); }
.cp-msg.mine .cp-msg-bub { background: var(--btn-grad, linear-gradient(300deg,#74ebd5,#9face6)); color: #fff; border-bottom-right-radius: 4px; }
.cp-msg-nm { font-size: 11px; margin-bottom: 3px; font-weight: 500; }
.cp-msg.other .cp-msg-nm { color: #858585; }
.cp-msg.mine .cp-msg-nm { color: rgba(255,255,255,.7); text-align: right; }
.cp-msg-tm { font-size: 10px; margin-top: 4px; }
.cp-msg.other .cp-msg-tm { color: #bbb; }
.cp-msg.mine .cp-msg-tm { color: rgba(255,255,255,.6); text-align: right; }
.cp-msg-img { max-width: 160px; max-height: 120px; border-radius: 10px; cursor: pointer; margin-top: 4px; }
.cp-face { width: 22px; height: 22px; display: inline-block; vertical-align: middle; }
.cp-face :deep(svg) { width: 22px; height: 22px; }

/* 用户列表 */
.cp-users { position: absolute; top: 56px; left: 0; right: 0; bottom: 52px; background: #fff; z-index: 5; overflow-y: auto; }
.cpu-tip { text-align: center; padding: 16px; color: #999; font-size: 13px; }
.cpu-item { display: flex; align-items: center; gap: 12px; padding: 12px 16px; cursor: pointer; border-bottom: 1px solid #f5f5f5; }
.cpu-item:hover { background: #f0f2f5; }
.cpu-av { width: 38px; height: 38px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 14px; font-weight: 600; }
.cpu-name { font-size: 14px; color: #4b4948; font-weight: 500; }
.cpu-dot { margin-left: auto; width: 8px; height: 8px; border-radius: 50%; background: #52c41a; }

/* 表情 */
.cp-emoji { display: flex; gap: 8px; padding: 8px 14px; border-bottom: 1px solid #f0f0f0; flex-wrap: wrap; }
.cp-emoji-i { width: 36px; height: 36px; cursor: pointer; border-radius: 8px; display: flex; align-items: center; justify-content: center; }
.cp-emoji-i:hover { background: #f0f0f0; }
.cp-emoji-i :deep(svg) { width: 30px; height: 30px; pointer-events: none; }

/* 输入 */
.cp-foot { padding: 10px 14px; border-top: 1px solid #f0f0f0; background: #fff; display: flex; gap: 8px; align-items: center; }
.cpf-btn { width: 36px; height: 36px; border: none; background: none; cursor: pointer; color: #858585; border-radius: 50%; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.cpf-btn:hover { background: #f0f0f0; color: var(--primary, #49b1f5); }
.cpf-up { position: relative; overflow: hidden; }
.cpf-up input { position: absolute; inset: 0; opacity: 0; cursor: pointer; }
.cpf-inp { flex: 1; height: 38px; border: 1px solid #e0e0e0; border-radius: 19px; padding: 0 14px; font-size: 14px; outline: none; background: #f5f5f5; }
.cpf-inp:focus { border-color: var(--primary, #49b1f5); background: #fff; }
.cpf-send { width: 38px; height: 38px; border-radius: 50%; border: none; background: var(--btn-grad, linear-gradient(300deg,#74ebd5,#9face6)); color: #fff; cursor: pointer; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.cpf-send:disabled { opacity: .4; }

@media (max-width: 480px) {
  .chat-panel { width: calc(100vw - 16px); right: 8px; bottom: 88px; height: 60vh; }
  .chat-fab { bottom: 20px; right: 20px; width: 50px; height: 50px; }
}
</style>
<style>
.chat-notify { z-index: 10001 !important; }
</style>
