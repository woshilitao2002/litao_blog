<template>
<div class="activeMenu">


<div  v-for="item in store.tabList" :key="item.path" @click="qh(item)" :class="{'active':item.path===activerouter}" >
 <span v-show="item.path===activerouter && item.path!=='/home'" class="sq"></span><span>{{ item.meta.title }}</span><span @click.stop="removes(item)"  v-show="item.path===activerouter && item.path!=='/home'"  class="close"><el-icon><Close /></el-icon></span>
</div>

</div>


</template>

<script setup>
import { Close } from '@element-plus/icons-vue'
import {ref,onMounted,watch} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import menuStore from '@/store/menuStore.js'

const route=useRoute()
const router=useRouter()
const store=menuStore()
//当前激活路由
const activerouter=ref('')

//添加菜单路由
const addRouterTab=()=>{
  const tab={
    path:route.path,
    meta:{
      title:route.meta.title
    }
  }
  store.addTab(tab)
    activerouter.value=route.path
}
const qh=(item)=>{
  router.push(item.path)

}
//删除路由
const removes=(item)=>{
  console.log(item,"删除");
  //获取所有激活路由信息
  const tabs= store.tabList
  //获取当前激活路由路径
  let activePath=activerouter.value
   if (activePath === item.path) {
      tabs.forEach((tab,index)=>{
        if(tab.path===item.path)
      {
        const nextTab=tabs[index+1] || tabs[index-1]
        if(nextTab)
      {
        activePath=nextTab.path
      }
      }
      })
   }
   activerouter.value=activePath
   store.removeTab(tabs.filter((tab)=>tab.path!==item.path))
   router.push(activePath)
}
 addRouterTab()
watch(()=>route.path,()=>{
  addRouterTab()
},{immediate: true})
</script>

<style lang="scss" scoped>
.active{
  background-color: rgb(64, 158, 255) !important;
    border-color: rgb(64, 158, 255)!important;
    color: #fff !important;
}
.activeMenu{
  // 修改为固定高度或视口相关高度
  height: 34px; // 根据你的标签高度调整
  // 或者使用 max-height
  // max-height: 34px;

  display: flex;
  align-items: center;
  overflow-x: auto; // 明确水平滚动
  overflow-y: hidden; // 禁止垂直滚动
  white-space: nowrap; // 防止内容换行
  width: 100%; // 确保宽度填满父容器

  // 可选：隐藏滚动条（如果需要）
  scrollbar-width: none; /* Firefox */
  &::-webkit-scrollbar {
    display: none; /* Chrome/Safari */
  }

  div{
  display: inline-block;
    position: relative;
    cursor: pointer;
    height: 26px;
    line-height: 26px;
    border: 1px solid #d8dce5;
    color: #495060;
    background: #fff;
    padding: 0 8px;
    font-size: 12px;
    margin-left: 5px;
    margin-top: 4px;

    .el-icon:hover{
      border-radius: 50%;
      background-color: rgba($color: #646262, $alpha: 0.6);
    }

    .sq::before{
        content: "";
    background: #fff;
    display: inline-block;
    width: 8px;
    height: 8px;
    border-radius: 50%;
    position: relative;
    margin-right: 5px;
    }
        .el-icon{
  //       background-color: red;
  // border-radius: 50%;
      top: 1.5px;


    }

  }


}

</style>