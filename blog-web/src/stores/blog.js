import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { blogInfo, getSiteStats } from '../api/blogInfo'

export const useBlogStore = defineStore('blog', () => {
  const blogConfig=ref({})
    const setBlogConfig=(value)=>{
        blogConfig.value=value
    }

  return {
    blogConfig,
    setBlogConfig
  }
}, {
  // 持久化：只缓存博客基本信息，不缓存统计数据（每次需要最新）
  persist: {
    key: 'blog-store',
    pick: ['blogConfig'], // 只持久化博客配置，统计数据实时获取
  }
})
