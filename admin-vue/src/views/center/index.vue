<template>
<div class="center">
  <div class="left"><el-card>
      <template #header>
      <div class="card-header">
        <span>个人信息管理</span>
      </div>
    </template>

      <CenterUser v-if="userInfo" :userInfos="userInfo"  />

  </el-card></div>
    <div class="right"><el-card>

            <template #header>
      <div class="card-header">
        <span>个人密码管理</span>
      </div>
    </template>
    <CenterPwd />
    </el-card></div>
</div>
</template>

<script setup>
import CenterUser from './component/center-user-manage/index.vue'
import CenterPwd from './component/center-password-manage/index.vue'
import {getInfo} from '@/api/Login'
import {onMounted,ref} from 'vue'
const userInfo=ref(null)

const getUserInfo=()=>{
  getInfo().then(res=>{
       userInfo.value=res.data

})
}
onMounted(()=>{
getUserInfo()
})
</script>

<style lang="scss" scoped>
.center{
  display: flex;
  justify-content: space-between;
  height: 100%;
  div{
    margin: 0 15px;
  }
  .left{
    flex: 1;
  }
  .right{
    flex: 0.8;
  }
}
</style>