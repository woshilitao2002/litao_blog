<template>
  <div class="link-mgmt">
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="名称 / 描述" clearable style="width: 200px" @clear="fetchList" @keyup.enter="fetchList" />
      <el-select v-model="filterStatus" placeholder="状态" clearable style="width: 120px" @change="fetchList">
        <el-option label="通过" :value="1" />
        <el-option label="待审核" :value="2" />
        <el-option label="拒绝" :value="3" />
      </el-select>
      <el-button type="primary" @click="fetchList">搜索</el-button>
      <el-button v-permission="'link:add'" type="success" @click="openAdd">新增友链</el-button>
      <el-button v-permission="'link:delete'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">批量删除 ({{ selectedIds.length }})</el-button>
      <div class="font-size-switch">
        <span class="fs-label">字号：</span>
        <el-radio-group v-model="tableFontSize" size="small">
          <el-radio-button label="large">大</el-radio-button>
          <el-radio-button label="default">中</el-radio-button>
          <el-radio-button label="small">小</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <el-table :data="list" stripe v-loading="loading" border class="lm-table" :class="'fs-' + tableFontSize"
      @selection-change="onSelectChange" tooltip-effect="dark">
      <el-table-column type="selection" width="50" />
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ (page - 1) * pageSize + $index + 1 }}</template>
      </el-table-column>
      <el-table-column label="头像" width="60" align="center">
        <template #default="{ row }">
          <el-avatar :size="36" :src="getMinioResourceUrl(row.siteAvatar)" shape="square">
            <span>{{ (row.siteName || '?')[0] }}</span>
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="siteName" label="名称" width="160" show-overflow-tooltip />
      <el-table-column prop="siteDesc" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="url" label="URL" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <a :href="row.url" target="_blank" class="link-url">{{ row.url }}</a>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'danger'">
            {{ row.status === 1 ? '通过' : row.status === 2 ? '待审核' : '拒绝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="时间" width="170" align="center" />
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'link:edit'" link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status !== 1" v-permission="'link:edit'" link type="success" size="small" @click="handleAudit(row, 1)">通过</el-button>
          <el-button v-permission="'link:delete'" link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="page" v-model:page-size="pageSize"
        :total="total" :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList" @current-change="fetchList"
      />
    </div>

    <!-- 表单弹窗 -->
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑友链' : '新增友链'" width="500px" @closed="resetForm">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="siteName">
          <el-input v-model="form.siteName" placeholder="网站名称" />
        </el-form-item>
        <el-form-item label="描述" prop="siteDesc">
          <el-input v-model="form.siteDesc" placeholder="网站描述" />
        </el-form-item>
        <el-form-item label="头像" prop="siteAvatar">
          <el-input v-model="form.siteAvatar" placeholder="头像URL（可选）" />
        </el-form-item>
        <el-form-item label="URL" prop="url">
          <el-input v-model="form.url" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="通过" :value="1" />
            <el-option label="待审核" :value="2" />
            <el-option label="拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import http from '@/utils/request'
import { getMinioResourceUrl } from '@/utils/resourceUtils'
import { ElMessage, ElMessageBox } from 'element-plus'

const keyword = ref('')
const filterStatus = ref(null)
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedIds = ref([])
const tableFontSize = ref(localStorage.getItem('tableFontSize') || 'default')
const formVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({ id: null, siteName: '', siteDesc: '', siteAvatar: '', url: '', status: 2, sort: 0 })
const rules = {
  siteName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  url: [{ required: true, message: '请输入URL', trigger: 'blur' }],
}

const fetchList = async () => {
  loading.value = true
  try {
    const params = { page: page.value, pageSize: pageSize.value, keyword: keyword.value }
    if (filterStatus.value) params.status = filterStatus.value
    const res = await http.get('/link/list', { params })
    if (res.code === 200) { list.value = res.data?.records || []; total.value = res.data?.total || 0 }
  } finally { loading.value = false }
}

const onSelectChange = (rows) => { selectedIds.value = rows.map(r => r.id) }

const openAdd = () => { isEdit.value = false; resetForm(); formVisible.value = true }
const openEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { id: row.id, siteName: row.siteName, siteDesc: row.siteDesc || '', siteAvatar: row.siteAvatar || '', url: row.url, status: row.status, sort: row.sort || 0 })
  formVisible.value = true
}

const resetForm = () => {
  Object.assign(form, { id: null, siteName: '', siteDesc: '', siteAvatar: '', url: '', status: 2, sort: 0 })
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const data = { ...form }
  const res = isEdit.value ? await http.put('/link', data) : await http.post('/link', data)
  if (res.code === 200) { ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); formVisible.value = false; fetchList() }
  else ElMessage.error(res.msg || '操作失败')
}

const handleAudit = async (row, status) => {
  const res = await http.put(`/link/audit/${row.id}`, null, { params: { status } })
  if (res.code === 200) { ElMessage.success('操作成功'); fetchList() }
  else ElMessage.error(res.msg || '操作失败')
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除「${row.siteName}」？`, '提示', { type: 'warning' })
  const res = await http.delete(`/link/${row.id}`)
  if (res.code === 200) { ElMessage.success('删除成功'); fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 个友链？`, '批量删除', { type: 'warning' })
  const res = await http.delete('/link/batch', { data: { ids: selectedIds.value } })
  if (res.code === 200) { ElMessage.success('删除成功'); selectedIds.value = []; fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

watch(tableFontSize, (v) => { localStorage.setItem('tableFontSize', v) })
onMounted(fetchList)
</script>

<style lang="scss" scoped>
.link-mgmt { padding: 16px; }
.search-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.font-size-switch { display: flex; align-items: center; gap: 6px; margin-left: auto; }
.fs-label { font-size: 13px; color: var(--el-text-color-secondary); white-space: nowrap; }
.lm-table.fs-large :deep(td), .lm-table.fs-large :deep(th) { font-size: 16px; }
.lm-table.fs-default :deep(td), .lm-table.fs-default :deep(th) { font-size: 14px; }
.lm-table.fs-small :deep(td), .lm-table.fs-small :deep(th) { font-size: 12px; }
.link-url { color: var(--theme-primary); text-decoration: none; &:hover { text-decoration: underline; } }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
