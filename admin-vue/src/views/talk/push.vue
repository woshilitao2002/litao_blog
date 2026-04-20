<template>
  <div class="talk-push-container">
    <el-card class="talk-push-card">
      <template #header>
        <div class="card-header">
          <span>{{ editMode ? "编辑说说" : "发布说说" }}</span>
        </div>
      </template>

      <div class="push-form">
        <el-input
          v-model="talkForm.content"
          type="textarea"
          :rows="5"
          placeholder="请输入说说内容"
          maxlength="255"
          show-word-limit
        />

        <div class="photo-upload-section">
          <div class="section-title">添加图片</div>
          <div class="upload-container">
            <!-- 上传按钮 -->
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
                  <!-- 显示上传进度 -->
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

            <!-- 已上传图片预览 -->
            <div class="uploaded-photos">
              <div
                v-for="(url, index) in talkForm.photoUrls"
                :key="index"
                class="uploaded-photo-item"
              >
                <el-image :src="getImageUrl(url)" class="preview-image" />
                <el-button
                  type="danger"
                  size="mini"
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
          <div class="section-title">发布设置</div>
          <el-radio-group v-model="talkForm.status">
            <el-radio :label="1">公开</el-radio>
            <el-radio :label="2">私密</el-radio>
          </el-radio-group>
        </div>

        <div class="button-group">
          <el-button
            type="primary"
            @click="handlePublish"
            :loading="publishing || isUploading"
          >
            {{ publishing ? "发布中..." : "发布说说" }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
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

/* 上传进度样式 */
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
import { publishTalk, updateTalk, getTalkDetail } from "@/api/talk"; // 导入说说相关接口
import { useRouter, useRoute } from "vue-router";

// 获取全局属性
const { proxy } = getCurrentInstance();

// 获取完整的MinIO资源URL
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
  status: 1, // 1公开，2私密
});

// 文件上传前处理
const handleBeforeUpload = (file) => {
  // 检查文件大小
  const isLt10M = file.size / 1024 / 1024 < 10;
  if (!isLt10M) {
    ElMessage.error("上传图片大小不能超过10MB");
    return false;
  }

  // 检查文件类型
  const isImage = /^image\/(jpeg|jpg|png|gif|webp)$/.test(file.type);
  if (!isImage) {
    ElMessage.error("请上传JPG、PNG、GIF或WebP格式的图片");
    return false;
  }

  return true;
};

// 自定义上传方法
const customUpload = (options) => {
  const { file, onProgress, onSuccess, onError } = options;

  // 初始化上传进度
  uploadProgress.value[file.uid] = 0;

  // 创建FormData
  const formData = new FormData();
  formData.append("file", file.raw);

  // 调用上传接口
  uploadFile(formData, {
    onProgress: (progressEvent) => {
      const percent = Math.floor(
        (progressEvent.loaded / progressEvent.total) * 100
      );
      uploadProgress.value[file.uid] = percent;
      // 更新Element Plus的进度回调
      if (onProgress) {
        onProgress({ percent });
      }
    },
  })
    .then((res) => {
      // 清除进度显示
      delete uploadProgress.value[file.uid];
      // 确保有正确的响应结构
      if (res && res.data && res.data.filePath) {
        // 确保talkForm.photoUrls是数组
        if (!Array.isArray(talkForm.photoUrls)) {
          talkForm.photoUrls = [];
        }
        talkForm.photoUrls.push(res.data.filePath);
        onSuccess(res.data.filePath);
      } else {
        throw new Error("上传成功但未返回文件路径");
      }
    })
    .catch((err) => {
      // 清除进度显示
      delete uploadProgress.value[file.uid];
      // 记录失败的文件
      uploadFailures.value.push({
        name: file.name,
        error: err.message || "上传失败",
      });
      onError(err);
    });
};

// 加载说说详情
const loadTalkDetail = async (id) => {
  try {
    const res = await getTalkDetail(id);
    if (res && res.code === 200) {
      const data = res.data;
      talkForm.content = data.content || "";
      talkForm.photoUrls = data.photoUrls || [];
      talkForm.status = data.status || 1;

      // 填充文件列表
      if (talkForm.photoUrls && talkForm.photoUrls.length > 0) {
        fileList.value = talkForm.photoUrls.map((url) => ({
          name: "已上传图片",
          url: getImageUrl(url),
          status: "success",
          response: url,
        }));
      }
    } else {
      ElMessage.error("获取说说详情失败");
    }
  } catch (err) {
    ElMessage.error("获取说说详情失败");
  }
};

// 组件挂载时检查是否有编辑参数
onMounted(() => {
  const id = route.query.id;
  if (id) {
    editMode.value = true;
    talkId.value = parseInt(id);
    loadTalkDetail(talkId.value);
  }
});

// 发布或更新说说
const handlePublish = async () => {
  // 表单验证
  if (!talkForm.content.trim()) {
    ElMessage.warning("请输入说说内容");
    return;
  }

  try {
    // 检查是否有未上传的文件
    const pendingFiles = fileList.value.filter(
      (file) => file.status !== "success"
    );

    // 如果有未上传的文件，先上传
    if (pendingFiles.length > 0) {
      ElMessage.info("正在上传文件，请稍候...");
      uploadFailures.value = [];

      isUploading.value = true;

      // 逐个上传文件
      const uploadPromises = pendingFiles.map((file) => {
        return new Promise((resolve) => {
          // 模拟Element Plus的upload请求配置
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

      // 等待所有上传完成
      const uploadResults = await Promise.all(uploadPromises);

      // 检查上传结果
      const failedUploads = uploadResults.filter((result) => !result.success);

      if (failedUploads.length > 0) {
        // 有文件上传失败，询问用户是否继续发布
        const confirmResult = await ElMessageBox.confirm(
          `有 ${failedUploads.length} 个文件上传失败，是否继续发布？`,
          "确认操作",
          {
            confirmButtonText: "继续发布",
            cancelButtonText: "取消发布",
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

    // 开始发布/更新
    publishing.value = true;

    // 确保talkForm.photoUrls是数组
    const photoUrls = Array.isArray(talkForm.photoUrls)
      ? talkForm.photoUrls
      : [];

    let res;
    if (editMode.value) {
      // 发送更新请求
      res = await updateTalk(talkId.value, {
        content: talkForm.content,
        photoUrls,
        status: talkForm.status,
      });
    } else {
      // 发送发布请求
      res = await publishTalk({
        content: talkForm.content,
        photoUrls,
        status: talkForm.status,
      });
    }

    if (res && res.code === 200) {
      ElMessage.success(editMode.value ? "更新成功" : "发布成功");
      handleCancel(); // 重置表单
      // 跳转到列表页
      router.push("/talk/list");
    } else {
      throw new Error(
        res?.message || (editMode.value ? "更新失败" : "发布失败")
      );
    }
  } catch (err) {
    ElMessage.error(`${editMode.value ? "更新" : "发布"}失败：${err.message}`);
  } finally {
    publishing.value = false;
  }
};

// 上传成功处理
const handleUploadSuccess = (response, file, fileList) => {
  // 这里可以添加额外的成功处理逻辑
  ElMessage.success(`文件 ${file.name} 上传成功`);
};

// 上传失败处理
const handleUploadError = (err, file, fileList) => {
  ElMessage.error(`文件 ${file.name} 上传失败: ${err.message || "未知错误"}`);
};

// 超过限制处理
const handleExceed = (files, fileList) => {
  ElMessage.warning(`最多只能上传9张图片`);
};

// 移除文件
const handleRemove = (file) => {
  // 从文件列表中移除
  const index = fileList.value.findIndex((item) => item.uid === file.uid);
  if (index > -1) {
    fileList.value.splice(index, 1);
  }

  // 如果是已上传的文件，从photoUrls中移除
  if (file.status === "success" && file.response) {
    const urlIndex = talkForm.photoUrls.indexOf(file.response);
    if (urlIndex > -1) {
      talkForm.photoUrls.splice(urlIndex, 1);
    }
  }

  // 清除进度信息
  delete uploadProgress.value[file.uid];
};

// 移除已上传的图片
const handleRemovePhoto = (index) => {
  talkForm.photoUrls.splice(index, 1);
};

// 取消操作
const handleCancel = () => {
  // 重置表单
  talkForm.content = "";
  talkForm.photoUrls = [];

  // 重置文件列表
  fileList.value = [];

  // 重置上传状态
  uploadProgress.value = {};
  uploadFailures.value = [];
};

// 暴露方法供父组件使用
defineExpose({
  handlePublish,
  handleCancel,
});
</script>