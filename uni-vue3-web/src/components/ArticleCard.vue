<template>
  <view class="article-card" @tap="$emit('click')">
    <image
      v-if="cover"
      class="card-cover"
      :src="cover"
      mode="aspectFill"
      lazy-load
    />
    <view v-else class="card-cover card-cover--empty">
      <text class="cover-letter">{{ titleLetter }}</text>
    </view>
    <view class="card-body">
      <text class="card-title">{{ title }}</text>
      <text v-if="desc" class="card-desc">{{ desc }}</text>
      <view class="card-meta">
        <text class="meta-item">{{ date }}</text>
        <text v-if="views !== undefined" class="meta-item">{{ views }} 阅读</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  desc: { type: String, default: '' },
  cover: { type: String, default: '' },
  date: { type: String, default: '' },
  views: { type: [Number, String], default: undefined },
})

defineEmits(['click'])

const titleLetter = computed(() => (props.title || '文').charAt(0))
</script>

<style scoped lang="scss">
.article-card {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 32rpx rgba(28, 25, 23, 0.06);
  margin-bottom: 28rpx;
}

.card-cover {
  width: 100%;
  height: 320rpx;
  background: #e7e5e4;

  &--empty {
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #f5ebe3 0%, #e7d5c4 100%);
  }
}

.cover-letter {
  font-size: 80rpx;
  color: #c45d3e;
  font-weight: 700;
  opacity: 0.5;
}

.card-body {
  padding: 28rpx 32rpx 32rpx;
}

.card-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #1c1917;
  line-height: 1.45;
  letter-spacing: 0.5rpx;
}

.card-desc {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #78716c;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-meta {
  display: flex;
  gap: 24rpx;
  margin-top: 20rpx;
}

.meta-item {
  font-size: 22rpx;
  color: #a8a29e;
  letter-spacing: 0.5rpx;
}
</style>
