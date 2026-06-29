// vite.config.js
import { defineConfig } from "file:///C:/Users/30441/Desktop/%E4%B8%AA%E4%BA%BA%E5%8D%9A%E5%AE%A2%E7%BD%91/blog-web/node_modules/.store/vite@4.5.14/node_modules/vite/dist/node/index.js";
import vue from "file:///C:/Users/30441/Desktop/%E4%B8%AA%E4%BA%BA%E5%8D%9A%E5%AE%A2%E7%BD%91/blog-web/node_modules/.store/@vitejs+plugin-vue@4.6.2/node_modules/@vitejs/plugin-vue/dist/index.mjs";
import path from "path";
import AutoImport from "file:///C:/Users/30441/Desktop/%E4%B8%AA%E4%BA%BA%E5%8D%9A%E5%AE%A2%E7%BD%91/blog-web/node_modules/.store/unplugin-auto-import@20.3.0/node_modules/unplugin-auto-import/dist/vite.mjs";
import Components from "file:///C:/Users/30441/Desktop/%E4%B8%AA%E4%BA%BA%E5%8D%9A%E5%AE%A2%E7%BD%91/blog-web/node_modules/.store/unplugin-vue-components@30.0.0/node_modules/unplugin-vue-components/dist/vite.js";
import { ElementPlusResolver } from "file:///C:/Users/30441/Desktop/%E4%B8%AA%E4%BA%BA%E5%8D%9A%E5%AE%A2%E7%BD%91/blog-web/node_modules/.store/unplugin-vue-components@30.0.0/node_modules/unplugin-vue-components/dist/resolvers.js";
var __vite_injected_original_dirname = "C:\\Users\\30441\\Desktop\\\u4E2A\u4EBA\u535A\u5BA2\u7F51\\blog-web";
var vite_config_default = defineConfig({
  plugins: [
    vue(),
    // 自动导入 Element Plus API（按需）
    AutoImport({
      resolvers: [ElementPlusResolver()]
    }),
    // 自动导入组件（按需）
    Components({
      resolvers: [ElementPlusResolver()]
    })
  ],
  resolve: {
    alias: {
      "@": path.resolve(__vite_injected_original_dirname, "src")
    }
  },
  server: {
    host: "0.0.0.0",
    port: "91",
    proxy: {
      "/wapi": {
        target: "http://192.168.137.128:3000",
        changeOrigin: true,
        rewrite: (path2) => path2.replace(/^\/wapi/, "")
      }
    },
    // 开发时启用 gzip 压缩预览
    compress: true
  },
  build: {
    // 启用代码分割
    rollupOptions: {
      output: {
        manualChunks: {
          // 将 Vue 核心单独打包
          "vue-vendor": ["vue", "vue-router", "pinia"],
          // Element Plus 按需引入的组件会自动分包
          "element-plus": ["element-plus/es/components/button/style/css"],
          // 工具库
          "utils": ["dayjs", "md-editor-v3"],
          // 图标
          "icons": ["@element-plus/icons-vue"]
        }
      }
    },
    // 启用 brotli 压缩（比 gzip 效率高 15-20%）
    reportCompressedSize: true,
    // chunk 大小警告阈值
    chunkSizeWarningLimit: 500
  },
  // 生产环境优化
  esbuild: {
    // 移除 console 和 debugger
    drop: process.env.NODE_ENV === "production" ? ["console", "debugger"] : [],
    // 压缩选项
    minify: "esbuild"
  }
});
export {
  vite_config_default as default
};
//# sourceMappingURL=data:application/json;base64,ewogICJ2ZXJzaW9uIjogMywKICAic291cmNlcyI6IFsidml0ZS5jb25maWcuanMiXSwKICAic291cmNlc0NvbnRlbnQiOiBbImNvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9kaXJuYW1lID0gXCJDOlxcXFxVc2Vyc1xcXFwzMDQ0MVxcXFxEZXNrdG9wXFxcXFx1NEUyQVx1NEVCQVx1NTM1QVx1NUJBMlx1N0Y1MVxcXFxibG9nLXdlYlwiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9maWxlbmFtZSA9IFwiQzpcXFxcVXNlcnNcXFxcMzA0NDFcXFxcRGVza3RvcFxcXFxcdTRFMkFcdTRFQkFcdTUzNUFcdTVCQTJcdTdGNTFcXFxcYmxvZy13ZWJcXFxcdml0ZS5jb25maWcuanNcIjtjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfaW1wb3J0X21ldGFfdXJsID0gXCJmaWxlOi8vL0M6L1VzZXJzLzMwNDQxL0Rlc2t0b3AvJUU0JUI4JUFBJUU0JUJBJUJBJUU1JThEJTlBJUU1JUFFJUEyJUU3JUJEJTkxL2Jsb2ctd2ViL3ZpdGUuY29uZmlnLmpzXCI7aW1wb3J0IHsgZGVmaW5lQ29uZmlnIH0gZnJvbSAndml0ZSdcbmltcG9ydCB2dWUgZnJvbSAnQHZpdGVqcy9wbHVnaW4tdnVlJ1xuaW1wb3J0IHBhdGggZnJvbSAncGF0aCdcbmltcG9ydCBBdXRvSW1wb3J0IGZyb20gXCJ1bnBsdWdpbi1hdXRvLWltcG9ydC92aXRlXCJcbmltcG9ydCBDb21wb25lbnRzIGZyb20gXCJ1bnBsdWdpbi12dWUtY29tcG9uZW50cy92aXRlXCJcbmltcG9ydCB7IEVsZW1lbnRQbHVzUmVzb2x2ZXIgfSBmcm9tIFwidW5wbHVnaW4tdnVlLWNvbXBvbmVudHMvcmVzb2x2ZXJzXCJcblxuLy8gaHR0cHM6Ly92aXRlanMuZGV2L2NvbmZpZy9cbmV4cG9ydCBkZWZhdWx0IGRlZmluZUNvbmZpZyh7XG4gIHBsdWdpbnM6IFtcbiAgICB2dWUoKSxcbiAgICAvLyBcdTgxRUFcdTUyQThcdTVCRkNcdTUxNjUgRWxlbWVudCBQbHVzIEFQSVx1RkYwOFx1NjMwOVx1OTcwMFx1RkYwOVxuICAgIEF1dG9JbXBvcnQoe1xuICAgICAgcmVzb2x2ZXJzOiBbRWxlbWVudFBsdXNSZXNvbHZlcigpXSxcbiAgICB9KSxcbiAgICAvLyBcdTgxRUFcdTUyQThcdTVCRkNcdTUxNjVcdTdFQzRcdTRFRjZcdUZGMDhcdTYzMDlcdTk3MDBcdUZGMDlcbiAgICBDb21wb25lbnRzKHtcbiAgICAgIHJlc29sdmVyczogW0VsZW1lbnRQbHVzUmVzb2x2ZXIoKV0sXG4gICAgfSksXG4gIF0sXG4gIHJlc29sdmU6IHtcbiAgICBhbGlhczoge1xuICAgICAgJ0AnOiBwYXRoLnJlc29sdmUoX19kaXJuYW1lLCAnc3JjJylcbiAgICB9XG4gIH0sXG4gIHNlcnZlcjoge1xuICAgIGhvc3Q6JzAuMC4wLjAnLFxuICAgIHBvcnQ6JzkxJyxcbiAgICBwcm94eToge1xuICAgICAgJy93YXBpJzoge1xuICAgICAgICB0YXJnZXQ6ICdodHRwOi8vMTkyLjE2OC4xMzcuMTI4OjMwMDAnLFxuICAgICAgICBjaGFuZ2VPcmlnaW46IHRydWUsXG4gICAgICAgIHJld3JpdGU6IChwYXRoKSA9PiBwYXRoLnJlcGxhY2UoL15cXC93YXBpLywgJycpXG4gICAgICB9XG4gICAgfSxcbiAgICAvLyBcdTVGMDBcdTUzRDFcdTY1RjZcdTU0MkZcdTc1MjggZ3ppcCBcdTUzOEJcdTdGMjlcdTk4ODRcdTg5QzhcbiAgICBjb21wcmVzczogdHJ1ZSxcbiAgfSxcbiAgYnVpbGQ6IHtcbiAgICAvLyBcdTU0MkZcdTc1MjhcdTRFRTNcdTc4MDFcdTUyMDZcdTUyNzJcbiAgICByb2xsdXBPcHRpb25zOiB7XG4gICAgICBvdXRwdXQ6IHtcbiAgICAgICAgbWFudWFsQ2h1bmtzOiB7XG4gICAgICAgICAgLy8gXHU1QzA2IFZ1ZSBcdTY4MzhcdTVGQzNcdTUzNTVcdTcyRUNcdTYyNTNcdTUzMDVcbiAgICAgICAgICAndnVlLXZlbmRvcic6IFsndnVlJywgJ3Z1ZS1yb3V0ZXInLCAncGluaWEnXSxcbiAgICAgICAgICAvLyBFbGVtZW50IFBsdXMgXHU2MzA5XHU5NzAwXHU1RjE1XHU1MTY1XHU3Njg0XHU3RUM0XHU0RUY2XHU0RjFBXHU4MUVBXHU1MkE4XHU1MjA2XHU1MzA1XG4gICAgICAgICAgJ2VsZW1lbnQtcGx1cyc6IFsnZWxlbWVudC1wbHVzL2VzL2NvbXBvbmVudHMvYnV0dG9uL3N0eWxlL2NzcyddLFxuICAgICAgICAgIC8vIFx1NURFNVx1NTE3N1x1NUU5M1xuICAgICAgICAgICd1dGlscyc6IFsnZGF5anMnLCAnbWQtZWRpdG9yLXYzJ10sXG4gICAgICAgICAgLy8gXHU1NkZFXHU2ODA3XG4gICAgICAgICAgJ2ljb25zJzogWydAZWxlbWVudC1wbHVzL2ljb25zLXZ1ZSddLFxuICAgICAgICB9XG4gICAgICB9XG4gICAgfSxcbiAgICAvLyBcdTU0MkZcdTc1MjggYnJvdGxpIFx1NTM4Qlx1N0YyOVx1RkYwOFx1NkJENCBnemlwIFx1NjU0OFx1NzM4N1x1OUFEOCAxNS0yMCVcdUZGMDlcbiAgICByZXBvcnRDb21wcmVzc2VkU2l6ZTogdHJ1ZSxcbiAgICAvLyBjaHVuayBcdTU5MjdcdTVDMEZcdThCNjZcdTU0NEFcdTk2MDhcdTUwM0NcbiAgICBjaHVua1NpemVXYXJuaW5nTGltaXQ6IDUwMCxcbiAgfSxcbiAgLy8gXHU3NTFGXHU0RUE3XHU3M0FGXHU1ODgzXHU0RjE4XHU1MzE2XG4gIGVzYnVpbGQ6IHtcbiAgICAvLyBcdTc5RkJcdTk2NjQgY29uc29sZSBcdTU0OEMgZGVidWdnZXJcbiAgICBkcm9wOiBwcm9jZXNzLmVudi5OT0RFX0VOViA9PT0gJ3Byb2R1Y3Rpb24nID8gWydjb25zb2xlJywgJ2RlYnVnZ2VyJ10gOiBbXSxcbiAgICAvLyBcdTUzOEJcdTdGMjlcdTkwMDlcdTk4NzlcbiAgICBtaW5pZnk6ICdlc2J1aWxkJyxcbiAgfVxufSlcbiJdLAogICJtYXBwaW5ncyI6ICI7QUFBcVYsU0FBUyxvQkFBb0I7QUFDbFgsT0FBTyxTQUFTO0FBQ2hCLE9BQU8sVUFBVTtBQUNqQixPQUFPLGdCQUFnQjtBQUN2QixPQUFPLGdCQUFnQjtBQUN2QixTQUFTLDJCQUEyQjtBQUxwQyxJQUFNLG1DQUFtQztBQVF6QyxJQUFPLHNCQUFRLGFBQWE7QUFBQSxFQUMxQixTQUFTO0FBQUEsSUFDUCxJQUFJO0FBQUE7QUFBQSxJQUVKLFdBQVc7QUFBQSxNQUNULFdBQVcsQ0FBQyxvQkFBb0IsQ0FBQztBQUFBLElBQ25DLENBQUM7QUFBQTtBQUFBLElBRUQsV0FBVztBQUFBLE1BQ1QsV0FBVyxDQUFDLG9CQUFvQixDQUFDO0FBQUEsSUFDbkMsQ0FBQztBQUFBLEVBQ0g7QUFBQSxFQUNBLFNBQVM7QUFBQSxJQUNQLE9BQU87QUFBQSxNQUNMLEtBQUssS0FBSyxRQUFRLGtDQUFXLEtBQUs7QUFBQSxJQUNwQztBQUFBLEVBQ0Y7QUFBQSxFQUNBLFFBQVE7QUFBQSxJQUNOLE1BQUs7QUFBQSxJQUNMLE1BQUs7QUFBQSxJQUNMLE9BQU87QUFBQSxNQUNMLFNBQVM7QUFBQSxRQUNQLFFBQVE7QUFBQSxRQUNSLGNBQWM7QUFBQSxRQUNkLFNBQVMsQ0FBQ0EsVUFBU0EsTUFBSyxRQUFRLFdBQVcsRUFBRTtBQUFBLE1BQy9DO0FBQUEsSUFDRjtBQUFBO0FBQUEsSUFFQSxVQUFVO0FBQUEsRUFDWjtBQUFBLEVBQ0EsT0FBTztBQUFBO0FBQUEsSUFFTCxlQUFlO0FBQUEsTUFDYixRQUFRO0FBQUEsUUFDTixjQUFjO0FBQUE7QUFBQSxVQUVaLGNBQWMsQ0FBQyxPQUFPLGNBQWMsT0FBTztBQUFBO0FBQUEsVUFFM0MsZ0JBQWdCLENBQUMsNkNBQTZDO0FBQUE7QUFBQSxVQUU5RCxTQUFTLENBQUMsU0FBUyxjQUFjO0FBQUE7QUFBQSxVQUVqQyxTQUFTLENBQUMseUJBQXlCO0FBQUEsUUFDckM7QUFBQSxNQUNGO0FBQUEsSUFDRjtBQUFBO0FBQUEsSUFFQSxzQkFBc0I7QUFBQTtBQUFBLElBRXRCLHVCQUF1QjtBQUFBLEVBQ3pCO0FBQUE7QUFBQSxFQUVBLFNBQVM7QUFBQTtBQUFBLElBRVAsTUFBTSxRQUFRLElBQUksYUFBYSxlQUFlLENBQUMsV0FBVyxVQUFVLElBQUksQ0FBQztBQUFBO0FBQUEsSUFFekUsUUFBUTtBQUFBLEVBQ1Y7QUFDRixDQUFDOyIsCiAgIm5hbWVzIjogWyJwYXRoIl0KfQo=
