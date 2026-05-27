<template >
  <template v-if="!item.hidden">
    <!-- <el-menu-item v-if="!item.children||item.children?.length==0"  :index="item.path">
          <el-icon ><i :class="{iconfont:true,[item.icon]}"></i></el-icon>
          <template #title>{{item.meta.title}}</template>
        </el-menu-item> -->

    <el-menu-item
      v-if="!item.children || item.children?.length == 0"
      :index="item.path"
    >
      <el-icon><i :class="['iconfont', item.meta.icon]"></i></el-icon>
      <template #title>{{ $t(item.meta.title) }}</template>
    </el-menu-item>

    <el-sub-menu v-if="item.children?.length > 0" :index="item.path">
      <template #title>
        <el-icon><i :class="['iconfont', item.meta.icon]"></i></el-icon>
        <span>{{ $t(item.meta.title) }}</span>
      </template>
      <SidebarItem
        v-for="(children, index) in item.children"
        :key="children.path + index"
        :item="children"
      />
    </el-sub-menu>
  </template>
</template>



<script setup>
import {
  Document,
  Menu as IconMenu,
  Location,
  Setting,
} from "@element-plus/icons-vue";
import { defineProps, ref } from "vue";
const prop = defineProps({
  item: {
    type: Object,
    required: true,
  },

  basePath: {
    type: String,
    default: "",
  },
});
</script>

<style lang="scss" scoped>
.el-menu-item,
:deep(.el-sub-menu__title) {
  color: rgba(254, 254, 254, 0.65);
}
:deep(.el-menu--inline) {
  background-color: #0f0303 !important;
}
:deep(.el-sub-menu__title):hover,
.el-menu-item:hover {
  background-color: transparent !important;
  color: #fff !important;
}

.el-menu-item.is-active {
  background-color: #4091f7 !important;
  color: #fff !important;
}
</style>
