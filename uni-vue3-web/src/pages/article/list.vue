<template>
  <view class="page">
    <view class="header">
      <text class="title">{{ pageTitle }}</text>
      <text class="count">共 {{ total }} 篇</text>
    </view>

    <ArticleCard
      v-for="item in articles"
      :key="item.id"
      :title="item.articleTitle || item.title"
      :desc="item.articleDescription || ''"
      :cover="getResourceUrl(item.articleCover)"
      :date="formatDate(item.createTime)"
      :views="item.viewTimes || 0"
      @click="goDetail(item.id)"
    />

    <EmptyState v-if="!loading && !articles.length" text="暂无文章" />

    <view v-if="hasMore" class="load-more" @tap="loadMore">
      {{ loadingMore ? '加载中...' : '加载更多' }}
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onReachBottom } from '@dcloudio/uni-app'
import { articleApi } from '@/api/article'
import { getResourceUrl } from '@/utils/url'
import { formatDate } from '@/utils/format'
import ArticleCard from '@/components/ArticleCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const listType = ref('')
const targetId = ref('')
const pageTitle = ref('文章列表')
const articles = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 8
const loading = ref(false)
const loadingMore = ref(false)
const hasMore = ref(true)

async function fetchList(reset = false) {
  if (reset) {
    pageNum.value = 1
    hasMore.value = true
  }
  reset ? (loading.value = true) : (loadingMore.value = true)
  try {
    let res
    const params = { pageNum: pageNum.value, pageSize }
    if (listType.value === 'category') {
      res = await articleApi.getArticleCategoryList(targetId.value, params)
    } else if (listType.value === 'tag') {
      res = await articleApi.getArticleListByTagId(targetId.value, params)
    } else {
      res = await articleApi.getArticleList(params)
    }
    if (res?.code === 200) {
      const list = res.data?.records || res.data?.list || res.data || []
      total.value = res.data?.total || list.length
      articles.value = reset ? list : [...articles.value, ...list]
      hasMore.value = list.length >= pageSize
    }
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function loadMore() {
  if (!hasMore.value || loadingMore.value) return
  pageNum.value++
  fetchList(false)
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/article/detail?id=${id}` })
}

onLoad((query) => {
  listType.value = query.type || ''
  targetId.value = query.id || ''
  pageTitle.value = decodeURIComponent(query.title || '文章列表')
  uni.setNavigationBarTitle({ title: pageTitle.value })
  fetchList(true)
})

onReachBottom(loadMore)
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
}

.header {
  margin-bottom: 28rpx;
}

.title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #1c1917;
}

.count {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #a8a29e;
}

.load-more {
  text-align: center;
  padding: 32rpx;
  color: #c45d3e;
  font-size: 26rpx;
}
</style>
