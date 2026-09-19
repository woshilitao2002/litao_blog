/**
 * SSE 消息推送 composable
 *
 * 后端接口:
 *  GET /web/sseGuest              — 游客连接（基于 session hash 生成临时 ID）
 *  GET /web/sse/connect?token=xxx — 已登录用户连接（通过 token 解析 userId）
 *  POST /web/sse/sendGroup       — 群发消息
 *  GET /web/sse/markRead         — 标记消息已读（传 token + articleId）
 */
import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'

const BASE_URL = import.meta.env.VITE_APP_API_URL

// 全局单例：SSE 连接状态
let eventSource = null
let reconnectTimer = null
const MAX_RECONNECT = 5
let reconnectCount = 0

// 事件名称常量（与后端 EventConstant 一致）
export const SSE_EVENT = {
  GUEST_CONNECTED: 'GUEST_CONNECTED',
  USER_CONNECTED: 'USER_CONNECTED',
  PRIVATE_CHAT: 'PRIVATE_CHAT',
  GROUP_CHAT: 'GROUP_CHAT',
  PRIVATE_OFFLINE: 'PRIVATE_OFFLINE',
  GROUP_OFFLINE: 'GROUP_OFFLINE',
}

/**
 * 创建 SSE 连接并监听消息
 *
 * @param {Object} options
 * @param {Function} options.onMessage     — 收到消息回调 (event, data) => void
 * @param {Function} options.onConnected   — 连接成功回调 () => void
 * @param {Function} options.onError       — 错误/断线回调 (error) => void
 * @returns {{ connect: Function, disconnect: Function, isConnected: Ref<boolean> }}
 */
export function useSSE(options = {}) {
  const userStore = useUserStore()
  const isConnected = ref(false)
  let currentUserId = null

  /**
   * 建立 SSE 连接
   * @param {string|null} token — 有 token 则传给后端解析 userId，null 用游客模式
   */
  const connect = (token = null) => {
    disconnect()

    currentUserId = token || null
    const url = currentUserId
      ? `http://${BASE_URL}/web/sse/connect?token=${encodeURIComponent(currentUserId)}`
      : `http://${BASE_URL}/web/sseGuest`
      console.log("当前地址",url);

    console.log(`[SSE] 连接中... ${currentUserId ? '已登录(携带token)' : '游客'}`)

    try {
      eventSource = new EventSource(url)
    } catch (e) {
      console.error('[SSE] EventSource 创建失败:', e)
      return
    }

    // 监听所有事件
    eventSource.onopen = () => {
      isConnected.value = true
      reconnectCount = 0
      console.log(`[SSE] 连接成功`)
      options.onConnected?.()
    }

    eventSource.onerror = (e) => {
      isConnected.value = false
      console.warn('[SSE] 连接错误或断开', e)
      options.onError?.(e)

      // 自动重连（有限次数）
      if (reconnectCount < MAX_RECONNECT) {
        reconnectCount++
        const delay = Math.min(1000 * Math.pow(2, reconnectCount), 30000)
        console.log(`[SSE] 将在 ${delay}ms 后尝试第 ${reconnectCount} 次重连...`)
        reconnectTimer = setTimeout(() => connect(currentUserId), delay)
      }
    }

    // 群发消息
    eventSource.addEventListener(SSE_EVENT.GROUP_CHAT, (e) => {
      console.log(`[SSE] 收到群发消息:`, e.data)
      options.onMessage?.('GROUP_CHAT', e.data)
    })

    // 私聊消息
    eventSource.addEventListener(SSE_EVENT.PRIVATE_CHAT, (e) => {
      console.log(`[SSE] 收到私聊消息:`, e.data)
      options.onMessage?.('PRIVATE_CHAT', e.data)
    })

    // 群发离线补发
    eventSource.addEventListener(SSE_EVENT.GROUP_OFFLINE, (e) => {
      console.log(`[SSE] 收到离线群发:`, e.data)
      options.onMessage?.('GROUP_OFFLINE', e.data)
    })

    // 私聊离线补发
    eventSource.addEventListener(SSE_EVENT.PRIVATE_OFFLINE, (e) => {
      console.log(`[SSE] 收到离线私聊:`, e.data)
      options.onMessage?.('PRIVATE_OFFLINE', e.data)
    })

    // 强制下线通知
    eventSource.addEventListener('kicked', () => {
      console.log('[SSE] 收到强制下线通知')
      userStore.clearUserState()
      disconnect()
      ElMessageBox.alert('您已被管理员强制下线', '提示', {
        confirmButtonText: '确定',
        type: 'warning',
        center: true,
      }).then(() => {
        window.location.href = '/'
      })
    })
  }

  /**
   * 断开连接
   */
  const disconnect = () => {
    if (reconnectTimer) {
      clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
    if (eventSource) {
      eventSource.close()
      eventSource = null
    }
    isConnected.value = false
  }

  /**
   * 根据当前登录状态自动选择连接方式（以 token 判断）
   */
  const autoConnect = () => {
    if (userStore.token) {
      connect(userStore.token)
    } else {
      connect(null)
    }
  }

  return {
    connect,
    disconnect,
    autoConnect,
    isConnected,
  }
}

/**
 * 发送群发消息
 * @param {string} message
 * @returns {Promise}
 */
export async function sendGroupMessage(message) {
  return fetch(`${BASE_URL}/sse/sendGroup?message=${encodeURIComponent(message)}`, {
    method: 'POST',
  }).then(res => res.json())
}

/**
 * 标记消息为已读（根据 articleId，写入 Redis 防止重复推送）
 * @param {number} articleId
 * @returns {Promise}
 */
export async function markMessageRead(articleId) {
  const userStore = useUserStore()
  const token = userStore.token

  if (!articleId) {
    console.warn('[SSE markRead] articleId 为空，跳过')
    return null
  }
  if (!token) {
    console.warn('[SSE markRead] 用户未登录（游客模式），无法持久化已读状态')
    return null
  }

  console.log(`[SSE markRead] 标记已读: articleId=${articleId}`)
  try {
    const res = await fetch(`${BASE_URL}/web/sse/markRead?token=${encodeURIComponent(token)}&articleId=${articleId}`)
    const data = await res.json()
    console.log('[SSE markRead] 结果:', data)
    return data
  } catch (e) {
    console.error('[SSE markRead] 请求失败:', e)
    return null
  }
}
