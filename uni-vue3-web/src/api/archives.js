import http from '@/utils/request'

export const getArchives = (params) =>
  http.get('/web/articles/archives', {
    pageNum: params.pageNum,
    pageSize: params.pageSize,
  })
