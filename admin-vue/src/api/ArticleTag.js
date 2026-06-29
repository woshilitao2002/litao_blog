import http from '@/utils/request'
//获取标签列表
export const getTagList=(data)=>{
  return http({
    method:'get',
    url:'/article/tag/list',
    params:data
  })
}
//新增分类列表
export const addTagList=(data)=>{
  return http({
    method:'post',
    url:'/article/tag/add',
    data
  })
}

//删除标签列表
export const deleteTagList=(id)=>{
  return http({
    method:'delete',
    url:'/article/tag/delete/'+id
  })
}
//根据id查询标签列表
export const getTagById=(id)=>{
  return http({
    method:'get',
    url:'/article/tag/get/tagById',
    params:{
      id
    }
  })
}

//根据id修改标签列表
export const updateTagById=(data)=>{
  return http({
    method:'put',
    url:'/article/tag/put/tagById',
    data
  })
}
//获取标签字典
export const getTagDictionary=()=>{
  return http({
    method:'get',
    url:'/article/tag/getTagDictionary',

  })
}