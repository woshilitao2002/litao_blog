<template>
  <div v-if="!isMobile" class="sidebar" :class="{ collapsed: store.isCollapse }">
    <div class="logo-area">
      <span class="logo-icon">LT</span>
      <h1 v-show="!store.isCollapse" class="logo-title">李韬博客</h1>
    </div>
    <div class="menu-scroll">
      <Menu :isCollapse="store.isCollapse" />
    </div>
  </div>

  <teleport to="body">
    <transition name="fade">
      <div v-if="isMobile && mobileOpen" class="mobile-mask" @click="closeMobile" />
    </transition>
    <transition name="slide">
      <aside v-if="isMobile && mobileOpen" class="mobile-drawer">
        <div class="mobile-logo">
          <span class="logo-icon">LT</span>
          <span>李韬博客</span>
          <i class="iconfont icon-guanbi close-icon" @click="closeMobile" />
        </div>
        <Menu :isCollapse="false" />
      </aside>
    </transition>
  </teleport>
</template>

<script setup>
import Menu from './component/menu/Menu.vue'
import { ref, onMounted, onUnmounted } from 'vue'
import asideStore from '@/store/asideStore'

const store = asideStore()
const isMobile = ref(false)
const mobileOpen = ref(false)

const onResize = () => {
  isMobile.value = window.innerWidth < 768
  if (!isMobile.value) mobileOpen.value = false
}
const toggleSidebar = () => { store.setIsCollapse() }
const openMobile = () => { mobileOpen.value = true }
const closeMobile = () => { mobileOpen.value = false }

onMounted(() => { onResize(); window.addEventListener('resize', onResize) })
onUnmounted(() => window.removeEventListener('resize', onResize))
defineExpose({ toggleSidebar, openMobile })
</script>

<style scoped>
.sidebar {
  width: 220px;
  min-width: 220px;
  height: 100vh;
  background: var(--aside-bg-colors);
  border-right: 1px solid var(--aside-border);
  display: flex;
  flex-direction: column;
  transition: width .2s, min-width .2s;
  overflow: hidden;
}
.sidebar.collapsed { width: 64px; min-width: 64px; }

.logo-area {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  background: var(--aside-bg-colors);
  border-bottom: 1px solid var(--aside-border);
  gap: 10px;
  flex-shrink: 0;
}
.logo-icon {
  width: 28px; height: 28px;
  border-radius: 6px;
  background: var(--theme-primary, #00a870);
  color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700;
  flex-shrink: 0;
}
.logo-title {
  font-size: 16px; font-weight: 600;
  color: var(--color-font);
  white-space: nowrap;
  margin: 0;
}
.collapsed .logo-area { padding: 0 18px; }
.menu-scroll { flex: 1; overflow: hidden auto; }

.mobile-mask { position: fixed; inset: 0; background: rgba(0,0,0,.45); z-index: 998; }
.mobile-drawer {
  position: fixed; left: 0; top: 0;
  width: 260px; height: 100%;
  background: var(--aside-bg-colors);
  z-index: 999;
  display: flex; flex-direction: column;
}
.mobile-logo {
  height: 56px; display: flex; align-items: center;
  padding: 0 20px;
  background: var(--aside-bg-colors);
  border-bottom: 1px solid var(--aside-border);
  gap: 10px; color: var(--color-font); font-size: 16px; font-weight: 600;
}
.close-icon { margin-left: auto; cursor: pointer; font-size: 18px; opacity: .7; }
.close-icon:hover { opacity: 1; }

.fade-enter-active, .fade-leave-active { transition: opacity .25s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.slide-enter-active, .slide-leave-active { transition: transform .25s; }
.slide-enter-from, .slide-leave-to { transform: translateX(-100%); }
</style>
