<template>
<el-form :model="form" ref="formRef" :rules="rules">
<el-form-item prop="oldPassword" label="旧密码">
  <el-input show-password type="password" v-model="form.oldPassword" placeholder="请输入旧密码" />
</el-form-item>
<el-form-item prop="newPassword" label="新密码">
  <el-input show-password type="password" v-model="form.newPassword" placeholder="请输入新密码" />
</el-form-item>
<el-form-item prop="confirmPassword" label="确认新密码">
  <el-input show-password type="password" v-model="form.confirmPassword" placeholder="请确认新密码" />
</el-form-item>
<el-form-item>
  <el-button type="primary" @click="onSubmit">修改密码</el-button>
</el-form-item>
</el-form>
</template>

<script setup>
import {ref} from 'vue'
import { ElMessage } from 'element-plus'
import {putUserPassword} from '@/api/user'
import userStore from '@/store/userStore'
const store=userStore()
const form=ref({
  oldPassword:'',
  newPassword:'',
  confirmPassword:''
})
const formRef=ref(null)
const rules=ref({
  oldPassword:[
    {required:true,message:'请输入旧密码',trigger:'blur'},

  ],
  newPassword:[
    {required:true,message:'请输入新密码',trigger:'blur'},
    {min:6,max:12,message:'新密码长度必须在6到12位之间',trigger:'blur'}
  ],
  confirmPassword:[
    {required:true,message:'请确认新密码',trigger:'blur'},
    {min:6,max:12,message:'确认新密码长度必须在6到12位之间',trigger:'blur'}
  ]
})
const onSubmit=()=>{
  formRef.value.validate((valid)=>{
    if(valid){


     //新密码不能和旧密码相同
     if(form.value.newPassword===form.value.oldPassword){
      ElMessage.error('新密码不能和旧密码相同')
      return
     }
     //确认新密码必须和新密码相同
     if(form.value.confirmPassword!==form.value.newPassword){
      ElMessage.error('确认新密码必须和新密码相同')
      return
     }

     form.value.id=store.userInfo.id
     putUserPassword(form.value).then(res=>{
      if(res.code===200){
        console.log(res);

        ElMessage.success('修改密码成功')
        //清空表单
        form.value={
          oldPassword:'',
          newPassword:'',
          confirmPassword:''
        }
        //重置表单校验
        formRef.value.resetFields()
      }
     })
    }
  })
}
</script>

<style>

</style>