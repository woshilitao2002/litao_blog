import http from '@/utils/request'

export const getOnlineUsers = () => {
  return http({ url: '/monitor/online/list', method: 'get' })
}

export const kickUser = (userId) => {
  return http({ url: '/monitor/online/kick/' + userId, method: 'delete' })
}
