import { useIntersectionObserver } from '@vueuse/core'

/**
 * 背景图懒加载指令 v-bg-lazy
 * 
 * 用法：
 * <div v-bg-lazy="'https://example.com/image.jpg'"></div>
 * 
 * 特点：
 * - 使用 IntersectionObserver 检测可见性
 * - 进入视口时才加载背景图
 * - 支持预加载图片再设置背景（避免闪烁）
 */
export default {
  mounted(el, binding) {
    const imageUrl = binding.value

    // 如果值为空，直接返回
    if (!imageUrl) return

    // 设置占位背景色（可选）
    el.style.backgroundColor = '#f0f0f0'

    // 使用 IntersectionObserver 监听元素是否进入可视区域
    const { stop } = useIntersectionObserver(el, ([entry]) => {
      if (entry.isIntersecting) {
        // 预加载图片
        const img = new Image()
        img.onload = () => {
          // 图片加载完成后设置背景
          el.style.backgroundImage = `url(${imageUrl})`
          // 可选：添加淡入效果
          el.style.transition = 'background-image 0.3s ease'
        }
        img.onerror = () => {
          // 图片加载失败时也可以尝试直接设置（浏览器会显示失败图标或空白）
          console.warn('[v-bg-lazy] 图片加载失败:', imageUrl)
          el.style.backgroundImage = `url(${imageUrl})`
        }
        img.src = imageUrl

        // 停止观察（只触发一次）
        stop()
      }
    })
  },
  
  // 值更新时重新处理
  updated(el, binding) {
    const imageUrl = binding.value
    if (imageUrl && !el.style.backgroundImage.includes(imageUrl)) {
      // 直接设置新图片（已进入视口，无需再次观察）
      el.style.backgroundImage = `url(${imageUrl})`
    }
  }
}
