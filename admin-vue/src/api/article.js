import http from '@/utils/request'
//文章背景图上传
export const uploadImage=(formData)=>{
console.log(formData.get("file"),"上传接口");

return http({
  url:'/articles/upload',
  method:'post',
 data: formData,  // 使用 data
    headers: {
      'Content-Type': 'multipart/form-data'  // 重要：设置正确的 Content-Type
    }
})
}
//新增文章
export const addArticle=(data)=>{
  return http({
    url:'/articles/add',
    method:'post',
    data
  })
}
//获取文章列表
export const getArticleList=(data)=>{
  return http({
    url:'/articles/list',
    method:'get',
    params: data
  })
}
//删除文章
export const deleteArticle=(id)=>{
  return http({
    url:'/articles/delete/'+id,
    method:'delete'
  })
}
//更新文章置顶状态
export const updateArticleTop=(data)=>{
  return http({
    url:'/articles/update/top',
    method:'put',
    data
  })
}

//根据ID获取文章详情
export const getArticleDetail=(id)=>{
  return http({
    url:'/articles/detail/'+id,
    method:'get'
  })
}

//更新文章
export const updateArticle=(data)=>{
  return http({
    url:'/articles/update',
    method:'put',
    data
  })
}