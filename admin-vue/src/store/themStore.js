import {defineStore} from 'pinia'
import {ref} from 'vue'
const themStore=defineStore('them',()=>{
  const them=ref(null)
  const setThem=(values)=>{
    them.value=values
  }
  return {
    them,setThem
  }
},{
  persist:true
})
export default themStore