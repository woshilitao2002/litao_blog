import http from '../utils/api'
export const getRoutesList=()=>{
  return http.get('/web/routes')
}