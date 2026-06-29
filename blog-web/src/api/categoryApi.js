import http from '../utils/api'

export const categoryApi = {
  // 获取分类列表
  getCategoryList: () => {
    return http.get('/web/categories')
  },
  // 获取分类详情
  getCategoryDetail: (id) => {
    return http.get(`/web/categories/${id}`)
  }
}