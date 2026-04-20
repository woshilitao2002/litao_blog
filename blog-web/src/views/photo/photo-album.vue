<template>
  <HeaderHome />
  <div class="photo-album-container">
    <!-- 标题区域 -->
    <div class="page-header">
      <h2 class="page-title">
        <i class="iconfont icon-xiangce"></i> 我的相册
      </h2>
      <p class="page-desc">记录生活中的美好瞬间</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="album-loading">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 相册列表 -->
    <div v-else-if="albums.length > 0" class="album-grid">
      <div
        v-for="album in albums"
        :key="album.id"
        class="album-item"
        @click="goToPhotos(album)"
      >
        <!-- 封面图 -->
        <div class="album-cover">
          <img
            v-img-lazy="getCoverUrl(album)"
            :alt="album.name"
            loading="lazy"
          />
          <!-- 遮罩层 -->
          <div class="album-overlay">
            <span class="photo-count">
              <i class="iconfont icon-tupian"></i> {{ album.photoCount || album.count || 0 }} 张
            </span>
          </div>
          <!-- 悬停操作 -->
          <div class="album-actions">
            <i class="iconfont icon-yulan"></i>
          </div>
        </div>

        <!-- 相册信息 -->
        <div class="album-info">
          <h3 class="album-name">{{ album.name }}</h3>
          <p class="album-desc" v-if="album.description || album.remark">
            {{ album.description || album.remark }}
          </p>
          <div class="album-meta">
            <span class="meta-time" v-if="album.createTime || album.date">
              <i class="iconfont icon-shijian1"></i>
              {{ formatTime(album.createTime || album.date) }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <i class="iconfont icon-xiangce"></i>
      <p>暂无相册</p>
      <span>快去上传照片，记录美好时光吧~</span>
    </div>
  </div>
</template>

<script setup>
import HeaderHome from '@/components/HeaderHome/index.vue';
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getAlbumList } from '../../api/albumApi';

const router = useRouter();

// 数据状态
const albums = ref([]);
const loading = ref(false);

// 获取封面URL
const getCoverUrl = (album) => {
  const cover = album.cover || album.coverImgUrl;
  if (!cover) return 'https://via.placeholder.com/400x300/909399/fff?text=No+Image';

  // 如果是完整URL直接返回
  if (cover.startsWith('http')) return cover;

  // 否则拼接MinIO URL
  const minioUrl = import.meta.env.VITE_MINIO_URL || '';
  return `${minioUrl}${cover}`;
};

// 格式化时间
const formatTime = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'short', day: 'numeric' });
};

// 跳转到照片详情页
const goToPhotos = (album) => {
  router.push({
    path: '/photos',
    query: { albumId: album.id, albumName: album.name }
  });
};

// 获取相册列表
const fetchAlbums = async () => {
  loading.value = true;
  try {
    const res = await getAlbumList();
    
    // 后端返回格式: { code: 200, data: { total, records: [...] }, msg }
    // http封装已解包code层，直接取 data.records
    albums.value = res?.data?.records || [];
    console.log('相册列表:', albums.value);
  } catch (error) {
    console.error('获取相册列表失败:', error);
    // 如果接口失败，使用空数据（不显示错误）
    albums.value = [];
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchAlbums();
});
</script>

<style scoped lang="scss">
.photo-album-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* ====== 标题区 ====== */
.page-header {
  text-align: center;
  margin-bottom: 40px;

  .page-title {
    font-size: 28px;
    font-weight: 600;
    color: var(--font-color, #333);
    margin: 0 0 10px;

    .iconfont {
      margin-right: 8px;
      color: #409eff;
    }
  }

  .page-desc {
    font-size: 14px;
    color: #999;
    margin: 0;
  }
}

/* ====== 加载状态 ====== */
.album-loading {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
}

/* ====== 相册网格 ====== */
.album-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 25px;
  justify-content: center;
}

/* ====== 相册卡片 ====== */
.album-item {
  width: calc(33.333% - 17px); /* 3列布局 */
  min-width: 280px;
  max-width: 350px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);

  &:hover {
    transform: translateY(-10px);
    box-shadow: 0 15px 30px rgba(0, 0, 0, 0.15);

    .album-cover img {
      transform: scale(1.08);
    }

    .album-overlay {
      opacity: 1;
    }

    .album-actions {
      opacity: 1;
      transform: translateY(0);
    }

    .album-name {
      color: #409eff;
    }
  }
}

/* ====== 封面图 ====== */
.album-cover {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s ease;
  }
}

/* ====== 遮罩层 ====== */
.album-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px;
  background: linear-gradient(
    to top,
    rgba(0, 0, 0, 0.75) 0%,
    rgba(0, 0, 0, 0.3) 50%,
    transparent 100%
  );
  display: flex;
  align-items: flex-end;
  justify-content: flex-start;
  opacity: 1;
  transition: opacity 0.3s ease;

  .photo-count {
    color: #fff;
    font-size: 13px;
    display: flex;
    align-items: center;
    gap: 5px;

    .iconfont {
      font-size: 14px;
    }
  }
}

/* ====== 悬停操作按钮 ====== */
.album-actions {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s ease;

  .iconfont {
    font-size: 24px;
    color: #409eff;
  }
}

/* ====== 相册信息 ====== */
.album-info {
  padding: 18px;
}

.album-name {
  font-size: 17px;
  font-weight: 600;
  color: var(--font-color, #333);
  margin: 0 0 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.3s ease;
}

.album-desc {
  font-size: 13px;
  color: #888;
  line-height: 1.5;
  margin: 0 0 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.album-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #bbb;

  .meta-item,
  .meta-time {
    display: flex;
    align-items: center;
    gap: 4px;

    .iconfont {
      font-size: 13px;
    }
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

/* ====== 响应式设计 ====== */

/* 平板设备 */
@media screen and (max-width: 1024px) {
  .album-item {
    width: calc(50% - 13px); /* 2列 */
  }
}

/* 手机横屏 */
@media screen and (max-width: 768px) {
  .container {
    padding: 16px;
  }

  .page-header {
    margin-bottom: 24px;

    .page-title {
      font-size: 22px;
    }
  }

  .album-grid {
    gap: 16px;
  }

  .album-item {
    width: calc(50% - 8px);
    min-width: auto;
  }

  .album-cover {
    height: 160px;
  }

  .album-info {
    padding: 12px;
  }

  .album-name {
    font-size: 15px;
  }

  .album-desc {
    display: none;
  }
}

/* 小屏手机 */
@media screen and (max-width: 480px) {
  .album-item {
    width: 100%; /* 单列 */
    max-width: 380px;
  }

  .album-cover {
    height: 200px;
  }

  .album-desc {
    display: block;
  }
}
</style>