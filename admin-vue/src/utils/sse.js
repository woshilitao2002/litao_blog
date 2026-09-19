import { removeToken, removeRefreshToken } from '@/utils/Cookie'
import userStore from '@/store/userStore'
import router from '@/router'

let source = null

/**
 * 登录后订阅 SSE，监听踢出等事件
 */
export function subscribeSSE(token) {
  disconnectSSE()
  source = new EventSource(`http://8.130.124.17:8080/sse/subscribe?token=${token}`)
  source.addEventListener('kicked', () => {
    disconnectSSE()
    removeToken()
    removeRefreshToken()
    userStore().setUserInfo(null)
    ElMessageBox.alert('您已被管理员强制下线', '提示', {
      confirmButtonText: '确定',
      type: 'warning',
      center: true,
    }).then(() => {
      router.replace('/login')
    })
  })
  source.onerror = () => {
    disconnectSSE()
  }
}

export function disconnectSSE() {
  if (source) { source.close(); source = null }
}
