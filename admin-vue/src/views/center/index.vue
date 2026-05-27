<template>
<div class="center-page">
  <div class="layout">
    <!-- 左侧：个人资料 -->
    <div class="profile-panel">
      <CenterUser v-if="userInfo" :userInfos="userInfo" />
    </div>

    <!-- 右侧：安全设置 -->
    <div class="security-panel">
      <CenterPwd />
    </div>
  </div>
</div>
</template>

<script setup>
import CenterUser from './component/center-user-manage/index.vue'
import CenterPwd from './component/center-password-manage/index.vue'
import { getInfo } from '@/api/Login'
import { onMounted, ref } from 'vue'

const userInfo = ref(null)

onMounted(() => {
  getInfo().then(res => { userInfo.value = res.data })
})
</script>

<style lang="scss" scoped>
.center-page {
  padding: 24px;
}

.layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;

  .profile-panel {
    flex: 1.2;
    min-width: 0;
  }

  .security-panel {
    flex: 0.8;
    min-width: 320px;
    max-width: 440px;
  }
}

@media (max-width: 860px) {
  .layout {
    flex-direction: column;

    .security-panel {
      max-width: none;
      min-width: auto;
    }
  }
}
</style>
