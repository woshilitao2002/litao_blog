import http from '@/utils/request'
export const getUser=(param)=>{
  return http({
    url:'/user/getlist',
    method:'get',
    params:{
      ...param
    }
  })
}


//根据id获取用户
export const getUserById=(id)=>{
  return http({
    url:'/user/'+id,
    method:'get'
  })
}

//新增用户
export const addUserList=(data)=>{
  return http({
    url:'/user',
    method:'post',
    data
  })
}

// api/user.js
export const userInfoUpdate = (data, onProgress) => {
  // 创建 FormData 对象
  const formData = new FormData();
  formData.append('id', data.id);
  formData.append('username', data.username);
  formData.append('phone', data.phone);
  formData.append('sex', data.sex);
  formData.append('email', data.email);

  // 如果有文件，添加到 FormData
  if (data.file) {
    formData.append('file', data.file);
  }


  return http({
    url: '/user/update',
    method: 'put',
    data: formData,  // 使用 data
    headers: {
      'Content-Type': 'multipart/form-data'  // 重要：设置正确的 Content-Type
    },
    onUploadProgress: onProgress  // 上传进度回调
  });
}
//根据id修改用户
export const updateUser=(data)=>{
  return http({
    url:'/user',
    method:'put',
    data
  })
}
//根据id删除用户
export const deleteUser=(id)=>{
  return http({
    url:'/user/'+id,
    method:'delete'
  })
}

//根据id恢复用户

export const putUserE=(id)=>{
  return http({
    url:'/user/'+id,
    method:'put',

  })
}
//根据id修改密码
export const putUserPassword=(data)=>{
  return http({
    url:'/user/update/passwordEdit',
    method:'put',
    data
  })
}
