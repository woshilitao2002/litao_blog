import router from '@/router/index'
import { getToken, removeToken } from '@/utils/Cookie'
import userStore from '@/store/userStore'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import i18n from '@/utils/i18n'
import { loadDynamicRoutes } from '@/router/asyncRoutes'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login']

/** main.js 在 router 安装前调用，确保路由就位 */
export async function initRoutes() {
  return loadDynamicRoutes()
}

router.beforeEach(async (to, from, next) => {
  const store = userStore()
  NProgress.start()
  //判断token是否存在
  if (getToken()) {
    const ok = await loadDynamicRoutes()

    // 路由加载失败 → token 失效，清空回登录页
    if (!ok) {
      removeToken()
      store.clearUser()
      next('/login')
      return
    }

    if (to.path === '/login') { next('/'); return }
    if (to.path === '/') { next('/home'); return }

    if (!store.userInfo?.id) {
      try { await store.getInfos() } catch (_) {}
    }

    // 路由未匹配且是首次尝试 → 重试一次
    if (to.matched.length === 0) {
      if (from.path === to.path) {
        // 已重试仍不匹配 → 回首页
        next('/')
      } else {
        next({ path: to.path, replace: true })
      }
      return
    }

    next()
  } else {
    if (whiteList.includes(to.path)) { next() } else { next('/login') }
  }
})

router.afterEach((to) => {
  NProgress.done()
  if (to.meta.title) {
    const { t } = i18n.global
    document.title = t(to.meta.title) + ' - 李韬博客'
  }
})
