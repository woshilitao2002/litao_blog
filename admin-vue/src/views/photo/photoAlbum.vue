<template>
  <div class="photo-album-container">
    <el-card class="content-card">
      <!-- 操作区域 -->
      <div class="action-bar">
      <div class="action-left">
        <el-button type="primary" @click="handleAddAlbum" :icon="Plus">{{ t('photo.createAlbum') }}</el-button>
      </div>
      <div class="action-right">
        <el-input
          v-model="searchKeyword"
          :placeholder="t('photo.searchAlbum')"
          style="width: 200px"
          :prefix-icon="Search"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        />
        <el-button @click="handleSearch" type="primary" style="margin-left: 10px">{{ t('btn.search') }}</el-button>
      </div>
    </div>

      <!-- 相册列表 -->
      <div class="album-list">
        <div 
          v-for="album in albumList" 
          :key="album.id" 
          class="album-item"
          @click="handleViewAlbum(album)"
        >
          <div class="album-cover">
            <img :src="minioUrl+album.cover || defaultCover" :alt="t('photo.albumCover')" />
            <div class="album-cover-overlay">
              <el-icon class="view-icon"><View /></el-icon>
              <span>{{ t('photo.view') }}</span>
            </div>
          </div>
          <div class="album-info">
            <h3 class="album-title">{{ album.name }}</h3>
            <div class="album-meta">
              <span class="photo-count">{{ album.photoCount || 0 }} {{ t('photo.photoCount') }}</span>
              <span class="create-time">{{ formatDate(album.createTime) }}</span>
            </div>
            <p class="album-description">{{ album.description || t('photo.noDescription') }}</p>
            <div class="album-actions">
              <el-button type="primary" size="small" @click.stop="handleEditAlbum(album)">
                <el-icon><Edit /></el-icon>{{ t('btn.edit') }}
              </el-button>
              <el-button type="danger" size="small" @click.stop="handleDeleteAlbum(album)">
                <el-icon><Delete /></el-icon>{{ t('btn.delete') }}
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- 空状态 -->
        <el-empty 
          v-if="albumList.length === 0 && !loading" 
          :description="t('photo.noAlbum')"
          style="margin: 50px 0"
        />
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 40]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        />
      </div>
    </el-card>

    <!-- 添加/编辑相册对话框 -->
    <Dialog v-model:dialogVisible="dialogVisible" :title="isEdit ? t('photo.editAlbum') : t('photo.createAlbum')" width="500px">
      <template #content>
        <el-form :model="albumForm" :rules="albumRules" ref="albumFormRef" label-width="80px">
          <el-form-item :label="t('photo.albumName')" prop="name">
            <el-input v-model="albumForm.name" :placeholder="t('photo.inputAlbumName')" />
          </el-form-item>
          <el-form-item :label="t('photo.albumDescription')" prop="description">
            <el-input
              v-model="albumForm.description"
              type="textarea"
              :rows="3"
              :placeholder="t('photo.albumDescription')"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
          <el-form-item :label="t('photo.albumCover')" prop="cover">
            <el-upload
              class="cover-uploader"
              action="#"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleCoverChange"
              :before-upload="beforeCoverUpload"
            >
              <img v-if="albumForm.coverUrl" :src="albumForm.coverUrl" class="cover" />
              <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">{{ t('photo.supportFormats') }}</div>
          </el-form-item>
          <el-form-item :label="t('photo.visibility')">
            <el-radio-group v-model="albumForm.visibility">
              <el-radio :label="1">{{ t('photo.public') }}</el-radio>
              <el-radio :label="2">{{ t('photo.private') }}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">{{ t('btn.cancel') }}</el-button>
          <el-button type="primary" @click="handleSubmitAlbum" :loading="submitting">
            {{ isEdit ? t('btn.saveChanges') : t('btn.create') }}
          </el-button>
        </div>
      </template>
    </Dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search, View, Edit, Delete } from '@element-plus/icons-vue';
import { getMinioUrl } from '@/utils/resourceUtils';
import { getAlbumList, createAlbum, updateAlbum, deleteAlbum, getAlbumDetail, checkAlbumNameExists } from '@/api/photoAlbum';
import Dialog from '@/components/dialog/Dialog.vue';
import { useI18n } from 'vue-i18n';

const router = useRouter();
const { t } = useI18n();

// 数据状态
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const isEdit = ref(false);
const searchKeyword = ref('');
const minioUrl = getMinioUrl();
// 分页相关
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 相册列表
const albumList = ref([]);
const defaultCover = '/src/assets/default-album-cover.jpg';

// 表单相关
const albumFormRef = ref();
const albumForm = reactive({
  id: '',
  name: '',
  description: '',
  coverUrl: '',
  cover: null,
  visibility: 1 // 1 公开，2 私密
});

// 表单验证规则
const albumRules = {
  name: [
    { required: true, message: t('photo.inputAlbumName'), trigger: 'blur' },
    { min: 2, max: 20, message: t('photo.lengthBetween'), trigger: 'blur' }
  ],
  cover: [
    { 
      validator: (rule, value, callback) => {
        // 编辑模式下，如果没有新的封面文件，则不需要验证
        if (isEdit.value && !value) {
          callback();
          return;
        }
        // 新建模式下，必须上传封面
        if (!isEdit.value && !value) {
          callback(new Error(t('photo.uploadAlbumCover')));
          return;
        }
        callback();
      }, 
      trigger: 'change' 
    }
  ]
};

// 获取相册列表
const fetchAlbumList = async () => {
  loading.value = true;
  try {
    const params = {
      keyword: searchKeyword.value,
      page: currentPage.value,
      size: pageSize.value
    };
    
    const res = await getAlbumList(params);
    
    if (res.code === 200) {
      albumList.value = res.data.records || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.msg || t('prompt.getListFailed'));
    }
  } catch (error) {
    ElMessage.error(t('prompt.getListFailed'));
  } finally {
    loading.value = false;
  }
};

// 获取相册详情
const fetchAlbumDetail = async (id) => {
  try {
    const res = await getAlbumDetail(id);
    
    if (res.code === 200 && res.data) {
      const detail = res.data;
      albumForm.id = detail.id;
      albumForm.name = detail.albumName || detail.name;
      albumForm.description = detail.description;
      albumForm.coverUrl = detail.albumCover || detail.cover ? `${minioUrl}${detail.albumCover || detail.cover}` : '';
      albumForm.visibility = detail.visibility || 1;
      albumForm.cover = null; // 重置文件对象，用户需要重新上传才会更改封面
    } else {
      ElMessage.error(res.msg || t('prompt.getDetailFailed'));
      dialogVisible.value = false;
    }
  } catch (error) {
    ElMessage.error(t('prompt.getDetailFailed'));
    dialogVisible.value = false;
  }
};

// 搜索相册
const handleSearch = () => {
  currentPage.value = 1;
  fetchAlbumList();
};

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  currentPage.value = 1;
  fetchAlbumList();
};

// 当前页变化
const handleCurrentChange = (page) => {
  currentPage.value = page;
  fetchAlbumList();
};

// 查看相册
const handleViewAlbum = (album) => {
  // 跳转到照片列表页，传递相册ID和名称
  router.push({
    path: `/photo/photoList/${album.id}`,
    query: {
      albumName: album.name
    }
  });
};

// 添加相册
const handleAddAlbum = () => {
  isEdit.value = false;
  resetForm();
  dialogVisible.value = true;
};

// 编辑相册
const handleEditAlbum = (album) => {
  isEdit.value = true;
  resetForm();
  dialogVisible.value = true;
  fetchAlbumDetail(album.id);
};

// 删除相册
const handleDeleteAlbum = (album) => {
  ElMessageBox.confirm(
    `${t('photo.deleteConfirm')}"${album.name}"${t('photo.deleteConfirmSuffix')}`,
    t('photo.deleteConfirmTitle'),
    {
      confirmButtonText: t('btn.confirmDelete'),
      cancelButtonText: t('btn.cancel'),
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteAlbum(album.id);
      
      if (res.code === 200) {
        ElMessage.success(t('prompt.deleteSuccess'));
        fetchAlbumList();
      } else {
        ElMessage.error(res.msg || t('prompt.deleteFailed'));
      }
    } catch (error) {
      ElMessage.error(t('prompt.deleteFailed'));
    }
  }).catch(() => {
    // 用户取消删除
  });
};

// 封面上传前检查
const beforeCoverUpload = (rawFile) => {
  const type = ['image/jpeg', 'image/jpg', 'image/png'];
  const isImage = type.includes(rawFile.type);
  const isLt2M = rawFile.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error(t('photo.coverFormatError'));
  }
  if (!isLt2M) {
    ElMessage.error(t('photo.coverSizeError'));
  }
  return isImage && isLt2M;
};

// 封面图片变化
const handleCoverChange = (file) => {
  albumForm.cover = file.raw;
  albumForm.coverUrl = URL.createObjectURL(file.raw);
};

// 提交相册表单
const handleSubmitAlbum = () => {
  albumFormRef.value.validate(async (valid) => {
    if (valid) {
      // 在提交前检查相册名是否已存在
      try {
        const checkRes = await checkAlbumNameExists(albumForm.name, isEdit.value ? albumForm.id : null);
        if (checkRes.code === 200 && checkRes.data) {
          ElMessage.error(t('photo.albumNameExists'));
          // 聚焦到名称输入框
          if (albumFormRef.value) {
            albumFormRef.value.validateField('name');
          }
          return;
        }
      } catch (error) {
        // 检查失败时，让后端来验证
      }
      
      submitting.value = true;
      try {
        const formData = new FormData();
        formData.append('albumName', albumForm.name);
        formData.append('description', albumForm.description);
        formData.append('visibility', albumForm.visibility);
        
        if (albumForm.cover) {
          formData.append('cover', albumForm.cover);
        }
        
        if (isEdit.value) {
          formData.append('id', albumForm.id);
          const res = await updateAlbum(formData);
          if (res.code === 200) {
            ElMessage.success(t('prompt.updateSuccess'));
            dialogVisible.value = false;
            fetchAlbumList();
          } else {
            // 针对相册名已存在的情况，提供更友好的提示
            if (res.msg && (res.msg.includes('相册名称已存在') || res.msg.includes('Album name already exists'))) {
              ElMessage.error(t('photo.albumNameExists'));
              // 聚焦到名称输入框
              if (albumFormRef.value) {
                albumFormRef.value.validateField('name');
              }
            } else {
              ElMessage.error(res.msg || t('prompt.updateFailed'));
            }
            return;
          }
        } else {
          const res = await createAlbum(formData);
          if (res.code === 200) {
            ElMessage.success(t('prompt.createSuccess'));
            dialogVisible.value = false;
            fetchAlbumList();
          } else {
            // 针对相册名已存在的情况，提供更友好的提示
            if (res.msg && (res.msg.includes('相册名称已存在') || res.msg.includes('Album name already exists'))) {
              ElMessage.error(t('photo.albumNameExists'));
              // 聚焦到名称输入框
              if (albumFormRef.value) {
                albumFormRef.value.validateField('name');
              }
            } else {
              ElMessage.error(res.msg || t('prompt.createFailed'));
            }
            return;
          }
        }
      } catch (error) {
        ElMessage.error(isEdit.value ? t('prompt.updateFailed') : t('prompt.createFailed'));
      } finally {
        submitting.value = false;
      }
    }
  });
};

// 重置表单
const resetForm = () => {
  albumForm.id = '';
  albumForm.name = '';
  albumForm.description = '';
  albumForm.coverUrl = '';
  albumForm.cover = null;
  albumForm.visibility = 1;
  if (albumFormRef.value) {
    albumFormRef.value.clearValidate();
  }
};

// 对话框关闭事件
const handleDialogClose = () => {
  resetForm();
};

// 格式化日期
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};

// 初始化
onMounted(() => {
  fetchAlbumList();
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
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .action-right {
    display: flex;
    align-items: center;
  }
}

.album-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.album-item {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--el-border-color-lighter);
  background-color: var(--el-bg-color);
  transition: all 0.3s ease;
  cursor: pointer;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: var(--el-box-shadow);
    
    .album-cover-overlay {
      opacity: 1;
    }
  }
  
  .album-cover {
    position: relative;
    height: 200px;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s ease;
    }
    
    .album-cover-overlay {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background-color: rgba(0, 0, 0, 0.5);
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      color: white;
      opacity: 0;
      transition: opacity 0.3s ease;
      
      .view-icon {
        font-size: 24px;
        margin-bottom: 5px;
      }
    }
  }
  
  .album-info {
    padding: 15px;
    
    .album-title {
      margin: 0 0 10px 0;
      font-size: 18px;
      font-weight: 500;
      color: var(--el-text-color-primary);
    }
    
    .album-meta {
      display: flex;
      justify-content: space-between;
      margin-bottom: 10px;
      font-size: 14px;
      color: var(--el-text-color-secondary);
      
      .photo-count {
        color: var(--el-color-primary);
      }
    }
    
    .album-description {
      margin: 0 0 15px 0;
      font-size: 14px;
      color: var(--el-text-color-regular);
      line-height: 1.5;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
    }
    
    .album-actions {
      display: flex;
      justify-content: space-between;
      
      .el-button {
        flex: 1;
        margin: 0 5px;
      }
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

// 对话框样式
.cover-uploader {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: 0.2s;
    
    &:hover {
      border-color: var(--el-color-primary);
    }
  }
  
  .cover {
    width: 178px;
    height: 178px;
    display: block;
    object-fit: cover;
  }
  
  .cover-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    text-align: center;
    line-height: 178px;
  }
}

.upload-tip {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 5px;
}
</style>