import router from './index'
import http from '@/utils/request'
import { getToken } from '@/utils/Cookie'

// 路径 → 组件映射表（所有可动态加载的页面）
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
}

// 已加载标记
let menuLoaded = false

/**
 * 将后端菜单树转为 Vue Router 路由
 */
function menuTreeToRoutes(menuTree) {
  return menuTree
    .map(item => {
      // 如果数据库有 component 字段就用它，否则用 componentMap
      const comp = item.component || componentMap[item.path]
      if (!comp && !item.children?.length) return null // 跳过无组件又无子菜单的

      const route = { path: item.path, meta: { title: item.menuName, icon: item.icon || '' } }
      if (comp) route.component = comp

      if (item.children?.length) {
        const children = menuTreeToRoutes(item.children).filter(Boolean)
        if (children.length > 0) {
          route.children = children
          route.redirect = children[0].path
        }
        if (!comp && children.length === 0) return null
      }
      return route
    })
    .filter(Boolean)
}

/**
 * 从后端加载菜单并动态注入路由（登录后调用一次）
 */
export async function loadDynamicRoutes() {
  if (menuLoaded) return true
  if (!getToken()) return false

  try {
    const res = await http.get('/menu/userTree')
    if (res.code !== 200 || !res.data?.length) return false

    const dynamicRoutes = menuTreeToRoutes(res.data)

    // 全部挂到 layout 下
    dynamicRoutes.forEach(route => {
      router.addRoute('layout', route)
    })

    // 404 必须最后添加
    router.addRoute('layout', {
      path: '/:matchPath(.*)',
      name: '404',
      component: () => import('@/views/notfound/404.vue'),
      meta: { hidden: true }
    })

    menuLoaded = true
    return true
  } catch {
    return false
  }
}

/**
 * 重置（退出登录时调用）
 */
export function resetDynamicRoutes() {
  menuLoaded = false
  // 重新加载页面来清除路由
  location.reload()
}

export default { loadDynamicRoutes, resetDynamicRoutes }
