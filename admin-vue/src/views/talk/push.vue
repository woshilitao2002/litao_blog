<template>
  <div class="talk-push-container">
    <el-card class="talk-push-card">
      <template #header>
        <div class="card-header">
          <span>{{ editMode ? t('talk.editTalk') : t('talk.publishTalk') }}</span>
        </div>
      </template>

      <div class="push-form">
        <el-input
          v-model="talkForm.content"
          type="textarea"
          :rows="5"
          :placeholder="t('talk.inputContent')"
          maxlength="255"
          show-word-limit
        />

        <div class="photo-upload-section">
          <div class="section-title">{{ t('talk.addImage') }}</div>
          <div class="upload-container">
            <el-upload
              ref="uploadRef"
              v-model:file-list="fileList"
              class="upload-demo"
              :http-request="customUpload"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :limit="9"
              :on-exceed="handleExceed"
              :before-upload="handleBeforeUpload"
              :auto-upload="false"
              list-type="picture-card"
            >
              <el-icon><Plus /></el-icon>
              <template #file="{ file }">
                <div>
                  <img
                    :src="
                      file.url ||
                      getImageUrl(file.response) ||
                      URL.createObjectURL(file.raw)
                    "
                    class="el-upload-list__item-thumbnail"
                  />
                  <div
                    v-if="
                      uploadProgress[file.uid] && uploadProgress[file.uid] < 100
                    "
                    class="upload-progress"
                  >
                    <el-progress
                      :percentage="uploadProgress[file.uid]"
                      :stroke-width="2"
                      status="primary"
                    />
                  </div>
                  <el-icon class="el-icon--delete" @click="handleRemove(file)"
                    ><Delete
                  /></el-icon>
                </div>
              </template>
            </el-upload>

            <div class="uploaded-photos">
              <div
                v-for="(url, index) in talkForm.photoUrls"
                :key="index"
                class="uploaded-photo-item"
              >
                <el-image :src="getImageUrl(url)" class="preview-image" />
                <el-button
                  type="danger"
                  size="small"
                  class="delete-btn"
                  @click.stop="handleRemovePhoto(index)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="status-section">
          <div class="section-title">{{ t('talk.publishSettings') }}</div>
          <el-radio-group v-model="talkForm.status">
            <el-radio :label="1">{{ t('talk.public') }}</el-radio>
            <el-radio :label="2">{{ t('talk.private') }}</el-radio>
          </el-radio-group>
        </div>

        <div class="button-group">
          <el-button
            type="primary"
            @click="handlePublish"
            :loading="publishing || isUploading"
          >
            {{ publishing ? t('talk.publishing') : t('talk.publishTalk') }}
          </el-button>
          <el-button @click="handleCancel">{{ t('btn.cancel') }}</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.talk-push-container {
  padding: 20px;
}

.talk-push-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.push-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.photo-upload-section {
  margin-top: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 10px;
}

.upload-container {
  position: relative;
}

.upload-progress {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 2px;
  background: rgba(0, 0, 0, 0.5);
}

.uploaded-photos {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.uploaded-photo-item {
  position: relative;
  width: 100px;
  height: 100px;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.delete-btn {
  position: absolute;
  top: -10px;
  right: -10px;
  width: 24px;
  height: 24px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-section {
  margin-top: 20px;
}

.button-group {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus, Delete } from "@element-plus/icons-vue";
import { uploadFile } from "@/api/upload";
import { publishTalk, updateTalk, getTalkDetail } from "@/api/talk";
import { useRouter, useRoute } from "vue-router";
import { useI18n } from "vue-i18n";

const { t } = useI18n();

const { proxy } = getCurrentInstance();

const getImageUrl = (path) => {
  if (!path) return "";
  return proxy.getMinioResourceUrl(path);
};

const router = useRouter();
const route = useRoute();
const publishing = ref(false);
const uploadProgress = ref({});
const isUploading = ref(false);
const uploadFailures = ref([]);
const uploadRef = ref(null);
const fileList = ref([]);
const editMode = ref(false);
const talkId = ref(null);
const talkForm = reactive({
  content: "",
  photoUrls: [],
  status: 1,
});

const handleBeforeUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 < 10;
  if (!isLt10M) {
    ElMessage.error(t('talk.uploadSizeLimit'));
    return false;
  }

  const isImage = /^image\/(jpeg|jpg|png|gif|webp)$/.test(file.type);
  if (!isImage) {
    ElMessage.error(t('talk.uploadFormatError'));
    return false;
  }

  return true;
};

const customUpload = (options) => {
  const { file, onProgress, onSuccess, onError } = options;

  uploadProgress.value[file.uid] = 0;

  const formData = new FormData();
  formData.append("file", file.raw);

  uploadFile(formData, {
    onProgress: (progressEvent) => {
      const percent = Math.floor(
        (progressEvent.loaded / progressEvent.total) * 100
      );
      uploadProgress.value[file.uid] = percent;
      if (onProgress) {
        onProgress({ percent });
      }
    },
  })
    .then((res) => {
      delete uploadProgress.value[file.uid];
      if (res && res.data && res.data.filePath) {
        if (!Array.isArray(talkForm.photoUrls)) {
          talkForm.photoUrls = [];
        }
        talkForm.photoUrls.push(res.data.filePath);
        onSuccess(res.data.filePath);
      } else {
        throw new Error(t('talk.uploadNoPath'));
      }
    })
    .catch((err) => {
      delete uploadProgress.value[file.uid];
      uploadFailures.value.push({
        name: file.name,
        error: err.message || t('talk.uploadFailed'),
      });
      onError(err);
    });
};

const loadTalkDetail = async (id) => {
  try {
    const res = await getTalkDetail(id);
    if (res && res.code === 200) {
      const data = res.data;
      talkForm.content = data.content || "";
      talkForm.photoUrls = data.photoUrls || [];
      talkForm.status = data.status || 1;

      if (talkForm.photoUrls && talkForm.photoUrls.length > 0) {
        fileList.value = talkForm.photoUrls.map((url) => ({
          name: t('talk.uploadedImage'),
          url: getImageUrl(url),
          status: "success",
          response: url,
        }));
      }
    } else {
      ElMessage.error(t('talk.getDetailFailed'));
    }
  } catch (err) {
    ElMessage.error(t('talk.getDetailFailed'));
  }
};

onMounted(() => {
  const id = route.query.id;
  if (id) {
    editMode.value = true;
    talkId.value = parseInt(id);
    loadTalkDetail(talkId.value);
  }
});

const handlePublish = async () => {
  if (!talkForm.content.trim()) {
    ElMessage.warning(t('talk.inputContent'));
    return;
  }

  try {
    const pendingFiles = fileList.value.filter(
      (file) => file.status !== "success"
    );

    if (pendingFiles.length > 0) {
      ElMessage.info(t('talk.uploading'));
      uploadFailures.value = [];

      isUploading.value = true;

      const uploadPromises = pendingFiles.map((file) => {
        return new Promise((resolve) => {
          const uploadOptions = {
            file,
            onProgress: () => {},
            onSuccess: () => {
              resolve({ success: true, file });
            },
            onError: (err) => {
              resolve({ success: false, file, error: err });
            },
          };

          customUpload(uploadOptions);
        });
      });

      const uploadResults = await Promise.all(uploadPromises);

      const failedUploads = uploadResults.filter((result) => !result.success);

      if (failedUploads.length > 0) {
        const confirmResult = await ElMessageBox.confirm(
          t('talk.uploadFailedConfirm', { count: failedUploads.length }),
          t('talk.confirmOperation'),
          {
            confirmButtonText: t('talk.continuePublish'),
            cancelButtonText: t('talk.cancelPublish'),
            type: "warning",
          }
        ).catch(() => false);

        if (!confirmResult) {
          isUploading.value = false;
          return;
        }
      }

      isUploading.value = false;
    }

    publishing.value = true;

    const photoUrls = Array.isArray(talkForm.photoUrls)
      ? talkForm.photoUrls
      : [];

    let res;
    if (editMode.value) {
      res = await updateTalk(talkId.value, {
        content: talkForm.content,
        photoUrls,
        status: talkForm.status,
      });
    } else {
      res = await publishTalk({
        content: talkForm.content,
        photoUrls,
        status: talkForm.status,
      });
    }

    if (res && res.code === 200) {
      ElMessage.success(editMode.value ? t('talk.updateSuccess') : t('talk.publishSuccess'));
      handleCancel();
      router.push("/talk/list");
    } else {
      throw new Error(
        res?.message || (editMode.value ? t('talk.updateFailed') : t('talk.publishFailed'))
      );
    }
  } catch (err) {
    ElMessage.error(`${editMode.value ? t('talk.update') : t('talk.publish')}${t('talk.failed')}：${err.message}`);
  } finally {
    publishing.value = false;
  }
};

const handleUploadSuccess = (response, file, fileList) => {
  ElMessage.success(t('talk.fileUploadSuccess', { name: file.name }));
};

const handleUploadError = (err, file, fileList) => {
  ElMessage.error(t('talk.fileUploadError', { name: file.name, error: err.message || t('talk.unknownError') }));
};

const handleExceed = (files, fileList) => {
  ElMessage.warning(t('talk.maxImages'));
};

const handleRemove = (file) => {
  const index = fileList.value.findIndex((item) => item.uid === file.uid);
  if (index > -1) {
    fileList.value.splice(index, 1);
  }

  if (file.status === "success" && file.response) {
    const urlIndex = talkForm.photoUrls.indexOf(file.response);
    if (urlIndex > -1) {
      talkForm.photoUrls.splice(urlIndex, 1);
    }
  }

  delete uploadProgress.value[file.uid];
};

const handleRemovePhoto = (index) => {
  talkForm.photoUrls.splice(index, 1);
};

const handleCancel = () => {
  talkForm.content = "";
  talkForm.photoUrls = [];
  fileList.value = [];
  uploadProgress.value = {};
  uploadFailures.value = [];
};

defineExpose({
  handlePublish,
  handleCancel,
});
</script>