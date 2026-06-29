<template>
  <view class="page">
    <view v-if="userStore.isLogin" class="profile">
      <image
        v-if="avatar"
        class="avatar"
        :src="avatar"
        mode="aspectFill"
      />
      <view v-else class="avatar avatar--null">{{ userStore.nickname.charAt(0) }}</view>
      <text class="nickname">{{ userStore.nickname }}</text>
      <text class="username">@{{ userStore.userInfo?.username }}</text>
    </view>

    <view v-else class="guest" @tap="goLogin">
      <view class="avatar avatar--null">?</view>
      <text class="guest-title">点击登录</text>
      <text class="guest-sub">登录后可评论、点赞</text>
    </view>

    <view class="menu-list">
      <view class="menu-item" @tap="go('/pages/archives/index')">
        <text class="menu-icon">◷</text>
        <text class="menu-text">我的文章时间轴</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @tap="go('/pages/talk/index')">
        <text class="menu-icon">◈</text>
        <text class="menu-text">说说</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @tap="go('/pages/link/index')">
        <text class="menu-icon">∞</text>
        <text class="menu-text">友情链接</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <button v-if="userStore.isLogin" class="btn-logout" @tap="handleLogout">退出登录</button>
  </view>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useBlogStore } from '@/stores/blog'
import { getResourceUrl } from '@/utils/url'

const userStore = useUserStore()
const blogStore = useBlogStore()

const avatar = computed(() => getResourceUrl(userStore.userInfo?.avatar))

function goLogin() {
  uni.navigateTo({ url: '/pages/login/index' })
}

function go(url) {
  uni.navigateTo({ url })
}

async function handleLogout() {
  await userStore.logout()
  uni.showToast({ title: '已退出', icon: 'success' })
}

onMounted(async () => {
  if (!blogStore.configLoaded) await blogStore.loadConfig()
  if (userStore.isLogin) await userStore.fetchUserInfo()
})
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: #faf7f2;
  padding: 32rpx;
}

.profile,
.guest {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(28, 25, 23, 0.06);
  margin-bottom: 32rpx;
}

.avatar {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  border: 4rpx solid #faf7f2;

  &--null {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #c45d3e;
    color: #fff;
    font-size: 56rpx;
    font-weight: 700;
  }
}

.nickname {
  margin-top: 20rpx;
  font-size: 36rpx;
  font-weight: 700;
  color: #1c1917;
}

.username {
  margin-top: 6rpx;
  font-size: 26rpx;
  color: #a8a29e;
}

.guest-title {
  margin-top: 20rpx;
  font-size: 32rpx;
  font-weight: 600;
  color: #c45d3e;
}

.guest-sub {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #78716c;
}

.menu-list {
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(28, 25, 23, 0.05);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 32rpx;
  border-bottom: 1rpx solid #f5f5f4;

  &:last-child {
    border-bottom: none;
  }
}

.menu-icon {
  font-size: 32rpx;
  color: #c45d3e;
  margin-right: 20rpx;
}

.menu-text {
  flex: 1;
  font-size: 30rpx;
  color: #1c1917;
}

.menu-arrow {
  font-size: 36rpx;
  color: #d6d3d1;
}

.btn-logout {
  margin-top: 48rpx;
  background: transparent;
  color: #78716c;
  border: 1rpx solid #e7e5e4;
  border-radius: 40rpx;
  font-size: 28rpx;
}
</style>
