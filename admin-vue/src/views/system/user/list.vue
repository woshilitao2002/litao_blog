<template>
  <div class="user-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="form" :inline="true">
        <el-form-item :label="t('user.username') + ':'">
          <el-input v-model="form.username" :placeholder="t('user.inputUsername')" clearable />
        </el-form-item>
        <el-form-item :label="t('user.role') + ':'">
          <el-select v-model="form.roleCode" :placeholder="t('user.selectRole')" style="width: 180px" clearable>
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.label" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="search" type="primary"><template #icon><i-ep-search /></template>{{ t('btn.search') }}</el-button>
          <el-button @click="cSearch"><template #icon><i-ep-refresh /></template>{{ t('btn.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作按钮 -->
    <div class="action-row">
      <el-button v-permission="'system:user:add'" @click="add" type="primary" plain><template #icon><i-ep-plus /></template>{{ t('btn.add') }}</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table v-loading="loading" :data="tableData" stripe size="default" highlight-current-row>
        <el-table-column align="center" label="#" type="index" width="60" />
        <el-table-column align="center" prop="username" :label="t('user.username')" min-width="120" />
        <el-table-column align="center" :label="t('user.avatar')" width="80">
          <template #default="scope">
            <el-avatar :size="40" :src="scope.row.avatar ? minioUrl + scope.row.avatar : undefined">
              {{ scope.row.username?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.role')" width="110">
          <template #default="scope">
            <el-tag :type="scope.row.roleCode === 'admin' ? 'danger' : 'info'" effect="plain" size="small">
              {{ scope.row.roleName || scope.row.roleCode || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.sex')" width="80">
          <template #default="scope">
            {{ scope.row.sex === '0' ? t('profile.female') : scope.row.sex === '1' ? t('profile.male') : t('profile.secret') }}
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.status')" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.status === '1' ? 'success' : 'danger'" effect="plain" size="small">
              {{ scope.row.status === '1' ? t('user.normal') : t('user.banned') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.createDate')" width="120">
          <template #default="scope">
            {{ dateFormatYmd(scope.row.createTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column align="center" v-permission="['system:user:edit','system:user:delete']" :label="t('user.operation')" width="240" fixed="right">
          <template #default="scope">
            <template v-if="scope.row.id !== 1">
              <el-tooltip effect="dark" :content="t('btn.edit')" placement="top">
                <el-button v-permission="'system:user:edit'" @click="update(scope.row)" link type="primary" size="small"><template #icon><i-ep-edit /></template></el-button>
              </el-tooltip>
              <el-tooltip effect="dark" :content="t('user.resetPassword')" placement="top">
                <el-button v-permission="'system:user:resetPwd'" @click="openResetPwd(scope.row)" link type="warning" size="small"><template #icon><i-ep-key /></template></el-button>
              </el-tooltip>
              <el-tooltip effect="dark" :content="t('btn.delete')" placement="top">
                <el-button v-permission="'system:user:delete'" @click="handleClick(scope.row)" link type="danger" size="small"><template #icon><i-ep-delete /></template></el-button>
              </el-tooltip>
              <el-tooltip v-if="scope.row.delFlag === '1'" v-permission="'system:user:delete'" effect="dark" :content="t('btn.recover')" placement="top">
                <el-button @click="onsubhf(scope.row)" :icon="hf" link type="success" size="small" />
              </el-tooltip>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="page-wrap">
      <el-pagination
        v-model:current-page="form.pageNum"
        v-model:page-size="form.pageSize"
        :page-sizes="[10, 20, 30, 40]"
        :background="true"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <Dialog v-model:dialogVisible="dialogVisible" :title="title" width="500">
      <template #content>
        <el-form ref="formRef" :model="formList" :rules="rules" label-width="90px">
          <el-form-item :label="t('user.username')" prop="username">
            <el-input v-model="formList.username" :placeholder="t('user.inputUsername')" />
          </el-form-item>
          <el-form-item v-if="formList.id === null" :label="t('security.changePassword')" prop="password">
            <el-input v-model="formList.password" :placeholder="t('user.inputPassword')" show-password />
          </el-form-item>
          <el-form-item :label="t('user.status')">
            <el-switch v-model="formList.status" active-value="1" inactive-value="0" />
          </el-form-item>
          <el-form-item :label="t('user.sex')">
            <el-select v-model="formList.sex" :placeholder="t('user.selectSex')" style="width:100%">
              <el-option v-for="item in sexOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item :label="t('user.role')">
            <el-select v-model="formList.roleId" :placeholder="t('user.selectRole')" style="width:100%">
              <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="cal">{{ t('btn.cancel') }}</el-button>
        <el-button type="primary" @click="onSub">{{ t('btn.confirmDelete') }}</el-button>
      </template>
    </Dialog>
  </div>
</template>

<script setup>

import hf from '@/assets/svg/hf.svg?component'
import { getUser, getUserById, addUserList, updateUser, deleteUser, putUserE } from '@/api/user'
import http from '@/utils/request'
import { ref, onMounted, getCurrentInstance, reactive } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const minioUrl = import.meta.env.VITE_MINIO_URL
const loading = ref(false)
const formRef = ref('')

const dialogVisible = ref(false)
const title = ref('')
const { proxy } = getCurrentInstance()

const formList = ref({
  id: null, username: null, password: null,
  status: '1', sex: null, phone: null, roleId: null,
  avatar: '', delFlag: '0', email: '', createTime: '', updateTime: ''
})

const form = ref({ username: '', roleCode: '', pageNum: 1, pageSize: 10 })
const total = ref(0)
const tableData = ref([])
const roleOptions = ref([])
const sexOptions = ref([
  { value: '0', label: t('profile.female') },
  { value: '1', label: t('profile.male') },
  { value: '2', label: t('profile.secret') }
])

const fetchRoles = async () => {
  const res = await http.get('/sys/role/list')
  roleOptions.value = (res.code === 200 ? res.data : []).map(r => ({ value: r.id, label: r.roleName }))
}

const reset = () => {
  formList.value = {
    id: null, username: null, password: null,
    status: '1', sex: null, phone: null, roleId: null,
    avatar: '', delFlag: '0', email: '', createTime: '', updateTime: ''
  }
}

const cal = () => { dialogVisible.value = false }

const add = () => { reset(); dialogVisible.value = true; title.value = t('user.addUser') }

const search = () => getList()

const update = (row) => {
  reset()
  getUserById(row.id).then(res => {
    formList.value = res.data
    dialogVisible.value = true
    title.value = t('user.editUser')
  })
}

const onsubhf = (item) => {
  putUserE(item.id).then(res => { proxy.msgSuccess(res.msg); getList() })
}

const openResetPwd = (row) => {
  ElMessageBox.prompt(`请输入 ${row.username} 的新密码`, '重置密码', {
    confirmButtonText: '确定',
    inputType: 'password',
  }).then(({ value }) => {
    if (!value) return
    http.put('/user/resetPassword', { id: row.id, password: value }).then(res => {
      proxy.msgSuccess(res.msg || '密码重置成功')
    })
  })
}

const getList = () => {
  loading.value = true
  getUser(form.value).then(res => {
    total.value = res.data.total
    tableData.value = res.data.records
    loading.value = false
  })
}

const onSub = () => {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = formList.value.id !== null ? updateUser(formList.value) : addUserList(formList.value)
    api.then(res => { dialogVisible.value = false; proxy.msgSuccess(res.msg); getList() })
  })
}

const handleClick = (row) => {
  ElMessageBox.confirm(
    `${t('user.deleteConfirm')}${row.username}${t('user.deleteConfirmUser')}`,
    t('user.warning'),
    { confirmButtonText: t('btn.confirmDelete'), cancelButtonText: t('btn.cancel'), type: 'warning' }
  ).then(() => { deleteUser(row.id).then(res => { proxy.msgSuccess(res.msg); getList() }) })
}

const cSearch = () => {
  form.value = { username: '', roleCode: '', pageNum: 1, pageSize: 10 }
  getList()
}

const handleSizeChange = () => getList()
const handleCurrentChange = () => getList()

onMounted(() => { fetchRoles(); getList() })
</script>

<style lang="scss" scoped>
@import url('../../../assets/style/card.scss');

.user-page {
  .search-bar {
    display: flex;
    align-items: center;
    padding: 20px 24px 4px;
    background: linear-gradient(135deg, var(--el-bg-color-page), var(--el-bg-color));
    border-radius: 8px 8px 0 0;
  }
  .action-row {
    padding: 12px 24px;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }
  .table-wrap {
    padding: 0 24px;
  }
  .page-wrap {
    padding: 16px 24px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
