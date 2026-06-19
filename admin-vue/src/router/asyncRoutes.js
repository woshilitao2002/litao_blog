import router from './index'
import http from '@/utils/request'
import { getToken } from '@/utils/Cookie'
import userStore from '@/store/userStore'

const componentMap = {
  '/home': () => import('@/views/home/index.vue'),
  '/route': () => import('@/views/route/index.vue'),
  '/center': () => import('@/views/center/index.vue'),
  '/article/articleList': () => import('@/views/article/articleList.vue'),
  '/article/articleAdd': () => import('@/views/article/articleAdd.vue'),
  '/article/labelManagement': () => import('@/views/article/labelManagement.vue'),
  '/article/sortManagement': () => import('@/views/article/sortManagement.vue'),
  '/talk/list': () => import('@/views/talk/list.vue'),
  '/talk/push': () => import('@/views/talk/push.vue'),
  '/photo/photoAlbum': () => import('@/views/photo/photoAlbum.vue'),
  '/photo/photoList/:albumId': () => import('@/views/photo/photoList.vue'),
  '/site/siteManagement': () => import('@/views/site/siteManagement.vue'),
  '/site/messageManagement': () => import('@/views/site/messageManagement.vue'),
  '/site/commentManagement': () => import('@/views/site/commentManagement.vue'),
  '/site/linkManagement': () => import('@/views/site/linkManagement.vue'),
  '/system/user/list': () => import('@/views/system/user/list.vue'),
  '/system/role': () => import('@/views/system/role/index.vue'),
  '/system/menu': () => import('@/views/system/menu/index.vue'),
  '/monitor/online': () => import('@/views/monitor/online/index.vue'),
}

let menuLoaded = false

function menuTreeToRoutes(menuTree) {
  return menuTree
    .map(item => {
      const comp = item.component || componentMap[item.path]
      if (!comp && !item.children?.length) return null
      const route = { path: item.path, meta: { title: item.menuName, icon: item.icon || '' } }
      if (comp) route.component = comp
      if (item.children?.length) {
        const children = menuTreeToRoutes(item.children).filter(Boolean)
        if (children.length > 0) { route.children = children; route.redirect = children[0].path }
        if (!comp && children.length === 0) return null
      }
      return route
    })
    .filter(Boolean)
}

function registerRoutes(menuData) {
  const dynamicRoutes = menuTreeToRoutes(menuData)
  dynamicRoutes.forEach(route => router.addRoute('layout', route))
  // 未在菜单表中但需要动态访问的路由（如相册详情）
  router.addRoute('layout', {
    path: '/photo/photoList/:albumId',
    component: () => import('@/views/photo/photoList.vue'),
    meta: { title: 'photoAlbum', hidden: true }
  })
  router.addRoute('layout', {
    path: '/:matchPath(.*)',
    name: '404',
    component: () => import('@/views/notfound/404.vue'),
    meta: { hidden: true }
  })
  menuLoaded = true
}

export async function loadDynamicRoutes() {
  // 标记路由是否加载完毕，加载完毕直接返回true
  if (menuLoaded) return true
  //如果token不存在，返回false
  if (!getToken()) return false

  const store = userStore()

  // 1. Pinia localStorage 缓存（跨会话持久化）
  const cached = store.getMenuCache()
  if (cached) { registerRoutes(cached); return true }

  // 2. 请求后端
  try {
    const res = await http.get('/menu/userTree')
    if (res.code !== 200 || !res.data?.length) return false
    store.setMenuCache(res.data)
    registerRoutes(res.data)
    return true
  } catch {
    return false
  }
}

export function resetDynamicRoutes() {
  menuLoaded = false
  userStore().clearMenuCache()
  location.reload()
}

export default { loadDynamicRoutes, resetDynamicRoutes }
