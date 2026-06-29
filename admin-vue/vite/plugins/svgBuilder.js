/**
 * Vite SVG 插件封装
 * 基于 vite-svg-loader，将 .svg 文件导入为 Vue 组件
 *
 * 使用方式：
 *   import SunIcon from '@/assets/svg/sun.svg?component'
 *   或直接：
 *   import SunIcon from '@/assets/svg/sun.svg'
 */
import svgLoader from 'vite-svg-loader'

export default function createSvgPlugin(options = {}) {
  return svgLoader({
    defaultImport: 'component',   // 默认按 Vue 组件导入
    svgoConfig: {
      multipass: true,
      plugins: [
        {
          name: 'preset-default',
          params: { overrides: { removeViewBox: false } }
        },
        'removeDimensions'          // 移除固定宽高，方便 CSS 控制
      ]
    },
    ...options
  })
}
