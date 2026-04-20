<template>
  <HeaderHome />
  <div class="talk-container">
    <h2 class="page-title">说说</h2>
    <div class="talk-content">
      <!-- 说说列表 -->
      <div class="talk-list">
        <div class="talk-item" v-for="talk in talks" :key="talk.id">
          <div class="talk-header">
            <div class="user-info">
              <img v-img-lazy="getAvatarUrl()" :alt="store.blogConfig.blogName" class="user-avatar">
              <div>
                <h3 class="username">{{ store.blogConfig.blogName }}</h3>
                <p class="talk-time">{{ formatTime(talk.createdTime) }}</p>
              </div>
            </div>
          </div>
          <div class="talk-body">
            <p class="talk-text">{{ talk.content }}</p>
            <!-- 说说图片（photoUrls 数组，MinIO 路径） -->
            <div class="talk-images" v-if="talk.photoUrls && talk.photoUrls.length">
              <img v-img-lazy="getImgUrl(img)" :alt="`说说图片${index+1}`" class="talk-image"
                v-for="(img, index) in talk.photoUrls" :key="index"
                @click="openImagePreview(index, talk.photoUrls)">

            </div>
               <div>111111</div>
          </div>
          <div class="talk-footer">
            <div class="talk-actions">
              <button class="action-btn">
                <span class="icon"><i class="iconfont icon-dianzan"></i></span>
                <span class="count">{{ talk.likeTimes || 0 }}</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && talks.length === 0" class="empty-state">
        <span>暂无说说，快去分享你的生活吧~</span>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <Teleport to="body">
      <div class="image-preview-overlay" v-if="preview.visible" @click="closePreview" @wheel.prevent @touchmove.prevent>
        <!-- 关闭按钮 -->
        <button class="preview-close-btn" @click.stop="closePreview">&times;</button>

        <!-- 上一张 -->
        <button v-if="preview.list.length > 1 && preview.index > 0"
          class="preview-arrow preview-prev" @click.stop="switchImage(-1)">&#8249;</button>

        <!-- 图片 -->
        <img :src="preview.currentUrl" :alt="`预览图${preview.index+1}`" class="preview-image" @click.stop>

        <!-- 下一张 -->
        <button v-if="preview.list.length > 1 && preview.index < preview.list.length - 1"
          class="preview-arrow preview-next" @click.stop="switchImage(1)">&#8250;</button>

        <!-- 计数器 -->
        <div class="preview-counter">{{ preview.index + 1 }} / {{ preview.list.length }}</div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive, getCurrentInstance } from 'vue'
import { getTalkList } from '@/api/talkApi'
import { useBlogStore } from '../../stores/blog'

const store = useBlogStore()
const { proxy } = getCurrentInstance()
const talks = ref([])
const loading = ref(true)

// 图片预览状态
const preview = reactive({
  visible: false,
  currentUrl: '',
  list: [],
  index: 0,
})

// 拼接MinIO完整URL
const getImgUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return proxy.urlConfig.getUrl(path)
}

// 获取头像URL
const getAvatarUrl = () => {
  return store.blogConfig?.avatarBg ? proxy.urlConfig.getUrl(store.blogConfig.avatarBg) : ''
}

// 格式化日期（使用全局 dayjs 方法）
const formatTime = (date) => {
  if (!date) return ''
  return proxy.dateFormatYmd(date, 'YYYY年MM月DD日 HH:mm')
}

const param = reactive({
  pageNum: 1,
  pageSize: 10
})

// ====== 图片预览功能 ======

/** 打开图片预览 */
const openImagePreview = (index, photoUrls) => {
  preview.list = photoUrls.map(url => getImgUrl(url))
  preview.index = index
  preview.currentUrl = preview.list[index]
  preview.visible = true
  document.body.style.overflow = 'hidden'
}

/** 关闭预览 */
const closePreview = () => {
  preview.visible = false
  document.body.style.overflow = ''
}

/** 切换图片 */
const switchImage = (direction) => {
  const newIndex = preview.index + direction
  if (newIndex >= 0 && newIndex < preview.list.length) {
    preview.index = newIndex
    preview.currentUrl = preview.list[newIndex]
  }
}

// 键盘事件：ESC关闭、左右切换
const handleKeydown = (e) => {
  if (!preview.visible) return
  if (e.key === 'Escape') closePreview()
  if (e.key === 'ArrowLeft') switchImage(-1)
  if (e.key === 'ArrowRight') switchImage(1)
}

const init = async () => {
  try {
    loading.value = true
    const res = await getTalkList(param)
    talks.value = res?.data?.records || []
    console.log("说说", talks.value)
  } catch (error) {
    console.error("获取说说列表失败:", error)
    talks.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)

  // 确保博客信息已加载
  if (!store.blogConfig?.id) {
    store.initBlogData()
  }
  init()
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})
</script>

<style scoped lang="scss">
.talk-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
  color: var(--font-color, #333);
  font-size: 24px;
  font-weight: 600;

  &::after {
    content: '';
    display: block;
    width: 50px;
    height: 3px;
    background: linear-gradient(90deg, #409eff, #66b1ff);
    margin: 12px auto 0;
    border-radius: 2px;
  }
}

.talk-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.talk-item {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  }
}

.talk-header {
  margin-bottom: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #ecf5ff;
}

.username {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--font-color, #333);
}

.talk-time {
  margin: 4px 0 0;
  font-size: 13px;
  color: #999;
}

.talk-body {
  margin-bottom: 16px;
}

.talk-text {
  margin: 0 0 12px 0;
  line-height: 1.8;
  color: #444;
  font-size: 15px;
  white-space: pre-wrap;
  word-break: break-word;
}

.talk-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 10px;
  max-width: 100%;
}

.talk-image {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    opacity: 0.85;
    transform: scale(1.03);
  }
}

.talk-footer {
  border-top: 1px solid #f0f0f0;
  padding-top: 14px;
}

.talk-actions {
  display: flex;
  gap: 16px;
}

.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #999;
  transition: all 0.3s ease;
  padding: 6px 12px;
  border-radius: 6px;

  &:hover {
    color: #409eff;
    background-color: #ecf5ff;
  }

  .icon {
    font-size: 16px;
  }

  .count {
    font-size: 13px;
    font-weight: 500;
  }
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 15px;
}

/* ====== 图片预览模态框 ====== */
.image-preview-overlay {
  position: fixed;
  z-index: 10000;
  left: 0;
  top: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 0, 0, 0.92);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: zoom-out;
}

.preview-close-btn {
  position: fixed;
  top: 20px;
  right: 30px;
  background: none;
  border: none;
  color: #fff;
  font-size: 42px;
  line-height: 1;
  cursor: pointer;
  z-index: 10;
  transition: all 0.3s;

  &:hover {
    transform: rotate(90deg) scale(1.15);
    color: #409eff;
  }
}

.preview-image {
  max-width: 92vw;
  max-height: 88vh;
  object-fit: contain;
  border-radius: 4px;
  animation: previewZoomIn 0.25s ease;
  cursor: default;
  user-select: none;
}

@keyframes previewZoomIn {
  from { transform: scale(0.9); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.preview-arrow {
  position: fixed;
  top: 50%;
  transform: translateY(-50%);
  width: 52px;
  height: 52px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  font-size: 28px;
  line-height: 1;
  cursor: pointer;
  transition: all 0.3s;
  backdrop-filter: blur(6px);

  &:hover {
    background: rgba(64, 158, 255, 0.75);
    transform: translateY(-50%) scale(1.12);
  }
}

.preview-prev {
  left: 24px;
}

.preview-next {
  right: 24px;
}

.preview-counter {
  position: fixed;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  background: rgba(0, 0, 0, 0.5);
  padding: 5px 16px;
  border-radius: 20px;
  letter-spacing: 1px;
}
</style>
