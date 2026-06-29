// 性能监控工具
export const PerformanceMonitor = {
  // 监控 FCP (First Contentful Paint)
  observeFCP() {
    if (!performance || !PerformanceObserver) return

    const observer = new PerformanceObserver((list) => {
      for (const entry of list.getEntries()) {
        if (entry.name === 'first-contentful-paint') {
          console.log(`FCP: ${entry.startTime.toFixed(2)}ms`)
          
          // 可以发送到监控平台
          this.sendMetrics({
            type: 'FCP',
            value: entry.startTime,
            timestamp: Date.now()
          })
        }
      }
    })

    observer.observe({ entryTypes: ['paint'] })
  },

  // 监控 LCP (Largest Contentful Paint)
  observeLCP() {
    if (!performance || !PerformanceObserver) return

    const observer = new PerformanceObserver((list) => {
      for (const entry of list.getEntries()) {
        if (entry.entryType === 'largest-contentful-paint') {
          console.log(`LCP: ${entry.startTime.toFixed(2)}ms`)
          
          this.sendMetrics({
            type: 'LCP',
            value: entry.startTime,
            timestamp: Date.now()
          })
        }
      }
    })

    observer.observe({ entryTypes: ['largest-contentful-paint'] })
  },

  // 监控 CLS (Cumulative Layout Shift)
  observeCLS() {
    if (!performance || !PerformanceObserver) return

    let clsValue = 0
    const observer = new PerformanceObserver((list) => {
      for (const entry of list.getEntries()) {
        if (!entry.hadRecentInput) {
          clsValue += entry.value
          console.log(`CLS: ${clsValue.toFixed(4)}`)
          
          this.sendMetrics({
            type: 'CLS',
            value: clsValue,
            timestamp: Date.now()
          })
        }
      }
    })

    observer.observe({ entryTypes: ['layout-shift'] })
  },

  // 获取页面加载性能数据
  getNavigationTiming() {
    if (!performance || !performance.timing) return null

    const timing = performance.timing
    const navigation = performance.navigation

    return {
      // 页面加载总时间
      loadTime: timing.loadEventEnd - timing.navigationStart,
      
      // 域名解析时间
      dnsTime: timing.domainLookupEnd - timing.domainLookupStart,
      
      // TCP连接时间
      tcpTime: timing.connectEnd - timing.connectStart,
      
      // 首字节时间 (TTFB)
      ttfbTime: timing.responseStart - timing.navigationStart,
      
      // 响应时间
      responseTime: timing.responseEnd - timing.responseStart,
      
      // DOM解析时间
      domParseTime: timing.domContentLoadedEventStart - timing.responseEnd,
      
      // 资源加载时间
      resourceLoadTime: timing.loadEventEnd - timing.domContentLoadedEventEnd,
      
      // 页面类型
      navigationType: navigation.type === 0 ? '正常进入' : 
                      navigation.type === 1 ? '刷新进入' : 
                      navigation.type === 2 ? '后退进入' : '未知',
      
      // 重定向次数
      redirectCount: navigation.redirectCount
    }
  },

  // 获取资源加载性能数据
  getResourceTiming() {
    if (!performance || !performance.getEntriesByType) return []

    const resources = performance.getEntriesByType('resource')
    return resources.map(resource => ({
      name: resource.name,
      duration: resource.duration,
      size: resource.transferSize || 0,
      startTime: resource.startTime
    })).sort((a, b) => b.duration - a.duration)
  },

  // 发送到监控平台（示例）
  sendMetrics(data) {
    // 实际项目中可以发送到监控平台
    // fetch('/api/metrics', {
    //   method: 'POST',
    //   body: JSON.stringify(data)
    // })
    
    // 开发环境打印日志
    if (process.env.NODE_ENV === 'development') {
      console.log('[Performance Metrics]', data)
    }
  },

  // 初始化所有监控
  init() {
    this.observeFCP()
    this.observeLCP()
    this.observeCLS()

    // 页面加载完成后打印完整性能报告
    window.addEventListener('load', () => {
      setTimeout(() => {
        const navigation = this.getNavigationTiming()
        const resources = this.getResourceTiming()
        
        console.log('=== 页面性能报告 ===')
        console.log('导航性能:', navigation)
        console.log('最慢的资源:', resources.slice(0, 5))
        console.log('===================')
      }, 1000)
    })
  }
}

// 使用示例
// 在 main.js 中
// import { PerformanceMonitor } from './utils/performance'
// PerformanceMonitor.init()

export default PerformanceMonitor