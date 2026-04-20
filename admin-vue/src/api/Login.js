import http from '@/utils/request'
export const getCode=()=>{
  return http({
    method:'get',
    url:'/captcha/img'

  })
}

export const Login=(data)=>{
  return http({
    method:'post',
    url:'/login',
    data
  })
}
//获取用户信息
export const getInfo=()=>{
  return http({
    method:'get',
    url:'/user/info'
  })
}


//退出登录
export const logouts=()=>{
  return http({
    method:'get',
    url:'/logout'
  })
}
