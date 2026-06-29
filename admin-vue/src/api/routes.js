import http from '@/utils/request'

export const addRoute = (data) => {
  return http({
    url: '/route/add',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const getAllRoutes = (params) => {
  return http({
    url: '/route/all',
    method: 'get',
    params
  })
}

export const getRouteDetail = (id) => {
  return http({
    url: `/route/${id}`,
    method: 'get'
  })
}

export const updateRoute = (data) => {
  return http({
    url: '/route/update',
    method: 'put',
    data
  })
}

export const deleteRoute = (id) => {
  return http({
    url: `/route/delete/${id}`,
    method: 'delete'
  })
}
