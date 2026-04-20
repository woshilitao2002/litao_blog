import http from '../utils/api'

export const tagApi = {
  // 获取标签列表
  getTagList: () => {
    return http.get('/web/tags')
  },
  // 获取标签详情
  getTagDetail: (id) => {
    return http.get(`/tags/${id}`)
  }
}
