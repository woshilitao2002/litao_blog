<template>
  <el-header class="header-container">
    <!-- 顶部导航栏 -->
    <div class="header-top">
      <!-- 左侧区域 -->
      <div class="header-left">
        <!-- 移动端菜单按钮 -->
        <div v-if="isMobile" class="mobile-menu-btn">
          <el-icon
            @click="toggleSidebar"
            class="iconfont icon-caidan"
          ></el-icon>
        </div>

        <!-- 桌面端折叠按钮 -->
        <div v-if="!isMobile" class="collapse-btn">
          <el-popover
            v-if="store.isCollapse == false"
            popper-class="header-popover"
            title=""
            :content="t('header.collapse')"
            placement="right"
          >
            <template #reference>
              <el-icon
                @click="setCollapse"
                class="iconfont icon-zhedie1"
              ></el-icon>
            </template>
          </el-popover>

          <el-popover
            v-else
            popper-class="header-popover"
            title=""
            :content="t('header.expand')"
            placement="right"
          >
            <template #reference>
              <el-icon
                @click="setCollapse"
                class="iconfont icon-zhedie2"
              ></el-icon>
            </template>
          </el-popover>
        </div>

        <!-- 面包屑导航 -->
        <div class="breadcrumb-container">
          <Breadcrumb />
        </div>
      </div>

      <!-- 右侧区域 -->
      <div class="header-right">
        <!-- 语言切换 -->
        <div class="lang-switch">
          <el-dropdown @command="changeLang" >
            <ArtSvgIcon height="30" icon="ri:translate-2" />
            <template #dropdown>
              <el-dropdown-menu >
                <el-dropdown-item command="zh">{{ t('login.langZh') }}</el-dropdown-item>
                <el-dropdown-item command="en">{{ t('login.langEn') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <!-- 主题切换 -->
        <div class="theme-switch">
          <themSwitch @changeThemeEvent="changeTheme" :isDark="isDark" />
        </div>

        <!-- 用户信息 -->
        <div class="user-info">
          <el-dropdown>
            <span class="user-avatar">
              <el-avatar
                v-if="!usestore.userInfo.avatar"
                :size="32"
                src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
              />
              <el-avatar
                v-else
                :size="32"
                :src="minioUrl + usestore.userInfo.avatar"
              />
            </span>

            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/center')"
                  >{{ t('header.personalCenter') }}</el-dropdown-item
                >
                <el-dropdown-item @click="logout">{{ t('btn.logout') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <span class="username">{{
            usestore.userInfo && usestore.userInfo.username ? usestore.userInfo.username : ''
          }}</span>
        </div>
      </div>
    </div>

    <!-- 标签页导航 -->
    <div class="header-tabs">
      <ActiveMenu />
    </div>
  </el-header>
</template>

<script setup>
import { ref, inject } from "vue";
import { useRouter } from "vue-router";
import useStore from "@/store/userStore";
import Breadcrumb from "@/components/breadcrumb/Breadcrumb.vue";
import ActiveMenu from "@/components/header/component/ActiveMenu.vue";
import asideStore from "@/store/asideStore";
import themStore from "@/store/themStore";
import { ElMessage } from "element-plus";
import { isModile } from "@/hook/isModile";
import { getMinioUrl } from '@/utils/resourceUtils';
import { useI18n } from 'vue-i18n';
import ArtSvgIcon from '@/components/artsvgicon/ArtSvgIcon.vue';

const { t, locale } = useI18n();
const minioUrl = getMinioUrl();
const usestore = useStore();
const router = useRouter();
const store = asideStore();
const themstore = themStore();
const isDark = ref(themstore.them === "dark" ? true : false);

// 获取移动端状态
const { isModile: isMobile } = isModile();

// 注入侧边栏切换方法
const toggleSidebar = inject('toggleSidebar', () => {
});

const changeLang = (lang) => {
  locale.value = lang;
  usestore.setLanguage(lang);
}

const changeTheme = () => {
  const newTheme = themstore.them === "dark" ? null : "dark";
  themstore.setThem(newTheme);
  isDark.value = newTheme === "dark";
};

const setCollapse = () => {
  store.setIsCollapse();
};

const logout = () => {
  usestore.logoutAll().then(() => {
    ElMessage.success(t('prompt.logoutSuccess'));
  });
};
</script>

<style lang="scss" scoped>
.header-container {
  background-color: var(--header-bg-color);
  height: 86px;
  position: relative;
  border-bottom: 1px solid var(--el-border-color-light);
  box-shadow: var(--el-box-shadow-light);
  padding: 0;
  display: flex;
  flex-direction: column;

  // 顶部导航区域
  .header-top {
    height: 48px;
    width: 100%;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 16px;
    box-sizing: border-box;

    // 左侧区域
    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;

      // 折叠按钮
      .collapse-btn {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 32px;
        height: 32px;
        cursor: pointer;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background-color: var(--el-fill-color-light);
        }
      }

      // 移动端菜单按钮
      .mobile-menu-btn {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 32px;
        height: 32px;
        cursor: pointer;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background-color: var(--el-fill-color-light);
        }

        .icon-caidan {
          font-size: 20px;
          color: var(--breadcrumb-active);
        }
      }

      // 面包屑容器
      .breadcrumb-container {
        flex: 1;
        min-width: 0; // 允许内容收缩
      }
    }

    // 右侧区域
    .header-right {
      display: flex;
      align-items: center;
      gap: 16px;

      // 语言切换
      .lang-switch {
        display: flex;
        align-items: center;
        cursor: pointer;
      }

      // 主题切换
      .theme-switch {
        display: flex;
        align-items: center;
      }

      // 用户信息
      .user-info {
        display: flex;
        align-items: center;
        gap: 8px;

        .user-avatar {
          cursor: pointer;
          transition: transform 0.2s;

          &:hover {
            transform: scale(1.05);
          }
        }

        .username {
          color: var(--color-font);
          font-size: 14px;
          white-space: nowrap;
        }
      }
    }
  }

  // 标签页区域
  .header-tabs {
    flex: 1;
    width: 100%;
    border-top: 1px solid var(--el-border-color-light);
    display: flex;
    align-items: center;
  }
}

// 图标样式
.icon-zhedie1,
.icon-zhedie2 {
  color: var(--breadcrumb-active);
  font-size: 18px;
}

// 弹出框样式
.header-popover {
  padding: 4px 8px;
}

// 响应式设计
// 平板和小型桌面
@media screen and (max-width: 1024px) {
  .header-container {
    .header-top {
      padding: 0 12px;

      .header-left {
        gap: 8px;
      }

      .header-right {
        gap: 12px;
      }
    }
  }
}

// 移动端
@media screen and (max-width: 768px) {
  .header-container {
    height: 80px;

    .header-top {
      height: 42px;
      padding: 0 8px;

      .header-right {
        .user-info {
          .username {
            display: none;
          }
        }
      }
    }
  }
}

// 小屏幕移动端
@media screen and (max-width: 480px) {
  .header-container {
    .header-top {
      .header-left {
        .breadcrumb-container {
          max-width: 180px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .header-right {
        gap: 8px;

        .theme-switch {
          display: none;
        }
      }
    }
  }
}
</style>
