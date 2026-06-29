import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'layout',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/home',
    children: [
      // 首页作为默认兜底，其他路由由 asyncRoutes 动态注入
      {
        path: '/home',
        name: 'home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: 'menu.home' }
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: 'login.title' }
  },
  {
    path: '/weather',
    name: 'weather',
    component: () => import('@/views/weather/index.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
