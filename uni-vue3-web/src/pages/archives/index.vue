<template>
  <view class="page">
    <view class="header">
      <text class="title">时间轴</text>
      <text class="sub">文章归档记录</text>
    </view>

    <view v-for="group in groups" :key="group.year" class="year-group">
      <text class="year">{{ group.year }}</text>
      <view
        v-for="item in group.articleList"
        :key="item.id"
        class="timeline-item"
        @tap="goDetail(item.id)"
      >
        <image
          v-if="item.articleCover"
          class="cover"
          :src="getResourceUrl(item.articleCover)"
          mode="aspectFill"
        />
        <view class="info">
          <text class="item-title">{{ item.articleTitle }}</text>
          <text class="item-time">{{ formatDate(item.createTime, 'YYYY-MM-DD hh:mm') }}</text>
        </view>
      </view>
    </view>

    <EmptyState v-if="!loading && !groups.length" text="暂无归档" />
    <view v-if="hasMore" class="load-more" @tap="loadMore">加载更多</view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getArchives } from '@/api/archives'
import { getResourceUrl } from '@/utils/url'
import { formatDate } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const groups = ref([])
const loading = ref(false)
const pageNum = ref(1)
const hasMore = ref(true)

async function fetchArchives(reset = false) {
  if (reset) pageNum.value = 1
  loading.value = true
  try {
    const res = await getArchives({ pageNum: pageNum.value, pageSize: 10 })
    if (res?.code === 200) {
      const list = res.data?.records || res.data || []
      groups.value = reset ? list : [...groups.value, ...list]
      hasMore.value = list.length >= 10
    }
  } finally {
    loading.value = false
  }
}

function loadMore() {
  pageNum.value++
  fetchArchives(false)
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/article/detail?id=${id}` })
}

onMounted(() => fetchArchives(true))
onReachBottom(() => {
  if (hasMore.value) loadMore()
})
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
}

.header {
  padding-bottom: 32rpx;
}

.title {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #1c1917;
}

.sub {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #78716c;
}

.year {
  display: block;
  font-size: 48rpx;
  font-weight: 700;
  color: #c45d3e;
  margin: 32rpx 0 20rpx;
  letter-spacing: 2rpx;
}

.timeline-item {
  display: flex;
  gap: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 4rpx 16rpx rgba(28, 25, 23, 0.04);
}

.cover {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  background: #e7e5e4;
}

.info {
  flex: 1;
  min-width: 0;
}

.item-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #1c1917;
  line-height: 1.4;
}

.item-time {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #a8a29e;
}

.load-more {
  text-align: center;
  padding: 32rpx;
  color: #c45d3e;
}
</style>
