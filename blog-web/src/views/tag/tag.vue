<template>
  <HeaderHome />
  <div class="tag-container">
    <h2 class="page-title">标签</h2>
    <div class="tag-content">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading">
        正在加载标签...
      </div>

      <!-- 标签云 -->
      <div v-else-if="tags.length > 0" class="tag-cloud">
        <div
          class="tag-item"
          v-for="tag in tags"
          :key="tag.id"
          :style="{ fontSize: `${getTagSize(tag.articleCount)}rem` }"
          @click="navigateToTag(tag)"
        >
          {{ tag.tagName }}
          <span class="tag-count">{{ tag.articleCount || 0 }}</span>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty">
        暂无标签
      </div>
    </div>
  </div>
</template>

<script setup>
import HeaderHome from "../../components/HeaderHome/index.vue";
// 标签页面逻辑
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { tagApi } from '../../api/tagApi';

const router = useRouter();
const tags = ref([]);
const loading = ref(false);

// 计算标签大小，根据文章数量生成不同的字体大小
const getTagSize = (count) => {
  // 根据文章数量计算标签大小，范围在1.5-2.8rem之间
  const minSize = 1.5;
  const maxSize = 2.8;
  const minCount = 0;
  // 获取最大文章数量
  const maxCount = tags.value.reduce((max, tag) => Math.max(max, tag.articleCount || 0), 0);

  if (maxCount === 0) return minSize;

  // 线性映射到字体大小范围
  return minSize + ((count - minCount) / (maxCount - minCount)) * (maxSize - minSize);
};

// 获取标签列表
const fetchTags = async () => {
  loading.value = true;
  try {
    const response = await tagApi.getTagList();
    tags.value = response?.data || [];
  } catch (error) {
    console.error('获取标签列表失败:', error);
  } finally {
    loading.value = false;
  }
};

// 跳转到标签文章列表
const navigateToTag = (tag) => {
  router.push({ name: 'ArticleList', query: { tagId: tag.id, tagName: tag.tagName, type:'tag' } });
};

// 组件挂载时获取标签列表
onMounted(() => {
  fetchTags();
});
</script>

<style scoped>
.tag-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.tag-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
}

.tag-item {
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.tag-item:hover {
  background-color: #66b1ff;
  transform: translateY(-3px);
  box-shadow: 0 3px 6px rgba(64, 158, 255, 0.3);
}

.tag-count {
  font-size: 0.8em;
  background-color: rgba(255, 255, 255, 0.2);
  padding: 2px 6px;
  border-radius: 10px;
}

.loading {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
  font-size: 1.1rem;
}

.empty {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
  font-size: 1.1rem;
}
</style>
