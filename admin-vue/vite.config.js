import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import createSvgPlugin from './vite/plugins/svgBuilder'

export default defineConfig({
  plugins: [
    vue(),
    createSvgPlugin()
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  }
})
