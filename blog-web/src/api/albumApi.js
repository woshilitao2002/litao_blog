import http from '../utils/api'

// 相册相关接口

/**
 * 获取相册列表
 * @returns {Promise}
 */
export const getAlbumList = () => {
  return http.get('/web/albums/list')
}

/**
 * 获取相册详情（含照片列表）
 * @param {number} albumId - 相册ID
 * @returns {Promise}
 */
export const getAlbumDetail = (albumId) => {
  return http.get(`/web/albums/${albumId}`)
}

/**
 * 创建相册
 * @param {Object} data - 相册信息 { name, cover, description }
 * @returns {Promise}
 */
export const createAlbum = (data) => {
  return http.post('/web/albums', data)
}

/**
 * 删除相册
 * @param {number} albumId - 相册ID
 * @returns {Promise}
 */
export const deleteAlbum = (albumId) => {
  return http.delete(`/web/albums/${albumId}`)
}

export default {
  getAlbumList,
  getAlbumDetail,
  createAlbum,
  deleteAlbum
}
