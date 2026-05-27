<template>
  <el-card>
    <el-form :model="routeModel" :inline="true">
      <el-form-item :label="t('route.route') + ':'">
        <el-input :placeholder="t('route.inputRoute')" v-model="routeModel.path"></el-input>
      </el-form-item>
      <el-form-item :label="t('route.routeName') + ':'">
        <el-input :placeholder="t('route.inputRouteName')" v-model="routeModel.name"></el-input>
      </el-form-item>
      <el-form-item>
      <el-button type="info" @click="handleReset">
        <template #icon><el-icon><Refresh /></el-icon></template>
        {{ t('btn.reset') }}</el-button>
      <el-button type="primary" @click="onSub" >
        <template #icon><el-icon><Search /></el-icon></template>
        {{ t('btn.search') }}</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-button type="primary" @click="handleAdd">
          <template #icon>
<el-icon><Plus /></el-icon>
          </template>
          {{ t('btn.add') }}</el-button>
      </el-col>
    </el-row>
    <div style="margin-top: 10px;">
        <el-table v-loading="loading"   :data="tableData" style="width: 100%;height: 100%;">
          <el-table-column :label="t('route.serialNumber')" type="index" :index="getRowIndex" width="70"></el-table-column>
      <el-table-column prop="path" :label="t('route.route')" width="200"></el-table-column>
      <el-table-column prop="pathName" :label="t('route.routeName')" width="200"></el-table-column>
      <el-table-column :label="t('route.bgImage')" width="220">
        <template #default="scope">
          <el-image
            v-if="scope.row.bgImage"
            :src="getImageUrl(scope.row.bgImage)"
            fit="cover"
            style="width: 180px;height: 100px;border-radius: 6px;"
            :preview-src-list="[getImageUrl(scope.row.bgImage)]"
            preview-teleported
          />
          <span v-else>{{ t('route.noImage') }}</span>
        </template>
      </el-table-column>
      <el-table-column fixed="right" :label="t('route.operation')">
    <template #default="scope">
        <el-button link type="primary" size="small" @click="handleEdit(scope.row)">
          <template #icon><el-icon><Edit /></el-icon></template>
          {{ t('btn.edit') }}
        </el-button>
        <el-button link type="danger" size="small" @click="handleDelete(scope.row)">
          <template #icon><el-icon><Delete /></el-icon></template>
          {{ t('btn.delete') }}</el-button>
      </template>
      </el-table-column>
    </el-table>
    </div>
    <el-pagination
      style="margin-top: 12px;display: flex;justify-content: flex-end;"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[5, 10, 20, 50]"
      :background="true"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
    <el-dialog :title="title" v-model="dialogVisible" width="30%" @closed="handleDialogClosed">
      <el-form :model="routeModel2" ref="formRef2" :rules="rules" >
        <el-form-item prop="path" :label="t('route.routeName') + ':'">
          <el-select
            v-model="routeModel2.path"
            :placeholder="t('route.selectRoute')"
            :disabled="isEdit"
                  @change="changes"
            style="width: 100%"
            filterable
            clearable
          >
            <el-option
              v-for="item in routerList"
              :key="item.value"
              :label="item.label"
              :value="item.value"

            />
          </el-select>
        </el-form-item>
        <el-form-item prop="name" :label="t('route.route') + ':'">
          <el-input :placeholder="t('route.inputRoute')" v-model="routesPath" disabled></el-input>
        </el-form-item>
        <el-form-item prop="file" :label="t('route.bgImage') + ':'">
          <el-upload class="avatar-uploader" :auto-upload="false" action="#" :show-file-list="false" :on-change="handleAvatarChange">
                <img v-if="imageUrl" :src="imageUrl" alt="avatar" class="avatar" />
    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('btn.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">{{ t('btn.confirm') }}</el-button>
      </template>
    </el-dialog>
  </el-card>

</template>
<script setup>
import {Plus,Refresh,Search,Edit,Delete} from '@element-plus/icons-vue'
import { addRoute, getAllRoutes, getRouteDetail, updateRoute, deleteRoute } from '@/api/routes'
import { uploadFile } from '@/api/upload'
import { getMinioResourceUrl } from '@/utils/resourceUtils'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import routerList from './routerList'

const { t } = useI18n()
const title=ref('')
const imageUrl=ref('')
const loading=ref(false)
const submitLoading=ref(false)
const dialogVisible=ref(false)
const isEdit=ref(false)
const formRef2=ref()
const currentImagePath=ref('')
const routesPath=ref('')
const rules=reactive({
  path: [{ required: true, message: t('route.inputRoute'), trigger: 'blur' }],
  name: [{ required: true, message: t('route.inputRouteName'), trigger: 'blur' }],
  file: [{
    validator: (rule, value, callback) => {
      if (routeModel2.file || currentImagePath.value) {
        callback()
        return
      }
      callback(new Error(t('route.uploadBgImage')))
    },
    trigger: 'change'
  }]
})

const routeModel=reactive({
  path:'',
  name:''
})
const routeModel2=reactive({
  id:null,
  path:'',
  name:'',
  file:null
})
const tableData=ref([])
const allTableData=ref([])
const currentPage=ref(1)
const pageSize=ref(10)
const total=ref(0)
const changes=(val)=>{
routesPath.value=routerList.filter(item=>item.value===val)[0].value
routeModel2.name=routerList.filter(item=>item.value===val)[0].label
}
const getImageUrl = (url) => {
  if (!url) {
    return ''
  }
  if (url.startsWith('http') || url.startsWith('blob:')) {
    return url
  }
  return getMinioResourceUrl(url)
}

const setPreviewUrl = (url) => {
  if (imageUrl.value && imageUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(imageUrl.value)
  }
  imageUrl.value = url
}

const resetEditModel = () => {
  routeModel2.id = null
  routeModel2.path = ''
  routeModel2.name = ''
  routeModel2.file = null
  currentImagePath.value = ''
  setPreviewUrl('')
}

const updatePagedData = () => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  tableData.value = allTableData.value.slice(start, end)
}

const fetchRouteList = async () => {
  loading.value = true
  try {
    const params = {
      path: routeModel.path.trim(),
      name: routeModel.name.trim()
    }
    const res = await getAllRoutes(params)
    if (res.code === 200) {
      const list = Array.isArray(res.data) ? res.data : (res.data?.records || [])
      allTableData.value = list
      total.value = list.length
      if ((currentPage.value - 1) * pageSize.value >= total.value) {
        currentPage.value = total.value > 0 ? Math.ceil(total.value / pageSize.value) : 1
      }
      updatePagedData()
    } else {
      ElMessage.error(res.msg || t('prompt.getListFailed'))
    }
  } finally {
    loading.value = false
  }
}

const handleAdd=()=>{
  isEdit.value = false
  title.value=t('route.addRoute')
  resetEditModel()
  dialogVisible.value=true
}

const handleEdit = async (row) => {
  isEdit.value = true
  title.value=t('route.editRoute')
  resetEditModel()
  try {
    const res = await getRouteDetail(row.id)
    if (res.code === 200 && res.data) {
      routeModel2.id = res.data.id
      routesPath.value = res.data.path || ''
      routeModel2.name = res.data.pathName || ''
      currentImagePath.value = res.data.bgImage || ''
      setPreviewUrl(getImageUrl(currentImagePath.value))
      dialogVisible.value = true
      return
    }
    ElMessage.error(res.msg || t('prompt.getDetailFailed'))
  } catch {
    ElMessage.error(t('prompt.getDetailFailed'))
  }
}

const handleAvatarChange=(file)=>{
  if (!file.raw) {
    return
  }
  routeModel2.file = file.raw
  currentImagePath.value = ''
  setPreviewUrl(URL.createObjectURL(file.raw))
  formRef2.value?.validateField('file')
}

const uploadRouteBgImage = async () => {
  if (!routeModel2.file) {
    return currentImagePath.value
  }
  const formData = new FormData()
  formData.append('file', routeModel2.file)
  const uploadRes = await uploadFile(formData)
  if (uploadRes.code !== 200) {
    throw new Error(uploadRes.msg || t('prompt.createFailed'))
  }
  return uploadRes.data?.filePath || uploadRes.filePath || uploadRes.data
}

const onSub = () => {
  currentPage.value = 1
  fetchRouteList()
}

const handleReset = () => {
  routeModel.path = ''
  routeModel.name = ''
  currentPage.value = 1
  fetchRouteList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  updatePagedData()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  updatePagedData()
}

const getRowIndex = (index) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`${t('route.deleteConfirm')} ${row.path}？`, t('route.deleteConfirm'), {
      type: 'warning',
      confirmButtonText: t('btn.confirmDelete'),
      cancelButtonText: t('btn.cancel')
    })
    const res = await deleteRoute(row.id)
    if (res.code === 200) {
      ElMessage.success(res.msg || t('prompt.deleteSuccess'))
      fetchRouteList()
      return
    }
    ElMessage.error(res.msg || t('prompt.deleteFailed'))
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(t('prompt.deleteFailed'))
    }
  }
}

const handleDialogClosed = () => {
  formRef2.value?.resetFields()
  resetEditModel()
}

const handleSubmit=async ()=>{
  if (!formRef2.value) {
    return
  }
  try {
    await formRef2.value.validate()
  } catch {
    return
  }
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const bgImage = await uploadRouteBgImage()
      const res = await updateRoute({
        path: routeModel2.path,
        pathName: routeModel2.name,
        bgImage
      })
      if (res.code === 200) {
        ElMessage.success(res.msg || t('prompt.updateSuccess'))
        dialogVisible.value = false
        fetchRouteList()
        return
      }
      ElMessage.error(res.msg || t('prompt.updateFailed'))
      return
    }
    const data = new FormData()
    data.append('path', routeModel2.path)
    data.append('name', routeModel2.name)
    data.append('file', routeModel2.file)
    const res = await addRoute(data)
    if (res.code === 200) {
      ElMessage.success(res.msg || t('prompt.createSuccess'))
      dialogVisible.value = false
      fetchRouteList()
      return
    }
    ElMessage.error(res.msg || t('prompt.createFailed'))
  } catch (error) {
    ElMessage.error(error?.message || t('prompt.createFailed'))
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchRouteList()
})
</script>
<style scoped lang="scss">
.avatar-uploader .avatar {
  width: 200px;
  height: 200px;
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
  width: 200px;
  height: 200px;
  text-align: center;
  line-height: 200px;
}
</style>
