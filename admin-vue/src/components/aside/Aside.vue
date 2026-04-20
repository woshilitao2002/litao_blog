


<template>
  <div class="sidebar-container">
    <!-- 移动端侧边栏 -->
    <transition name="slide">
      <el-aside
        v-if="!isModile.isModile || sidebarVisible"
        id="aside"
        :width="store.isCollapse?'54px':'200px'"
        :class="{ 'mobile-sidebar': isModile.isModile }"
      >
        <div class="header">
          <span class="sidebar-title"> 李韬的个人博客 </span>
          <!-- 移动端关闭按钮 -->
          <el-icon
            v-if="isModile.isModile"
            @click="toggleSidebar"
            class="close-btn iconfont icon-close"
          ></el-icon>
        </div>
        <div class="menu">
          <keep-alive>
            <Menu :isCollapse="store.isCollapse" />
          </keep-alive>
        </div>
        <div class="container" v-if="!isModile.isModile">
          <el-popover
            v-if="store.isCollapse==false"
            popper-class="popover"
            title=""
            content="点击折叠"
            placement="right"
          >
            <template #reference>
              <el-icon @click="setCollapse" class="iconfont icon-zhedie1"></el-icon>
            </template>
          </el-popover>

          <el-popover
            v-else
            popper-class="popover"
            title=""
            content="点击展开"
            placement="right"
          >
            <template #reference>
              <el-icon @click="setCollapse" class="iconfont icon-zhedie2"></el-icon>
            </template>
          </el-popover>
        </div>
      </el-aside>
    </transition>

    <!-- 移动端遮罩层 -->
    <transition name="fade">
      <div
        v-if="isModile.isModile && sidebarVisible"
        class="sidebar-mask"
        @click="toggleSidebar"
      ></div>
    </transition>
  </div>
</template>

<script  setup>
import Menu from './component/menu/Menu.vue'
import asideStore from '@/store/asideStore'
import { ref, watch } from 'vue'
import { isModile } from '@/hook/isModile'

const store = asideStore()
const { isModile: isMobile } = isModile()
const sidebarVisible = ref(!isMobile.value) // 默认在非移动端显示侧边栏

// 监听窗口大小变化，在变为桌面端时自动显示侧边栏
watch(() => isMobile.value, (newVal) => {
  if (!newVal) {
    sidebarVisible.value = true
  } else {
    sidebarVisible.value = false
  }
})

// 切换侧边栏显示/隐藏
const toggleSidebar = () => {
  sidebarVisible.value = !sidebarVisible.value
}

// 切换折叠状态
const setCollapse = () => {
  store.setIsCollapse()
}

// 暴露toggleSidebar方法给父组件
defineExpose({
  toggleSidebar
})
</script>

<style lang="scss"  scoped>
.sidebar-container {
  position: relative;
  height: 100%;
}

.header {
  height: 68px;

  position: relative;
  text-align: center;
  line-height: 68px;
  width: 100%;
  background-color: var(--sidebar-logo-container-color);
  .sidebar-title {
    color: #1890ff;
    display: block;
    font-family: Avenir, Helvetica Neue, Arial, Helvetica, sans-serif;
    font-size: 20px;
    font-weight: 600;

    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .close-btn {
    position: absolute;
    right: 10px;
    top: 50%;
    transform: translateY(-50%);
    color: #fff;
    cursor: pointer;
    font-size: 18px;
  }
}

.icon-zhedie1, .icon-zhedie2 {
  color: #409EFF;
}

.el-aside {
  overflow: hidden;
  background-color: var(--aside-bg-colors);
  position: relative;
  height: 100%;
}

// 移动端侧边栏样式
.mobile-sidebar {
  position: fixed !important;
  z-index: 1001;
  top: 0;
  left: 0;
  height: 100vh;
  box-shadow: var(--el-box-shadow-light);
}

.menu {
  height: calc(100% - 68px - 40px);

  overflow-x: hidden;
}

.container {
  bottom: 0;
  height: 40px;
  line-height: 40px;
  width: 100%;
  position: absolute;
  text-align: center;
  border-top: 1px solid var(--el-border-color-light);
}

// 移动端遮罩层样式
.sidebar-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;

  [theme="dark"] & {
    background-color: rgba(255, 255, 255, 0.1);
  }
}

// 过渡动画
.slide-enter-active,
.slide-leave-active {
  transition: transform 0.3s ease;
}

.slide-enter-from {
  transform: translateX(-100%);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>