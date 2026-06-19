import { defineStore } from 'pinia'
import { getToken, removeToken, removeRefreshToken } from '@/utils/Cookie'
import { getInfo, logouts } from '@/api/Login'
import { disconnectSSE } from '@/utils/sse'
import { ref } from 'vue'
import router from '@/router'

const userStore = defineStore('user', () => {
  const userInfo = ref('')
  const language = ref('zh')
  const permissions = ref([])
  const roles = ref([])
  // 菜单树缓存（Pinia persist）
  const menuCache = ref(null)
  // 标签页列表（原 menuStore）
  const tabList = ref([{ path: '/home', meta: { title: 'menu.home' } }])

  const setUserInfo = (data) => { userInfo.value = data }
  const setLanguage = (data) => { language.value = data }
  const setPermissions = (list) => { permissions.value = list || [] }
  const setRoles = (list) => { roles.value = list || [] }

  const hasPermission = (perm) => !perm || permissions.value.includes(perm)
  const hasRole = (role) => !role || roles.value.includes(role)
  const hasAnyPermission = (perms) => !perms?.length || perms.some(p => permissions.value.includes(p))

  const setMenuCache = (data) => { menuCache.value = data }
  const getMenuCache = () => menuCache.value
  const clearMenuCache = () => { menuCache.value = null }

  const addTab = (tab) => { if (!tabList.value.some(t => t.path === tab.path)) tabList.value.push(tab) }
  const removeTab = (tabs) => { tabList.value = tabs }
  const initTabList = () => {
    const map = { '首页':'menu.home', '路由背景':'menu.route', '用户管理':'menu.user', '角色管理':'menu.role', '菜单管理':'menu.menu', '个人中心':'menu.center', '相册管理':'photo.albumTitle', '相册':'menu.photoAlbum', '文章':'menu.article', '文章列表':'menu.articleList', '新增文章':'menu.articleAdd', '标签管理':'menu.labelManagement', '分类管理':'menu.sortManagement', '说说':'menu.talk', '说说列表':'menu.talkList', '发布说说':'menu.talkPush', '网站管理':'menu.site', '网站信息管理':'menu.siteManagement', '留言管理':'menu.messageManagement' }
    tabList.value.forEach(t => { if (map[t.meta.title]) t.meta.title = map[t.meta.title] })
  }

  const clearUser = () => {
    userInfo.value = ''
    permissions.value = []
    roles.value = []
    clearMenuCache()
    tabList.value = [{ path: '/home', meta: { title: 'menu.home' } }]
  }

  const getInfos = () => {
    return new Promise((resolve, reject) => {
      getInfo().then(res => { userInfo.value = res.data; resolve(res) }).catch(error => reject(error))
    })
  }

  const logoutAll = () => {
    return new Promise((resolve, reject) => {
      logouts().then(res => {
        clearUser()
        removeToken()
        removeRefreshToken()
        disconnectSSE()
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
    language, setLanguage,
    menuCache, setMenuCache, getMenuCache, clearMenuCache,
    tabList, addTab, removeTab, initTabList,
  }
}, { persist: true })

export default userStore
