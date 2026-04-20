import http from '../utils/api'

export const blogInfo=()=>{
  return http.get('/web/getBlogConfig')
}

export const getSiteStats = () => {
  return http.get('/web/siteStats')
}
//增加访问量
export const addView=()=>{
  return http.put('/web/addViewCount')
}
