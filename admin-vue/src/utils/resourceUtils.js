/**
 * 文件路径和资源相关的工具方法
 */

/**
 * 获取MinIO服务器地址
 * @returns {string} MinIO服务器地址
 */
export const getMinioUrl = () => {
  return import.meta.env.VITE_MINIO_URL;
};

/**
 * 获取完整的MinIO资源URL
 * @param {string} path - 资源相对路径
 * @returns {string} 完整的MinIO资源URL
 */
export const getMinioResourceUrl = (path) => {
  if (!path) return '';
  return `${getMinioUrl()}${path}`;
};

/**
 * 获取默认头像URL
 * @returns {string} 默认头像URL
 */
export const getDefaultAvatar = () => {
  return `${getMinioUrl()}/default-avatar.png`;
};

/**
 * 获取默认图片URL
 * @returns {string} 默认图片URL
 */
export const getDefaultImage = () => {
  return `${getMinioUrl()}/default-image.png`;
};