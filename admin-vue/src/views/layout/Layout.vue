<template>
  <div class="container">
    <el-container :class="{ 'mobile-layout': isModile.isModile }">
      <Aside ref="asideRef" />
      <el-container direction="vertical">
        <Header />
        <Main />
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, provide } from 'vue'
import Aside from '@/components/aside/Aside.vue'
import Header from '@/components/header/Header.vue'
import Main from '@/components/main/Main.vue'
import { isModile } from '@/hook/isModile'

const { isModile: isMobile } = isModile()
const asideRef = ref(null)

// 提供侧边栏切换方法给子组件（如Header组件）
provide('toggleSidebar', () => {
  if (asideRef.value) {
    asideRef.value.toggleSidebar()
  }
})

onMounted(() => {
  // 组件挂载后初始化布局
})
</script>

<style lang="scss" scoped>
@import url('./style/layout-theme-default.scss');

.container {
  height: 100vh;
  overflow: hidden;
}

// 移动端布局样式
.mobile-layout {
  @media screen and (max-width: 750px) {
    display: block; // 覆盖Element的flex布局，让主内容区域可以正常显示
  }
}
</style>