import http from '@/utils/api'

/** 用户登录 */
export const loginApi = (data) => {
    return http({
        method: 'post',
        url: '/login/noCode',
        data
    })
}

/** 用户注册 */
export const registerApi = (data) => {
    return http({
        method: 'post',
        url: '/user/register',
        data
    })
}

/** 获取当前用户信息 */
export const getUserInfo = () => {
    return http({ method: 'get', url: '/user/info' })
}

/** 退出登录 */
export const logoutApi = () => {
    return http({ method: 'post', url: '/user/logout' })
}
