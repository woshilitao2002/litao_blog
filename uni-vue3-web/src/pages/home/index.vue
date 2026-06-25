<template>
  <view class="page">
    <view class="status-bar" :style="{ height: statusBarHeight + 'px' }" />
    <view class="nav-bar">
      <text class="nav-title">{{ blogName }}</text>
      <view class="nav-search" @tap="goSearch">
        <text class="search-icon">⌕</text>
      </view>
    </view>

    <PageHeader
      :blog-name="blogName"
      :tagline="tagline"
      :avatar="avatarUrl"
      :avatar-bg="avatarBgUrl"
      :stats="statsItems"
    />

    <view class="article-section">
      <view class="section-head">
        <text class="section-title">最新文章</text>
        <text class="section-count">{{ total }} 篇</text>
      </view>

      <view v-if="loading && !articles.length" class="loading-wrap">
        <text class="loading-text">加载中...</text>
      </view>

      <ArticleCard
        v-for="item in articles"
        :key="item.blogArticle?.id || item.id"
        :title="getTitle(item)"
        :desc="getDesc(item)"
        :cover="getCover(item)"
        :date="formatDate(getTime(item))"
        :views="getViews(item)"
        @click="goDetail(getId(item))"
      />

      <EmptyState v-if="!loading && !articles.length" text="暂无文章" sub="博主正在创作中" />

      <view v-if="hasMore" class="load-more" @tap="loadMore">
        <text>{{ loadingMore ? '加载中...' : '加载更多' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { useBlogStore } from '@/stores/blog'
import { articleApi } from '@/api/article'
import { getResourceUrl } from '@/utils/url'
import { formatDate, stripMarkdown } from '@/utils/format'
import PageHeader from '@/components/PageHeader.vue'
import ArticleCard from '@/components/ArticleCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const blogStore = useBlogStore()
const statusBarHeight = ref(20)
const articles = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = 8
const hasMore = ref(true)

const blogName = computed(() => blogStore.blogConfig.blogName || 'Litao Blog')
const tagline = computed(() => blogStore.blogConfig.personalTagline || '')
const avatarUrl = computed(() => getResourceUrl(blogStore.blogConfig.avatar))
const avatarBgUrl = computed(() => getResourceUrl(blogStore.blogConfig.avatarBg))

const statsItems = computed(() => {
  const s = blogStore.siteStats
  return [
    { label: '文章', value: s.articleCount ?? '—' },
    { label: '分类', value: s.categoryCount ?? '—' },
    { label: '标签', value: s.tagCount ?? '—' },
  ]
})

const getArticle = (item) => item.blogArticle || item
const getId = (item) => getArticle(item).id
const getTitle = (item) => getArticle(item).articleTitle || getArticle(item).title || ''
const getDesc = (item) => {
  const a = getArticle(item)
  return a.articleDescription || stripMarkdown(a.articleContent || '').slice(0, 80)
}
const getCover = (item) => getResourceUrl(getArticle(item).articleCover)
const getTime = (item) => getArticle(item).createTime || getArticle(item).createdTime
const getViews = (item) => getArticle(item).viewTimes || getArticle(item).views || 0

async function fetchArticles(reset = false) {
  if (reset) {
    pageNum.value = 1
    hasMore.value = true
  }
  if (!hasMore.value) return
  reset ? (loading.value = true) : (loadingMore.value = true)
  try {
    const res = await articleApi.getArticleList({ pageNum: pageNum.value, pageSize })
    if (res?.code === 200) {
      const list = res.data?.records || res.data?.list || res.data || []
      total.value = res.data?.total || list.length
      articles.value = reset ? list : [...articles.value, ...list]
      hasMore.value = list.length >= pageSize
    }
  } finally {
    loading.value = false
    loadingMore.value = false
    uni.stopPullDownRefresh()
  }
}

function loadMore() {
  if (loadingMore.value || !hasMore.value) return
  pageNum.value++
  fetchArticles(false)
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/article/detail?id=${id}` })
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/index' })
}

onMounted(async () => {
  const sys = uni.getSystemInfoSync()
  statusBarHeight.value = sys.statusBarHeight || 20
  if (!blogStore.configLoaded) await blogStore.loadConfig()
  blogStore.loadStats()
  blogStore.recordVisit()
  fetchArticles(true)
})

onPullDownRefresh(() => {
  blogStore.loadStats()
  fetchArticles(true)
})

onReachBottom(loadMore)
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding-bottom: 40rpx;
}

.status-bar {
  background: #faf7f2;
}

.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 32rpx 8rpx;
}

.nav-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #1c1917;
  letter-spacing: 1rpx;
}

.nav-search {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(28, 25, 23, 0.08);
}

.search-icon {
  font-size: 32rpx;
  color: #78716c;
}

.article-section {
  padding: 0 32rpx;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin: 24rpx 0 28rpx;
}

.section-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1c1917;
}

.section-count {
  font-size: 24rpx;
  color: #a8a29e;
}

.loading-wrap {
  padding: 80rpx 0;
  text-align: center;
}

.loading-text {
  font-size: 28rpx;
  color: #a8a29e;
}

.load-more {
  text-align: center;
  padding: 32rpx;
  font-size: 26rpx;
  color: #c45d3e;
}
</style>
