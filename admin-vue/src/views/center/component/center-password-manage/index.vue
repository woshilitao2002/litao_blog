<template>
<div class="security-card">
  <div class="security-header">
    <div class="icon-box">
      <el-icon :size="20"><Lock /></el-icon>
    </div>
    <div>
      <h3 class="title">{{ t('security.title') }}</h3>
      <p class="desc">{{ t('security.desc') }}</p>
    </div>
  </div>


  <el-divider />

  <div class="pwd-form">
    <h4 class="section-title">{{ t('security.changePassword') }}</h4>
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="default">
      <el-form-item :label="t('security.currentPassword')" prop="oldPassword">
        <el-input
          v-model="form.oldPassword"
          type="password"
          show-password
          :placeholder="t('security.inputCurrentPassword')"
        />
      </el-form-item>
      <el-form-item :label="t('security.newPassword')" prop="newPassword">
        <el-input
          v-model="form.newPassword"
          type="password"
          show-password
          :placeholder="t('security.passwordLength')"
        />
      </el-form-item>
      <el-form-item :label="t('security.confirmPassword')" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          show-password
          :placeholder="t('security.inputConfirmPassword')"
        />
      </el-form-item>

      <div class="form-footer">
        <el-button type="primary" @click="onSubmit">{{ t('btn.confirm') }}</el-button>
        <el-button @click="resetForm">{{ t('btn.reset') }}</el-button>
      </div>
    </el-form>
  </div>
</div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock } from '@element-plus/icons-vue'
import { putUserPassword } from '@/api/user'
import userStore from '@/store/userStore'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const store = userStore()
const formRef = ref(null)
const form = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const rules = {
  oldPassword: [
    { required: true, message: t('security.inputCurrentPassword'), trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: t('security.inputNewPassword'), trigger: 'blur' },
    { min: 6, max: 12, message: t('security.passwordLengthRule'), trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: t('security.confirmNewPassword'), trigger: 'blur' },
    { min: 6, max: 12, message: t('security.passwordLengthRule'), trigger: 'blur' }
  ]
}

const onSubmit = () => {
  formRef.value.validate(valid => {
    if (!valid) return
    if (form.value.newPassword === form.value.oldPassword) {
      return ElMessage.error(t('prompt.passwordSame'))
    }
    if (form.value.confirmPassword !== form.value.newPassword) {
      return ElMessage.error(t('prompt.passwordNotMatch'))
    }

    form.value.id = store.userInfo.id
    putUserPassword(form.value).then(res => {
      if (res.code === 200) {
        ElMessage.success(t('prompt.passwordChanged'))
        formRef.value.resetFields()
      }
    })
  })
}

const resetForm = () => {
  formRef.value.resetFields()
}
</script>

<style lang="scss" scoped>
.security-card {
  padding: 4px;
}

.security-header {
  display: flex;
  align-items: center;
  gap: 16px;

  .icon-box {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    background: #f0fdf4;
    color: #22c55e;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .title {
    margin: 0 0 4px;
    font-size: 18px;
    font-weight: 600;
    color: #303133;
  }

  .desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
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

.pwd-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }

  :deep(.el-form-item__label) {
    font-size: 13px;
    color: #606266;
    padding-bottom: 6px;
  }

  :deep(.el-input__wrapper) {
    border-radius: 8px;
  }
}

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 8px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
</style>
