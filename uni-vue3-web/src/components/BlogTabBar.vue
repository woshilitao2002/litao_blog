<template>
  <view class="tab-bar">
    <view
      v-for="item in tabs"
      :key="item.path"
      class="tab-item"
      :class="{ active: current === item.key }"
      @tap="switchTab(item)"
    >
      <text class="tab-icon">{{ item.icon }}</text>
      <text class="tab-label">{{ item.label }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  current: { type: String, default: 'home' },
})

const tabs = [
  { key: 'home', label: '首页', icon: '⌂', path: '/pages/home/index' },
  { key: 'discover', label: '发现', icon: '◎', path: '/pages/discover/index' },
  { key: 'message', label: '留言', icon: '✎', path: '/pages/message/index' },
  { key: 'mine', label: '我的', icon: '◉', path: '/pages/mine/index' },
]

function switchTab(item) {
  uni.switchTab({ url: item.path })
}
</script>

<style scoped lang="scss">
.tab-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 999;
  display: flex;
  height: calc(100rpx + env(safe-area-inset-bottom));
  padding-bottom: env(safe-area-inset-bottom);
  background: rgba(250, 247, 242, 0.96);
  border-top: 1rpx solid rgba(28, 25, 23, 0.08);
  backdrop-filter: blur(12px);
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  color: #78716c;
  transition: color 0.2s;

  &.active {
    color: #c45d3e;

    .tab-icon {
      transform: scale(1.08);
    }
  }
}

.tab-icon {
  font-size: 36rpx;
  line-height: 1;
  transition: transform 0.2s;
}

.tab-label {
  font-size: 22rpx;
  letter-spacing: 1rpx;
}
</style>
