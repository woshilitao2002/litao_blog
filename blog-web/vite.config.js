import { defineConfig,loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import AutoImport from "unplugin-auto-import/vite"
import Components from "unplugin-vue-components/vite"
import { ElementPlusResolver } from "unplugin-vue-components/resolvers"

// https://vitejs.dev/config/
export default defineConfig(({mode})=>{
  return {
  plugins: [
    vue(),
    // 自动导入 Element Plus API（按需，含 CSS）
    AutoImport({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
    }),
    // 自动导入组件（按需，含 CSS）
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
    }),
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    host:'0.0.0.0',
    port:'91',
    proxy: {
      '/wapi': {
        target: 'http://192.168.137.128:3000',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/wapi/, '')
      }
    },
    // 开发时启用 gzip 压缩预览
    compress: true,
  },
  build: {
    // 启用代码分割
    rollupOptions: {
      output: {
        manualChunks: {
          // 将 Vue 核心单独打包
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          // Element Plus 按需引入的组件会自动分包
          'element-plus': ['element-plus/es/components/button/style/css'],
          // 工具库
          'utils': ['dayjs', 'md-editor-v3'],
          // 图标
          'icons': ['@element-plus/icons-vue'],
        }
      }
    },
    // 启用 brotli 压缩（比 gzip 效率高 15-20%）
    reportCompressedSize: true,
    // chunk 大小警告阈值
    chunkSizeWarningLimit: 500,
  },
  // 生产环境优化
  esbuild: {
    // 移除 console 和 debugger
    drop: process.env.NODE_ENV === 'production' ? ['console', 'debugger'] : [],
    // 压缩选项
    minify: 'esbuild',
  }
}
})
