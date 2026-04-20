<template>
  <HeaderHome />
  <div class="category-container">
    <el-card>
      <div class="category-total">分类</div>
      <!-- 分类标签容器：使用 flex 自动换行 -->
      <div class="cate-wrapper">
        <span 
          class="cate_title" 
          :style="{ color: item.color, borderColor: item.color + '40', backgroundColor: item.color + '15' }"
          v-for="item in categories" 
          :key="item.id"
          @click="navigateToCategory(item)"
        >{{ item.categoryName || item.name }}</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
// 分类页面逻辑
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { categoryApi } from '../../api/categoryApi';

const router = useRouter();
const categories = ref([]);
const loading = ref(false);

const colors = ref([
  // 红粉系
  '#E74C3C',  // 珊瑚红
  '#FF6B9D',  // 樱花粉
  
  // 橙黄系  
  '#F39C12',  // 琥珀橙
  '#F1C40F',  // 向日葵黄
  '#FFEAA7',  // 奶油黄
  
  // 绿系
  '#2ECC71',  // 翡翠绿
  '#1ABC9C',  // 薄荷绿
  '#48C9B0',  // 青碧色
  
  // 蓝紫系
  '#3498DB',  // 天空蓝
  '#9B59B6',  // 紫罗兰
  '#A569BD',  // 淡紫藤
  '#5DADE2',  // 浅天蓝
  
  // 中性色
  '#95A5A6',  // 银灰色
])
// 获取分类列表
const fetchCategories = async () => {


  loading.value = true;
  try {
    const response = await categoryApi.getCategoryList();
    const list=response?.data || [];
    categories.value=list.map(item=>{
  return {
    ...item,color:colors.value[parseInt(Math.random()*colors.value.length)]
  }
})
    console.log(categories.value,"分类");


} catch (error) {
    console.error('获取分类列表失败:', error);
  } finally {
    loading.value = false;
  }
};

// 跳转到分类文章列表
const navigateToCategory = (category) => {
  router.push({ name: 'ArticleList', query: { categoryId: category.id, type: category.categoryName } });
};

// 组件挂载时获取分类列表
onMounted(() => {
  fetchCategories();
});
</script>

<style lang="scss" scoped>
.category-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.category-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.category-item {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s ease;
}
.category-total{
  text-align: center;
      font-size: 22px;
    line-height: 2;
    font-weight: 600;
    color: var(--font-color);
}
.category-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.category-name {
  font-size: 1.5rem;
  margin-bottom: 10px;
  color: #409eff;
}

.category-count {
  font-size: 0.9rem;
  color: #666;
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
/* 分类标签容器：flex 布局，自动换行 */
.cate-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
  padding: 16px 0;
}

.cate_title{
  display: inline-block;
  padding: 8px 20px;
  white-space: nowrap;          /* 防止文字换行被压缩 */
  font-size: 14px;
  font-weight: 500;
  background-color: #f0f2f5;
  border-radius: 20px;
  border: 1.5px solid transparent;  // 边框，会被 :style 覆盖颜色
  cursor: pointer;
  transition: all 0.3s ease;
  
  // 默认文字色（会被 :style 覆盖）
  color: var(--font-color, #555);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    
    // hover 时加深当前颜色
    filter: brightness(0.9);
  }
}
</style>
