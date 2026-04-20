import http from '../utils/api'

/**
 * 评论API
 */

// 获取评论列表
export const getComments = (articleId) => {
  return http.get(`/comments/${articleId}`)
}

// 发表评论
export const addComment = (comment) => {
  return http.post('/comments', comment)
}

// 点赞评论
export const likeComment = (commentId) => {
  return http.post(`/comments/like/${commentId}`)
}

// 回复评论
export const replyComment = (reply) => {
  return http.post('/comments/reply', reply)
}
