<template>
  <el-breadcrumb separator="/">
    <el-breadcrumb-item v-for="(item,index) in tabs" :key="item.path">
   <span :class="item.path==='/home'?'active':''" @click="to(item,index)"> {{ $t(item.meta.title) }}</span>

    </el-breadcrumb-item>


  </el-breadcrumb>
</template>
<script setup>
import {ref,onMounted,watch} from 'vue'
import {useRoute,useRouter} from 'vue-router'
const route=useRoute()
const router=useRouter()
const tabs=ref([])
//获取面包屑数据
const getBredrumv=()=>{
  let matched=route.matched.filter(item=>item.meta&&item.meta.title)
//获取第一个
const first=matched[0]
// 判断是否为首页
if(first.path!=="/home")
{
  matched = [{ path: '/home', meta: { title: 'menu.home' } }].concat(matched)
}

tabs.value=matched


}
const to=(item,index)=>{


  if(item.path=="/home" )
{
router.push(item.path)
}
}
  getBredrumv()
watch(()=>route.path,()=>{
  getBredrumv()
})
</script>
<style scoped>
.active{
  color: var(--breadcrumb-active);
}
</style>
