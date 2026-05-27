<script setup>
import { ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import en from 'element-plus/es/locale/lang/en'
import {watchThem} from './hook/isThem'
import { onMounted, watch, computed } from 'vue'
import themStore from '@/store/themStore'
import useStore from '@/store/userStore'
import {useI18n} from 'vue-i18n'
import menuStore from '@/store/menuStore'
const store2=useStore()
const {locale} = useI18n()
// 监听主题变化
watchThem()

// 计算 Element Plus 的 locale
const elementPlusLocale = computed(() => {
  return locale.value === 'zh' ? zhCn : en
})

// 初始化主题
onMounted(() => {
  const store = themStore()
  // 设置初始主题
  document.documentElement.setAttribute("theme", store.them || 'light')
  // 为HTML添加主题类名，方便全局样式控制
  document.documentElement.className = store.them === 'dark' ? 'dark-theme' : 'light-theme'

  const lang=store2.language
  locale.value=lang

  // 初始化标签页列表，修复缓存的旧数据
  const menu = menuStore()
  menu.initTabList()
})

// 监听主题变化，更新HTML类名
watch(() => themStore().them, (newTheme) => {
  document.documentElement.className = newTheme === 'dark' ? 'dark-theme' : 'light-theme'
})
</script>

<template>
    <el-config-provider     size="default" :locale="elementPlusLocale"    :z-index="3000"
    :card="{
      shadow: 'never'
    }">
      <router-view v-slot="{ Component }">
        <transition name="fade">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-config-provider>
</template>

<style>
/* 全局过渡动画 */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

/* 确保Element Plus组件适应主题 */
:root {
  --el-color-primary: #409eff;
}

:root[theme="dark"] {
  --el-color-primary: #409eff;
}

/* 暗黑主题下的一些特殊样式调整 */
.dark-theme {
  /* 确保全局背景色正确 */
  background-color: var(--el-bg-color-page);
  color: var(--el-text-color-primary);
}

/* 确保所有页面容器都使用主题背景 */
.dark-theme .el-container,
.dark-theme .el-main,
.dark-theme .el-aside,
.dark-theme .el-header,
.dark-theme .el-footer {
  background-color: var(--el-bg-color);
}

/* 确保卡片组件使用主题背景 */
.dark-theme .el-card {
  background-color: var(--el-bg-color);
  border-color: var(--el-border-color-light);
}

/* 确保表单组件使用主题背景 */
.dark-theme .el-form-item__label {
  color: var(--el-text-color-regular);
}

.dark-theme .el-input__wrapper {
  background-color: var(--el-fill-color-blank);
  border-color: var(--el-border-color);
}

.dark-theme .el-input__inner {
  color: var(--el-text-color-primary);
  background-color: transparent;
}

.dark-theme .el-select .el-input__wrapper {
  background-color: var(--el-fill-color-blank);
}

.dark-theme .el-textarea__inner {
  background-color: var(--el-fill-color-blank);
  border-color: var(--el-border-color);
  color: var(--el-text-color-primary);
}
</style>
