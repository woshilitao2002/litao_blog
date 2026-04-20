/**
 * 图片优化工具
 * 
 * 功能：
 * 1. 根据显示尺寸生成自适应图片URL
 * 2. 支持现代格式转换提示（WebP/AVIF）
 * 3. 图片质量压缩
 */

// MinIO 基础 URL
const getMinioUrl = () => import.meta.env.VITE_MINIO_URL || '';

/**
 * 获取设备像素比（用于高清屏）
 */
const getDevicePixelRatio = () => {
  if (typeof window === 'undefined') return 1;
  // 限制最大 DPR 为 3，避免超大图片
  return Math.min(window.devicePixelRatio || 1, 3);
};

/**
 * 检测浏览器支持的图片格式
 */
const supportedFormats = (() => {
  const formats = { webp: false, avif: false };
  
  if (typeof document !== 'undefined') {
    const canvas = document.createElement('canvas');
    canvas.width = 1;
    canvas.height = 1;
    
    // 检测 AVIF
    try {
      formats.avif = canvas.toDataURL('image/avif').startsWith('data:image/avif');
    } catch (e) { /* 不支持 */ }
    
    // 检测 WebP
    try {
      formats.webp = canvas.toDataURL('image/webp').startsWith('data:image/webp');
    } catch (e) { /* 不支持 */ }
  }
  
  return formats;
})();

/**
 * 图片尺寸预设
 * 根据常见场景定义合适的尺寸
 */
export const ImageSizePresets = {
  // 头像类（小图）
  avatar: { width: 100, height: 100, quality: 80 },
  avatarSmall: { width: 40, height: 40, quality: 75 },
  
  // 缩略图
  thumbnail: { width: 200, height: 150, quality: 80 },
  thumbnailLarge: { width: 400, height: 300, quality: 82 },
  
  // 卡片封面
  cardCover: { width: 600, height: 400, quality: 85 },
  cardCoverSmall: { width: 300, height: 200, quality: 82 },
  
  // 文章配图
  articleImage: { width: 1200, height: 800, quality: 87 },
  
  // 相册/图库
  photoGrid: { width: 400, height: 400, quality: 85 },
  photoPreview: { width: 1200, height: 1200, quality: 90 },
  
  // Banner/Hero
  banner: { width: 1920, height: 600, quality: 88 },
};

/**
 * 生成优化的图片 URL
 * 
 * @param {string} path - MinIO 中的相对路径
 * @param {object} options - 配置选项
 * @param {number} options.width - 目标宽度
 * @param {number} options.height - 目标高度
 * @param {number} options.quality - 质量 (1-100)，默认 85
 * @param {boolean} options.enableWebP - 是否启用 WebP 格式提示，默认 true
 * @param {string} options.preset - 使用预设尺寸名称
 * @returns {string} 优化后的图片 URL
 */
export function getOptimizedImageUrl(path, options = {}) {
  if (!path) return '';
  
  // 如果已经是完整 URL，提取路径部分
  let relativePath = path;
  if (path.startsWith('http://') || path.startsWith('https://')) {
    try {
      const urlObj = new URL(path);
      relativePath = urlObj.pathname + urlObj.search + urlObj.hash;
      // 移除开头的斜杠
      if (relativePath.startsWith('/')) {
        relativePath = relativePath.substring(1);
      }
    } catch (e) {
      console.warn('[imageOpt] Invalid URL:', path);
      return path;
    }
  }

  // 解析预设配置
  let config = {};
  if (options.preset && ImageSizePresets[options.preset]) {
    config = { ...ImageSizePresets[options.preset] };
  }
  
  // 合并用户自定义配置（优先级更高）
  const finalConfig = {
    width: options.width || config.width,
    height: options.height || config.height,
    quality: options.quality || config.quality || 85,
    enableWebP: options.enableWebP !== false, // 默认启用
  };

  // 构建基础 URL
  const baseUrl = getMinioUrl();
  const fullPath = `${baseUrl}/${relativePath}`;

  // 构建查询参数（用于后端图片处理）
  // 注意：这需要后端支持图片处理接口
  const params = new URLSearchParams();
  
  if (finalConfig.width) {
    params.set('w', Math.round(finalConfig.width * getDevicePixelRatio()));
  }
  if (finalConfig.height) {
    params.set('h', Math.round(finalConfig.height * getDevicePixelRatio()));
  }
  params.set('q', finalConfig.quality);
  
  // 如果浏览器支持 WebP，添加格式参数
  if (finalConfig.enableWebP) {
    params.set('fmt', 'webp');
  }

  // 返回带参数的 URL（如果后端支持图片处理）
  // 如果后端不支持，返回原 URL 并在控制台给出优化建议
  const optimizedUrl = `${fullPath}?${params.toString()}`;
  
  // 开发环境输出优化建议
  if (import.meta.env.DEV) {
    logOptimizationInfo(path, finalConfig);
  }
  
  return optimizedUrl;
}

/**
 * 输出图片优化建议到控制台
 */
function logOptimizationInfo(originalUrl, config) {
  console.groupCollapsed(`%c🖼️ 图片优化信息`, 'color: #409eff; font-weight: bold;');
  console.log(`原始路径:`, originalUrl);
  console.log(`目标尺寸: ${config.width || 'auto'}x${config.height || 'auto'}`);
  console.log(`质量: ${config.quality}%`);
  console.log(`设备DPR: ${getDevicePixelRatio()}x`);
  console.log(
    `%c💡 提示: 后端需实现图片缩放接口才能生效`,
    'color: #e6a23c; font-size: 11px;'
  );
  console.groupEnd();
}

/**
 * 获取响应式 srcSet 属性值（用于 <picture> 或 img[srcset]）
 * 
 * @param {string} path - 图片路径
 * @param {Array<number>} widths - 断点宽度数组 [320, 640, 960, 1280]
 * @returns {string} srcset 字符串
 */
export function generateSrcSet(path, widths = [320, 640, 960, 1280]) {
  if (!path) return '';
  
  const baseUrl = getMinioUrl();
  
  return widths
    .map(w => {
      const dprWidth = Math.round(w * getDevicePixelRatio());
      return `${baseUrl}/${path}?w=${dprWidth}&q=85&fmt=webp ${w}w`;
    })
    .join(', ');
}

/**
 * 创建响应式图片组件所需的属性对象
 * 
 * @param {string} path - 图片路径
 * @param {object} options - 配置
 * @returns {object} { src, srcSet, sizes, alt } 用于 v-bind
 */
export function getResponsiveImageAttrs(path, options = {}) {
  const defaultSizes = options.sizes || '(max-width: 768px) 100vw, (max-width: 1200px) 50vw, 33vw';
  
  return {
    src: getOptimizedImageUrl(path, options),
    srcSet: generateSrcSet(path, options.breakpoints),
    sizes: defaultSizes,
    alt: options.alt || '',
  };
}

/**
 * 图片懒加载 + 优化组合指令的值计算器
 * 
 * 用法: v-img-lazy="getLazyOptimizedUrl(url, { preset: 'cardCover' })"
 */
export function getLazyOptimizedUrl(path, options = {}) {
  return getOptimizedImageUrl(path, options);
}

/**
 * 浏览器支持的图片格式检测结果
 * 可以在前端根据此结果选择最优格式
 */
export const browserFormatSupport = supportedFormats;

/**
 * 计算图片优化后的预期大小估算
 * 
 * @param {number} originalWidth - 原始宽度
 * @param {number} originalHeight - 原始高度
 * @param {number} targetWidth - 目标宽度
 * @param {number} targetHeight - 目标高度
 * @param {number} originalSizeKB - 原始文件大小(KB)
 * @returns {object} 估算结果 { originalKB, estimatedKB, savingsPercent }
 */
export function estimateOptimizedSize(originalWidth, originalHeight, targetWidth, targetHeight, originalSizeKB) {
  // 计算面积比
  const areaRatio = (targetWidth * targetHeight) / (originalWidth * originalHeight);
  
  // JPEG 转 WebP 通常可减少 25-35% 的体积
  const formatSavings = 0.30;
  
  // 质量压缩节省（假设原始质量为 95%，目标质量为 85%）
  const qualitySavings = 0.10;
  
  const totalSavings = 1 - ((areaRatio * (1 - formatSavings)) * (1 - qualitySavings));
  const estimatedSize = originalSizeKB * (1 - Math.min(totalSavings, 0.90)); // 最多节省 90%
  
  return {
    originalKB: originalSizeKB.toFixed(1),
    estimatedKB: Math.max(estimatedSize, 5).toFixed(1), // 最小 5KB
    savingsPercent: Math.min(totalSavings * 100, 90).toFixed(1),
  };
}

export default {
  getOptimizedImageUrl,
  generateSrcSet,
  getResponsiveImageAttrs,
  getLazyOptimizedUrl,
  browserFormatSupport,
  estimateOptimizedSize,
  ImageSizePresets,
};
