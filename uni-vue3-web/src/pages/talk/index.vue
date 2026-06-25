<template>
  <view class="page">
    <view class="header">
      <text class="title">说说</text>
      <text class="sub">记录生活点滴</text>
    </view>

    <view v-for="talk in talks" :key="talk.id" class="talk-card">
      <view class="talk-head">
        <image v-if="avatar" class="avatar" :src="avatar" mode="aspectFill" />
        <view class="talk-meta">
          <text class="name">{{ blogName }}</text>
          <text class="time">{{ formatRelativeTime(talk.createdTime) }}</text>
        </view>
      </view>
      <text class="talk-content">{{ talk.content }}</text>
      <view v-if="talk.photoUrls?.length" class="photo-grid">
        <image
          v-for="(img, i) in talk.photoUrls"
          :key="i"
          class="photo"
          :src="getResourceUrl(img)"
          mode="aspectFill"
          @tap="previewImage(i, talk.photoUrls)"
        />
      </view>
      <view class="talk-actions">
        <text :class="{ liked: talk.isLiked }" @tap="handleLike(talk)">
          {{ talk.isLiked ? '♥' : '♡' }} {{ talk.likeTimes || 0 }}
        </text>
      </view>
    </view>

    <EmptyState v-if="!loading && !talks.length" text="暂无说说" />
    <view v-if="hasMore" class="load-more" @tap="loadMore">加载更多</view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getTalkList } from '@/api/talk'
import { toggleLike, batchGetLikeStatus } from '@/api/like'
import { useBlogStore } from '@/stores/blog'
import { useUserStore } from '@/stores/user'
import { getResourceUrl } from '@/utils/url'
import { formatRelativeTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const blogStore = useBlogStore()
const userStore = useUserStore()
const talks = ref([])
const loading = ref(false)
const pageNum = ref(1)
const hasMore = ref(true)

const blogName = computed(() => blogStore.blogConfig.blogName || '博主')
const avatar = computed(() => getResourceUrl(blogStore.blogConfig.avatar))

async function fetchTalks(reset = false) {
  if (reset) pageNum.value = 1
  loading.value = true
  try {
    const res = await getTalkList({ pageNum: pageNum.value, pageSize: 10 })
    if (res?.code === 200) {
      const list = res.data?.records || res.data || []
      talks.value = reset ? list : [...talks.value, ...list]
      hasMore.value = list.length >= 10
      await loadLikeStatus()
    }
  } finally {
    loading.value = false
  }
}

async function loadLikeStatus() {
  const ids = talks.value.map((t) => t.id)
  if (!ids.length) return
  const res = await batchGetLikeStatus(2, ids, userStore.userId || 0)
  if (res?.code === 200) {
    const map = res.data || {}
    talks.value.forEach((t) => {
      t.isLiked = map[t.id]?.isLiked || false
    })
  }
}

async function handleLike(talk) {
  const res = await toggleLike(2, talk.id, userStore.userId || 0)
  if (res?.code === 200) {
    talk.isLiked = res.data?.isLiked ?? !talk.isLiked
    talk.likeTimes = res.data?.likeCount ?? talk.likeTimes
  }
}

function previewImage(index, urls) {
  uni.previewImage({
    current: index,
    urls: urls.map((u) => getResourceUrl(u)),
  })
}

function loadMore() {
  pageNum.value++
  fetchTalks(false)
}

onMounted(async () => {
  if (!blogStore.configLoaded) await blogStore.loadConfig()
  fetchTalks(true)
})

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

.talk-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(28, 25, 23, 0.05);
}

.talk-head {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #e7e5e4;
}

.talk-meta {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1c1917;
}

.time {
  font-size: 22rpx;
  color: #a8a29e;
  margin-top: 4rpx;
}

.talk-content {
  font-size: 30rpx;
  line-height: 1.7;
  color: #44403c;
}

.photo-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 16rpx;
}

.photo {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
}

.talk-actions {
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #78716c;
}

.liked {
  color: #c45d3e;
}

.load-more {
  text-align: center;
  padding: 32rpx;
  color: #c45d3e;
}
</style>
