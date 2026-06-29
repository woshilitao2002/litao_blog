<template>
  <view class="page">
    <view class="header">
      <text class="title">标签</text>
      <text class="sub">通过关键词发现文章</text>
    </view>

    <view class="tag-wrap">
      <view
        v-for="(item, i) in tags"
        :key="item.id"
        class="tag-item"
        :style="tagStyle(i)"
        @tap="goList(item)"
      >
        # {{ item.tagName || item.name }}
      </view>
    </view>

    <EmptyState v-if="!loading && !tags.length" text="暂无标签" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { tagApi } from '@/api/tag'
import EmptyState from '@/components/EmptyState.vue'

const tags = ref([])
const loading = ref(false)
const colors = ['#C45D3E', '#78716C', '#2ECC71', '#3498DB', '#9B59B6', '#F39C12']

function tagStyle(i) {
  const c = colors[i % colors.length]
  return { color: c, backgroundColor: c + '12' }
}

function goList(item) {
  uni.navigateTo({
    url: `/pages/article/list?type=tag&id=${item.id}&title=${encodeURIComponent(item.tagName || item.name)}`,
  })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await tagApi.getTagList()
    tags.value = res?.data || []
  } finally {
    loading.value = false
  }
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

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.tag-item {
  padding: 12rpx 24rpx;
  border-radius: 12rpx;
  font-size: 26rpx;
}
</style>
