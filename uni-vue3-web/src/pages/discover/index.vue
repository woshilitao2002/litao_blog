<template>
  <view class="page">
    <view class="hero">
      <text class="hero-title">探索</text>
      <text class="hero-sub">浏览博客的全部内容</text>
    </view>

    <view class="menu-grid">
      <view
        v-for="item in menus"
        :key="item.path"
        class="menu-item"
        :style="{ background: item.bg }"
        @tap="go(item.path)"
      >
        <text class="menu-icon">{{ item.icon }}</text>
        <text class="menu-label">{{ item.label }}</text>
        <text class="menu-desc">{{ item.desc }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
const menus = [
  { label: '分类', desc: '按主题浏览', icon: '▦', path: '/pages/category/index', bg: 'linear-gradient(135deg,#fff5eb,#fde8d8)' },
  { label: '标签', desc: '关键词检索', icon: '#', path: '/pages/tag/index', bg: 'linear-gradient(135deg,#f0fdf4,#dcfce7)' },
  { label: '时间轴', desc: '文章归档', icon: '◷', path: '/pages/archives/index', bg: 'linear-gradient(135deg,#eff6ff,#dbeafe)' },
  { label: '说说', desc: '日常动态', icon: '◈', path: '/pages/talk/index', bg: 'linear-gradient(135deg,#fdf4ff,#fae8ff)' },
  { label: '相册', desc: '图片图库', icon: '▣', path: '/pages/photo/album', bg: 'linear-gradient(135deg,#fef2f2,#fecaca)' },
  { label: '友链', desc: '友情链接', icon: '∞', path: '/pages/link/index', bg: 'linear-gradient(135deg,#f8fafc,#e2e8f0)' },
  { label: '搜索', desc: '全文检索', icon: '⌕', path: '/pages/search/index', bg: 'linear-gradient(135deg,#fffbeb,#fef3c7)' },
]

function go(path) {
  uni.navigateTo({ url: path })
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
  padding-bottom: 40rpx;
}

.hero {
  padding: 24rpx 8rpx 40rpx;
}

.hero-title {
  display: block;
  font-size: 52rpx;
  font-weight: 700;
  color: #1c1917;
  letter-spacing: 2rpx;
}

.hero-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #78716c;
}

.menu-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24rpx;
}

.menu-item {
  padding: 36rpx 28rpx;
  border-radius: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(28, 25, 23, 0.05);
}

.menu-icon {
  display: block;
  font-size: 40rpx;
  color: #c45d3e;
  margin-bottom: 16rpx;
}

.menu-label {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #1c1917;
}

.menu-desc {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #78716c;
}
</style>
