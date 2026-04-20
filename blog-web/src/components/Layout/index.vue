<script setup>
import BlogHeader from "./header/blog-header.vue";
import BlogMain from "./main/blog-main.vue";
import BlogFooter from "./footer/blog-footer.vue";
</script>
<template>
  <div class="layout">
    <BlogHeader></BlogHeader>
    <BlogMain></BlogMain>
    <BlogFooter></BlogFooter>
  </div>
</template>

<style lang="scss" scoped>
.layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  position: relative;
  
  /* 确保main内容区域占满剩余空间 */
  :deep(.main_box) {
    flex: 1;
  }
  
  /* 确保footer在底部 */
  :deep(.footer_box) {
    margin-top: auto; /* 将footer推到最底部 */
    flex: 0;   /* 防止footer被压缩 */
  }
}
</style>
