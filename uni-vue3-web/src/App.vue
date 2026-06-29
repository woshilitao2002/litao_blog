<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { useBlogStore } from '@/stores/blog'

onLaunch(async () => {
  const blogStore = useBlogStore()
  await blogStore.loadConfig()
  blogStore.recordVisit()
})
</script>

<style lang="scss">
@import './uni.scss';

page {
  background-color: #faf7f2;
  color: #1c1917;
  font-family: 'PingFang SC', 'Helvetica Neue', sans-serif;
  font-size: 28rpx;
  line-height: 1.6;
}

button::after {
  border: none;
}
</style>
