/**
 * 管理端 Vite 配置
 * 
 * 自动导入机制：
 *   - Element Plus 组件/API → 无需 import，直接使用
 *   - Element Plus 图标     → 模板中用 <i-ep-xxx />（如 <i-ep-edit />）
 *   - SVG 文件              → 作为 Vue 组件导入（vite-svg-loader）
 * 
 * 构建输出：
 *   dist/js/        JS 文件
 *   dist/style/     CSS 文件
 *   dist/image/     图片资源
 *   dist/font/      字体资源
 *   dist/static/    其他资源
 */
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
// SVG 组件加载器（.svg → Vue 组件，defaultImport: 'component'）
import createSvgPlugin from './vite/plugins/svgBuilder'
// Gzip 压缩（生产构建生成 .gz 文件）
import viteCompression from 'vite-plugin-compression'
// Element Plus API 自动导入（ElMessage / ElMessageBox / ElLoading 等）
import AutoImport from 'unplugin-auto-import/vite'
// Element Plus 组件自动注册（<el-button> / <el-table> 等无需导入）
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
// @iconify 图标自动导入（<i-ep-edit /> 等无需导入）
import Icons from 'unplugin-icons/vite'
import IconsResolver from 'unplugin-icons/resolver'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())
  
  return {
    define: {
      __NODE_ENV__: JSON.stringify(env.NODE_ENV),
      __BLOCK_DEVTOOLS__: JSON.stringify(env.VITE_BLOCK_DEVTOOLS === 'true'),
    },
    plugins: [
      // 1. Vue SFC 编译
      vue(),

      // 2. SVG 文件作为 Vue 组件加载
      createSvgPlugin(),

      // 3. Element Plus API 自动导入（ElMessage / ElMessageBox / ElNotification / ElLoading）
      //    + 图标自动导入（API 层面）
      AutoImport({
        resolvers: [
          // Element Plus JS API（含 CSS 样式，避免 ElMessage 等无样式）
          ElementPlusResolver({ importStyle: 'css' }),
          // 图标 API 自动导入
          IconsResolver({ prefix: 'Icon' }),
        ],
      }),

      // 4. Element Plus 组件自动注册 + 图标组件自动注册
      //    模板中直接使用 <el-button> <i-ep-edit />，无需 import
      Components({
        resolvers: [
          ElementPlusResolver({ importStyle: 'css' }),
          // ep = Element Plus 图标集（@iconify-json/ep）
          IconsResolver({ enabledCollections: ['ep'] }),
        ],
      }),

      // 5. 图标编译插件（首次启动自动安装 @iconify-json/ep）
      Icons({ autoInstall: true }),

      // 6. Gzip 压缩（生产构建时生成 .gz 文件，Nginx gzip_static 直接使用）
      viteCompression({
        verbose: true,       // 控制台输出压缩结果
        threshold: 10240,    // 大于 10KB 才压缩
        algorithm: 'gzip',   // 压缩算法
        ext: '.gz',          // 压缩文件后缀
      }),
    ],

    // 路径别名
    resolve: {
      alias: {
        '@': path.resolve(__dirname, './src')
      }
    },

    // 构建配置
    build: {
      rollupOptions: {
        output: {
          // JS 入口文件 → dist/js/
          entryFileNames: 'js/[name].[hash].js',
          // JS chunk 文件 → dist/js/
          chunkFileNames: 'js/[name].[hash].js',
          // 静态资源按类型分类到不同目录
          assetFileNames: (assetInfo) => {
            const n = assetInfo.name || ''
            if (/\.css$/.test(n)) return 'style/[name].[hash].[ext]'              // CSS
            if (/\.(png|jpe?g|gif|svg|webp|ico)$/.test(n)) return 'image/[name].[hash].[ext]'  // 图片
            if (/\.(woff2?|eot|ttf|otf)$/.test(n)) return 'font/[name].[hash].[ext]'           // 字体
            return 'static/[name].[hash].[ext]'                                                 // 其他
          },
        }
      },
      // chunk 体积超过 500KB 才警告
      chunkSizeWarningLimit: 500,
    },

    // esbuild 编译优化
    esbuild: {
      // 生产构建移除 console.log 和 debugger
      drop: mode === 'production' ? ['console', 'debugger'] : [],
    }
  }
})
