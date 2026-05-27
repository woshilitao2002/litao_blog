import {defineStore } from 'pinia'
import {getToken,removeToken,removeRefreshToken} from '@/utils/Cookie'
import {getInfo,logouts} from '@/api/Login'

import {ref} from 'vue'
import {useRouter} from 'vue-router'
 const userStore=defineStore('user',()=>{
  const router=useRouter()
  const userInfo=ref('')
  //语言
  const language=ref('zh')
  const setUserInfo=(data)=>{
    userInfo.value=data
  }
  //设置语言
  const setLanguage=(data)=>{
    language.value=data
  }


  const clearUser=()=>{
        userInfo.value=''

  }
  //获取用户信息
  const getInfos=()=>{

    return new Promise((resolve,reject)=>{
        getInfo().then(res=>{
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
    logoutAll,
    language,
    setLanguage
  }
},
    {
      persist:true
    })
export default userStore