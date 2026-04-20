import http from '@/utils/request'

// 获取博客信息
export const getBlogSiteInfo = () => {
  return http({
    url: '/blogSiteManagement/info',
    method: 'get'
  })
}

// 更新博客信息
export const updateBlogSiteInfo = (data) => {
  return http({
    url: '/blogSiteManagement/update',
    method: 'put',
    data
  })
}
