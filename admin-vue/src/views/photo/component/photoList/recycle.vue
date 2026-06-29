<template>
  <!-- 回收站照片列表 -->
  <div class="photo-grid">
    <el-skeleton v-if="loading" :rows="12" animated>
      <template #template>
        <el-skeleton-item variant="image" style="width: 100%; height: 150px;" />
      </template>
    </el-skeleton>

    <div
      v-for="photo in trashList"
      :key="photo.id"
      class="photo-item"
      style="width:100px;height:100px"
      @click="handlePhotoClick(photo)"
    >
      <!-- 复选框 -->
      <div v-if="isEdit" class="checkbox-wrapper">
        <el-checkbox v-model="selectedPhotos" :label="photo.id" size="large" :disabled="deleting" />
      </div>

      <!-- 照片 -->
      <div class="photo-wrapper">
        <el-image :src="minioUrl + photo.url" fit="cover" lazy class="photo-image trash">
          <template #placeholder><ImagePlaceholder class="photo-ph" /></template>
          <template #error><ImageError class="photo-ph" /></template>
        </el-image>
        <div class="photo-overlay">
          <el-icon class="preview-icon"><ZoomIn /></el-icon>
        </div>
      </div>

      <!-- 删除时间 -->
      <div class="delete-time">{{ formatDeleteTime(photo.deleteTime) }}</div>
    </div>
  </div>

  <!-- 空状态 -->
  <el-empty
    v-if="trashList.length === 0 && !loading"
    description="回收站为空"
    style="margin: 50px 0"
  />

  <!-- 分页 -->
  <div class="pagination-container">
    <div class="total-info">共{{ total }}条</div>
    <el-pagination
      v-model:current-page="localCurrentPage"
      v-model:page-size="localPageSize"
      :page-sizes="[10, 20, 30, 40]"
      layout="sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';

import ImagePlaceholder from '@/assets/svg/image-placeholder.svg';
import ImageError from '@/assets/svg/image-error.svg';

// Props
const props = defineProps({
  trashList: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  isEdit: {
    type: Boolean,
    default: false
  },
  deleting: {
    type: Boolean,
    default: false
  },
  total: {
    type: Number,
    default: 0
  },
  pageSize: {
    type: Number,
    default: 40
  },
  currentPage: {
    type: Number,
    default: 1
  },
  minioUrl: {
    type: String,
    required: true
  }
});

// Emits
const emit = defineEmits([
  'photo-click',
  'size-change',
  'current-change'
]);

// 本地状态
const selectedPhotos = ref([]);
const localCurrentPage = computed({
  get: () => props.currentPage,
  set: (value) => handleCurrentChange(value)
});
const localPageSize = computed({
  get: () => props.pageSize,
  set: (value) => handleSizeChange(value)
});

// 处理照片点击预览
const handlePhotoClick = (photo) => {
  if (!props.isEdit) {
    emit('photo-click', photo);
  }
};

// 处理分页大小变化
const handleSizeChange = (size) => {
  emit('size-change', size);
};

// 处理当前页变化
const handleCurrentChange = (current) => {
  emit('current-change', current);
};

// 格式化删除时间
const formatDeleteTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  const now = new Date();
  const diffMs = now - date;
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));

  if (diffDays === 0) {
    return '今天删除';
  } else if (diffDays === 1) {
    return '昨天删除';
  } else if (diffDays < 7) {
    return `${diffDays}天前删除`;
  } else {
    return date.toLocaleDateString('zh-CN');
  }
};

// 暴露给父组件的方法
defineExpose({
  selectedPhotos
});
</script>

<style scoped>
.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.photo-item {
  position: relative;
  background: #f5f5f5;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.photo-item:hover {
  transform: translateY(-2px);
}

.checkbox-wrapper {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 10;
}

.photo-wrapper {
  position: relative;
  width: 100%;
  padding-top: 100%; /* 1:1 宽高比 */
  overflow: hidden;
}

.photo-image {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  transition: transform .3s ease;
}
.photo-ph {
  width: 100%; height: 100%;
}

.photo-image.trash {
  filter: grayscale(80%);
  opacity: 0.8;
}

.photo-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  color: white;
}

.photo-item:hover .photo-overlay {
  opacity: 1;
}

.preview-icon {
  font-size: 24px;
}

.delete-time {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 12px;
  padding: 4px 8px;
  text-align: center;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.total-info {
  color: #606266;
  font-size: 14px;
}
</style>