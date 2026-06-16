import router from '@/router/index'
import { getToken } from '@/utils/Cookie'
import userStore from '@/store/userStore'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import i18n from '@/utils/i18n'
import { loadDynamicRoutes } from '@/router/asyncRoutes'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login']

router.beforeEach(async (to, from, next) => {
  const store = userStore()
  NProgress.start()

  if (getToken()) {
    await loadDynamicRoutes()

    if (to.path === '/login') {
      next('/')
      return
    }
    if (to.path === '/') {
      next('/home')
      return
    }

    // 确保用户信息存在
    if (!store.userInfo || !store.userInfo?.nickname) {
      try { await store.getInfos() } catch {}
    }

    // 路由刚注入，to.matched 为空时需重新匹配一次
    if (to.matched.length === 0) {
      next({ ...to, replace: true })
    } else {
      next()
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next('/login')
    }
  }
})

router.afterEach((to) => {
  NProgress.done()
  if (to.meta.title) {
    const { t } = i18n.global
    document.title = t(to.meta.title) + ' - 李韬博客'
  }
})
