<template>
<div class="profile-card">
  <!-- 顶部信息展示区 -->
  <div class="profile-header">
    <div class="avatar-col">
      <el-upload
        class="avatar-uploader"
        action="#"
        :auto-upload="false"
        :show-file-list="false"
        :on-change="handleAvatarChange"
      >
        <img v-if="imageUrl" :src="imageUrl" class="avatar" />
        <div v-else class="avatar-empty">
          <el-icon :size="28"><Plus /></el-icon>
        </div>
      </el-upload>
    </div>

    <div class="info-col">
      <h3 class="username">{{ form.username || t('profile.untitled') }}</h3>
      <p class="meta">
        <span v-if="form.phone">{{ form.phone }}</span>
        <span v-else class="text-muted">{{ t('profile.noPhone') }}</span>
        <span class="divider">|</span>
        <span v-if="form.email">{{ form.email }}</span>
        <span v-else class="text-muted">{{ t('profile.noEmail') }}</span>
      </p>
      <el-tag v-if="form.sex !== '' && form.sex !== '2'" size="small" type="info">
        {{ form.sex === '1' ? t('profile.male') : t('profile.female') }}
      </el-tag>
    </div>
  </div>

  <!-- 分割线 -->
  <el-divider />

  <!-- 编辑表单 -->
  <div class="profile-form">
    <h4 class="section-title">{{ t('profile.editProfile') }}</h4>
    <el-form :model="form" label-position="top">
      <div class="form-grid">
        <el-form-item :label="t('profile.username')">
          <el-input v-model="form.username" :placeholder="t('profile.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="t('profile.gender')">
          <el-select v-model="form.sex" :placeholder="t('profile.pleaseSelect')" style="width:100%">
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('profile.phone')">
          <el-input v-model="form.phone" :placeholder="t('profile.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="t('profile.email')">
          <el-input v-model="form.email" :placeholder="t('profile.pleaseInput')" />
        </el-form-item>
      </div>
      <div class="form-footer">
        <el-button type="primary" @click="onSubmit">{{ t('btn.save') }}</el-button>
      </div>
    </el-form>
  </div>
</div>

<!-- 上传进度弹窗 -->
<teleport to="body">
  <transition name="fade">
    <div v-if="uploadProgress > 0" class="upload-modal">
      <div class="upload-modal-content">
        <el-progress type="circle" :percentage="uploadProgress" :width="80" />
        <p class="upload-text">{{ t('profile.uploading') }}</p>
      </div>
    </div>
  </transition>
</teleport>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { ref, onMounted, watch, getCurrentInstance } from 'vue'
import { userInfoUpdate } from '@/api/user'
import userStore from "@/store/userStore"
import { getMinioUrl } from '@/utils/resourceUtils'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const store = userStore()
const { proxy } = getCurrentInstance()
const minioUrl = getMinioUrl()
const imageUrl = ref('')
const uploadProgress = ref(0)
const form = ref({
  id: '', username: '', phone: '', sex: '', email: '', file: null
})

const options = [
  { value: '0', label: t('profile.female') },
  { value: '1', label: t('profile.male') },
  { value: '2', label: t('profile.secret') }
]

const beforeAvatarUpload = (rawFile) => {
  const type = ["image/jpeg", "image/jpg", "image/png", "image/svg"]
  if (!type.includes(rawFile.type)) {
    ElMessage.error(t('profile.imageFormat'))
    return false
  }
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error(t('profile.imageSize'))
    return false
  }
  return true
}

const handleAvatarChange = (file) => {
  if (beforeAvatarUpload(file.raw)) {
    imageUrl.value = URL.createObjectURL(file.raw)
    form.value.file = file.raw
  }
}

const props = defineProps({
  userInfos: { type: Object, default: () => ({}) }
})

const onSubmit = () => {
  uploadProgress.value = 0
  userInfoUpdate(form.value, (e) => {
    if (e.total) uploadProgress.value = Math.round((e.loaded * 100) / e.total)
  }).then(res => {
    uploadProgress.value = 100
    store.getInfos()
    proxy.msgSuccess(res.msg)
    setTimeout(() => { uploadProgress.value = 0 }, 1000)
  })
}

watch(() => props.userInfos, (val) => {
  if (val) {
    form.value = { ...val, file: null }
    imageUrl.value = val.avatar || ''
  }
}, { immediate: true })

onMounted(() => {
  if (props.userInfos) {
    form.value = { ...props.userInfos, file: null }
    imageUrl.value = minioUrl + props.userInfos.avatar || ''
  }
})
</script>

<style lang="scss" scoped>
.profile-card {
  padding: 4px;
}

.profile-header {
  display: flex;
  gap: 24px;
  align-items: center;
}

.avatar-col {
  flex-shrink: 0;
}

.avatar-uploader :deep(.el-upload) {
  border: 2px dashed #dcdfe6;
  border-radius: 50%;
  width: 88px;
  height: 88px;
  overflow: hidden;
  cursor: pointer;
  transition: border-color .2s;

  &:hover { border-color: #409eff; }
}

.avatar {
  width: 88px;
  height: 88px;
  object-fit: cover;
}

.avatar-empty {
  width: 88px;
  height: 88px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
}

.info-col {
  min-width: 0;

  .username {
    margin: 0 0 8px;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
  }

  .meta {
    margin: 0 0 10px;
    font-size: 13px;
    color: #606266;

    .divider { margin: 0 8px; color: #dcdfe6; }
    .text-muted { color: #c0c4cc; }
  }
}

.el-divider {
  margin: 20px 0;
}

.section-title {
  margin: 0 0 18px;
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.form-footer {
  margin-top: 12px;
  padding-top: 16px;
  text-align: right;
  border-top: 1px solid #f0f0f0;
}

// 弹窗进度条
.upload-modal {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.upload-modal-content {
  background: #fff;
  padding: 32px 40px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);

  .upload-text {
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
