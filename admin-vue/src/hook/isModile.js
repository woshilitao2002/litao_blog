import {ref,onMounted,onUnmounted} from 'vue'


export const isModile=()=>{
  //innerWidth包括滚动条
  const isModile=ref(window.innerWidth<=750)
  const handleResize=()=>{
    isModile.value=window.innerWidth<=750
  }
  onMounted(()=>{
    window.addEventListener('resize',handleResize)
  })
  onUnmounted(()=>{
    window.removeEventListener('resize',handleResize)
  })
  return {isModile}
}