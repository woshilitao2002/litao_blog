<template>
  <view class="page">
    <view class="search-bar">
      <input
        v-model="keyword"
        class="search-input"
        placeholder="搜索文章..."
        confirm-type="search"
        @confirm="doSearch"
      />
      <button class="btn-search" size="mini" @tap="doSearch">搜索</button>
    </view>

    <ArticleCard
      v-for="item in results"
      :key="item.id"
      :title="item.articleTitle || item.title"
      :desc="item.articleDescription || ''"
      :cover="getResourceUrl(item.articleCover)"
      :date="formatDate(item.createTime)"
      :views="item.viewTimes || 0"
      @click="goDetail(item.id)"
    />

    <EmptyState v-if="searched && !results.length" text="未找到相关文章" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { articleApi } from '@/api/article'
import { getResourceUrl } from '@/utils/url'
import { formatDate } from '@/utils/format'
import ArticleCard from '@/components/ArticleCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const keyword = ref('')
const results = ref([])
const searched = ref(false)

async function doSearch() {
  if (!keyword.value.trim()) return
  searched.value = true
  const res = await articleApi.searchArticles({ keyword: keyword.value.trim(), pageNum: 1, pageSize: 20 })
  if (res?.code === 200) {
    results.value = res.data?.records || res.data || []
  }
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/article/detail?id=${id}` })
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
}

.search-bar {
  display: flex;
  gap: 16rpx;
  margin-bottom: 32rpx;
}

.search-input {
  flex: 1;
  height: 80rpx;
  padding: 0 24rpx;
  background: #fff;
  border-radius: 40rpx;
  font-size: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(28, 25, 23, 0.06);
}

.btn-search {
  background: #c45d3e;
  color: #fff;
  border: none;
  border-radius: 40rpx;
  height: 80rpx;
  line-height: 80rpx;
  padding: 0 32rpx;
}
</style>
