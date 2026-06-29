<template>
  <div class="category-list-container">
    <h2 class="page-title">资源分类</h2>
    <div class="category-list-content">
      <!-- 分类筛选 -->
      <div class="category-filter">
        <button class="filter-btn active">前端</button>
        <button class="filter-btn">后端</button>
        <button class="filter-btn">工具</button>
        <button class="filter-btn">其他</button>
      </div>
      
      <!-- 资源列表 -->
      <div class="resource-list">
        <div class="resource-item" v-for="resource in resources" :key="resource.id">
          <div class="resource-icon">
            <span class="icon">{{ resource.icon }}</span>
          </div>
          <div class="resource-info">
            <h3 class="resource-name">{{ resource.name }}</h3>
            <p class="resource-description">{{ resource.description }}</p>
          </div>
          <div class="resource-actions">
            <a :href="resource.url" target="_blank" rel="noopener noreferrer" class="visit-btn">访问</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// 资源分类列表页面逻辑
import { ref } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const resources = ref([
  {
    id: 1,
    icon: '🖥️',
    name: 'Vue.js',
    description: '渐进式JavaScript框架，易学易用，性能出色',
    url: 'https://vuejs.org/'
  },
  {
    id: 2,
    icon: '⚛️',
    name: 'React',
    description: '用于构建用户界面的JavaScript库',
    url: 'https://react.dev/'
  },
  {
    id: 3,
    icon: '🌐',
    name: 'HTML5',
    description: '网页的结构和内容标准',
    url: 'https://developer.mozilla.org/zh-CN/docs/Web/HTML'
  },
  {
    id: 4,
    icon: '🎨',
    name: 'CSS3',
    description: '网页的样式和布局标准',
    url: 'https://developer.mozilla.org/zh-CN/docs/Web/CSS'
  },
  {
    id: 5,
    icon: '💻',
    name: 'JavaScript',
    description: '网页的交互和行为脚本语言',
    url: 'https://developer.mozilla.org/zh-CN/docs/Web/JavaScript'
  },
  {
    id: 6,
    icon: '🔧',
    name: 'Webpack',
    description: '现代JavaScript应用的模块打包工具',
    url: 'https://webpack.js.org/'
  }
]);
</script>

<style scoped>
.category-list-container {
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

.category-list-content {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.category-filter {
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
}

.filter-btn {
  padding: 10px 20px;
  border: 1px solid #dcdfe6;
  border-radius: 20px;
  background-color: white;
  color: #606266;
  cursor: pointer;
  font-size: 0.95rem;
  transition: all 0.2s ease;
}

.filter-btn:hover {
  color: #409eff;
  border-color: #c6e2ff;
}

.filter-btn.active {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 15px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.2s ease;
}

.resource-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.resource-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  background-color: #ecf5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon {
  font-size: 2rem;
}

.resource-info {
  flex: 1;
}

.resource-name {
  font-size: 1.2rem;
  color: #333;
  margin: 0 0 5px;
}

.resource-description {
  font-size: 0.9rem;
  color: #666;
  margin: 0;
  line-height: 1.4;
}

.resource-actions {
  display: flex;
  gap: 10px;
}

.visit-btn {
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border-radius: 4px;
  text-decoration: none;
  font-size: 0.9rem;
  transition: background-color 0.2s ease;
}

.visit-btn:hover {
  background-color: #66b1ff;
}
</style>