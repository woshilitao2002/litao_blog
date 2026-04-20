<template>
  <HeaderHome />
  <div class="link-list-container">
    <h2 class="page-title">友情链接</h2>
    <div class="link-list-content">
      <!-- 友链列表 -->
      <div class="link-list">
        <div class="link-item" v-for="link in links" :key="link.id">
          <a :href="link.url" target="_blank" rel="noopener noreferrer" class="link-card">
            <div class="link-avatar">
              <img v-img-lazy="link.avatar" :alt="link.name" class="avatar-image">
            </div>
            <div class="link-info">
              <h3 class="link-name">{{ link.name }}</h3>
              <p class="link-description">{{ link.description }}</p>
            </div>
          </a>
        </div>
      </div>

      <!-- 申请友链 -->
      <div class="apply-link">
        <h3 class="apply-title">申请友链</h3>
        <p class="apply-description">如果您也想交换友情链接，请联系我：</p>
        <div class="contact-info">
          <span class="contact-item">邮箱：example@example.com</span>
          <span class="contact-item">QQ：123456789</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// 友链列表页面逻辑
import { ref } from 'vue';
import HeaderHome from '@/components/HeaderHome/index.vue';
const links = ref([
  {
    id: 1,
    name: 'Vue.js官方网站',
    url: 'https://vuejs.org/',
    avatar: 'https://vuejs.org/images/logo.png',
    description: '渐进式JavaScript框架'
  },
  {
    id: 2,
    name: 'React官方网站',
    url: 'https://react.dev/',
    avatar: 'https://react.dev/favicon.ico',
    description: '用于构建用户界面的JavaScript库'
  },
  {
    id: 3,
    name: 'JavaScript教程',
    url: 'https://developer.mozilla.org/zh-CN/docs/Web/JavaScript',
    avatar: 'https://developer.mozilla.org/favicon.ico',
    description: 'MDN JavaScript文档'
  }
]);
</script>

<style scoped>
.link-list-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.link-list-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.link-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.link-item {
  transition: transform 0.2s ease;
}

.link-item:hover {
  transform: translateY(-5px);
}

.link-card {
  display: flex;
  align-items: center;
  gap: 15px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  text-decoration: none;
  transition: box-shadow 0.2s ease;
}

.link-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.link-avatar {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f0f0f0;
  flex-shrink: 0;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.link-info {
  flex: 1;
}

.link-name {
  font-size: 1.2rem;
  color: #333;
  margin: 0 0 5px;
}

.link-description {
  font-size: 0.9rem;
  color: #666;
  margin: 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.apply-link {
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  text-align: center;
}

.apply-title {
  font-size: 1.5rem;
  color: #333;
  margin: 0 0 15px;
}

.apply-description {
  color: #666;
  margin: 0 0 20px;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
  color: #409eff;
  font-size: 1rem;
}

.contact-item {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
</style>