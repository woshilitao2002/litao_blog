<template>
  <view class="page-header">
    <view class="header-bg" :style="bgStyle" />
    <view class="header-content">
      <image
        v-if="avatar"
        class="avatar"
        :src="avatar"
        mode="aspectFill"
      />
      <view v-else class="avatar avatar--placeholder">
        <text>{{ nameLetter }}</text>
      </view>
      <text class="blog-name">{{ blogName }}</text>
      <text v-if="tagline" class="tagline">{{ tagline }}</text>
      <view v-if="stats.length" class="stats-row">
        <view v-for="s in stats" :key="s.label" class="stat">
          <text class="stat-num">{{ s.value }}</text>
          <text class="stat-label">{{ s.label }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  blogName: { type: String, default: 'Litao Blog' },
  tagline: { type: String, default: '' },
  avatar: { type: String, default: '' },
  avatarBg: { type: String, default: '' },
  stats: { type: Array, default: () => [] },
})

const nameLetter = computed(() => (props.blogName || 'B').charAt(0))

const bgStyle = computed(() => {
  if (props.avatarBg) {
    return { backgroundImage: `url(${props.avatarBg})` }
  }
  return {}
})
</script>

<style scoped lang="scss">
.page-header {
  position: relative;
  overflow: hidden;
  margin-bottom: 8rpx;
}

.header-bg {
  height: 280rpx;
  background: linear-gradient(145deg, #2c2420 0%, #5c4033 50%, #c45d3e 100%);
  background-size: cover;
  background-position: center;
}

.header-content {
  position: relative;
  margin-top: -80rpx;
  padding: 0 40rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  border: 6rpx solid #faf7f2;
  box-shadow: 0 12rpx 40rpx rgba(28, 25, 23, 0.15);

  &--placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #c45d3e;
    color: #fff;
    font-size: 56rpx;
    font-weight: 700;
  }
}

.blog-name {
  margin-top: 20rpx;
  font-size: 40rpx;
  font-weight: 700;
  color: #1c1917;
  letter-spacing: 2rpx;
}

.tagline {
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #78716c;
  text-align: center;
  line-height: 1.5;
}

.stats-row {
  display: flex;
  gap: 48rpx;
  margin-top: 32rpx;
  padding: 24rpx 40rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(28, 25, 23, 0.05);
}

.stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.stat-num {
  font-size: 32rpx;
  font-weight: 700;
  color: #c45d3e;
}

.stat-label {
  font-size: 22rpx;
  color: #a8a29e;
}
</style>
