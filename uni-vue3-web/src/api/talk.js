import http from '@/utils/request'

export const getTalkList = (params) => http.get('/web/talk/list', params)
