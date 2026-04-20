<template>
  <HeaderHome />
  <div class="photos-container">
    <!-- 标题区域 -->
    <div class="page-header">
      <el-button text @click="goBack" class="back-btn">
        <i class="iconfont icon-fanhui"></i> 返回相册
      </el-button>
      <h2 class="page-title" v-if="albumName">{{ albumName }}</h2>
      <h2 class="page-title" v-else>图库</h2>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="photo-loading">
      <el-skeleton :rows="4" animated />
    </div>

    <!-- 照片网格 -->
    <div v-else-if="photos.length > 0" class="photo-grid">
      <div
        class="photo-item"
        v-for="(photo, index) in photos"
        :key="photo.id || index"
        @click="openPreview(index)"
        :style="{ animationDelay: `${index * 0.05}s` }"
      >
        <img
          v-img-lazy="getPhotoUrl(photo)"
          :alt="photo.title || photo.name || `照片${index + 1}`"
          loading="lazy"
        />
        <!-- 悬停遮罩 -->
        <div class="photo-overlay">
          <span class="photo-index">{{ index + 1 }}</span>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <i class="iconfont icon-tupian"></i>
      <p>暂无照片</p>
      <span>快去上传照片吧~</span>
    </div>

    <!-- 图片预览模态框（支持左右切换） -->
    <Teleport to="body">
      <div
        class="preview-modal"
        v-if="previewIndex !== null"
        @click="closePreview"
      >
        <!-- 关闭按钮 -->
        <span class="close-btn" @click.stop="closePreview">&times;</span>

        <!-- 上一张 -->
        <button
          v-if="photos.length > 1 && previewIndex > 0"
          class="nav-btn prev-btn"
          @click.stop="prevPhoto"
        >
          &#8249;
        </button>

        <!-- 图片 -->
        <div class="preview-content" @click.stop>
          <img
            :src="getFullUrl(photos[previewIndex])"
            :alt="photos[previewIndex]?.title || ''"
            class="preview-image"
            @load="onImageLoad"
          />
          <!-- 图片信息 -->
          <div class="preview-info" v-if="currentPhotoInfo.title || currentPhotoInfo.description">
            <p class="info-title">{{ currentPhotoInfo.title }}</p>
            <p class="info-desc" v-if="currentPhotoInfo.description">{{ currentPhotoInfo.description }}</p>
          </div>
          <!-- 计数 -->
          <span class="preview-counter">{{ previewIndex + 1 }} / {{ photos.length }}</span>
        </div>

        <!-- 下一张 -->
        <button
          v-if="photos.length > 1 && previewIndex < photos.length - 1"
          class="nav-btn next-btn"
          @click.stop="nextPhoto"
        >
          &#8250;
        </button>

        <!-- 缩略图列表 -->
        <div class="thumbnail-bar" v-if="photos.length > 1" @click.stop>
          <div
            class="thumb-item"
            v-for="(photo, idx) in photos"
            :key="idx"
            :class="{ active: idx === previewIndex }"
            @click="previewIndex = idx"
          >
            <img :src="getPhotoUrl(photo)" :alt="`缩略图${idx + 1}`" />
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import HeaderHome from '@/components/HeaderHome/index.vue';
import { getAlbumDetail } from '../../api/albumApi';

const route = useRoute();
const router = useRouter();

// 相册信息
const albumId = computed(() => route.query.albumId);
const albumName = computed(() => route.query.albumName || '');

// 数据状态
const photos = ref([]);
const loading = ref(false);

// 预览相关
const previewIndex = ref(null);

// 当前预览图片信息
const currentPhotoInfo = computed(() => {
  if (previewIndex.value === null) return {};
  return photos.value[previewIndex.value] || {};
});

// 获取照片URL
const getPhotoUrl = (photo) => {
  const url = photo.url || photo.imageUrl || photo.photoUrl || photo.src;
  if (!url) return 'https://via.placeholder.com/300x250/909399/fff?text=No+Image';
  if (url.startsWith('http')) return url;

  const minioUrl = import.meta.env.VITE_MINIO_URL || '';
  return `${minioUrl}${url}`;
};

// 获取全尺寸URL（用于预览）
const getFullUrl = (photo) => {
  return getPhotoUrl(photo); // 目前使用同一地址，后续可扩展大图接口
};

// 获取相册详情（含照片列表）
const fetchPhotos = async () => {
  if (!albumId.value) {
    console.warn('缺少相册ID');
    return;
  }

  loading.value = true;
  try {
    const res = await getAlbumDetail(albumId.value);

    // 后端返回格式: { code: 200, data: { album: {...}, photos: [...] }, msg }
    // http封装已解包code层
    const data = res?.data || res;

    // 兼容多种返回格式：data.photos / data.records / data.photoList
    photos.value = data?.photos || data?.records || data?.photoList || [];

    console.log(`相册 ${albumId.value} 的照片:`, photos.value.length, '张');
  } catch (error) {
    console.error('获取相册详情失败:', error);
    photos.value = [];
  } finally {
    loading.value = false;
  }
};

// 打开预览
const openPreview = (index) => {
  previewIndex.value = index;
  document.body.style.overflow = 'hidden';
};

// 关闭预览
const closePreview = () => {
  previewIndex.value = null;
  document.body.style.overflow = '';
};

// 上一张
const prevPhoto = () => {
  if (previewIndex.value > 0) {
    previewIndex.value--;
  }
};

// 下一张
const nextPhoto = () => {
  if (previewIndex.value < photos.value.length - 1) {
    previewIndex.value++;
  }
};

// 图片加载完成回调
const onImageLoad = () => {
  // 可添加加载动画等逻辑
};

// 返回相册页
const goBack = () => {
  router.push('/photoAlbum');
};

// 键盘事件 - 左右切换 + ESC关闭
onMounted(() => {
  fetchPhotos();

  const handleKeydown = (e) => {
    if (previewIndex.value === null) return;

    switch (e.key) {
      case 'ArrowLeft':
        prevPhoto();
        break;
      case 'ArrowRight':
        nextPhoto();
        break;
      case 'Escape':
        closePreview();
        break;
    }
  };

  window.addEventListener('keydown', handleKeydown);

  // 组件卸载时移除监听
  return () => {
    window.removeEventListener('keydown', handleKeydown);
  };
});
</script>

<style scoped lang="scss">
.photos-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  min-height: calc(100vh - 200px);
}

/* ====== 标题区 ====== */
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 30px;

  .back-btn {
    font-size: 14px;
    color: #666;
    padding: 6px 12px;
    border-radius: 6px;

    .iconfont {
      margin-right: 4px;
    }

    &:hover {
      color: #409eff;
      background-color: #ecf5ff;
    }
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--font-color, #333);
    margin: 0;
  }
}

/* ====== 加载状态 ====== */
.photo-loading {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
}

/* ====== 照片网格 (瀑布流风格) ====== */
.photo-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  justify-content: center;
}

.photo-item {
  position: relative;
  width: calc((100% - 32px) / 4); /* 默认4列 */
  min-width: 220px;
  max-width: 280px;
  aspect-ratio: 1; /* 正方形 */
  overflow: hidden;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.08);
  animation: fadeInUp 0.5s ease forwards;
  opacity: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s ease;
  }

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 28px rgba(0, 0, 0, 0.15);

    img {
      transform: scale(1.08);
    }

    .photo-overlay {
      opacity: 1;
    }
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 悬停遮罩 */
.photo-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    transparent 50%,
    rgba(0, 0, 0, 0.5) 100%
  );
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  padding: 10px;
  opacity: 0;
  transition: opacity 0.3s ease;

  .photo-index {
    color: #fff;
    font-size: 13px;
    background: rgba(0, 0, 0, 0.5);
    padding: 2px 8px;
    border-radius: 10px;
  }
}

/* ====== 空状态 ====== */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #ccc;

  i {
    font-size: 64px;
    display: block;
    margin-bottom: 16px;
  }

  p {
    font-size: 18px;
    margin: 0 0 8px;
    color: #999;
  }

  span {
    font-size: 14px;
  }
}

/* ====== 预览模态框 ====== */
.preview-modal {
  position: fixed;
  z-index: 9999;
  left: 0;
  top: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 0, 0, 0.95);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: zoom-out;
}

.close-btn {
  position: fixed;
  top: 20px;
  right: 30px;
  color: #fff;
  font-size: 40px;
  line-height: 1;
  cursor: pointer;
  z-index: 10;
  transition: all 0.3s;

  &:hover {
    transform: rotate(90deg) scale(1.1);
    color: #409eff;
  }
}

.preview-content {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-image {
  max-width: 90vw;
  max-height: 85vh;
  object-fit: contain;
  border-radius: 4px;
  animation: previewZoomIn 0.3s ease;
}

@keyframes previewZoomIn {
  from {
    transform: scale(0.9);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

.preview-info {
  position: absolute;
  bottom: -60px;
  left: 50%;
  transform: translateX(-50%);
  text-align: center;
  white-space: nowrap;

  .info-title {
    color: #fff;
    font-size: 16px;
    margin: 0 0 4px;
  }

  .info-desc {
    color: #aaa;
    font-size: 13px;
    margin: 0;
  }
}

.preview-counter {
  position: absolute;
  top: 20px;
  right: 20px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  background: rgba(0, 0, 0, 0.5);
  padding: 4px 12px;
  border-radius: 15px;
}

/* 导航按钮 */
.nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 48px;
  height: 48px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
  font-size: 28px;
  line-height: 1;
  cursor: pointer;
  transition: all 0.3s;
  backdrop-filter: blur(4px);

  &:hover {
    background: rgba(64, 158, 255, 0.7);
    transform: translateY(-50%) scale(1.1);
  }
}

.prev-btn {
  left: 30px;
}

.next-btn {
  right: 30px;
}

/* 底部缩略图条 */
.thumbnail-bar {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  max-width: 80%;
  overflow-x: auto;
  padding: 8px;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 10px;

  &::-webkit-scrollbar {
    height: 4px;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.3);
    border-radius: 2px;
  }
}

.thumb-item {
  flex-shrink: 0;
  width: 56px;
  height: 56px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.3s;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  &.active {
    border-color: #409eff;
    transform: scale(1.1);
  }

  &:hover:not(.active) {
    border-color: rgba(255, 255, 255, 0.6);
  }
}

/* ====== 响应式设计 ====== */

@media screen and (max-width: 1024px) {
  .photo-item {
    width: calc((100% - 24px) / 3); /* 3列 */
  }
}

@media screen and (max-width: 768px) {
  .container {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;

    .page-title {
      font-size: 20px;
    }
  }

  .photo-item {
    width: calc(50% - 8px); /* 2列 */
    min-width: auto;
  }

  .nav-btn {
    width: 38px;
    height: 38px;
    font-size: 22px;
  }

  .prev-btn {
    left: 10px;
  }

  .next-btn {
    right: 10px;
  }

  .thumb-item {
    width: 44px;
    height: 44px;
  }

  .preview-counter {
    top: 10px;
    right: 10px;
    font-size: 12px;
  }
}

@media screen and (max-width: 480px) {
  .photo-grid {
    gap: 10px;
  }

  .photo-item {
    width: 100%; /* 单列 */
    max-width: 350px;
    aspect-ratio: 4 / 3;
  }

  .thumbnail-bar {
    max-width: 95%;

    .thumb-item {
      width: 40px;
      height: 40px;
    }
  }
}
</style>
