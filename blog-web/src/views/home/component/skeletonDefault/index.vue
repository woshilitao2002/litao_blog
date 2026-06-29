<template>
  <div
    class="skeletonDefault"
    :style="{
      display: 'flex',
      gap: '20px',
      'flex-direction': index % 2 === 0 ? 'row' : 'row-reverse',
    }"
  >
    <!-- 左侧图片 - 首张图片使用优先加载（LCP优化） -->
    <div class="left" @click="openRouter">
      <!-- 第一篇文章的封面图：高优先级加载，不懒加载 -->
      <img
        v-if="isFirstArticle"
        :src="getMinioResourceUrl(data.blogArticle.articleCover)"
        :alt="data.blogArticle.articleTitle"
        class="img img-priority"
        :width="318"
        :height="224"
        loading="eager"
        fetchpriority="high"
      />
      <!-- 其他文章：懒加载 -->
      <img
        v-else
        v-img-lazy="getMinioResourceUrl(data.blogArticle.articleCover)"
        :alt="data.blogArticle.articleTitle"
        class="img"
        loading="lazy"
        :width="318"
        :height="224"
      />
    </div>
    <!-- 右侧内容 -->
    <div class="right">
      <h2 :title="data.blogArticle.articleTitle">
        {{ data.blogArticle.articleTitle }}
      </h2>

      <p class="article-description">
        <span v-if="data.blogArticle.isTop === 1">
          <i class="iconfont icon-zhiding-yizhiding"></i> 置顶
        </span>
        <span
          v-if="data.blogArticle.isTop === 1"
          class="article-meta__separator"
        ></span>
        <span
          ><i class="iconfont icon-shijian1"></i> 发表于
          {{
            dateFormatYmd(data.blogArticle.createTime, "YYYY-MM-DD HH:mm:ss")
          }}</span
        >
        <span style="padding-left: 5px"
          ><i class="iconfont icon-shijian"></i> 更新于
          {{
            dateFormatYmd(data.blogArticle.updateTime, "YYYY-MM-DD HH:mm:ss")
          }}</span
        >
        <span class="article-meta__separator"></span>
        <span
          ><i class="iconfont icon-fenlei1"></i> {{ data.categoryName }}</span
        >
        <span class="article-meta__separator"></span>
        <span
          ><i class="iconfont icon-biaoqian_o"></i>
          {{ data.tagNameList.join("、") }}</span
        >
        <span class="article-meta__separator"></span>
        <!-- 点赞数 -->
        <span
          ><i class="iconfont icon-icon"></i>
          <NumberRoll :number="data.likeCount || 0"
        /></span>
        <span class="article-meta__separator"></span>
        <!-- 浏览数 -->
        <span
          ><i class="iconfont icon-liulan"></i>
          {{
            data.blogArticle.viewTimes ? data.blogArticle.viewTimes : "0"
          }}</span
        >
      </p>
      <el-popover
        :content="data.blogArticle.articleDescription"
        placement="top"
      >
        <template #reference>
          <span>{{ data.blogArticle.articleDescription }}</span>
        </template>
      </el-popover>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { computed } from "vue";
import NumberRoll from "../NumberRoll.vue";

const props = defineProps({
  index: {
    type: Number,
    required: true,
  },
  data: {
    type: Object,
    required: true,
  },
});

const router = useRouter();

// 判断是否是第一篇文章（用于LCP优化）
const isFirstArticle = computed(() => props.index === 0);

// 获取全局方法
const getMinioResourceUrl = (path) => {
  const urlConfig = window.__VUE_APP_CONFIG__?.urlConfig || null;
  if (!urlConfig && typeof window !== "undefined") {
    // fallback: 直接拼接
    return (import.meta.env.VITE_MINIO_URL || "") + path;
  }
  return path ? `${urlConfig?._minioUrl || ""}${path}` : "";
};

// 从 proxy 获取 dateFormatYmd（组件内可能没有直接访问权限，通过 globalProperties）
const dateFormatYmd = (data, format) => {
  try {
    const dayjs = require("dayjs");
    return dayjs(data).format(format);
  } catch {
    return new Date(data).toLocaleString();
  }
};

const openRouter = () => {
  router.push({
    path: "/article",
    query: {
      id: props.data.blogArticle.id,
    },
  });
};
</script>

<style lang="scss" scoped>
.left {
  width: 19.875rem;
  height: 14rem;
  flex-shrink: 0;
  overflow: hidden;
  background-color: #f0f0f0; /* 占位背景色，防止白屏闪烁 */

  .img {
    width: 100%;
    height: 100%;
    object-fit: cover; /* 改为 cover，避免变形且更美观 */
    transition: transform 0.3s ease;
  }

  .img:hover {
    transform: scale(1.05);
  }

  // LCP 优先加载图片样式
  .img-priority {
    animation: fadeIn 0.3s ease-out;
  }

  @keyframes fadeIn {
    from {
      opacity: 0.8;
    }
    to {
      opacity: 1;
    }
  }
}

.right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.article-info,
.article-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #666;
  font-size: 14px;
}

.article-info el-icon,
.article-meta el-icon {
  margin-right: 4px;
  color: #aeaeae;
}

.article-description {
  color: var(--font-color);
  line-height: 1.6;
  margin: 0;

  .icon-zhiding-yizhiding {
    color: rgb(230, 80, 16);
  }
}

.article-meta__separator {
  margin: 0 0.4rem;
  font-size: 1.1rem;
  position: relative;

  &::after {
    content: "|";
    position: absolute;
    top: -3px;
    right: 0;
  }
}

.article-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 8px;
}

h2 {
  margin: 0 0 8px 0;
  color: var(--font-color);
  font-size: 20px;
  font-weight: 600;
  line-height: 1.4;
  // 文本截断，防止长标题导致布局偏移
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

@media (max-width: 768px) {
  .skeletonDefault {
    display: block !important;
  }

  .left {
    width: 100%;
    height: 12.25rem;
  }

  .right {
    width: 95%;
    overflow: hidden;
  }
}

span:hover {
  color: var(--primary);
}
</style>
