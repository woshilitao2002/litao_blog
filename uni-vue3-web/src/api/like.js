import http from '@/utils/request'

export const toggleLike = (type, forId, userId) =>
  http.post('/web/like/toggle', { type, forId, userId })

export const getLikeStatus = (type, forId, userId) =>
  http.get('/web/like/status', { type, forId, userId })

export const batchGetLikeStatus = (type, forIds, userId) =>
  http.get('/web/like/batchStatus', { type, forIds: forIds.join(','), userId })
