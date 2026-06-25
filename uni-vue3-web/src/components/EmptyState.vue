<template>
  <view class="empty">
    <text class="empty-icon">{{ icon }}</text>
    <text class="empty-text">{{ text }}</text>
    <text v-if="sub" class="empty-sub">{{ sub }}</text>
  </view>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '—' },
  text: { type: String, default: '暂无内容' },
  sub: { type: String, default: '' },
})
</script>

<style scoped lang="scss">
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 40rpx;
}

.empty-icon {
  font-size: 64rpx;
  color: #d6d3d1;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #78716c;
}

.empty-sub {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #a8a29e;
}
</style>
