<template>
  <div class="app-layout" :class="{ mobile: isMobile }">
    <Aside ref="asideRef" />
    <div class="main-area">
      <Header />
      <Main />
    </div>
  </div>
</template>

<script setup>
import { ref, provide } from 'vue'
import Aside from '@/components/aside/Aside.vue'
import Header from '@/components/header/Header.vue'
import Main from '@/components/main/Main.vue'
import { isModile } from '@/hook/isModile'

const { isModile: isMobile } = isModile()
const asideRef = ref(null)

provide('toggleSidebar', () => {
  if (!asideRef.value) return
  isMobile.value ? asideRef.value.openMobile() : asideRef.value.toggleSidebar()
})
</script>

<style lang="scss" scoped>
.app-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--bg-color);
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

// 移动端
&.mobile {
  .main-area {
    width: 100%;
  }
}
</style>
