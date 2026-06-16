<template>
  <div class="message-mgmt">
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="留言内容 / 昵称" clearable style="width: 220px" @clear="fetchList" @keyup.enter="fetchList" />
      <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 260px" />
      <el-button type="primary" @click="fetchList">搜索</el-button>
      <el-button v-permission="'message:delete'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">批量删除 ({{ selectedIds.length }})</el-button>
      
      <!-- 字体大小切换 -->
      <div class="font-size-switch">
        <span class="fs-label">字号：</span>
        <el-radio-group v-model="tableFontSize" size="small">
          <el-radio-button label="large">大</el-radio-button>
          <el-radio-button label="default">中</el-radio-button>
          <el-radio-button label="small">小</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="list" stripe v-loading="loading" border class="msg-table" :class="'fs-' + tableFontSize" @selection-change="onSelectChange" max-height="calc(100vh - 260px)" tooltip-effect="dark">
      <el-table-column type="selection" width="55" />
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ (page - 1) * pageSize + $index + 1 }}</template>
      </el-table-column>
      <el-table-column label="头像" width="70" align="center">
        <template #default="{ row }">
          <el-avatar :size="40" :src="row.avatar" class="msg-avatar">
            <span>{{ (row.nickName || '游')[0].toUpperCase() }}</span>
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="nickName" label="昵称" width="130" show-overflow-tooltip />
      <el-table-column label="留言内容" min-width="260" show-overflow-tooltip>
        <template #default="{ row }">
          <span :style="{ color: row.color || '#676767', fontWeight: row.fontWeight || 500, fontSize: (row.fontSize || 16) + 'px' }">
            {{ row.message }}
          </span>
          <el-tag v-if="row.tag" size="small" effect="plain" type="warning" style="margin-left:6px">{{ row.tag }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="tag" label="标签" width="100" show-overflow-tooltip />
      <el-table-column prop="likeTimes" label="点赞" width="80" align="center" sortable />
      <el-table-column prop="createdAt" label="留言日期" width="170" align="center" />
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'message:delete'" link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          <el-button v-if="row.status === 3" link type="success" size="small" @click="handleRestore(row)">恢复</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import http from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const keyword = ref('')
const dateRange = ref([])
const tableFontSize = ref(localStorage.getItem('tableFontSize') || 'default')
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedIds = ref([])

const fetchList = async () => {
  loading.value = true
  try {
    const params = { page: page.value, pageSize: pageSize.value, keyword: keyword.value }
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await http.get('/message/list', { params })
    if (res.code === 200) {
      list.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } finally { loading.value = false }
}

const onSelectChange = (rows) => { selectedIds.value = rows.map(r => r.id) }

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除「${row.nickName}」的留言？`, '提示', { type: 'warning' })
  const res = await http.delete('/message/batch', { data: { ids: [row.id] } })
  if (res.code === 200) { ElMessage.success('删除成功'); fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条留言？`, '批量删除', { type: 'warning' })
  const res = await http.delete('/message/batch', { data: { ids: selectedIds.value } })
  if (res.code === 200) { ElMessage.success('删除成功'); selectedIds.value = []; fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

const handleRestore = async (row) => {
  const res = await http.put(`/message/toggle/${row.id}`, null, { params: { status: 1 } })
  if (res.code === 200) { ElMessage.success('恢复成功'); fetchList() }
  else ElMessage.error(res.msg || '操作失败')
}

watch(tableFontSize, (v) => { localStorage.setItem('tableFontSize', v) })

onMounted(fetchList)
</script>

<style lang="scss" scoped>
.message-mgmt { padding: 16px; }

.search-bar {
  display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;
}

.msg-table {
  .msg-avatar { flex-shrink: 0; }
}

.font-size-switch {
  display: flex; align-items: center; gap: 6px; margin-left: auto;
}
.fs-label { font-size: 13px; color: var(--el-text-color-secondary); white-space: nowrap; }

// 表格字号
.msg-table.fs-large :deep(td), .msg-table.fs-large :deep(th) { font-size: 16px; }
.msg-table.fs-default :deep(td), .msg-table.fs-default :deep(th) { font-size: 14px; }
.msg-table.fs-small :deep(td), .msg-table.fs-small :deep(th) { font-size: 12px; }

.pagination-wrap {
  display: flex; justify-content: flex-end; margin-top: 16px;
}
</style>
