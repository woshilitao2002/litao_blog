<template>
  <view class="page">
    <view v-if="loading" class="loading">加载中...</view>
    <view class="photo-grid">
      <image
        v-for="(photo, i) in photos"
        :key="photo.id || i"
        class="photo"
        :src="getResourceUrl(photo.url || photo.photoUrl || photo.path)"
        mode="aspectFill"
        @tap="preview(i)"
      />
    </view>
    <EmptyState v-if="!loading && !photos.length" text="暂无照片" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getAlbumDetail } from '@/api/album'
import { getResourceUrl } from '@/utils/url'
import EmptyState from '@/components/EmptyState.vue'

const photos = ref([])
const loading = ref(false)
const albumId = ref('')

async function loadAlbum(id) {
  loading.value = true
  try {
    const res = await getAlbumDetail(id)
    if (res?.code === 200) {
      photos.value = res.data?.photos || res.data?.photoList || res.data || []
    }
  } finally {
    loading.value = false
  }
}

function preview(index) {
  uni.previewImage({
    current: index,
    urls: photos.value.map((p) => getResourceUrl(p.url || p.photoUrl || p.path)),
  })
}

onLoad((query) => {
  albumId.value = query.id
  uni.setNavigationBarTitle({ title: decodeURIComponent(query.name || '图库') })
  loadAlbum(query.id)
})
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 16rpx;
}

.loading {
  text-align: center;
  padding: 80rpx;
  color: #a8a29e;
}

.photo-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 8rpx;
}

.photo {
  width: 100%;
  height: 220rpx;
  border-radius: 8rpx;
  background: #e7e5e4;
}
</style>
