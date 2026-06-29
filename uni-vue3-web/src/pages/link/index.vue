<template>
  <view class="page">
    <view class="hero">
      <text class="hero-title">友情链接</text>
      <text class="hero-sub">交换友链，一起成长</text>
      <button class="btn-apply" size="mini" @tap="showForm = true">+ 申请友链</button>
    </view>

    <view v-for="link in links" :key="link.id" class="link-card" @tap="openLink(link.url)">
      <image v-if="link.siteAvatar" class="avatar" :src="getResourceUrl(link.siteAvatar)" mode="aspectFill" />
      <view v-else class="avatar avatar--null">{{ (link.siteName || '?')[0] }}</view>
      <view class="info">
        <text class="name">{{ link.siteName }}</text>
        <text class="desc">{{ link.siteDesc }}</text>
      </view>
    </view>

    <EmptyState v-if="!loading && !links.length" text="暂无友链" />

    <view v-if="showForm" class="modal" @tap="showForm = false">
      <view class="modal-card" @tap.stop>
        <text class="modal-title">申请友链</text>
        <input v-model="form.siteName" class="input" placeholder="网站名称" />
        <input v-model="form.siteDesc" class="input" placeholder="网站描述" />
        <input v-model="form.url" class="input" placeholder="https://" />
        <button class="btn-submit" :loading="submitting" @tap="submit">提交申请</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLinkList, applyLink } from '@/api/link'
import { getResourceUrl } from '@/utils/url'
import EmptyState from '@/components/EmptyState.vue'

const links = ref([])
const loading = ref(false)
const showForm = ref(false)
const submitting = ref(false)
const form = reactive({ siteName: '', siteDesc: '', url: '' })

async function fetchLinks() {
  loading.value = true
  try {
    const res = await getLinkList()
    if (res?.code === 200) links.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openLink(url) {
  if (!url) return
  // #ifdef H5
  window.open(url, '_blank')
  // #endif
  // #ifndef H5
  uni.setClipboardData({ data: url, success: () => uni.showToast({ title: '链接已复制', icon: 'none' }) })
  // #endif
}

async function submit() {
  if (!form.siteName.trim() || !form.url.trim()) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  submitting.value = true
  try {
    const res = await applyLink({
      siteName: form.siteName.trim(),
      siteDesc: form.siteDesc.trim(),
      url: form.url.trim(),
    })
    if (res?.code === 200) {
      uni.showToast({ title: '申请已提交', icon: 'success' })
      showForm.value = false
      form.siteName = ''
      form.siteDesc = ''
      form.url = ''
    } else {
      uni.showToast({ title: res?.msg || '提交失败', icon: 'none' })
    }
  } finally {
    submitting.value = false
  }
}

onMounted(fetchLinks)
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
}

.hero {
  text-align: center;
  padding: 24rpx 0 40rpx;
}

.hero-title {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #1c1917;
}

.hero-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #78716c;
}

.btn-apply {
  margin-top: 24rpx;
  background: #c45d3e;
  color: #fff;
  border: none;
  border-radius: 32rpx;
}

.link-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 28rpx;
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 4rpx 16rpx rgba(28, 25, 23, 0.05);
}

.avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 16rpx;
  flex-shrink: 0;

  &--null {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #e7e5e4;
    font-size: 36rpx;
    font-weight: 700;
    color: #78716c;
  }
}

.info {
  flex: 1;
  min-width: 0;
}

.name {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: #1c1917;
}

.desc {
  display: block;
  margin-top: 6rpx;
  font-size: 24rpx;
  color: #78716c;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.modal-card {
  width: 85%;
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx 32rpx;
}

.modal-title {
  display: block;
  text-align: center;
  font-size: 34rpx;
  font-weight: 700;
  margin-bottom: 32rpx;
}

.input {
  width: 100%;
  height: 80rpx;
  padding: 0 20rpx;
  margin-bottom: 20rpx;
  border: 1rpx solid #e7e5e4;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.btn-submit {
  background: #c45d3e;
  color: #fff;
  border-radius: 40rpx;
  margin-top: 8rpx;
}
</style>
