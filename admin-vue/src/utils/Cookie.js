import Cookies from 'js-cookie'


export const getCsrfToken=()=>{
  return Cookies.get('XSRF-TOKEN')
}

export const getToken=(()=>{
  return Cookies.get('token')
})

export const setToken=((token)=>{
  // 不设置token过期时间，由后端处理token的有效性
  return Cookies.set('token', token)
})

export const removeToken=()=>{
  return Cookies.remove('token')
}



//保存刷新token
export const setRefreshToken=((token)=>{
  // 设置refresh_token过期时间为7天（与后端一致）
  return Cookies.set('refresh_token', token, { expires: 7 })
})
export const getRefreshToken=()=>{
  return Cookies.get('refresh_token')
}
export const removeRefreshToken=()=>{
  return Cookies.remove('refresh_token')
}