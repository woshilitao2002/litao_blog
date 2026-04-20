import http from '../utils/api'

/**
 * 点赞API
 */

// 点赞或取消点赞
export const toggleLike = (type, forId, userId) => {
  return http.post('/web/like/toggle', {
    type,
    forId,
    userId
  })
}

// 查询点赞状态
export const getLikeStatus = (type, forId, userId) => {
  return http.get('/web/like/status', {
    params: {
      type,
      forId,
      userId
    }
  })
}

// 批量查询点赞状态
export const batchGetLikeStatus = (type, forIds, userId) => {
  return http.get('/web/like/batchStatus', {
    params: {
      type,
      forIds: forIds.join(','),
      userId
    }
  })
}
