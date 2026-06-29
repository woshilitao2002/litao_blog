import http from '@/utils/request'

export const getLinkList = () => http.get('/link/web/list')
export const applyLink = (data) => http.post('/link/apply', data)
