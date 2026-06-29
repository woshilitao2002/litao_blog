import axios from 'axios'
const http2=axios.create({
    baseURL:'/wapi',
    timeout:60000
})
http2.interceptors.request.use(config=>{
  return config
},error=>{
  return Promise.reject(error)
})
http2.interceptors.response.use(response=>{
  return response.data
},error=>{
  return Promise.reject(error)

})
export default http2