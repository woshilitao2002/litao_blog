import {watch} from 'vue'
import themStore from '@/store/themStore'

export const watchThem=()=>{
  const store=themStore()
  watch(()=>store.them,(newTheme)=>{
    console.log("主题切换为:", newTheme);
    
    // 设置HTML主题属性
    document.documentElement.setAttribute("theme", newTheme || 'light')
    
    // 添加主题类名
    document.documentElement.className = newTheme === 'dark' ? 'dark-theme' : 'light-theme'
    
    // 更新Element Plus主题变量
    if (newTheme === 'dark') {
      document.documentElement.style.setProperty('--el-bg-color', '#141414')
      document.documentElement.style.setProperty('--el-bg-color-page', '#0a0a0a')
      document.documentElement.style.setProperty('--el-text-color-primary', '#e5eaf3')
    } else {
      document.documentElement.style.setProperty('--el-bg-color', '#ffffff')
      document.documentElement.style.setProperty('--el-bg-color-page', '#f5f7fa')
      document.documentElement.style.setProperty('--el-text-color-primary', '#303133')
    }
  },{immediate: true})
}