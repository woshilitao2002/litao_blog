import http from '@/utils/request'

/**
 * 通用文件上传接口
 * @param {FormData} formData - 包含文件的FormData对象
 * @param {Object} options - 上传配置选项
 * @param {Function} options.onProgress - 上传进度回调函数
 * @returns {Promise} - 返回上传Promise
 */
export const uploadFile = (formData, options = {}) => {
  return http.post('/upload/img', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    // 上传进度处理
    onUploadProgress: (progressEvent) => {
      if (progressEvent.total && options.onProgress) {
        const percent = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        options.onProgress({ percent })
      }
    }
  })
}