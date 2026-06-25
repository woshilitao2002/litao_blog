import http from '@/utils/request'

export const tagApi = {
  getTagList: () => http.get('/web/tags'),
  getTagDetail: (id) => http.get(`/tags/${id}`),
}
