import { createApp } from 'vue'
import Particles from 'vue3-particles'
import { loadFull } from 'tsparticles'
import { createPinia } from 'pinia'
import router from '@/router/index'
import App from './App.vue'
import './per'
import { initRoutes } from './per'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import './assets/style/index.scss'
import './assets/style/dark-theme.scss'
import './assets/font/font_5054723_zkvklqv0v5q/iconfont.css'
import detectDevTools from '@/utils/detectDevTools'


import themSwitch from '@/components/switch/themSwitch.vue'
import Dialog from '@/components/dialog/Dialog.vue'
import Edit from '@/components/edit/index.vue'
import { vRole, vPermission } from '@/directive/permissionDirective'
import { dateFormatYmd } from '@/utils/dateUtils'
import { msgSuccess } from '@/utils/Message'
import ArtSvgIcon from '@/components/artsvgicon/ArtSvgIcon.vue'
import i18n from '@/utils/i18n'
import { getMinioUrl, getMinioResourceUrl, getDefaultAvatar, getDefaultImage } from '@/utils/resourceUtils'

async function bootstrap() {
  if (__BLOCK_DEVTOOLS__) {
    detectDevTools()
  }

  const pinia = createPinia()
  pinia.use(piniaPluginPersistedstate)

  const app = createApp(App)
  app.config.globalProperties.dateFormatYmd = dateFormatYmd
  app.config.globalProperties.msgSuccess = msgSuccess
  app.config.globalProperties.getMinioUrl = getMinioUrl
  app.config.globalProperties.getMinioResourceUrl = getMinioResourceUrl
  app.config.globalProperties.getDefaultAvatar = getDefaultAvatar
  app.config.globalProperties.getDefaultImage = getDefaultImage
  app.directive('role', vRole)
  app.directive('permission', vPermission)
  app.component('themSwitch', themSwitch)
  app.component('Dialog', Dialog)
  app.component('Edit', Edit)
  app.component('ArtSvgIcon', ArtSvgIcon)
  app.use(pinia)

  // 在 router 安装前加载动态路由，消除 "No match" 警告
  await initRoutes()

  app.use(router)
  app.use(i18n)
  app.use(Particles, {
    init: async (engine) => { await loadFull(engine) },
  })
  app.mount('#app')

  detectDevTools()
}

bootstrap()//确保在应用程序启动时加载动态路由
