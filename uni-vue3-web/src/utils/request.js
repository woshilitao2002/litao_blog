import { API_BASE_URL } from '@/config'

function getToken() {
  try {
    const raw = uni.getStorageSync('user-store')
    if (!raw) return ''
    const data = typeof raw === 'string' ? JSON.parse(raw) : raw
    return data?.token || ''
  } catch {
    return ''
  }
}

export function request(options) {
  const { url, method = 'GET', data, header = {} } = options
  return new Promise((resolve, reject) => {
    const token = getToken()
    uni.request({
      url: `${API_BASE_URL}${url}`,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { authorization: token } : {}),
        ...header,
      },
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(res.data)
        } else {
          reject(res)
        }
      },
      fail: reject,
    })
  })
}

export const http = {
  get: (url, params) => request({ url, method: 'GET', data: params }),
  post: (url, data) => request({ url, method: 'POST', data }),
  put: (url, data) => request({ url, method: 'PUT', data }),
  delete: (url, data) => request({ url, method: 'DELETE', data }),
}

export default http
