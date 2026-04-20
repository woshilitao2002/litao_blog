import {defineStore} from 'pinia'
import {ref} from 'vue'
const menuStore=defineStore('menu',()=>{
  const tabList=ref([{
    path:'/home',
    meta:{
      title:"首页"
    }
  }  ])
  //添加
  const addTab=(tab)=>{
  if(tabList.value.some(item=>item.path===tab.path))
  {
    return
  }
  tabList.value.push(tab)
  }
  //删除
  const removeTab=(tab)=>{
      tabList.value=tab
  }
  return {tabList, addTab,removeTab}
},{
        persist:true
})
export default  menuStore