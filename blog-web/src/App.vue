<script setup>
import { onMounted, ref,h,onBeforeUnmount,nextTick } from 'vue'
import { getRoutesList } from './api/routes'
import {addView} from './api/blogInfo'
import { usePageHeaderStore } from '@/stores/pageHeader'
import ConfigService from './utils/configService';
import BackTop from './components/BackTop/index.vue'
import Music from './components/Music/index.vue'

const pageHeaderStore = usePageHeaderStore()


// 加载配置文件并设置页面元数据
const getRouteList = () => {
  getRoutesList().then(res => {
    console.log(res, "路由");
    pageHeaderStore.addTagList(res.data)
  })
}
const loadConfig = () => {
  ConfigService.loadConfig()
}
const init = async () => {
  try {
    await getRouteList()
    await loadConfig()
    await addView()
  } catch (e) {
    console.error('初始化出错:', e)
  }
  // open()
}
const open=()=>{
  console.log("aap下显示弹");

    ElNotification({
    title: 'App',
    dangerouslyUseHTMLString: true,
    message: '<strong>This is <i>HTML</i> string</strong>',
  })
}


onMounted(() => {


  init()
})

</script>

<template>
  <div class="app">
    <router-view />
    <Music />
    <BackTop />

  </div>
</template>

<style lang="scss">
.app {
  width: 100%;
  box-sizing: border-box;
  position: relative;
}




</style>
