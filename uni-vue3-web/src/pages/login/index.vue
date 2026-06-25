<template>
  <view class="page">
    <view class="card">
      <text class="title">{{ isRegister ? '注册账号' : '欢迎回来' }}</text>
      <text class="sub">{{ isRegister ? '创建账号以参与互动' : '登录后可评论与点赞' }}</text>

      <input v-model="form.username" class="input" placeholder="用户名" />
      <input v-model="form.password" class="input" password placeholder="密码" />

      <button class="btn-primary" :loading="userStore.loading" @tap="handleSubmit">
        {{ isRegister ? '注册' : '登录' }}
      </button>

      <text class="switch" @tap="isRegister = !isRegister">
        {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
      </text>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const isRegister = ref(false)
const form = reactive({ username: '', password: '' })

async function handleSubmit() {
  if (!form.username.trim() || !form.password.trim()) {
    uni.showToast({ title: '请填写用户名和密码', icon: 'none' })
    return
  }
  try {
    if (isRegister.value) {
      await userStore.register(form)
      uni.showToast({ title: '注册成功，请登录', icon: 'success' })
      isRegister.value = false
    } else {
      await userStore.login(form)
      uni.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => uni.navigateBack(), 500)
    }
  } catch (e) {
    uni.showToast({ title: e.message || '操作失败', icon: 'none' })
  }
}
</script>

<style scoped lang="scss">
.page {
  min-height: 100vh;
  background: linear-gradient(160deg, #2c2420 0%, #5c4033 40%, #faf7f2 40%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32rpx;
}

.card {
  width: 100%;
  background: #fff;
  border-radius: 28rpx;
  padding: 56rpx 40rpx;
  box-shadow: 0 20rpx 60rpx rgba(28, 25, 23, 0.12);
}

.title {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #1c1917;
  text-align: center;
}

.sub {
  display: block;
  text-align: center;
  margin: 12rpx 0 48rpx;
  font-size: 26rpx;
  color: #78716c;
}

.input {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  margin-bottom: 24rpx;
  border: 1rpx solid #e7e5e4;
  border-radius: 16rpx;
  font-size: 30rpx;
  box-sizing: border-box;
}

.btn-primary {
  background: #c45d3e;
  color: #fff;
  border: none;
  border-radius: 44rpx;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 32rpx;
  margin-top: 8rpx;
}

.switch {
  display: block;
  text-align: center;
  margin-top: 32rpx;
  font-size: 26rpx;
  color: #c45d3e;
}
</style>
