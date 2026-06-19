import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import App from './App.vue'
import router from './router'
import "./assets/style/tailwind.css";
import "./assets/style/base.scss"
import { dateFormatYmd, getMinioResourceUrl, daysExact } from './utils/tool'
import urlConfig from '@/utils/urlConfig.js'
import directivesPlugin from './directives/directivesPlugin'
import BaseSkeleton from './components/Skeleton/BaseSkeleton.vue'

const app = createApp(App)

// 创建 Pinia 实例并添加持久化插件
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

// 全局工具方法
app.config.globalProperties.dateFormatYmd = dateFormatYmd
app.config.globalProperties.daysExact = daysExact
app.config.globalProperties.getMinioResourceUrl = getMinioResourceUrl
app.config.globalProperties.urlConfig = urlConfig

// 注册全局组件
app.component('BaseSkeleton', BaseSkeleton)

app.use(directivesPlugin)
app.use(pinia)
app.use(router)
app.mount('#app')
