import axios from 'axios'
import { useUserStore } from '@/stores/user'

const http=axios.create({
  baseURL:import.meta.env.VITE_APP_API_URL,
  timeout:60000
})
http.interceptors.request.use(config=>{
  const userStore = useUserStore()
  if (userStore?.token) {
    config.headers['authorization'] = userStore.token
  }
  return config
},error=>{
  return Promise.reject(error)
})
http.interceptors.response.use(response=>{
  return response.data
},error=>{
  return Promise.reject(error)

})
export default http