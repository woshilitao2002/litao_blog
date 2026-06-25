import http from '@/utils/request'

export const articleApi = {
  getArticleList: (params) => http.get('/articles/blogWeb/list', params),
  searchArticles: (params) => http.get('/articles/blogWeb/search', params),
  getArticleListByTagId: (tagId, params) => http.get(`/web/articles/tag/${tagId}`, params),
  getArticleCategoryList: (id, params) => http.get(`/web/articles/category/${id}`, params),
  getArticleDetail: (id) => http.get(`/web/articles/detail/${id}`),
  addArticleView: (id) => http.put(`/web/addArticleViewCount/${id}`),
  getComments: (articleId) => http.get(`/web/comments/${articleId}`),
  addComment: (comment) => http.post('/web/comments', comment),
  likeComment: (commentId) => http.post(`/web/comments/like/${commentId}`),
  replyComment: (reply) => http.post('/web/comments/reply', reply),
}
