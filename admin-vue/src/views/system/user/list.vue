<template>
  <div>
    <el-card>

    <div>
      <el-form :model="form" :inline="true">
        <el-form-item :label="t('user.username') + ':'">
          <el-input v-model="form.username" :placeholder="t('user.inputUsername')"></el-input>
        </el-form-item>
        <el-form-item :label="t('user.role') + ':'">
          <el-select v-model="form.role" :placeholder="t('user.selectRole')" style="width: 240px">
            <el-option v-for="item in option" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="search" type="primary" :icon="Search">{{ t('btn.search') }}</el-button>
          <el-button @click="cSearch" :icon="Refresh">{{ t('btn.reset') }}</el-button>

        </el-form-item>
      </el-form>
    </div>
    <el-row :gutter="20">
      <el-col :span="6"><el-button v-role="['1']" @click="add" :icon="Plus" type="primary" plain>{{ t('btn.add') }}</el-button></el-col>

    </el-row>
    <div style="margin-top: 15px;">

      <el-table v-loading="loading" :data="tableData" style="width: 100%;height: 100%;">
        <el-table-column align="center" :label="t('route.serialNumber')" type="index" width="180" />
        <el-table-column align="center" prop="username" :label="t('user.username')" width="180" />
        <el-table-column align="center" :label="t('user.avatar')" width="180">
          <template #default="scope">
            <el-avatar v-if="!scope.row.avatar"
              src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <el-avatar v-else :src="minioUrl + scope.row.avatar" />
          </template>
        </el-table-column>
        <el-table-column align="center" prop="role" :label="t('user.role')">
          <template #default="scope">
            <el-tag v-if="scope.row.role === '1'" type="primary">{{ t('user.admin') }}</el-tag>
            <el-tag v-else type="info">{{ t('user.normalUser') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.sex')">
          <template #default="scope">
            <el-text v-if="scope.row.sex === '0'" type="primary">{{ t('profile.female') }}</el-text>
            <el-text v-else-if="scope.row.sex === '1'" type="success">{{ t('profile.male') }}</el-text>
            <el-text v-else type="info">{{ t('profile.secret') }}</el-text>
          </template>
        </el-table-column>
        <el-table-column align="center" prop="status" :label="t('user.status')">
          <template #default="scope">
            <el-text v-if="scope.row.status === '1'" type="success">{{ t('user.normal') }}</el-text>
            <el-text v-else type="danger">{{ t('user.banned') }}</el-text>
          </template>
        </el-table-column>
        <el-table-column v-role="['1']" align="center" :label="t('user.deleteStatus')">
          <template #default="scope">
            <el-text v-if="scope.row.delFlag === '0'" type="success">{{ t('user.existed') }}</el-text>
            <el-text v-else type="danger">{{ t('user.notExisted') }}</el-text>
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.createDate')">
          <template #default="scope">
            {{ dateFormatYmd(scope.row.createTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column align="center" :label="t('user.updateDate')">
          <template #default="scope">
            {{ scope.row.updateTime && dateFormatYmd(scope.row.updateTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column align="center" v-role="['1']" fixed="right" :label="t('user.operation')">
          <template #default="scope">
            <el-tooltip class="box-item" effect="dark" :content="t('btn.delete')" placement="top" v-if="scope.row.id !== 1">
              <el-button link type="danger" size="small" :icon="Delete" @click="handleClick(scope.row)" />
            </el-tooltip>
            <el-tooltip class="box-item" effect="dark" :content="t('btn.edit')" placement="top" v-if="scope.row.id !== 1">
              <el-button @click="update(scope.row)" :icon="Edit" link type="primary" size="small" />
            </el-tooltip>


            <el-tooltip class="box-item" effect="dark" :content="t('user.resetPassword')" placement="top" v-if="scope.row.id !== 1">
              <el-button :icon="Key" link type="primary" size="small" />
            </el-tooltip>
              <el-tooltip class="box-item" effect="dark" :content="t('btn.recover')" placement="top" v-if="scope.row.id !== 1&&scope.row.delFlag==='1'">
              <el-button @click="onsubhf(scope.row)"  :icon="hf" link type="primary" size="small" />
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

    </div>
    <el-pagination style="margin-top: 10px;float: right;" v-model:current-page="form.pageNum"
      v-model:page-size="form.pageSize" :page-sizes="[10, 20, 30, 40]" :background="true"
      layout="total, sizes, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
      @current-change="handleCurrentChange" />
  </el-card>
  <Dialog v-model:dialogVisible="dialogVisible" :title="title" width="500">
    <template #content>
      <el-form ref="formRef" :model="formList" :rules="rules">
        <el-form-item :label="t('user.username') + ':'" prop="username">
          <el-input v-model="formList.username" :placeholder="t('user.inputUsername')"></el-input>
        </el-form-item>
        <el-form-item v-if="formList.id === null" :label="t('security.changePassword') + ':'" prop="password">
          <el-input v-model="formList.password" :placeholder="t('user.inputPassword')"></el-input>
        </el-form-item>
        <el-form-item :label="t('user.status') + ':'">
          <el-switch v-model="formList.status" active-value="1" inactive-value="0" :active-text="t('user.normal')"
            :inactive-text="t('user.banned')" />
        </el-form-item>
        <el-form-item :label="t('user.sex') + ':'">
          <el-select v-model="formList.sex" :placeholder="t('user.selectSex')">
            <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('user.role')">
          <el-select v-model="formList.role" :placeholder="t('user.selectRole')">
            <el-option v-for="item in option" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
    </template>
    <template #footer>
      <el-button @click="cal">{{ t('btn.cancel') }}</el-button>
      <el-button type="primary" @click="onSub">
        {{ t('btn.confirmDelete') }}
      </el-button>

    </template>
  </Dialog>
  </div>
</template>

<script setup>
import { Search, Refresh, Plus, Edit, Delete, Key } from '@element-plus/icons-vue'
import hf from '@/assets/svg/hf.svg?component'
import { ElMessageBox } from 'element-plus'
import { getUser, getUserById, addUserList, updateUser,deleteUser,putUserE } from '@/api/user'
import userStore from '@/store/userStore'
import { ref, onMounted, getCurrentInstance, reactive, watch } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const minioUrl=import.meta.env.VITE_MINIO_URL
const loading = ref(false)
const formRef = ref('')
const rules = reactive({
  username: [
    { required: true, message: t('user.inputUsername'), trigger: 'blur' }
  ],
  password: [
    {
      required: true, message: t('user.inputPassword'), trigger: 'blur'
    }
  ]
})
const userstore = userStore()
const dialogVisible = ref(false)
const title = ref('')
const { proxy } = getCurrentInstance()

const formList = ref({
  id: null,
  username: null,
  password: null,
  status: '1',
  sex: null,
  phone: null,
  role: '2',
  avatar: '',
  delFlag: '0',
  email: '',
  createTime: '',
  updateTime: ''
})
const reset = () => {
  formList.value = {
    id: null,
    username: null,
    password: null,
    status: '1',
    sex: null,
    phone: null,
    role: '2',
    avatar: '',
    delFlag: '0',
    email: '',
    createTime: '',
    updateTime: ''
  }
}
const form = ref({
  username: '',
  role: '',
  pageNum: 1,
  pageSize: 10
})
const total = ref(0)
const option = ref([
  {
    value: '1',
    label: t('user.admin')
  },
  {
    value: '2',
    label: t('user.normalUser')
  }
])
const options = ref([
  {
    value: '0',
    label: t('profile.female')
  },
  {
    value: '1',
    label: t('profile.male')
  },
  {
    value: '2',
    label: t('profile.secret')
  }
])
const tableData = ref([
])
const cal = () => {
  dialogVisible.value = false
}
const add = () => {
  reset()
  dialogVisible.value = true
  title.value = t('user.addUser')
}
const search = () => {
  getList()
}
const update = (row) => {
  reset()
  const id = row.id
  getUserById(id).then(res => {

    formList.value = res.data
    dialogVisible.value = true
    title.value = t('user.editUser')
  })
}
const onsubhf=(item)=>{

putUserE(item.id).then(res=>{
    proxy.msgSuccess(res.msg)
          getList()

})

}
const handleSizeChange = () => {
  getList()
}
const handleCurrentChange = () => {
  getList()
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
    if (valid) {
      if (formList.value.id !== null) {

        updateUser(formList.value).then(res => {

          dialogVisible.value = false
          proxy.msgSuccess(res.msg)
          getList()
        })


      }
      else {
        addUserList(formList.value).then(res => {
          dialogVisible.value = false
          proxy.msgSuccess(res.msg)
          getList()
        })
      }
    }

  })

}

const handleClick = (row) => {
  ElMessageBox.confirm(
    `${t('user.deleteConfirm')}${row.username}${t('user.deleteConfirmUser')}`,
    t('user.warning'),
    {
      confirmButtonText: t('btn.confirmDelete'),
      cancelButtonText: t('btn.cancel'),
      type: 'warning',
    }
  ).then(() => {

    deleteUser(row.id).then(res=>{
             proxy.msgSuccess(res.msg)
          getList()
    })

  }).catch(() => {


  })
}
const cSearch = () => {
  form.value = {
    username: '',
    role: '',
    pageNum: 1,
    pageSize: 10
  }
  getList()
}
onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
@import url('../../../assets/style/card.scss');
// .el-card {
//   height: 100%;
//   overflow-y: auto;
//   background: var(--bg-color);
//   border: 1px solid var(--table-border);

// }

.el-table :deep(th.el-table__cell) {
  background: var(--bg-color);
  color: var(--color-font);

}

.el-table :deep(tr) {
  background: var(--bg-color);
  color: var(--color-font);
}

.el-table :deep(td.el-table__cell),
.el-table :deep(th.el-table__cell.is-leaf) {
  border: 1px solid var(--table-border);
}

:deep(.el-table--fit) {
  border: none !important;
}

:deep(.el-table__inner-wrapper:before) {
  display: none;
}
</style>