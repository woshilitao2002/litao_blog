import http from '@/utils/request'

export const loginApi = (data) => http.post('/login/noCode', data)
export const registerApi = (data) => http.post('/register', data)
export const getUserInfo = () => http.get('/user/info')
export const logoutApi = () => http.post('/user/logout')
