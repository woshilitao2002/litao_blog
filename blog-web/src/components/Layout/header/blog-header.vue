<template>
   <div
    :class="['header_box', headerState.headerClass]"
    :style="{
      background: headerState.scrollTop < 50 ? 'transparent' : 'var(--header-bg)',
    }"
  >
      <div class="pc_menu flex_r_between">
      <div class="sub-avatar">
        <el-avatar class="el-avatar" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
        <!-- <i class="iconfont icon-xiaoxi" @click="toggleDrawer"></i> -->
        <Message type="pc" />
      </div>
      <div class="flex_r_around">
        <BlogSearch />
        <el-menu
            class="sub-menu"
                mode="horizontal"
                :default-active="getPath"
                :ellipsis="false"
                menu-trigger="click"
                @select="(val) => handleSelect(val, 'pc')"
        >
                <el-menu-item index="/home"><i class="iconfont icon-home"></i> 主页</el-menu-item>
                <el-menu-item index="/archives"><i class="iconfont icon-icon"></i> 时间轴</el-menu-item>
                <el-menu-item index="/category"><i class="iconfont icon-icon"></i> 分类</el-menu-item>
                <el-menu-item index="/tag"><i class="iconfont icon-icon"></i> 标签</el-menu-item>

                <el-menu-item index="/photoAlbum"><i class="iconfont icon-icon"></i> 相册</el-menu-item>
                <el-menu-item index="/talk"><i class="iconfont icon-icon"></i> 说说</el-menu-item>
                <el-menu-item index="/link/list"><i class="iconfont icon-icon"></i> 友链</el-menu-item>
                <el-sub-menu index="/resources">
                    <template #title>
                        <span><i class="iconfont icon-icon"></i> 资源导航</span>
                    </template>
                    <el-menu-item index="/resources/front">前端推荐</el-menu-item>
                    <el-menu-item index="/resources/back">后端推荐</el-menu-item>
                </el-sub-menu>
        </el-menu>
        <div class="theme-switch">
          <el-switch
            v-model="isDark"
            inline-prompt
            :active-icon="Moon"
            :inactive-icon="Sunny"
            @change="toggleTheme"
          />
        </div>
      </div>
      </div>
  </div>
</template>
<script setup>
import { reactive,onMounted,ref,computed } from 'vue'
import { useRoute, useRouter } from "vue-router";
import { debounce } from "@/utils/tool";
import { Moon, Sunny } from '@element-plus/icons-vue'
import Message from '../../Message/index.vue'
import BlogSearch from '../../BlogSearch/index.vue'
const router = useRouter();
const route = useRoute();
const headerState = reactive({
  drawerShow: false,
  startScrollTop: 0,
  headerClass: "",
  activeIndex: 0,
  scrollTop: 0,
});
const getPath = computed(() => {
  return route.path;
});
// 主题切换逻辑
const isDark = ref(false);

// 初始化主题
onMounted(() => {
  // 检查本地存储中是否有主题设置
  const savedTheme = localStorage.getItem('theme');
  if (savedTheme === 'dark') {
    isDark.value = true;
    document.documentElement.classList.add('dark');
  } else {
    isDark.value = false;
    document.documentElement.classList.remove('dark');
  }
});

// 切换主题的方法
const toggleTheme = (value) => {
  if (value) {
    document.documentElement.classList.add('dark');
    localStorage.setItem('theme', 'dark');
  } else {
    document.documentElement.classList.remove('dark');
    localStorage.setItem('theme', 'light');
  }
};

// 菜单选择处理
const handleSelect = (val) => {
  router.push(val);
};
// 顶部导航固定
const scroll = debounce(() => {
  let scrollTop = document.documentElement.scrollTop || document.body.scrollTop;
  const { startScrollTop } = headerState;
  headerState.scrollTop = scrollTop;

  if (scrollTop <= 50) {
    headerState.headerClass = "fixed-header";
    headerState.startScrollTop = scrollTop;
    return;
  }
  if (startScrollTop > scrollTop) {
    headerState.headerClass = "fixed-header";
  } else if (startScrollTop <= scrollTop) {
    headerState.headerClass = "hide-header";
  }
  headerState.startScrollTop = scrollTop;
}, 5);
onMounted(() => {
  // 页面增加滚动事件
  window.addEventListener("scroll", scroll);
});
</script>
<style lang="scss"  scoped>
    .sub-avatar {
    padding: 5px 0 0 10px;
    display: flex;
    align-items: center;
  }
.fixed-header {
  animation-name: header;
  animation-duration: 0.8s;
  animation-fill-mode: forwards;
}
.hide-header {
  animation-name: hideHeader;
  animation-duration: 0.8s;
  animation-fill-mode: forwards;
}
.flex_r_between{
    display: flex;
  justify-content: space-between;
  align-items: center;

}
.flex_r_around {
  display: flex;
  justify-content: space-around;
  align-items: center;
  gap: 20px;
}

.theme-switch {
  margin-right: 20px;
}
.sub-menu{
      height: 53px;
      .el-menu-item,
      .el-sub-menu__title {
        color: var(--menu-color);
        height: 53px;
        line-height: 53px;
      }
      .el-menu-item:hover,
      .el-sub-menu__title:hover {
        color: var(--primary);
      }
      .el-menu-item.is-active {
        color: var(--primary);
      }
}
</style>