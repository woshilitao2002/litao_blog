import {defineStore } from 'pinia'
import {getToken,removeToken,removeRefreshToken} from '@/utils/Cookie'
import {getInfo,logouts} from '@/api/Login'

import {ref} from 'vue'
import {useRouter} from 'vue-router'
 const userStore=defineStore('user',()=>{
  const router=useRouter()
  const userInfo=ref('')
  const setUserInfo=(data)=>{
    userInfo.value=data
  }



  const clearUser=()=>{
        userInfo.value=''

  }
  //获取用户信息
  const getInfos=()=>{

    return new Promise((resolve,reject)=>{
        getInfo().then(res=>{
          console.log("获取用户信息");

            userInfo.value=res.data
            resolve(res)
        }).catch(error=>{
          reject(error)
        })
    })
  }


  //退出登录
  const logoutAll=()=>{

    return new Promise((resolve,reject)=>{
      logouts().then(res=>{
        clearUser()
          removeToken()
removeRefreshToken()
    router.replace("/login")
          resolve(res)
      }).catch(error=>{
        reject(error)
      })
    })

  }
  return {
    userInfo,
    setUserInfo,


    getInfos,
    clearUser,
    logoutAll
  }
},
    {
      persist:true
    })
export default userStore