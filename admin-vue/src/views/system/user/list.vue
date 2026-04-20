<template>
  <div>
    <el-card>

    <div>
      <el-form :model="form" :inline="true">
        <el-form-item label="用户名称:">
          <el-input v-model="form.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="角色:">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 240px">
            <el-option v-for="item in option" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="search" type="primary" :icon="Search">搜索</el-button>
          <el-button @click="cSearch" :icon="Refresh">重置</el-button>

        </el-form-item>
      </el-form>
    </div>
    <el-row :gutter="20">
      <el-col :span="6"><el-button v-role="['1']" @click="add" :icon="Plus" type="primary" plain>新增</el-button></el-col>

    </el-row>
    <div style="margin-top: 15px;">

      <el-table v-loading="loading" :data="tableData" style="width: 100%;height: 100%;">
        <el-table-column align="center" label="序号" type="index" width="180" />
        <el-table-column align="center" prop="username" label="用户名称" width="180" />
        <el-table-column align="center" label="头像" width="180">
          <template #default="scope">
            <el-avatar v-if="!scope.row.avatar"
              src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <el-avatar v-else :src="minioUrl + scope.row.avatar" />
          </template>
        </el-table-column>
        <el-table-column align="center" prop="role" label="角色">
          <template #default="scope">
            <el-tag v-if="scope.row.role === '1'" type="primary">管理员</el-tag>
            <el-tag v-else type="info">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" label="性别">
          <template #default="scope">
            <el-text v-if="scope.row.sex === '0'" type="primary">女</el-text>
            <el-text v-else-if="scope.row.sex === '1'" type="success">男</el-text>
            <el-text v-else type="info">保密</el-text>
          </template>
        </el-table-column>
        <el-table-column align="center" prop="status" label="状态">
          <template #default="scope">
            <el-text v-if="scope.row.status === '1'" type="success">正常</el-text>
            <el-text v-else type="danger">封禁</el-text>
          </template>
        </el-table-column>
        <el-table-column v-role="['1']" align="center" label="删除状态">
          <template #default="scope">
            <el-text v-if="scope.row.delFlag === '0'" type="success">存在</el-text>
            <el-text v-else type="danger">不存在</el-text>
          </template>
        </el-table-column>
        <el-table-column align="center" label="创建日期">
          <template #default="scope">
            {{ dateFormatYmd(scope.row.createTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column align="center" label="修改日期">
          <template #default="scope">
            {{ scope.row.updateTime && dateFormatYmd(scope.row.updateTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column align="center" v-role="['1']" fixed="right" label="操作">
          <template #default="scope">
            <el-tooltip class="box-item" effect="dark" content="删除" placement="top" v-if="scope.row.id !== 1">
              <el-button link type="danger" size="small" :icon="Delete" @click="handleClick(scope.row)" />
            </el-tooltip>
            <el-tooltip class="box-item" effect="dark" content="修改" placement="top" v-if="scope.row.id !== 1">
              <el-button @click="update(scope.row)" :icon="Edit" link type="primary" size="small" />
            </el-tooltip>


            <el-tooltip class="box-item" effect="dark" content="重置密码" placement="top" v-if="scope.row.id !== 1">
              <el-button :icon="Key" link type="primary" size="small" />
            </el-tooltip>
              <el-tooltip class="box-item" effect="dark" content="恢复" placement="top" v-if="scope.row.id !== 1&&scope.row.delFlag==='1'">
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
        <el-form-item label="用户名:" prop="username">
          <el-input v-model="formList.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item v-if="formList.id === null" label="密码:" prop="password">
          <el-input v-model="formList.password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="状态:">
          <el-switch v-model="formList.status" active-value="1" inactive-value="0" active-text="正常"
            inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="性别:">
          <el-select v-model="formList.sex" placeholder="请选择性别">
            <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formList.role" placeholder="请选择角色">
            <el-option v-for="item in option" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
    </template>
    <template #footer>
      <el-button @click="cal">取消</el-button>
      <el-button type="primary" @click="onSub">
        确定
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
const minioUrl=import.meta.env.VITE_MINIO_URL
const loading = ref(false)
const formRef = ref('')
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    {
      required: true, message: '请输入密码', trigger: 'blur'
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
    label: '管理员'
  },
  {
    value: '2',
    label: '普通用户'
  }
])
const options = ref([
  {
    value: '0',
    label: '女'
  },
  {
    value: '1',
    label: '男'
  }
  , {
    value: '2',
    label: '保密'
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
  title.value = "新增用户"
}
const search = () => {
  getList()
}
const update = (row) => {
  reset()
  const id = row.id
  getUserById(id).then(res => {
    console.log(res, "修改用户");
    formList.value = res.data
    dialogVisible.value = true
    title.value = "修改用户"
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
          console.log("提交修改");
          console.log(res);
          dialogVisible.value = false
          proxy.msgSuccess(res.msg)
          getList()
        })


      }
      else {
        console.log("提交新增");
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
    `你的确定要删除${row.username}用户吗?`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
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