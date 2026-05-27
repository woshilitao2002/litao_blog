<template>
  <!-- 首页使用完整的首页头部 -->
  <HomeHeader class="!w-[100%] !h-[100vh]" v-if="route.path == '/home'" />

  <!-- 其他页面使用统一的页面头部 -->
<div v-else class="other-page-header" :style="styles">
  <!-- 调试背景图 -->
  <!-- <div v-if="route.path == '/article' && !prop.articleObj?.articleCover" style="position: absolute; top: 10px; left: 10px; color: red; background: white; padding: 5px; z-index: 9999;">
    警告: 文章封面图为空
  </div> -->
  <div class="article-title" v-if="route.path == '/article'">
    <h2 class="article-title-text">{{ articleObj.article_title }}</h2>

    <!-- 文章元信息 -->
    <div class="article-meta-info">
      <div class="meta-row">
        <span class="meta-item">
          <i class="iconfont icon-shijian1"></i>
          发表于 {{ dateFormatYmd(articleObj.createTime, 'YYYY-MM-DD HH:mm:ss') }}
        </span>
        <span class="meta-separator">|</span>
        <span class="meta-item">
          <i class="iconfont icon-shijian"></i>
          更新于 {{ dateFormatYmd(articleObj.updateTime, 'YYYY-MM-DD HH:mm:ss') }}
        </span>
        <span class="meta-separator">|</span>
        <span class="meta-item">
          <i class="iconfont icon-fenlei1"></i>
          {{ articleObj.categoryName }}
        </span>
        <span class="meta-separator">|</span>
        <span class="meta-item">
          <i class="iconfont icon-biaoqian_o"></i>
          {{ tabListData }}
        </span>
      </div>

      <div class="meta-row">
        <span class="meta-item">
          <i class="iconfont icon-icon"></i>
          点赞 {{ articleObj.thumbsUpTimes ? articleObj.thumbsUpTimes : '0' }}
        </span>
        <span class="meta-separator">|</span>
        <span class="meta-item">
          <i class="iconfont icon-liulan"></i>
          浏览 {{ articleObj.viewTimes ? articleObj.viewTimes : '0' }}
        </span>
      </div>
    </div>

    <!-- 主题切换 -->
    <div class="theme-switchers">
      <!-- 预览主题下拉菜单 - 鼠标移入触发 -->
      <el-dropdown @command="changePreviewTheme" trigger="hover">
        <span class="theme-dropdown-label">
          预览主题: {{ currentPreviewThemeLabel }}
          <el-icon class="el-icon--right"><arrow-down /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item
              v-for="theme in previewThemeList"
              :key="theme.value"
              :command="theme.value"
            >
              {{ theme.label }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <!-- 代码主题下拉菜单 - 鼠标移入触发 -->
      <el-dropdown @command="changeCodeTheme" trigger="hover">
        <span class="theme-dropdown-label">
          代码主题: {{ currentCodeThemeLabel }}
          <el-icon class="el-icon--right"><arrow-down /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item
              v-for="theme in codeThemeList"
              :key="theme.value"
              :command="theme.value"
            >
              {{ theme.label }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
<Waves />
</div>
</template>

<script setup>
import { computed } from "vue";
import { useRoute } from "vue-router";
import { usePageHeaderStore } from '@/stores/pageHeader.js';
import { useEditorThemeStore } from '@/stores/editorTheme.js';
import { ArrowDown } from '@element-plus/icons-vue'

import HomeHeader from './home/HomeHeader.vue';
import Waves from '../WelcomeComps/waves.vue';
import im from '../../assets/image/im.png'

const prop = defineProps({
  articleObj: {
    type: Object,
    default: undefined
  }
})
console.log("头部111",prop);

const route = useRoute();
const pageHeaderStore = usePageHeaderStore();
const editorThemeStore = useEditorThemeStore();

// 获取主题列表
const previewThemeList = computed(() => editorThemeStore.previewThemeList);
const codeThemeList = computed(() => editorThemeStore.codeThemeList);

// 获取当前主题标签
const currentPreviewThemeLabel = computed(() => {
  const theme = previewThemeList.value.find(t => t.value === editorThemeStore.previewTheme);
  return theme?.label || '默认';
});

const currentCodeThemeLabel = computed(() => {
  const theme = codeThemeList.value.find(t => t.value === editorThemeStore.codeTheme);
  return theme?.label || 'Atom';
});

// 主题切换方法
const changePreviewTheme = (theme) => {
  editorThemeStore.setPreviewTheme(theme);
};

const changeCodeTheme = (theme) => {
  editorThemeStore.setCodeTheme(theme);
};

// 获取MinIO URL前缀（从环境变量）
const MINIO_URL = import.meta.env.VITE_MINIO_URL || 'http://192.168.137.128:9000'
const styles = computed(() => {
  const pageHeader = pageHeaderStore.tagList.find(item => item.path == route.path)
  console.log('pageHeader:', prop.articleObj);

  const img = pageHeader?.bgImage ? MINIO_URL + pageHeader.bgImage : im
  const isA = route.path == '/article' ? prop.articleObj?.article_cover: img

  console.log('文章详情背景图URL:', prop.articleObj);
  console.log('articleObj数据:', route.path == '/article');


  return {
    backgroundImage: `url("${isA}")`,
    minHeight: route.path == '/category' ? '400px' : '300px'
  }
})

const tabListData = computed(() => {
  if (!prop.articleObj?.tagLists) return '';
  return prop.articleObj.tagLists.map(item => {
    return item.tagName
  }).join("、")
})
</script>

<style lang="scss" scoped>
.other-page-header {
  position: relative;
  background-repeat: no-repeat;
  background-position: center center;
  background-size: 100% 100%;
}

.article-title {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  max-width: 90%;
    z-index: 1000; /* 提高 z-index 确保在 Waves 上方 */
}

.article-title-text {
  padding-bottom: 25px;
  text-align: center;
  font-size: 35px;
  line-height: 1.3;
  margin: 0 auto 20px;
  color: white;
}

/* 文章元信息 */
.article-meta-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 25px;
  padding: 0 20px;
  position: relative;
  z-index: 10;
}

.meta-row {
  display: flex;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 13px;
  color: #e0e0e0;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 2px 0;

  .iconfont {
    font-size: 14px;
    opacity: 0.8;
  }
}

.meta-separator {
  color: rgba(255, 255, 255, 0.3);
  font-size: 12px;
  margin: 0 2px;
}

/* 主题切换区域 - 居中 */
.theme-switchers {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
  padding: 0 20px;
  position: relative;

}

/* 主题下拉菜单标签样式 */
.theme-dropdown-label {
  display: inline-flex;
  align-items: center;
  padding: 8px 16px;
  font-size: 14px;
  color: #fff;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);

  &:hover {
    background: rgba(0, 0, 0, 0.5);
    transform: translateY(-2px);
  }

  .el-icon {
    margin-left: 6px;
    font-size: 12px;
    transition: transform 0.3s;
  }
}

/* 下拉菜单项样式 */
:deep(.el-dropdown-menu) {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 8px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
  z-index: 1000 !important; /* 确保下拉菜单在最高层 */

  .el-dropdown-menu__item {
    font-size: 14px;
    padding: 8px 20px;
    transition: all 0.2s;

    &:hover {
      background: rgba(64, 158, 255, 0.1);
      color: #409eff;
    }

    &.is-selected {
      background: rgba(64, 158, 255, 0.2);
      color: #409eff;
      font-weight: 500;
    }
  }
}

@media screen and (max-width: 768px) {
  .article-title-text {
    font-size: 25px;
    margin-bottom: 15px;
  }

  .article-meta-info {
    gap: 10px;
    margin-bottom: 20px;
  }

  .meta-row {
    font-size: 12px;
    gap: 10px;
  }

  .theme-switchers {
    gap: 15px;
  }

  .theme-dropdown-label {
    font-size: 12px;
    padding: 6px 12px;

    .el-icon {
      margin-left: 4px;
    }
  }
}
</style>

<!-- 全局样式确保 dropdown 在最高层 -->
<style>
/* 确保 Element Plus dropdown 在最高层，不被 Waves 组件遮挡 */
.el-popper.el-dropdown__popper {
  z-index: 9999 !important;
}
</style>