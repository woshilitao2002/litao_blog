<template>
  <div class="site-management">
    <el-row :gutter="24">
      <el-col :xs="24" :sm="12"
        ><el-card>
          <template #header>
            <div class="header">
              <span>{{ t('site.blogInfo') }}</span>
              <div style="display: flex; align-items: center">
                <div v-if="types === 'site'">
                  <el-button @click="edit('')">{{ t('site.cancel') }}</el-button>
                  <el-button type="danger" size="small" @click="submitForm">
                    {{ t('site.save') }}
                  </el-button>
                </div>
                <el-button
                  v-else
                  type="primary"
                  size="small"
                  @click="edit('site')"
                >
                  {{ t('site.edit') }}
                </el-button>
              </div>
            </div>
          </template>
          <template #default>
            <el-form :model="form" v-permission="'site:manage'">

              <el-form-item style="height: 195px;">
                <div class="blog_avatar" :style="{
                  backgroundImage: form.avatarBg ? `url(${form.avatarBg})` : 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                  backgroundSize: 'cover',
                  backgroundPosition: 'center',
                  width: '292px',
                  height: '160px',
                  position: 'relative',
                  borderRadius: '15px',
                  overflow: 'visible'
                }">
                  <!-- 博客头像 -->
                  <div class="avatar-circle" :style="{
                    backgroundImage: form.blogAvatar ? `url(${form.blogAvatar})` : 'none',
                    backgroundColor: !form.blogAvatar ? 'rgba(255,255,255,0.9)' : 'transparent'
                  }">
                    <el-upload
                      v-if="types === 'site'"
                      class="avatar-uploader blog-avatar-upload"
                      action="#"
                      :show-file-list="false"
                      :before-upload="beforeBlogAvatarUpload"
                      :http-request="uploadBlogAvatar"
                    >
                      <el-icon v-if="!form.blogAvatar" class="avatar-icon"><Plus /></el-icon>
                      <div v-if="!form.blogAvatar" class="upload-hint">{{ t('site.uploadAvatar') }}</div>
                    </el-upload>
                  </div>

                  <!-- 博客背景上传按钮 -->
                  <el-upload
                    v-if="types === 'site'"
                    class="bg-upload"
                    action="#"
                    :show-file-list="false"
                    :before-upload="beforeAvatarBgUpload"
                    :http-request="uploadAvatarBg"
                  >
                    <el-button size="small" type="primary" icon="Picture" circle />
                  </el-upload>
                </div>
              </el-form-item>
              <el-form-item :label="t('site.blogName')" prop="blogName">
                <el-input
                  v-if="types === 'site'"
                  v-model="form.blogName"
                  :placeholder="t('site.inputBlogName')"
                ></el-input>
                <div v-else>{{ form.blogName || t('site.notSet') }}</div>
              </el-form-item>
              <el-form-item :label="t('site.personalTagline')">
                <el-input
                  v-if="types === 'site'"
                  v-model="form.personalTagline"
                  :placeholder="t('site.inputPersonalTagline')"
                ></el-input>
                <div v-else>{{ form.personalTagline || t('site.notSet') }}</div>
              </el-form-item>
              <el-form-item :label="t('site.giteeUrl')">
                <el-input
                  v-if="types === 'site'"
                  v-model="form.giteeUrl"
                  :placeholder="t('site.inputGiteeUrl')"
                ></el-input>
                <div v-else>{{ form.giteeUrl || t('site.notSet') }}</div>
              </el-form-item>
              <el-form-item :label="t('site.bilibiliUrl')">
                <el-input
                  v-if="types === 'site'"
                  v-model="form.bilibiliUrl"
                  :placeholder="t('site.inputBilibiliUrl')"
                ></el-input>
                <div v-else>{{ form.bilibiliUrl || t('site.notSet') }}</div>
              </el-form-item>
              <el-form-item :label="t('site.githubUrl')">
                <el-input
                  v-if="types === 'site'"
                  v-model="form.githubUrl"
                  :placeholder="t('site.inputGithubUrl')"
                ></el-input>
                <div v-else>{{ form.githubUrl || t('site.notSet') }}</div>
              </el-form-item>
            </el-form>
          </template>
        </el-card></el-col
      >
      <el-col :xs="24" :sm="12"
        ><el-card>
          <el-form :model="form" v-permission="'site:manage'">
            <el-form-item :label="t('site.qq')">
              <div class="contact-uploader" :style="{
                backgroundImage: form.qq ? `url(${form.qq})` : 'none',
                backgroundColor: !form.qq ? '#f5f7fa' : 'transparent'
              }">
                <el-upload
                  v-if="types === 'site'"
                  class="qq-upload"
                  action="#"
                  :show-file-list="false"
                  :before-upload="beforeQqUpload"
                  :http-request="uploadQq"
                >
                  <el-button size="small" type="primary" icon="Picture" circle />
                </el-upload>
                <div v-if="!form.qq" class="no-image-hint">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <span>{{ t('site.uploadQq') }}</span>
                </div>
              </div>
            </el-form-item>
            <el-form-item :label="t('site.wechat')">
              <div class="contact-uploader" :style="{
                backgroundImage: form.wechat ? `url(${form.wechat})` : 'none',
                backgroundColor: !form.wechat ? '#f5f7fa' : 'transparent'
              }">
                <el-upload
                  v-if="types === 'site'"
                  class="wechat-upload"
                  action="#"
                  :show-file-list="false"
                  :before-upload="beforeWechatUpload"
                  :http-request="uploadWechat"
                >
                  <el-button size="small" type="primary" icon="Picture" circle />
                </el-upload>
                <div v-if="!form.wechat" class="no-image-hint">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <span>{{ t('site.uploadWechat') }}</span>
                </div>
              </div>
            </el-form-item>
            <el-form-item :label="t('site.groupChat')">
              <el-input
                v-if="types === 'site'"
                v-model="form.groupChat"
                :placeholder="t('site.inputGroupChat')"
              ></el-input>
              <div v-else>{{ form.groupChat || t('site.notSet') }}</div>
            </el-form-item>
            <el-form-item :label="t('site.blogAccount')">
              <el-input
                v-if="types === 'site'"
                v-model="form.blogAccount"
                type="textarea"
                :rows="4"
                :maxlength="255"
                show-word-limit
                :placeholder="t('site.inputBlogAccount')"
              ></el-input>
              <div v-else>{{ form.blogAccount || t('site.notSet') }}</div>
            </el-form-item>
          </el-form>
        </el-card></el-col
      >
    </el-row>
  </div>
</template>

<script setup>
import { Plus } from "@element-plus/icons-vue";
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { getBlogSiteInfo, updateBlogSiteInfo } from "@/api/blogSite";
import { uploadFile } from "@/api/upload";
import { getMinioResourceUrl } from "@/utils/resourceUtils";
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const form = ref({
  id: null,
  blogName: "",
  personalTagline: "",
  giteeUrl: "",
  bilibiliUrl: "",
  githubUrl: "",
  qq: "",
  wechat: "",
  groupChat: "",
  blogAccount: "",
  blogAvatar: "",
  avatarBg: "",
});

const types = ref("");

// 获取博客信息
const getBlogSite = async () => {
  try {
    const res = await getBlogSiteInfo();
    if (res.data) {
      form.value = { ...form.value, ...res.data };
      // 如果图片路径是相对路径，拼接完整地址
      if (form.value.blogAvatar && !form.value.blogAvatar.startsWith('http')) {
        form.value.blogAvatar = getMinioResourceUrl(form.value.blogAvatar);
      }
      if (form.value.avatarBg && !form.value.avatarBg.startsWith('http')) {
        form.value.avatarBg = getMinioResourceUrl(form.value.avatarBg);
      }
      if (form.value.qq && !form.value.qq.startsWith('http')) {
        form.value.qq = getMinioResourceUrl(form.value.qq);
      }
      if (form.value.wechat && !form.value.wechat.startsWith('http')) {
        form.value.wechat = getMinioResourceUrl(form.value.wechat);
      }
    }
  } catch (error) {
  }
};

const edit = (type) => {
  types.value = type;
};

// 提交表单
const submitForm = async () => {
  try {
    // 提交时去除MinIO地址前缀，只保存相对路径
    const submitData = { ...form.value };
    const minioUrl = import.meta.env.VITE_MINIO_URL;
    if (submitData.blogAvatar && submitData.blogAvatar.startsWith(minioUrl)) {
      submitData.blogAvatar = submitData.blogAvatar.replace(minioUrl, '');
    }
    if (submitData.avatarBg && submitData.avatarBg.startsWith(minioUrl)) {
      submitData.avatarBg = submitData.avatarBg.replace(minioUrl, '');
    }
    if (submitData.qq && submitData.qq.startsWith(minioUrl)) {
      submitData.qq = submitData.qq.replace(minioUrl, '');
    }
    if (submitData.wechat && submitData.wechat.startsWith(minioUrl)) {
      submitData.wechat = submitData.wechat.replace(minioUrl, '');
    }

    await updateBlogSiteInfo(submitData);
    ElMessage.success(t('site.saveSuccess'));
    types.value = "";
  } catch (error) {
    ElMessage.error(t('site.saveFailed'));
  }
};

// 博客头像上传验证
const beforeBlogAvatarUpload = (file) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isJpgOrPng) {
    ElMessage.error(t('site.uploadFormatError'));
    return false;
  }
  if (!isLt2M) {
    ElMessage.error(t('site.avatarSizeError'));
    return false;
  }
  return true;
};

// 上传博客头像
const uploadBlogAvatar = async (options) => {
  const { file } = options;
  try {
    const formData = new FormData();
    formData.append('file', file);
    const res = await uploadFile(formData);
    if (res && (res.data || res.filePath)) {
      // 根据后端返回格式，可能返回 filePath 或 data.filePath
      const filePath = res.data?.filePath || res.filePath || res.data;
      // 拼接完整的MinIO地址
      form.value.blogAvatar = filePath.startsWith('http') ? filePath : getMinioResourceUrl(filePath);
      ElMessage.success(t('site.avatarUploadSuccess'));
    }
  } catch (error) {
    ElMessage.error(t('site.saveFailed'));
  }
};

// 博客背景上传验证
const beforeAvatarBgUpload = (file) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt5M = file.size / 1024 / 1024 < 5;

  if (!isJpgOrPng) {
    ElMessage.error(t('site.uploadFormatError'));
    return false;
  }
  if (!isLt5M) {
    ElMessage.error(t('site.bgSizeError'));
    return false;
  }
  return true;
};

// 上传博客背景
const uploadAvatarBg = async (options) => {
  const { file } = options;
  try {
    const formData = new FormData();
    formData.append('file', file);
    const res = await uploadFile(formData);
    if (res && (res.data || res.filePath)) {
      // 根据后端返回格式，可能返回 filePath 或 data.filePath
      const filePath = res.data?.filePath || res.filePath || res.data;
      // 拼接完整的MinIO地址
      form.value.avatarBg = filePath.startsWith('http') ? filePath : getMinioResourceUrl(filePath);
      ElMessage.success(t('site.bgUploadSuccess'));
    }
  } catch (error) {
    ElMessage.error(t('site.saveFailed'));
  }
};

// 企鹅号图片上传验证
const beforeQqUpload = (file) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isJpgOrPng) {
    ElMessage.error(t('site.uploadFormatError'));
    return false;
  }
  if (!isLt2M) {
    ElMessage.error(t('site.avatarSizeError'));
    return false;
  }
  return true;
};

// 上传企鹅号图片
const uploadQq = async (options) => {
  const { file } = options;
  try {
    const formData = new FormData();
    formData.append('file', file);
    const res = await uploadFile(formData);
    if (res && (res.data || res.filePath)) {
      const filePath = res.data?.filePath || res.filePath || res.data;
      form.value.qq = filePath.startsWith('http') ? filePath : getMinioResourceUrl(filePath);
      ElMessage.success(t('site.qqUploadSuccess'));
    }
  } catch (error) {
    ElMessage.error(t('site.saveFailed'));
  }
};

// 微信号图片上传验证
const beforeWechatUpload = (file) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isJpgOrPng) {
    ElMessage.error(t('site.uploadFormatError'));
    return false;
  }
  if (!isLt2M) {
    ElMessage.error(t('site.avatarSizeError'));
    return false;
  }
  return true;
};

// 上传微信号图片
const uploadWechat = async (options) => {
  const { file } = options;
  try {
    const formData = new FormData();
    formData.append('file', file);
    const res = await uploadFile(formData);
    if (res && (res.data || res.filePath)) {
      const filePath = res.data?.filePath || res.filePath || res.data;
      form.value.wechat = filePath.startsWith('http') ? filePath : getMinioResourceUrl(filePath);
      ElMessage.success(t('site.wechatUploadSuccess'));
    }
  } catch (error) {
    ElMessage.error(t('site.saveFailed'));
  }
};

// 组件挂载时获取数据
onMounted(() => {
  getBlogSite();
});
</script>

<style scoped lang="scss">
.el-col-24,
.el-col-24.is-guttered {
  padding: 7px;

}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: 0.2s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}

// 博客头像和背景样式
.blog_avatar {
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;

  .blog-avatar-upload {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;

    :deep(.el-upload) {
      width: 100%;
      height: 100%;
      border: none;
      background: transparent;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }

  .avatar-circle {

    width: 100px;
    height: 100px;
    border-radius: 50%;
    position: absolute;
    bottom: -30px;
    left: 50%;
    transform: translateX(-50%);
    border: 4px solid #fff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
    background-size: cover;
    background-position: center;
    transition: all 0.3s ease;
    display: flex;
    align-items: center;
    justify-content: center;

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.25);
      transform: translateX(-50%) scale(1.05);
    }

    .avatar-icon {
      font-size: 40px;
      color: #409eff;
    }

    .upload-hint {
      position: absolute;
      bottom: -30px;
      left: 50%;
      transform: translateX(-50%);
      font-size: 12px;
      color: #666;
      white-space: nowrap;
      background: rgba(255, 255, 255, 0.9);
      padding: 3px 10px;
      border-radius: 10px;
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
      z-index: 1;
    }
  }

  .bg-upload {
    position: absolute;
    top: 10px;
    right: 10px;

    :deep(.el-button) {
      width: 32px;
      height: 32px;
      padding: 0;
      background: rgba(255, 255, 255, 0.9);
      border: none;
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);

      &:hover {
        background: #fff;
        transform: scale(1.1);
      }
    }
  }

}

.contact-uploader {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border: 2px dashed #dcdfe6;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  overflow: hidden;
  position: relative;
  background-size: cover;
  background-position: center;

  &:hover {
    border-color: #409eff;
    box-shadow: 0 0 12px rgba(64, 158, 255, 0.15);
  }

  .qq-upload,
  .wechat-upload {
    position: absolute;
    top: 10px;
    right: 10px;

    :deep(.el-button) {
      width: 32px;
      height: 32px;
      padding: 0;
      background: rgba(255, 255, 255, 0.9);
      border: none;
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);

      &:hover {
        background: #fff;
        transform: scale(1.1);
      }
    }
  }

  .no-image-hint {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;

    .upload-icon {
      font-size: 40px;
      color: #409eff;
      margin-bottom: 8px;
    }

    span {
      font-size: 12px;
      color: #666;
      max-width: 80px;
      line-height: 1.2;
    }
  }
}

</style>