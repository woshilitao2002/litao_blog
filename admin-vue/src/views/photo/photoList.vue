<template>
  <div class="photo-album-container">
    <el-card class="content-card">
      <template #header>
        <div style="display: flex;" class="card-header">
          <div style="flex: 1;"><span>图库名称-{{ albumInfo.albumName }}</span></div>
          <div v-if="!isEdit" style="flex: 0.5;">
            <el-button :icon="Plus" size="small" type="primary" @click="handleUpload" :loading="uploading">新增</el-button>
            <el-button @click="() => { isEdit = true }" :icon="Edit" size="small" type="success">编辑</el-button>
          </div>
          <div v-else style="flex: 0.5;">
            <el-button :icon="Delete" size="small" type="danger" @click="handleBatchDelete" :loading="deleting">批量删除</el-button>
            <el-button @click="() => { isEdit = false }" :icon="Edit" size="small" type="info">取消</el-button>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleTabClick">
        <el-tab-pane label="相册图片" :name="1">
          <!-- 相册图片组件 -->
          <Photo
            ref="photoRef"
            :photo-list="photoList"
            :loading="loading"
            :is-edit="isEdit"
            :deleting="deleting"
            :total="total"
            :page-size="pageSize"
            :current-page="currentPage"
            :minio-url="minioUrl"
            @photo-click="handlePhotoClick"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </el-tab-pane>

        <el-tab-pane label="回收站" :name="2">
          <!-- 回收站组件 -->
          <Recycle
            ref="recycleRef"
            :trash-list="trashList"
            :loading="loading"
            :is-edit="isEdit"
            :deleting="deleting"
            :total="trashTotal"
            :page-size="pageSize"
            :current-page="trashCurrentPage"
            :minio-url="minioUrl"
            @photo-click="handlePhotoClick"
            @size-change="handleTrashSizeChange"
            @current-change="handleTrashCurrentChange"
          />

          <!-- 回收站操作 -->
          <div v-if="trashList.length > 0" class="trash-actions">
            <el-button type="danger" @click="handleEmptyTrash" :loading="deleting">清空回收站</el-button>
            <el-button type="primary" @click="handleBatchRestore" :loading="deleting">恢复所选</el-button>
            <el-button type="warning" @click="handlePermanentDelete" :loading="deleting">彻底删除所选</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传照片"
      width="600px"
      :before-close="handleUploadDialogClose"
      class="upload-dialog"
    >
      <el-upload
        class="upload-demo"
        drag
        :action="'/api/photos/upload'"
        :multiple="true"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :file-list="uploadFileList"
        :auto-upload="false"
        :show-file-list="true"
        :headers="{ 'Content-Type': 'multipart/form-data' }"
        :on-remove="handleRemoveFile"
        :before-upload="beforeUpload"
        :on-progress="handleUploadProgress"
        :on-preview="handleFilePreview"
        :on-change="handleFileChange"
        ref="uploadRef"
        list-type="picture"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          拖放文件到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持jpg、png格式，单个文件不超过5MB
          </div>
        </template>
        <!-- 自定义文件列表模板，添加进度显示 -->
        <template #file="{ file }">
          <div class="custom-file-item">
            <img v-if="file.url || file.preview" :src="file.url || file.preview" class="el-upload-list__item-thumbnail" />
            <div v-else class="el-upload-list__item-thumbnail">
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            </div>
            <div class="el-upload-list__item-content">
              <div class="el-upload-list__item-info">
                <span class="el-upload-list__item-filename">{{ file.name }}</span>
                <el-button size="small" type="info" link @click.stop="handleFilePreview(file)">
                  预览
                </el-button>
                <el-button size="small" type="danger" link @click.stop="handleRemoveFile(file)">
                  删除
                </el-button>
              </div>
              <div v-if="file.status === 'uploading'" class="el-upload-list__item-progress">
                <el-progress :percentage="file.percentage" :stroke-width="2" />
              </div>
              <div v-if="file.status === 'success'" class="el-upload-list__item-status">
                <el-icon class="el-icon-circle-check"><CircleCheckFilled /></el-icon>
              </div>
              <div v-if="file.status === 'error'" class="el-upload-list__item-status">
                <el-icon class="el-icon-circle-close"><CircleCloseFilled /></el-icon>
              </div>
              <div v-if="file.errorMsg" class="el-upload-list__item-error-msg">{{ file.errorMsg }}</div>
            </div>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="info" @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUpload" :loading="uploading">上传</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="照片预览"
      width="800px"
      :before-close="handlePreviewDialogClose"
      :close-on-click-modal="true"
    >
      <div class="preview-container">
        <img :src="minioUrl + previewPhoto.url" :alt="previewPhoto.name || '照片'" class="preview-image" />
        <div v-if="previewPhoto.createTime" class="photo-info">
          <p>上传时间: {{ formatDate(previewPhoto.createTime) }}</p>
          <p v-if="previewPhoto.fileName">文件名: {{ previewPhoto.fileName }}</p>
          <p v-if="previewPhoto.size">文件大小: {{ formatSize(previewPhoto.size) }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 文件预览对话框 -->
    <el-dialog
      v-model="filePreviewDialogVisible"
      title="图片预览"
      width="600px"
      :before-close="handleFilePreviewClose"
    >
      <div class="file-preview-container">
        <img v-if="currentPreviewFile && (currentPreviewFile.url || currentPreviewFile.preview)"
             :src="currentPreviewFile.url || currentPreviewFile.preview"
             class="preview-image"
             alt="预览图片" />
        <div v-if="currentPreviewFile" class="file-info">
          <p>文件名: {{ currentPreviewFile.name }}</p>
          <p v-if="currentPreviewFile.size">文件大小: {{ formatSize(currentPreviewFile.size) }}</p>
          <p v-if="currentPreviewFile.type">文件类型: {{ currentPreviewFile.type }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 上传进度弹窗 -->
    <teleport to="body">
      <transition name="fade">
        <div v-if="uploadProgress > 0" class="upload-progress-modal">
          <div class="upload-progress-content">
            <el-progress type="circle" :percentage="uploadProgress" :width="90" />
            <p class="upload-progress-text">{{ uploadProgress < 100 ? '正在上传...' : '上传完成' }}</p>
          </div>
        </div>
      </transition>
    </teleport>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox, ElDialog } from 'element-plus';
import { Plus, Edit, Delete, UploadFilled, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue';
import { getMinioUrl } from '@/utils/resourceUtils';
import {
  getPhotoList,
  uploadPhotos,
  deletePhoto,
  restorePhoto,
  permanentlyDeletePhoto,
  getTrashList,
  emptyTrash,
  batchDeletePhotos
} from '@/api/photo';

// 导入子组件
import Photo from './component/photoList/photo.vue';
import Recycle from './component/photoList/recycle.vue';

const route = useRoute();
const router = useRouter();
const uploadRef = ref();
const photoRef = ref();
const recycleRef = ref();

// 相册信息
const albumInfo = ref({
  albumId: '',
  albumName: ''
});

// 状态管理
const activeName = ref(1);
const loading = ref(false);
const isEdit = ref(false);
const deleting = ref(false);
const uploading = ref(false);
const uploadProgress = ref(0);
const minioUrl = getMinioUrl();
const uploadDialogVisible = ref(false);
const uploadFileList = ref([]);
const previewDialogVisible = ref(false);
const previewPhoto = ref({});
const filePreviewDialogVisible = ref(false);
const currentPreviewFile = ref(null);

// 分页相关
const currentPage = ref(1);
const pageSize = ref(40); // 与图片中保持一致
const total = ref(0);
const trashCurrentPage = ref(1);
const trashTotal = ref(0);

// 数据列表
const photoList = ref([]);
const trashList = ref([]);

// 获取照片列表
const fetchPhotoList = async () => {
  loading.value = true;
  try {
    const params = {
      albumId: albumInfo.value.albumId,
      page: currentPage.value,
      size: pageSize.value
    };

    const res = await getPhotoList(params);

    if (res.code === 200) {
      photoList.value = res.data.records || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.msg || '获取照片列表失败');
    }
  } catch (error) {
    ElMessage.error('获取照片列表失败');
  } finally {
    loading.value = false;
  }
};

// 获取回收站照片列表
const fetchTrashList = async () => {
  loading.value = true;
  try {
    const params = {
      albumId: albumInfo.value.albumId,
      page: trashCurrentPage.value,
      size: pageSize.value
    };

    const res = await getTrashList(params);

    if (res.code === 200) {
      trashList.value = res.data.records || [];
      trashTotal.value = res.data.total || 0;
    } else {
      ElMessage.error(res.msg || '获取回收站列表失败');
    }
  } catch (error) {
    ElMessage.error('获取回收站列表失败');
  } finally {
    loading.value = false;
  }
};

// 处理标签切换
const handleTabClick = () => {
  // 重置选择状态 (通过refs访问子组件的selectedPhotos)

  // 根据当前标签获取对应数据
  if (activeName.value === 1) {
    fetchPhotoList();
  } else {
    fetchTrashList();
  }
};

// 处理上传
const handleUpload = () => {
  uploadDialogVisible.value = true;
  uploadFileList.value = [];
};

// 文件上传前检查
const beforeUpload = (rawFile) => {
  const type = ['image/jpeg', 'image/jpg', 'image/png'];
  const isImage = type.includes(rawFile.type);
  const isLt5M = rawFile.size / 1024 / 1024 < 5;

  if (!isImage) {
    ElMessage.error('只能上传 JPG 或 PNG 格式的图片!');
    return false;
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!');
    return false;
  }

  // 生成预览URL
  const reader = new FileReader();
  reader.onload = (e) => {
    rawFile.preview = e.target.result;
  };
  reader.readAsDataURL(rawFile);

  return true;
};

// 处理文件移除
const handleRemoveFile = (file, fileList) => {
  uploadFileList.value = fileList;
};

// 处理文件选择变化
const handleFileChange = (file, fileList) => {
  uploadFileList.value = fileList;
};

// 提交上传
const submitUpload = async () => {
  if (uploadFileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件');
    return;
  }

  uploading.value = true;
  let successCount = 0;
  let failCount = 0;
  const failFiles = [];

  try {
    // 创建一个FormData对象
    const formData = new FormData();
    uploadFileList.value.forEach(file => {
      formData.append('files', file.raw);
    });
    formData.append('albumId', albumInfo.value.albumId);

    uploadProgress.value = 0;
    const res = await uploadPhotos(formData, (progressEvent) => {
      if (progressEvent.total) {
        uploadProgress.value = Math.round((progressEvent.loaded * 100) / progressEvent.total);
      }
    });

    if (res.code === 200) {
      uploadProgress.value = 100;
      successCount = uploadFileList.value.length;
      ElMessage.success(`成功上传 ${successCount} 张照片`);
      uploadDialogVisible.value = false;
      fetchPhotoList();
    } else {
      failCount = uploadFileList.value.length;
      failFiles.push(...uploadFileList.value.map(file => file.name));
      ElMessage.error(`${res.msg || '上传失败'}，请重试`);
    }
  } catch (error) {
    failCount = uploadFileList.value.length;
    failFiles.push(...uploadFileList.value.map(file => file.name));
    ElMessage.error(`上传照片时发生错误，请重试`);
  } finally {
    uploading.value = false;
    // 延迟隐藏进度弹窗
    if (uploadProgress.value === 100) {
      setTimeout(() => { uploadProgress.value = 0 }, 1000);
    }

    // 如果有失败的文件，显示详细信息
    if (failCount > 0) {
      ElMessageBox.alert(
        `部分文件上传失败:<br>${failFiles.join('<br>')}`,
        '上传结果',
        {
          dangerouslyUseHTMLString: true,
          type: 'warning'
        }
      );
    }
  }
};

// 处理上传进度
const handleUploadProgress = (event, file, fileList) => {
  // 文件进度会自动更新到file.percentage
};

// 处理文件预览
const handleFilePreview = (file) => {
  if (file.url || file.preview) {
    currentPreviewFile.value = file;
    filePreviewDialogVisible.value = true;
  }
};

// 处理上传成功
const handleUploadSuccess = (response, file) => {
};

// 处理上传失败
const handleUploadError = (error, file) => {
  // 设置错误信息，会在文件列表中显示
  file.errorMsg = error.msg || '上传失败，请重试';
};

// 关闭文件预览对话框
const handleFilePreviewClose = () => {
  filePreviewDialogVisible.value = false;
  currentPreviewFile.value = null;
};

// 关闭上传对话框
const handleUploadDialogClose = () => {
  uploadDialogVisible.value = false;
  uploadFileList.value = [];
};

// 批量删除照片
const handleBatchDelete = async () => {
  const selectedPhotos = photoRef.value?.selectedPhotos || [];
  if (selectedPhotos.length === 0) {
    ElMessage.warning('请选择要删除的照片');
    return;
  }

  ElMessageBox.confirm(
    `确定要删除选中的${selectedPhotos.length}张照片吗？删除后可在回收站找回。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    deleting.value = true;
    try {
      // 使用批量删除API
      const res = await batchDeletePhotos(selectedPhotos);

      if (res.code === 200) {
        ElMessage.success(`成功删除 ${selectedPhotos.length} 张照片`);
        // 重置子组件的选中状态
        if (photoRef.value) {
          photoRef.value.selectedPhotos = [];
        }
        fetchPhotoList();
        fetchTrashList(); // 同时刷新回收站列表，确保删除的照片能在回收站中显示
      } else {
        ElMessage.error(res.msg || '批量删除照片失败');
      }
    } catch (error) {
      ElMessage.error('批量删除照片时发生错误，请重试');
    } finally {
      deleting.value = false;
    }
  }).catch(() => {
    // 用户取消删除
  });
};

// 批量恢复照片
const handleBatchRestore = async () => {
  const selectedTrashPhotos = recycleRef.value?.selectedPhotos || [];
  if (selectedTrashPhotos.length === 0) {
    ElMessage.warning('请选择要恢复的照片');
    return;
  }

  ElMessageBox.confirm(
    `确定要恢复选中的${selectedTrashPhotos.length}张照片吗？`,
    '恢复确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    deleting.value = true;
    try {
      // 逐个恢复照片（可以改为批量接口调用）
      let successCount = 0;
      for (const photoId of selectedTrashPhotos) {
        try {
          const res = await restorePhoto(photoId);
          if (res.code === 200) {
            successCount++;
          }
        } catch (err) {
        }
      }

      ElMessage.success(`成功恢复 ${successCount}/${selectedTrashPhotos.length} 张照片`);
      // 重置子组件的选中状态
      if (recycleRef.value) {
        recycleRef.value.selectedPhotos = [];
      }
      fetchTrashList();
    } catch (error) {
      ElMessage.error('批量恢复照片时发生错误，请重试');
    } finally {
      deleting.value = false;
    }
  }).catch(() => {
    // 用户取消恢复
  });
};

// 彻底删除所选照片
const handlePermanentDelete = async () => {
  const selectedTrashPhotos = recycleRef.value?.selectedPhotos || [];
  if (selectedTrashPhotos.length === 0) {
    ElMessage.warning('请选择要彻底删除的照片');
    return;
  }

  ElMessageBox.confirm(
    `确定要彻底删除选中的${selectedTrashPhotos.length}张照片吗？此操作不可恢复！`,
    '彻底删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    }
  ).then(async () => {
    deleting.value = true;
    try {
      // 逐个彻底删除照片（可以改为批量接口调用）
      let successCount = 0;
      for (const photoId of selectedTrashPhotos) {
        try {
          const res = await permanentlyDeletePhoto(photoId);
          if (res.code === 200) {
            successCount++;
          }
        } catch (err) {
        }
      }

      ElMessage.success(`成功彻底删除 ${successCount}/${selectedTrashPhotos.length} 张照片`);
      // 重置子组件的选中状态
      if (recycleRef.value) {
        recycleRef.value.selectedPhotos = [];
      }
      fetchTrashList();
    } catch (error) {
      ElMessage.error('批量彻底删除照片时发生错误，请重试');
    } finally {
      deleting.value = false;
    }
  }).catch(() => {
    // 用户取消删除
  });
};

// 清空回收站
const handleEmptyTrash = async () => {
  ElMessageBox.confirm(
    '确定要清空回收站吗？此操作不可恢复！',
    '清空回收站确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    }
  ).then(async () => {
    deleting.value = true;
    try {
      const res = await emptyTrash();

      if (res.code === 200) {
        ElMessage.success('回收站清空成功');
        fetchTrashList();
      } else {
        ElMessage.error(res.msg || '清空回收站失败');
      }
    } catch (error) {
      ElMessage.error('清空回收站时发生错误，请重试');
    } finally {
      deleting.value = false;
    }
  }).catch(() => {
    // 用户取消操作
  });
};

// 照片点击事件 - 打开预览
const handlePhotoClick = (photo) => {
  if (!isEdit.value) {
    previewPhoto.value = photo;
    previewDialogVisible.value = true;
  }
};

// 关闭预览对话框
const handlePreviewDialogClose = () => {
  previewDialogVisible.value = false;
  previewPhoto.value = {};
};

// 格式化日期
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
};

// 格式化文件大小
const formatSize = (bytes) => {
  if (!bytes) return '0 B';
  const units = ['B', 'KB', 'MB', 'GB'];
  let size = bytes;
  let unitIndex = 0;

  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024;
    unitIndex++;
  }

  return `${size.toFixed(2)} ${units[unitIndex]}`;
};

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  currentPage.value = 1;
  fetchPhotoList();
};

// 当前页变化
const handleCurrentChange = (page) => {
  currentPage.value = page;
  fetchPhotoList();
};

// 回收站分页大小变化
const handleTrashSizeChange = (size) => {
  pageSize.value = size;
  trashCurrentPage.value = 1;
  fetchTrashList();
};

// 回收站当前页变化
const handleTrashCurrentChange = (page) => {
  trashCurrentPage.value = page;
  fetchTrashList();
};

// 初始化
onMounted(() => {
  albumInfo.value = {
    albumId: route.params.albumId,
    albumName: route.query.albumName,
  };
  // 默认获取照片列表
  fetchPhotoList();
});
</script>

<style lang="scss" scoped>
.photo-album-container {
  padding: 20px;

}

.content-card {
  border-radius: 8px;
  box-shadow: var(--el-box-shadow-lighter);
  background-color: var(--el-bg-color);
  border: 1px solid var(--el-border-color-light);
  max-height: 650px;
  overflow-y: auto;
}

.card-header {
  align-items: center;
}

.el-button {
  margin-left: 10px;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 15px;
  margin: 20px 0;
}

.photo-item {
  position: relative;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f0f0f0;
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }
}

.checkbox-wrapper {
  position: absolute;
  top: 5px;
  left: 5px;
  z-index: 10;
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 2px;
}

.photo-wrapper {
  position: relative;
  padding-top: 100%; /* 1:1 宽高比 */

  .photo-image {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;
  }

  &:hover .photo-image {
    transform: scale(1.05);
  }

  .photo-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.3);
    opacity: 0;
    display: flex;
    justify-content: center;
    align-items: center;
    transition: opacity 0.3s ease;

    .preview-icon {
      font-size: 24px;
      color: white;
    }
  }

  &:hover .photo-overlay {
    opacity: 1;
  }
}

.trash-item {
  opacity: 0.7;

  .trash-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.3);
    display: flex;
    justify-content: center;
    align-items: center;

    .trash-label {
      color: white;
      font-size: 12px;
      background-color: rgba(0, 0, 0, 0.5);
      padding: 2px 8px;
      border-radius: 4px;
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 0 10px;
}

.total-info {
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.trash-actions {
  display: flex;
  justify-content: flex-end;
  margin: 20px 0 10px;

  .el-button {
    margin-left: 10px;
  }
}

// 上传对话框样式
:deep(.el-upload-dragger) {
  width: 100%;
  height: 200px;
}

// 自定义文件列表样式
:deep(.el-upload-list__item) {
  display: flex;
  align-items: center;
  padding: 10px;
  margin-bottom: 10px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 4px;
  background-color: var(--el-fill-color-blank);
}

:deep(.el-upload-list__item-thumbnail) {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--el-bg-color);
  overflow: hidden;
}

:deep(.el-upload-list__item-content) {
  flex: 1;
  margin-left: 12px;
  min-width: 0;
}

:deep(.el-upload-list__item-info) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

:deep(.el-upload-list__item-filename) {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--el-text-color-primary);
}

:deep(.el-upload-list__item-progress) {
  margin-top: 5px;
}

:deep(.el-upload-list__item-status) {
  color: var(--el-text-color-secondary);
}

:deep(.el-upload-list__item-error-msg) {
  color: var(--el-color-danger);
  font-size: 12px;
  margin-top: 4px;
}

// 文件预览对话框样式
.file-preview-container {
  display: flex;
  flex-direction: column;
  align-items: center;

  .preview-image {
    max-width: 100%;
    max-height: 400px;
    border-radius: 4px;
  }

  .file-info {
    margin-top: 20px;
    text-align: left;
    width: 100%;

    p {
      margin: 5px 0;
      color: var(--el-text-color-regular);
    }
  }
}

// 主题相关的按钮样式优化
:root[theme="dark"] {
  // 深色主题下增强按钮对比度
  .el-button--primary {
    --el-button-bg-color: #409eff;
    --el-button-border-color: #409eff;
  }

  .el-button--success {
    --el-button-bg-color: #67c23a;
    --el-button-border-color: #67c23a;
  }

  .el-button--danger {
    --el-button-bg-color: #f56c6c;
    --el-button-border-color: #f56c6c;
  }

  .el-button--warning {
    --el-button-bg-color: #e6a23c;
    --el-button-border-color: #e6a23c;
  }

  .el-button--info {
    --el-button-bg-color: #909399;
    --el-button-border-color: #909399;
    --el-button-text-color: #ffffff;
  }
}

:root:not([theme="dark"]) {
  // 浅色主题下的按钮优化
  .el-button--info {
    --el-button-text-color: #ffffff;
  }
}

// 预览对话框样式
.preview-container {
  display: flex;
  flex-direction: column;
  align-items: center;

  .preview-image {
    max-width: 100%;
    max-height: 500px;
    border-radius: 4px;
  }

  .photo-info {
    margin-top: 20px;
    text-align: left;
    width: 100%;

    p {
      margin: 5px 0;
      color: var(--el-text-color-regular);
    }
  }
}

// 上传进度弹窗
.upload-progress-modal {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

// 上传弹窗内容区滚动
.upload-dialog {
  :deep(.el-dialog__body) {
    max-height: 50vh;
    overflow-y: auto;
    padding: 16px 20px;
  }
}

.upload-progress-content {
  background: #fff;
  padding: 32px 40px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);

  .upload-progress-text {
    margin: 16px 0 0;
    font-size: 14px;
    color: #606266;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>