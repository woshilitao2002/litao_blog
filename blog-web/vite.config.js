/**
 * 用户端 Vite 配置
 *
 * 自动导入机制：
 *   - Element Plus 组件/API → 无需 import，直接使用
 *   - Element Plus 图标     → 模板中用 <i-ep-xxx />（如 <i-ep-home-filled />）
 *
 * 构建输出：
 *   dist/js/        JS 文件
 *   dist/style/     CSS 文件
 *   dist/image/     图片资源
 *   dist/font/      字体资源
 *   dist/static/    其他资源
 */
import { defineConfig,loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
// Element Plus API 自动导入（ElMessage / ElMessageBox / ElNotification 等）
import AutoImport from "unplugin-auto-import/vite"
// Element Plus 组件自动注册（<el-button> / <el-table> 等无需导入）
import Components from "unplugin-vue-components/vite"
import { ElementPlusResolver } from "unplugin-vue-components/resolvers"
// @iconify 图标自动导入（<i-ep-edit /> 等无需导入）
import Icons from 'unplugin-icons/vite'
import IconsResolver from 'unplugin-icons/resolver'
// Gzip 压缩（生产构建生成 .gz 文件）
import viteCompression from 'vite-plugin-compression'

export default defineConfig(({ mode }) => {
  const env=loadEnv(mode,process.cwd())
  // console.log(env,"代理",env.VITE_MUSIC_URL,mode);
  console.log(env.VITE_USER_NODE_ENV,"运行环境");

  return {
    plugins: [
      // 1. Vue SFC 编译
      vue(),

      // 2. Element Plus API 自动导入（ElMessage / ElMessageBox / ElNotification / ElLoading）
      //    + 图标自动导入（API 层面）
      AutoImport({
        resolvers: [
          // Element Plus JS API（含 CSS 样式，避免 ElMessage 等无样式）
          ElementPlusResolver({ importStyle: 'css' }),
          // 图标 API 自动导入
          IconsResolver({ prefix: 'Icon' }),
        ],
      }),

      // 3. Element Plus 组件自动注册 + 图标组件自动注册
      //    模板中直接使用 <el-button> <i-ep-home-filled />，无需 import
      Components({
        resolvers: [
          ElementPlusResolver({ importStyle: 'css' }),
          // ep = Element Plus 图标集（@iconify-json/ep）
          IconsResolver({ enabledCollections: ['ep'] }),
        ],
      }),

      // 4. 图标编译插件（首次启动自动安装 @iconify-json/ep）
      Icons({ autoInstall: true }),

      // 5. Gzip 压缩（生产构建时生成 .gz 文件，Nginx gzip_static 直接使用）
      viteCompression({
        verbose: true,       // 控制台输出压缩结果
        threshold: 10240,    // 大于 10KB 才压缩
        algorithm: 'gzip',   // 压缩算法
        ext: '.gz',          // 压缩文件后缀
      }),
    ],

    // 路径别名（@ → src/）
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    },

    // 开发服务器配置
    server: {
      host: '0.0.0.0',     // 监听所有网卡（局域网可访问）
      port: '91',            // 开发服务器端口
      // API 代理（/wapi 转发到音乐 API 服务）
      proxy: {
        '/wapi': {
          target:env.VITE_MUSIC_URL ,
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/wapi/, '')
        }
      },
      compress: true,        // 开启 gzip 压缩
    },

    // 构建配置
    build: {
      outDir:'blog_web2',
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
          // 代码分割：抽离公共依赖为独立 chunk
          manualChunks: {
            'vue-vendor': ['vue', 'vue-router', 'pinia'],   // Vue 生态
            'utils': ['dayjs', 'md-editor-v3'],              // 工具库
          }
        }
      },
      // chunk 体积超过 500KB 才警告
      chunkSizeWarningLimit: 500,
    },

    // esbuild 编译优化
    esbuild: {
      // 生产构建移除 console.log 和 debugger
      drop: env.VITE_USER_NODE_ENV === 'production' ? ['console', 'debugger'] : [],
    }
  }
})
