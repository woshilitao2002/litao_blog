import http from '@/utils/request'
//查询分类列表
export const getCategoryList=(data)=>{
  return http({
    method:'get',
    url:'/article/list'
    ,params:data
  })
}
//新增分类列表
export const addCategoryList=(data)=>{
  return http({
    method:'post',
    url:'/article/add/category',
    data
  })
}
//删除分类列表
export const deleteCategoryList=(id)=>{
  return http({
    method:'delete',
    url:'/article/delete/category/'+id
  })
}
//根据id获取分类
export const getCategoryById=(id)=>{
  return http({
    method:'get',
    url:'/article/get/categoryById',
    params:{
      id
    }
  })
}

//根据id修改分类
export const updateCategoryById=(data)=>{
  return http({
    method:'put',
    url:'/article/put/categoryById',
    data
  })
}
  //获取分类字典
  export const getCategoryDict=()=>{
  return http({
    method:'get',
    url:'/article/getCategoryDictionary'
  })
}
