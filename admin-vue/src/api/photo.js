import http from '@/utils/request'

// 获取照片列表
export const getPhotoList = (params) => {
  return http({
    url: '/photos/list',
    method: 'get',
    params
  })
}

// 上传照片
export const uploadPhotos = (data, onProgress) => {
  return http({
    url: '/photos/upload',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress: onProgress
  })
}

// 删除照片
export const deletePhoto = (id) => {
  return http({
    url: `/photos/delete/${id}`,
    method: 'delete'
  })
}

// 恢复照片
export const restorePhoto = (id) => {
  return http({
    url: `/photos/restore/${id}`,
    method: 'put'
  })
}

// 彻底删除照片
export const permanentlyDeletePhoto = (id) => {
  return http({
    url: `/photos/permanentlyDelete/${id}`,
    method: 'delete'
  })
}

// 获取回收站照片列表
export const getTrashList = (params) => {
  return http({
    url: '/photos/trash/list',
    method: 'get',
    params
  })
}

// 清空回收站
export const emptyTrash = () => {
  return http({
    url: '/photos/trash/empty',
    method: 'delete'
  })
}

// 批量删除照片
export const batchDeletePhotos = (ids) => {
  return http({
    url: '/photos/batchDelete',
    method: 'post',
    data: ids
  })
}