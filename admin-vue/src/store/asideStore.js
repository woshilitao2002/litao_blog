import {defineStore} from 'pinia'
import {ref} from 'vue'
const asideStore=defineStore('aside',()=>{
  const isCollapse=ref(false)
  const setIsCollapse=()=>{
    isCollapse.value=!isCollapse.value
  }

  return {
    isCollapse,setIsCollapse
  }
},{
  persist:true
})
export default asideStore