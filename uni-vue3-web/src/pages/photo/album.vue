<template>
  <view class="page">
    <view class="header">
      <text class="title">相册</text>
      <text class="sub">记录美好瞬间</text>
    </view>

    <view class="album-grid">
      <view
        v-for="album in albums"
        :key="album.id"
        class="album-item"
        @tap="goDetail(album)"
      >
        <image
          class="cover"
          :src="getCover(album)"
          mode="aspectFill"
        />
        <view class="overlay">
          <text class="name">{{ album.name }}</text>
          <text class="count">{{ album.photoCount || album.count || 0 }} 张</text>
        </view>
      </view>
    </view>

    <EmptyState v-if="!loading && !albums.length" text="暂无相册" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAlbumList } from '@/api/album'
import { getResourceUrl } from '@/utils/url'
import EmptyState from '@/components/EmptyState.vue'

const albums = ref([])
const loading = ref(false)

function getCover(album) {
  return getResourceUrl(album.cover || album.coverUrl || album.photoCover)
}

function goDetail(album) {
  uni.navigateTo({
    url: `/pages/photo/detail?id=${album.id}&name=${encodeURIComponent(album.name || '图库')}`,
  })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getAlbumList()
    albums.value = res?.data || []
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

.album-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.album-item {
  position: relative;
  border-radius: 16rpx;
  overflow: hidden;
  height: 280rpx;
}

.cover {
  width: 100%;
  height: 100%;
  background: #e7e5e4;
}

.overlay {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 20rpx;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
}

.name {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #fff;
}

.count {
  display: block;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 4rpx;
}
</style>
