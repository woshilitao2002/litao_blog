<template>
<el-card>
<template #header>
    <div class="card-header">
<div class="left">
  <div><span >背景管理</span></div>
  <div><span></span></div>
</div>
<div class="right"><el-button @click="openDialog" type="primary">
  <template #icon>
<el-icon><Plus /></el-icon>
  </template>
  新增
</el-button></div>
    </div>
    </template>
</el-card>

  <el-dialog
    v-model="dialogVisible"
    :title="title"
    width="500"
    :before-close="handleClose"
    center
  >
    <el-form ref="formRef" :model="form" :rules="rules"  >
      <el-form-item label="背景名称" prop="name" >
        <el-input v-model="form.name" placeholder="请输入背景名称" />
      </el-form-item>
      <el-form-item label="路由" prop="route">
        <el-input v-model="form.route" placeholder="请输入路由"></el-input>
      </el-form-item>
      <el-form-item label="背景图片" prop="image">
       <el-upload
    class="avatar-uploader"
    action="https://run.mocky.io/v3/9d059bf9-4660-45f2-925d-ce80ad6c4d15"
    :show-file-list="false"
   :on-change="handleAvatarChange"
  >
    <img style="width: 178px;height: 178px;" v-if="imageUrl" :src="imageUrl" class="avatar" />
    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
  </el-upload>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="dialogVisible = false">
          确定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>


<script setup>
import {Plus} from '@element-plus/icons-vue'
import { ref,reactive } from "vue";

const dialogVisible = ref(false);
const title=ref("新增背景")
const formRef=ref()

const form=ref({
  name:"",
  route:""
})
const rules=reactive({
  name:[
    { required: true, message: '请输入背景名称', trigger: 'blur' }
  ],
  route:[
    { required: true, message: '请输入路由', trigger: 'blur' }
  ]
})
const imageUrl=ref("")

const openDialog=()=>{
  dialogVisible.value=true
  title.value="新增背景"
}
const handleAvatarChange=(file)=>{
  // console.log(URL.createObjectURL(file.raw));
  imageUrl.value=URL.createObjectURL(file.raw)
}
</script>

<style lang="scss" scoped>
.card-header{
  display: flex;
  .left{
    flex: 1;
  }
  .right{
    flex: 0.2;
  }
}
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>