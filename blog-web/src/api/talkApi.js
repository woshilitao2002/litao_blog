import http from '../utils/api'
export const getTalkList = (param) => {
  return http.get('/web/talk/list', {
    params: {

      ...param

    }
  })
}