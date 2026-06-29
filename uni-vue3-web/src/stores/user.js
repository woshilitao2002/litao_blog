import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, registerApi, getUserInfo, logoutApi } from '@/api/user'

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref('')
    const userInfo = ref(null)
    const loading = ref(false)

    const isLogin = computed(() => !!token.value)
    const nickname = computed(
      () => userInfo.value?.nickname || userInfo.value?.username || '访客'
    )
    const userId = computed(() => userInfo.value?.id || 0)

    const login = async (loginForm) => {
      loading.value = true
      try {
        const res = await loginApi({
          username: loginForm.username,
          password: loginForm.password,
        })
        if (res.code !== 200) throw new Error(res.msg || '登录失败')
        const data = res.data || res
        token.value = data.token || ''
        userInfo.value = data.user || data.userInfo || {
          id: data.id || data.userId,
          username: loginForm.username,
          nickname: data.nickname || loginForm.username,
          avatar: data.avatar || '',
        }
        return { success: true }
      } finally {
        loading.value = false
      }
    }

    const register = async (registerForm) => {
      loading.value = true
      try {
        await registerApi({
          username: registerForm.username,
          password: registerForm.password,
        })
        return { success: true }
      } finally {
        loading.value = false
      }
    }

    const fetchUserInfo = async () => {
      if (!token.value) return false
      try {
        const res = await getUserInfo()
        userInfo.value = res.data || res
        return true
      } catch {
        return false
      }
    }

    const logout = async () => {
      try {
        if (token.value) await logoutApi().catch(() => {})
      } finally {
        token.value = ''
        userInfo.value = null
      }
    }

    return { token, userInfo, loading, isLogin, nickname, userId, login, register, fetchUserInfo, logout }
  },
  {
    persist: {
      key: 'user-store',
      paths: ['token', 'userInfo'],
    },
  }
)
