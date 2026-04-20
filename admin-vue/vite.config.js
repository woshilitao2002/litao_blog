import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import svgLoader from 'vite-svg-loader'
// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue(),
    svgLoader({
       svgoConfig: {
    multipass: true
  }
    })
  ],
  resolve:{
    alias:{
      '@':path.resolve(__dirname,"./src")
    }
  },
  // server:{
  //   port:81,
  //   open:true,
  //   hmr:true,
  //   proxy:{
  //     '/api':{
  //       target:'http://localhost:8080',
  //       changeOrigin:true,
  //       rewrite:path=>path.replace(/^\/api/,'')
  //     }
  //   }
  // }
})
