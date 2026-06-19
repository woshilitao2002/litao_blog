<template>
  <div class="photo-grid">
    <el-skeleton v-if="loading" :rows="12" animated>
      <template #template>
        <el-skeleton-item variant="image" style="width: 100%; height: 150px;" />
      </template>
    </el-skeleton>

    <div v-for="photo in photoList" :key="photo.id" class="photo-item" @click="handlePhotoClick(photo)">
      <div v-if="isEdit" class="checkbox-wrapper">
        <el-checkbox v-model="selectedPhotos" :label="photo.id" size="large" :disabled="deleting" />
      </div>
      <div class="photo-wrapper">
        <el-image :src="minioUrl + photo.url" fit="cover" lazy class="photo-image">
          <template #placeholder>
            <ImagePlaceholder class="photo-ph" />
          </template>
          <template #error>
            <ImageError class="photo-ph" />
          </template>
        </el-image>
        <div class="photo-overlay">
          <el-icon class="preview-icon"><ZoomIn /></el-icon>
        </div>
      </div>
    </div>
  </div>

  <el-empty v-if="photoList.length === 0 && !loading" description="暂无照片" style="margin: 50px 0" />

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
      background
    />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

import ImagePlaceholder from '@/assets/svg/image-placeholder.svg'
import ImageError from '@/assets/svg/image-error.svg'

const props = defineProps({
  photoList: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  isEdit: { type: Boolean, default: false },
  deleting: { type: Boolean, default: false },
  total: { type: Number, default: 0 },
  pageSize: { type: Number, default: 40 },
  currentPage: { type: Number, default: 1 },
  minioUrl: { type: String, required: true }
})

const emit = defineEmits(['photo-click', 'size-change', 'current-change'])
const selectedPhotos = ref([])
const localCurrentPage = computed({ get: () => props.currentPage, set: (v) => handleCurrentChange(v) })
const localPageSize = computed({ get: () => props.pageSize, set: (v) => handleSizeChange(v) })
const handlePhotoClick = (photo) => { if (!props.isEdit) emit('photo-click', photo) }
const handleSizeChange = (size) => emit('size-change', size)
const handleCurrentChange = (current) => emit('current-change', current)
defineExpose({ selectedPhotos })
</script>

<style scoped>
.photo-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(100px, 1fr)); gap: 16px; margin-bottom: 20px }
.photo-item { position: relative; background: #f5f5f5; border-radius: 8px; overflow: hidden; cursor: pointer; transition: transform .2s }
.photo-item:hover { transform: translateY(-2px) }
.checkbox-wrapper { position: absolute; top: 8px; left: 8px; z-index: 10 }
.photo-wrapper { position: relative; width: 100%; padding-top: 100%; overflow: hidden }
.photo-image { position: absolute; top: 0; left: 0; width: 100%; height: 100% }
.photo-ph { width: 100%; height: 100% }
.photo-overlay { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,.3); display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity .3s; color: #fff }
.photo-item:hover .photo-overlay { opacity: 1 }
.preview-icon { font-size: 24px }
.pagination-container { display: flex; justify-content: space-between; align-items: center; margin-top: 20px; padding-top: 20px; border-top: 1px solid #ebeef5 }
.total-info { color: #606266; font-size: 14px }
</style>
