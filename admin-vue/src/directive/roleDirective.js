import userStore from '@/store/userStore'
export const vRole={
  mounted(el,binding){
    const store=userStore()


      if(binding.value.indexOf(store.userInfo.role)===-1)
      {

      el.remove()
      }


  }
}