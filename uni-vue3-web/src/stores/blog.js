import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getBlogConfig, getSiteStats, addView } from '@/api/blog'

export const useBlogStore = defineStore(
  'blog',
  () => {
    const blogConfig = ref({})
    const siteStats = ref({})
    const configLoaded = ref(false)

    const loadConfig = async () => {
      try {
        const res = await getBlogConfig()
        if (res?.code === 200) {
          blogConfig.value = res.data || {}
          configLoaded.value = true
        }
      } catch (e) {
        console.error('加载博客配置失败', e)
      }
    }

    const loadStats = async () => {
      try {
        const res = await getSiteStats()
        if (res?.code === 200) siteStats.value = res.data || {}
      } catch (e) {
        /* ignore */
      }
    }

    const recordVisit = () => addView().catch(() => {})

    return { blogConfig, siteStats, configLoaded, loadConfig, loadStats, recordVisit }
  },
  {
    persist: {
      key: 'blog-store',
      paths: ['blogConfig'],
    },
  }
)
