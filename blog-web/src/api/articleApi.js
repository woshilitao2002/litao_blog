import http from '../utils/api'

export const articleApi = {
  //根据标签id获取文章
  getArticleListByTagId: (tagId, params) => {
    return http.get(`/web/articles/tag/${tagId}`, { params })
  },
  // 获取文章列表
  getArticleList: (params) => {
    return http.get('/articles/blogWeb/list', { params })
  },
  // 搜索文章
  searchArticles: (params) => {
    return http.get('/articles/blogWeb/search', { params })
  },
  //根据分类获取分章列表
  getArticleCategoryList:(id,param)=>{
    return http.get(`/web/articles/category/${id}`, { params:{
      ...param
    } })
  },
  //新增文章访问
  addArticleView:(id)=>{
      return http.put(`/web/addArticleViewCount/${id}`)
  },



  // 获取文章详情（包含推荐文章、上一篇下一篇）
  getArticleDetail: (id) => {
    return http.get(`/web/articles/detail/${id}`)
  },
  // 获取文章评论
  getComments: (articleId) => {
    return http.get(`/web/comments/${articleId}`)
  },
  // 添加评论
  addComment: (comment) => {
    return http.post('/web/comments', comment)
  },
  // 点赞评论
  likeComment: (commentId) => {
    return http.post(`/web/comments/like/${commentId}`)
  },
  // 回复评论
  replyComment: (reply) => {
    return http.post('/web/comments/reply', reply)
  }
}