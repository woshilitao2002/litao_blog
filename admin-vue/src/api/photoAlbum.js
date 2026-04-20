import http from '@/utils/request'

// 获取相册列表
export const getAlbumList = (params) => {
  return http({
    url: '/albums/list',
    method: 'get',
    params
  })
}

// 创建相册
export const createAlbum = (data) => {
  return http({
    url: '/albums/create',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 更新相册
export const updateAlbum = (data) => {
  return http({
    url: '/albums/update',
    method: 'put',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除相册
export const deleteAlbum = (id) => {
  return http({
    url: `/albums/delete/${id}`,
    method: 'delete'
  })
}

// 获取相册详情
export const getAlbumDetail = (id) => {
  return http({
    url: `/albums/detail/${id}`,
    method: 'get'
  })
}

// 检查相册名是否已存在
export const checkAlbumNameExists = (albumName, excludeId) => {
  return http({
    url: '/albums/check-name',
    method: 'get',
    params: {
      albumName,
      excludeId
    }
  })
}