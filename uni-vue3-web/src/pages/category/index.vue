<template>
  <view class="page">
    <view class="header">
      <text class="title">分类</text>
      <text class="sub">按主题浏览文章</text>
    </view>

    <view v-if="loading" class="loading">加载中...</view>

    <view v-else class="tag-wrap">
      <view
        v-for="(item, i) in categories"
        :key="item.id"
        class="cate-tag"
        :style="tagStyle(i)"
        @tap="goList(item)"
      >
        {{ item.categoryName || item.name }}
        <text class="count">{{ item.articleCount || 0 }}</text>
      </view>
    </view>

    <EmptyState v-if="!loading && !categories.length" text="暂无分类" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { categoryApi } from '@/api/category'
import EmptyState from '@/components/EmptyState.vue'

const categories = ref([])
const loading = ref(false)

const colors = ['#C45D3E', '#2ECC71', '#3498DB', '#9B59B6', '#F39C12', '#1ABC9C', '#E74C3C', '#5DADE2']

function tagStyle(i) {
  const c = colors[i % colors.length]
  return {
    color: c,
    borderColor: c + '40',
    backgroundColor: c + '15',
  }
}

function goList(item) {
  uni.navigateTo({
    url: `/pages/article/list?type=category&id=${item.id}&title=${encodeURIComponent(item.categoryName || item.name)}`,
  })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await categoryApi.getCategoryList()
    categories.value = res?.data || []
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
  gap: 20rpx;
}

.cate-tag {
  padding: 16rpx 28rpx;
  border-radius: 40rpx;
  border: 1rpx solid;
  font-size: 28rpx;
  font-weight: 500;
}

.count {
  margin-left: 8rpx;
  font-size: 22rpx;
  opacity: 0.7;
}

.loading {
  text-align: center;
  padding: 80rpx;
  color: #a8a29e;
}
</style>
