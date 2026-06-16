import { defineStore } from 'pinia'
import { getToken, removeToken, removeRefreshToken } from '@/utils/Cookie'
import { getInfo, logouts } from '@/api/Login'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const userStore = defineStore('user', () => {
  const router = useRouter()
  const userInfo = ref('')
  const language = ref('zh')
  // 权限码列表：如 ['article:add', 'article:delete', 'user:manage']
  const permissions = ref([])
  // 角色列表：如 ['admin', 'editor']
  const roles = ref([])

  const setUserInfo = (data) => { userInfo.value = data }
  const setLanguage = (data) => { language.value = data }
  const setPermissions = (list) => { permissions.value = list || [] }
  const setRoles = (list) => { roles.value = list || [] }

  /** 判断是否拥有某个权限码（严格校验，不因 admin 角色而绕过） */
  const hasPermission = (perm) => {
    if (!perm) return true
    return permissions.value.includes(perm)
  }

  /** 判断是否拥有某个角色 */
  const hasRole = (role) => {
    if (!role) return true
    return roles.value.includes(role)
  }

  /** 判断是否拥有任意一个权限 */
  const hasAnyPermission = (perms) => {
    if (!perms || !perms.length) return true
    return perms.some(p => permissions.value.includes(p))
  }

  const clearUser = () => {
    userInfo.value = ''
    permissions.value = []
    roles.value = []
  }

  const getInfos = () => {
    return new Promise((resolve, reject) => {
      getInfo().then(res => {
        userInfo.value = res.data
        resolve(res)
      }).catch(error => reject(error))
    })
  }

  const logoutAll = () => {
    return new Promise((resolve, reject) => {
      logouts().then(res => {
        clearUser()
        removeToken()
        removeRefreshToken()
        router.replace('/login')
        resolve(res)
      }).catch(error => reject(error))
    })
  }

  return {
    userInfo, setUserInfo,
    permissions, setPermissions,
    roles, setRoles,
    hasPermission, hasAnyPermission, hasRole,
    getInfos, clearUser, logoutAll,
    language, setLanguage
  }
}, { persist: true })

export default userStore
