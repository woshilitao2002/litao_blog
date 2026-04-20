<template>
  <!-- 最外层 div 是占位置的 -->
  <div
    v-if="route.path !== '/message/chat'"
    class="footer_box flex flex-col items-center justify-center"
  >
    <!-- eslint-disable-next-line -->
    <div class="footer-color">&copy 李韬的博客 2025</div>
    <a
      class="footer-color change-color mt-[5px]"
      href="http://beian.miit.gov.cn/"
      target="_blank"
    ></a>
    <div class="footer-color mt-[5px] flex justify-center flex-wrap">
      <!-- <a
        class="p-[3px]"
        href="https://www.aliyun.com/?spm=5176.28055625.J_3207526240.1.6a27154aw7v5VK"
        target="_blank"
      >
        <img
          src="https://img.shields.io/badge/%E9%98%BF%E9%87%8C%E4%BA%91-ECS%E6%9C%8D%E5%8A%A1%E5%99%A8-orange"
          alt=""
      /></a>
      <a
        class="p-[3px]"
        href="https://imzbf.github.io/md-editor-v3/docs/index"
        target="_blank"
      >
        <img
          src="https://img.shields.io/badge/MdEditorV3-MD%E7%BC%96%E8%BE%91%E5%99%A8-159957"
          alt=""
      /></a>
      <a class="p-[3px]" href="https://butterfly.js.org/" target="_blank">
        <img src="https://img.shields.io/badge/HEXO-BUTTERFLY-blue" alt="" />
      </a>
      <a class="p-[3px]" href="https://min.io/" target="_blank">
        <img
          src="https://img.shields.io/badge/minio-%E5%AF%B9%E8%B1%A1%E5%AD%98%E5%82%A8%E7%B3%BB%E7%BB%9F-purple
"
          alt=""
        />
      </a> -->
    </div>
  </div>
</template>

<script setup>
import { useRoute } from "vue-router";
const route = useRoute();
</script>

<style lang="scss" scoped>
.footer_box {
  width: 100%;
  min-height: 60px; /* 设置最小高度 */
  padding: 20px 0;
  background: transparent; /* 使用透明背景，因为layout已经有背景 */
  position: relative;
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.footer-color {
  color: var(--font-color);
  text-align: center;
  font-size: 14px;
  line-height: 1.5;
}

.change-color {
  text-decoration: none;
  transition: all 0.3s;
  color: var(--font-color);
  font-size: 13px;

  &:hover {
    color: var(--global-black);
    text-decoration: underline;
  }
}

/* 响应式调整 */
@media screen and (max-width: 768px) {
  .footer_box {
    padding: 15px 0;
    min-height: 50px;
  }
  
  .footer-color {
    font-size: 13px;
  }
  
  .change-color {
    font-size: 12px;
  }
}

/* 超小屏幕 */
@media screen and (max-width: 480px) {
  .footer_box {
    padding: 10px 0;
  }
  
  .footer-color {
    font-size: 12px;
  }
}
</style>
