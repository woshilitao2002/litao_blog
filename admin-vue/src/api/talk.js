import request from '@/utils/request'

// 发布说说
export const publishTalk = (data) => {
  return request({
    url: '/talk/publish',
    method: 'post',
    data
  })
}

// 获取说说列表
export const getTalkList = (params) => {
  return request({
    url: '/talk/list',
    method: 'get',
    params
  })
}

// 更新说说状态
export const updateTalkStatus = (id, status) => {
  return request({
    url: `/talk/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// 更新置顶状态
export const updateTopStatus = (id, isTop) => {
  return request({
    url: `/talk/top/${id}`,
    method: 'put',
    params: { isTop }
  })
}

// 删除说说
export const deleteTalk = (id) => {
  return request({
    url: `/talk/${id}`,
    method: 'delete'
  })
}

// 更新说说
export const updateTalk = (id, data) => {
  return request({
    url: `/talk/${id}`,
    method: 'put',
    data
  })
}

// 获取说说详情
export const getTalkDetail = (id) => {
  return request({
    url: `/talk/${id}`,
    method: 'get'
  })
}