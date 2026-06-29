import http from '@/utils/request'

export const categoryApi = {
  getCategoryList: () => http.get('/web/categories'),
  getCategoryDetail: (id) => http.get(`/web/categories/${id}`),
}
