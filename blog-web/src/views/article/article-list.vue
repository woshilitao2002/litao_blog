<template>
  <HeaderHome />
  <div class="article-list-container">
    <el-card>
      <!-- 标题栏 -->
      <div class="list-header">
        <h2 class="header-title">{{ pageTitle }}</h2>
        <span class="header-count">共 {{ total }} 篇文章</span>
      </div>

      <!-- 文章列表 -->
      <div v-if="articles.length > 0" class="article-grid">
        <div
          v-for="(article, index) in articles"
          :key="article.id || index"
          class="article-card"
          @click="goToArticle(article.id)"
        >
          <!-- 封面图 -->
          <div class="card-cover">
            <img
              :src="getCoverUrl(article)"
              :alt="article.articleTitle || article.title"
              loading="lazy"
            />
            <!-- 首篇文章大卡片标记 -->
            <span v-if="index === 0" class="card-badge">推荐</span>

          </div>

          <!-- 文章信息 -->
          <div class="card-content">
            <h3 class="card-title">{{ article.articleTitle || article.title }}</h3>
            <p class="card-desc">{{ article.articleDescription || article.description || '暂无描述' }}</p>
            <div class="card-meta">
              <span class="meta-item">
                <i class="iconfont icon-shijian1"></i>
                {{dateFormatYmd(article.createTime || article.createdTime,"YYYY-MM-DD hh:mm:ss")  }}
              </span>
              <span class="meta-item">
                <i class="iconfont icon-liulan"></i>
                {{ article.viewTimes || article.views || 0 }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <i class="iconfont icon-wenzhang" style="font-size: 48px; color: #ccc;"></i>
        <p>暂无文章</p>
      </div>

<div class="pagination">
   <el-pagination @current-change="change" background layout="prev, pager, next" :total="total" v-model:current-page="page.pageNum" v-model:page-size="page.pageSize" />
</div>
    </el-card>
  </div>
</template>

<script setup>
// 文章列表页面逻辑
import { ref, onMounted, watch, reactive } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { articleApi } from '../../api/articleApi';
import { categoryApi } from '../../api/categoryApi';
import { tagApi } from '../../api/tagApi';

const route = useRoute();
const router = useRouter();

const articles = ref([]);
const loading = ref(false);
const total = ref(0);
const pageTitle = ref(`${route.query.type==="tag"?"标签":"分类"} - ${route.query.type==="tag"?route.query.tagName:route.query.type}`)
const page=reactive({
  pageNum:1,
  pageSize:5,
})


// 获取封面URL
const getCoverUrl = (article) => {
  const cover = article.articleCover || article.cover;
  if (!cover) return 'https://via.placeholder.com/400x225/409eff/fff?text=No+Image';

  // 如果已经是完整URL直接返回
  if (cover.startsWith('http')) return cover;

  // 否则拼接MinIO URL
  const minioUrl = import.meta.env.VITE_MINIO_URL || '';
  return `${minioUrl}${cover}`;
};

// 跳转到文章详情
const goToArticle = (id) => {
  router.push({ path: '/article', query: { id } });
};

// 获取文章列表
const fetchArticles = async () => {
  loading.value=true
if(route.query.type==='tag')
{
//根据标签id获取文章
 const res=await articleApi.getArticleListByTagId(route.query.tagId,page)
  console.log(res,"文章22222");
articles.value=res.data.records
total.value=res.data.total
loading.value=false
}else{

   const res= await articleApi.getArticleCategoryList(route.query.categoryId,page)
   console.log(res,"文章111");

   articles.value=res.data
   total.value=res.total
loading.value=false
}

};
// 切换页码
const change = async (e) => {
  // 更新页码
  page.pageNum = e

  // 重新获取数据（必须 await 等待完成）
  await fetchArticles()


}




onMounted(() => {
  fetchArticles();
});
</script>

<style lang="scss" scoped>
.article-list-container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 20px;

  /* ====== 标题栏 ====== */
  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 16px;
    margin-bottom: 20px;
    border-bottom: 2px solid #f0f0f0;
  }

  .header-title {
    font-size: 22px;
    font-weight: 600;
    color: var(--font-color, #333);
    margin: 0;
  }

  .header-count {
    font-size: 14px;
    color: #909399;
    background: #f5f7fa;
    padding: 4px 12px;
    border-radius: 12px;
  }

  /* ====== 文章列表 (Flex布局) ====== */
  .article-grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: center; /* 居中排列 */
    gap: 20px;
  }

  /* ====== 文章卡片 ====== */
  .article-card {
    width: calc((100% - 40px) / 3); /* 默认3列，40px = gap*2 */
    min-width: 280px;
    max-width: 320px;
    border-radius: 12px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

    &:hover {
      transform: translateY(-6px);
      box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);

      .card-cover img {
        transform: scale(1.05);
      }

      .card-title {
        color: #409eff;
      }
    }
  }

  .card-cover {
    position: relative;
    width: 100%;
    height: 180px;
    overflow: hidden;
    background: #f5f7fa;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.4s ease;
    }
  }

  .card-badge {
    position: absolute;
    top: 10px;
    left: 10px;
    background: linear-gradient(135deg, #ff6b6b, #ee5a24);
    color: #fff;
    font-size: 11px;
    padding: 3px 10px;
    border-radius: 10px;
    font-weight: 500;
  }

  .card-content {
    padding: 16px;
    text-align: center;
  }

  .card-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--font-color, #333);
    line-height: 1.5;
    margin: 0 auto 8px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    transition: color 0.3s ease;
  }

  .card-desc {
    font-size: 13px;
    color: #999;
    line-height: 1.6;
    margin: 0 auto 12px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .card-meta {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
    font-size: 12px;
    color: #bbb;

    .meta-item {
      display: flex;
      align-items: center;
      gap: 4px;

      .iconfont {
        font-size: 13px;
      }
    }
  }

  /* ====== 空状态 ====== */
  .empty-state {
    text-align: center;
    padding: 60px 20px;
    color: #ccc;

    p {
      margin-top: 12px;
      font-size: 14px;
    }
  }

  /* ====== 分页 ====== */
  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 30px;
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;
  }

  /* ====== 响应式设计 (Flex) ====== */

  /* 平板设备 (≤1024px) */
  @media screen and (max-width: 1024px) {
    max-width: 95%;

    .article-grid {
      gap: 16px;
    }

    .article-card {
      width: calc((100% - 32px) / 3); /* 3列 */
      min-width: 220px;
    }

    .card-cover {
      height: 160px;
    }
  }

  /* 手机横屏 (≤768px) */
  @media screen and (max-width: 768px) {
    padding: 16px;

    .list-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 8px;

      .header-title {
        font-size: 18px;
      }
    }

    .article-grid {
      gap: 12px;
    }

    .article-card {
      width: calc(50% - 6px); /* 2列 */
      min-width: auto;
    }

    .card-cover {
      height: 120px;
    }

    .card-content {
      padding: 12px;
    }

    .card-title {
      font-size: 14px;
    }

    .card-desc {
      display: none; /* 手机端隐藏描述节省空间 */
    }
  }

  /* 小屏手机 (≤480px) */
  @media screen and (max-width: 480px) {
    padding: 12px;

    .article-grid {
      flex-direction: column; /* 单列布局 */
      align-items: center;
    }

    .article-card {
      width: 100%;
      max-width: 400px;
    }

    .card-cover {
      height: 180px; /* 恢复高度，单列可以更大 */
    }

    .card-desc {
      display: -webkit-box; /* 显示一行描述 */
      -webkit-line-clamp: 1;
    }
  }
}

/* Element Plus 卡片样式覆盖 */
:deep(.el-card) {
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.pagination{
    width: 100%;

   display: flex;
    align-items: center;
    flex-direction: column;
    padding: 10px 0;
}
</style>