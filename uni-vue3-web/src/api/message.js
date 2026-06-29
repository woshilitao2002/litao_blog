import http from '@/utils/request'

export const getMessageList = (params) => http.get('/message/web/list', params)
export const submitMessage = (data) => http.post('/message/web/submit', data)
export const likeMessage = (id) => http.post('/message/web/like', { id })
