<template>
<div>
<el-form :model="form">
  <el-form-item label="头像:">
  <el-upload
    class="avatar-uploader"
    action="#"
    :auto-upload="false"
    :show-file-list="false"
    :on-change="handleAvatarChange"

  >
  <img v-if="imageUrl" :src=" imageUrl" alt="avatar" class="avatar" />

    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
  </el-upload>
  </el-form-item>
  <el-form-item label="用户名:">
    <el-input v-model="form.username" placeholder="请输入用户名" />
  </el-form-item>
  <el-form-item label="手机号:">
    <el-input v-model="form.phone" placeholder="请输入手机号" />
  </el-form-item>
  <el-form-item label="邮箱:">
    <el-input v-model="form.email" placeholder="请输入邮箱" />
  </el-form-item>
  <el-form-item label="性别:">
    <el-select v-model="form.sex" placeholder="请选择性别" >
      <el-option
        v-for="item in options"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      />
    </el-select>
  </el-form-item>
  <el-form-item>
    <el-button type="primary" @click="onSubmit">修改</el-button>
  </el-form-item>
</el-form>
</div>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { ref, onMounted, watch,getCurrentInstance } from 'vue'
import { userInfoUpdate } from '@/api/user'
import userStore from "@/store/userStore";
import { getMinioUrl } from '@/utils/resourceUtils';
  const store = userStore();
const {proxy}=getCurrentInstance()

// 获取MinIO URL环境变量
const minioUrl = getMinioUrl();
const imageUrl = ref('')
const form = ref({
  id: '',
  username: '',
  phone: '',
  sex: '',
  email: '',
  file: null
})

const options = [
  {
    value: '0',
    label: '女',
  },
  {
    value: '1',
    label: '男',
  },
  {
    value: '2',
    label: '保密',
  }
]

// 文件验证
const beforeAvatarUpload = (rawFile) => {
  const type = ["image/jpeg", "image/jpg", "image/png", "image/svg"];
  if (!type.includes(rawFile.type)) {
    ElMessage.error('上传图片格式必须为jpg、jpeg、png、svg')
    return false
  }
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error('上传图片大小不能超过2MB')
    return false
  }
  return true
}

// 处理头像变化
const handleAvatarChange = (file) => {
  if (beforeAvatarUpload(file.raw)) {
    imageUrl.value = URL.createObjectURL(file.raw)
    form.value.file = file.raw
  }
}

const props = defineProps({
  userInfos: {
    type: Object,
    default: () => ({})
  }
})

// 提交表单
const onSubmit = () => {


 userInfoUpdate(form.value).then((res)=>{
  console.log("修改个人信息",res);
  store.getInfos()
  proxy.msgSuccess(res.msg)
 })



}

// 监听 props 变化，更新表单数据
watch(() => props.userInfos, (newVal) => {
  if (newVal) {
    form.value = {
      ...newVal,
      file: null
    }
    imageUrl.value = newVal.avatar || ''
  }
}, { immediate: true })

onMounted(() => {
  console.log(import.meta.env,"环境");

  // 初始化数据
  if (props.userInfos) {
    form.value = {
      ...props.userInfos,
      file: null
    }
    imageUrl.value = minioUrl+props.userInfos.avatar || ''
  }
})
</script>

<style lang="scss" scoped>
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: .2s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}
</style>