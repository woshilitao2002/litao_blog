<template>
  <div class="site-list-container">
    <h2 class="page-title">网站列表</h2>
    <div class="site-list-content">
      <!-- 网站列表 -->
      <div class="site-list">
        <div class="site-item" v-for="site in sites" :key="site.id">
          <div class="site-card">
            <div class="site-header">
              <div class="site-avatar">
                <img v-img-lazy="site.avatar" :alt="site.name" class="avatar-image">
              </div>
              <h3 class="site-name">{{ site.name }}</h3>
            </div>
            <div class="site-info">
              <p class="site-description">{{ site.description }}</p>
              <div class="site-meta">
                <span class="meta-item">分类：{{ site.category }}</span>
                <span class="meta-item">更新：{{ site.updated }}</span>
              </div>
            </div>
            <div class="site-actions">
              <a :href="site.url" target="_blank" rel="noopener noreferrer" class="visit-btn">访问网站</a>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination">
        <button class="page-btn">上一页</button>
        <button class="page-btn active">1</button>
        <button class="page-btn">2</button>
        <button class="page-btn">3</button>
        <button class="page-btn">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
// 网站列表页面逻辑
import { ref } from 'vue';

const sites = ref([
  {
    id: 1,
    name: 'GitHub',
    url: 'https://github.com/',
    avatar: 'https://github.githubassets.com/favicons/favicon.svg',
    description: '全球最大的代码托管平台',
    category: '开发工具',
    updated: '2023-10-15'
  },
  {
    id: 2,
    name: 'Stack Overflow',
    url: 'https://stackoverflow.com/',
    avatar: 'https://cdn.sstatic.net/Sites/stackoverflow/Img/favicon.ico',
    description: '程序员问答社区',
    category: '技术社区',
    updated: '2023-10-14'
  },
  {
    id: 3,
    name: 'MDN Web Docs',
    url: 'https://developer.mozilla.org/',
    avatar: 'https://developer.mozilla.org/favicon.ico',
    description: 'Mozilla开发者网络文档',
    category: '技术文档',
    updated: '2023-10-13'
  }
]);
</script>

<style scoped>
.site-list-container {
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

.site-list-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.site-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.site-item {
  transition: transform 0.2s ease;
}

.site-item:hover {
  transform: translateY(-5px);
}

.site-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.site-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.site-avatar {
  width: 50px;
  height: 50px;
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

.site-name {
  font-size: 1.2rem;
  color: #333;
  margin: 0;
  flex: 1;
}

.site-info {
  flex: 1;
}

.site-description {
  color: #444;
  line-height: 1.5;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.site-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 0.85rem;
  color: #666;
}

.meta-item {
  display: inline-flex;
  align-items: center;
}

.site-actions {
  display: flex;
  justify-content: center;
}

.visit-btn {
  padding: 8px 20px;
  background-color: #409eff;
  color: white;
  border-radius: 4px;
  text-decoration: none;
  font-size: 0.9rem;
  transition: background-color 0.2s ease;
  text-align: center;
  width: 100%;
}

.visit-btn:hover {
  background-color: #66b1ff;
}

.pagination {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 30px;
}

.page-btn {
  padding: 8px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: white;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s ease;
}

.page-btn:hover:not(.active) {
  color: #409eff;
  border-color: #c6e2ff;
}

.page-btn.active {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}
</style>