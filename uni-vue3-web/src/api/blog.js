import http from '@/utils/request'

export const getBlogConfig = () => http.get('/web/getBlogConfig')
export const getSiteStats = () => http.get('/web/siteStats')
export const addView = () => http.put('/web/addViewCount')
