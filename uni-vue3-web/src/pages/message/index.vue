<template>
  <view class="page">
    <view class="header">
      <text class="title">留言板</text>
      <text class="sub">已有 {{ messages.length }} 条留言</text>
    </view>

    <view class="msg-list">
      <view
        v-for="m in messages"
        :key="m.id"
        class="msg-card"
        :style="cardStyle(m)"
      >
        <view class="mc-top">
          <image v-if="m.avatar" class="mc-avatar" :src="getAvatar(m.avatar)" mode="aspectFill" />
          <view v-else class="mc-avatar mc-avatar--null">{{ (m.nickName || '?')[0] }}</view>
          <text class="mc-nick">{{ m.nickName || '匿名' }}</text>
          <text v-if="m.tag" class="mc-tag">{{ m.tag }}</text>
        </view>
        <text class="mc-body">{{ m.message }}</text>
        <view class="mc-foot">
          <text class="mc-time">{{ fmtTime(m.createdAt) }}</text>
          <view class="mc-like" @tap="doLike(m)">
            <text :class="{ liked: m._liked }">♥ {{ m.likeTimes || 0 }}</text>
          </view>
        </view>
      </view>
    </view>

    <EmptyState v-if="!loading && !messages.length" icon="✎" text="暂无留言" sub="快来留下第一条脚印吧" />

    <view v-if="hasMore" class="load-more" @tap="loadMore">加载更多</view>

    <view class="form">
      <view class="form-row">
        <input v-model="nickName" class="input-nick" placeholder="昵称（可选）" maxlength="20" />
        <picker :range="tags" @change="onTagChange">
          <view class="picker-tag">{{ tag || '选择标签' }}</view>
        </picker>
      </view>
      <textarea v-model="content" class="input-text" placeholder="说点什么..." maxlength="200" />
      <view class="color-row">
        <view
          v-for="c in cardColors"
          :key="c"
          class="color-dot"
          :class="{ active: bgColor === c }"
          :style="{ background: c === 'transparent' ? '#fff' : c, border: c === 'transparent' ? '2rpx dashed #d6d3d1' : 'none' }"
          @tap="bgColor = c"
        />
      </view>
      <button class="btn-send" :loading="submitting" @tap="submit">发布留言</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getMessageList, submitMessage, likeMessage } from '@/api/message'
import { getResourceUrl } from '@/utils/url'
import { formatRelativeTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const nickName = ref('')
const content = ref('')
const tag = ref('')
const bgColor = ref('transparent')
const submitting = ref(false)
const loading = ref(false)
const messages = ref([])
const page = ref(1)
const hasMore = ref(true)

const tags = ['赞不绝口', '火钳刘明', '顶一下', '好文推荐', '大佬带带', '学到了', '感谢分享', '马克一下']
const cardColors = ['transparent', '#fff5f5', '#fffbe6', '#f0fff4', '#e6f7ff', '#f9f0ff']
const colorMap = {
  '#fff5f5': '#e03e3e',
  '#fffbe6': '#333',
  '#f0fff4': '#00a870',
  '#e6f7ff': '#1677ff',
  '#f9f0ff': '#722ed1',
}

const getAvatar = (url) => getResourceUrl(url)
const fmtTime = formatRelativeTime

function cardStyle(m) {
  return {
    background: m.bgColor || '#fff',
    color: m.color || '#333',
  }
}

function onTagChange(e) {
  tag.value = tags[e.detail.value]
}

async function fetchList(append = false) {
  if (loading.value) return
  loading.value = true
  try {
    const res = await getMessageList({ page: page.value, pageSize: 20 })
    if (res?.code === 200) {
      const list = res.data?.records || res.data || []
      messages.value = append ? [...messages.value, ...list] : list
      hasMore.value = list.length >= 20
    }
  } finally {
    loading.value = false
  }
}

function loadMore() {
  page.value++
  fetchList(true)
}

async function submit() {
  if (!content.value.trim()) {
    uni.showToast({ title: '请输入内容', icon: 'none' })
    return
  }
  submitting.value = true
  try {
    const data = {
      nickName: nickName.value.trim() || undefined,
      message: content.value.trim(),
      tag: tag.value || undefined,
      bgColor: bgColor.value === 'transparent' ? undefined : bgColor.value,
      color: bgColor.value !== 'transparent' ? colorMap[bgColor.value] || '#333' : '#676767',
      fontSize: 16,
      fontWeight: 500,
    }
    const res = await submitMessage(data)
    if (res?.code === 200) {
      messages.value.unshift(res.data)
      content.value = ''
      tag.value = ''
      bgColor.value = 'transparent'
      uni.showToast({ title: '留言成功', icon: 'success' })
    } else {
      uni.showToast({ title: res?.msg || '留言失败', icon: 'none' })
    }
  } finally {
    submitting.value = false
  }
}

async function doLike(m) {
  try {
    await likeMessage(m.id)
    m.likeTimes = (m.likeTimes || 0) + 1
    m._liked = true
  } catch {
    /* ignore */
  }
}

onMounted(() => fetchList())
onReachBottom(() => {
  if (hasMore.value) loadMore()
})
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
  padding-bottom: 60rpx;
}

.header {
  text-align: center;
  padding: 24rpx 0 36rpx;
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

.msg-card {
  padding: 28rpx;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(28, 25, 23, 0.05);
}

.mc-top {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.mc-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;

  &--null {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #e7e5e4;
    font-size: 26rpx;
    font-weight: 600;
    color: #78716c;
  }
}

.mc-nick {
  font-size: 28rpx;
  font-weight: 600;
}

.mc-tag {
  margin-left: auto;
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  background: rgba(0, 0, 0, 0.06);
}

.mc-body {
  font-size: 28rpx;
  line-height: 1.7;
  word-break: break-all;
}

.mc-foot {
  display: flex;
  justify-content: space-between;
  margin-top: 16rpx;
  font-size: 22rpx;
  color: #a8a29e;
}

.liked {
  color: #c45d3e;
}

.load-more {
  text-align: center;
  padding: 24rpx;
  color: #c45d3e;
  font-size: 26rpx;
}

.form {
  margin-top: 40rpx;
  padding: 32rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(28, 25, 23, 0.05);
}

.form-row {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.input-nick {
  flex: 1;
  height: 72rpx;
  padding: 0 20rpx;
  border: 1rpx solid #e7e5e4;
  border-radius: 12rpx;
  font-size: 28rpx;
}

.picker-tag {
  height: 72rpx;
  line-height: 72rpx;
  padding: 0 20rpx;
  border: 1rpx solid #e7e5e4;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #78716c;
  min-width: 180rpx;
}

.input-text {
  width: 100%;
  min-height: 160rpx;
  padding: 20rpx;
  border: 1rpx solid #e7e5e4;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.color-row {
  display: flex;
  gap: 16rpx;
  margin: 20rpx 0;
}

.color-dot {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;

  &.active {
    box-shadow: 0 0 0 4rpx #c45d3e;
  }
}

.btn-send {
  background: #c45d3e;
  color: #fff;
  border: none;
  border-radius: 40rpx;
  font-size: 30rpx;
  height: 80rpx;
  line-height: 80rpx;
}
</style>
