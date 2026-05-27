import { createI18n } from 'vue-i18n'

import zh from '../locales/zh'
import en from '../locales/en'

const messages = {
  'zh': zh,
  'en': en
}

// 获取浏览器默认语言或本地缓存的语言
const getDefaultLanguage = () => {

  const language = JSON.parse(localStorage.getItem('user'))?.language
  if(language)
  {
    return language
  }

  // 简单判断浏览器语言
  return navigator.language.includes('zh') ? 'zh' : 'en'
}

const i18n = createI18n({
  legacy: false, // 设置为 false 以启用 Composition API 模式
  globalInjection: true, // 全局注入 $t 函数，方便在模板中直接使用
  locale: getDefaultLanguage(), // 当前语言标识
  fallbackLocale: 'en', // 备用语言
  messages // 引入语言包对象
})

export default i18n