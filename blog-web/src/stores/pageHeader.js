import {defineStore} from 'pinia'
import {ref} from 'vue'
export const usePageHeaderStore = defineStore('pageHeader', ()=>{
  const tagList = ref([])
  const addTagList=(data)=>{
    tagList.value=data
  }
  return {tagList,addTagList}
},{
  persist: true
})