import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, registerApi, getUserInfo, logoutApi } from '@/api/userApi'

export const useUserStore = defineStore('user', () => {
  // ====== 状态（persist 插件自动持久化到 localStorage）======
  const token = ref('')
  const userInfo = ref(null)
  const loading = ref(false)
  const loginDialogVisible = ref(false)

  // ====== 计算属性 ======
  const isLogin = computed(() => !!token.value)
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')

  // ====== 方法 ======

  /** 登录 */
  const login = async (loginForm) => {
    loading.value = true
    try {
      const res = await loginApi({
        username: loginForm.username,
        password: loginForm.password,
      })

      if (res.code !== 200) throw new Error(res.msg || '登录失败')

      const data = res.data || res
      token.value = data.token || data.accessToken || ''
      userInfo.value = data.user || data.userInfo || {
        id: data.id,
        username: loginForm.username,
        nickname: data.nickname || loginForm.username,
        avatar: data.avatar || '',
      }

      return { success: true }
    } finally {
      loading.value = false
    }
  }

  /** 注册 */
  const register = async (registerForm) => {
    loading.value = true
    try {
      const res=await registerApi({
        username: registerForm.username,
        password: registerForm.password,
      })
      if(res.code!=200)
      {
        throw new Error(res.msg || '注册失败')
      }
      return { success: true }
    } finally {
      loading.value = false
    }
  }

  /** 获取用户信息 */
  const fetchUserInfo = async () => {
    if (!token.value) return false

    try {
      const res = await getUserInfo()
      userInfo.value = res.data || res
      return true
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // 不自动 clearUserState，避免 token 过期时误清持久化数据
      // 由调用方根据业务需求决定是否退出登录
      return false
    }
  }

  /** 退出登录 */
  const logout = async () => {
    try {
      if (token.value) {
        await logoutApi().catch(() => {})
      }
    } finally {
      clearUserState()
    }
  }

  /** 打开登录弹窗 */
  const openLoginDialog = () => { loginDialogVisible.value = true }

  /** 清除状态 */
  const clearUserState = () => {
    token.value = ''
    userInfo.value = null
  }

  return {
    // 状态
    token,
    userInfo,
    loading,
    loginDialogVisible,
    // 计算属性
    isLogin,
    nickname,
    // 方法
    login,
    register,
    fetchUserInfo,
    logout,
    openLoginDialog,
    clearUserState,
  }
}, {
  // 持久化配置：token + userInfo（刷新后恢复登录状态和 userId）
  persist: {
    key: 'user-store',
    paths: ['token', 'userInfo'],
  },
})
