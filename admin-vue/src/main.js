import { createApp } from 'vue'
import Particles from 'vue3-particles';
import { loadFull } from 'tsparticles';
import {createPinia} from 'pinia'
import router from '@/router/index'
import App from './App.vue'
import './per'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import './assets/style/index.scss'
import './assets/style/dark-theme.scss'
import './assets/font/font_5054723_zkvklqv0v5q/iconfont.css'

import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

import themSwitch from '@/components/switch/themSwitch.vue'
import Dialog from '@/components/dialog/Dialog.vue'
import Edit from '@/components/edit/index.vue'
import { vRole } from '@/directive/permissionDirective'
import { vPermission } from '@/directive/permissionDirective'
import {dateFormatYmd} from '@/utils/dateUtils'
import {msgSuccess} from '@/utils/Message'
import ArtSvgIcon from '@/components/artsvgicon/ArtSvgIcon.vue'
import i18n from '@/utils/i18n'
import {getMinioUrl, getMinioResourceUrl, getDefaultAvatar, getDefaultImage} from '@/utils/resourceUtils'




const pinia=createPinia()
pinia.use(piniaPluginPersistedstate);
const app=createApp(App)
app.config.globalProperties.dateFormatYmd=dateFormatYmd
app.config.globalProperties.msgSuccess=msgSuccess
app.config.globalProperties.getMinioUrl=getMinioUrl
app.config.globalProperties.getMinioResourceUrl=getMinioResourceUrl
app.config.globalProperties.getDefaultAvatar=getDefaultAvatar
app.config.globalProperties.getDefaultImage=getDefaultImage
app.directive('role', vRole)
app.directive('permission', vPermission)
app.component('themSwitch',themSwitch)
app.component('Dialog',Dialog)
app.component('Edit',Edit)
app.component('ArtSvgIcon',ArtSvgIcon)
app.use(pinia)
app.use(router)
app.use(i18n) // 注册 i18n
app.use(ElementPlus)
app.use(Particles,{
  init: async (engine) => {
await loadFull(engine); // 加载完整引擎
},
})
app.mount('#app')
