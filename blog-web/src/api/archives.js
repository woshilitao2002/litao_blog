import http from '../utils/api'
export const getArchives=(param)=>{
    return http({
      method:'get',
      url:'/web/articles/archives',
      params:{
        pageNum:param.PageNum,
        pageSize:param.PageSize
      }
    })
}