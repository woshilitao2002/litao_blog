<template>
  <div class="comment-mgmt">
    <!-- 搜索 -->
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="评论内容 / 评论者" clearable style="width: 240px" @clear="fetchList" @keyup.enter="fetchList" />
      <el-button type="primary" @click="fetchList">搜索</el-button>
      <el-button v-permission="'comment:delete'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
        批量删除 ({{ selectedIds.length }})
      </el-button>
      <div class="font-size-switch">
        <span class="fs-label">字号：</span>
        <el-radio-group v-model="tableFontSize" size="small">
          <el-radio-button label="large">大</el-radio-button>
          <el-radio-button label="default">中</el-radio-button>
          <el-radio-button label="small">小</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 树状评论表格 -->
    <el-table :data="treeList" stripe v-loading="loading" border class="cm-table" :class="'fs-' + tableFontSize"
      row-key="id" :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      default-expand-all
      @selection-change="onSelectChange" tooltip-effect="dark">
      <el-table-column type="selection" width="50" reserve-selection />
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ $index + 1 }}</template>
      </el-table-column>
      <el-table-column label="头像" width="60" align="center">
        <template #default="{ row }">
          <el-avatar :size="32" :src="row.fromAvatar">
            <span>{{ (row.fromName || '?')[0] }}</span>
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column label="评论者" width="130">
        <template #default="{ row }">
          <div class="comment-user">
            <span class="cu-name">{{ row.fromName }}</span>
            <template v-if="row.toName">
              <el-icon class="cu-arrow"><ArrowRight /></el-icon>
              <span class="cu-to">{{ row.toName }}</span>
            </template>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="评论内容" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span :class="{ 'is-reply': row.parentId }">{{ row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="targetTitle" label="关联文章" width="180" show-overflow-tooltip />
      <el-table-column label="类型" width="70" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="row.type === 1 ? '' : 'success'">
            {{ row.type === 1 ? '文章' : '说说' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="thumbsUp" label="点赞" width="70" align="center" sortable />
      <el-table-column prop="createdAt" label="时间" width="170" align="center" />
      <el-table-column label="操作" width="80" align="center" fixed="right">
        <template #default="{ row }">
          <el-button v-permission="'comment:delete'" link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import http from '@/utils/request'
import { ArrowRight } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const keyword = ref('')
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(50)
const total = ref(0)
const selectedIds = ref([])
const tableFontSize = ref(localStorage.getItem('tableFontSize') || 'default')

// 构建树状结构：顶层评论 + 子回复嵌套为 children
const treeList = computed(() => {
  const arr = list.value
  if (!arr.length) return []
  const map = {}
  const roots = []
  // 先建索引
  arr.forEach(item => { map[item.id] = { ...item, children: [] } })
  // 建立父子关系
  arr.forEach(item => {
    const node = map[item.id]
    if (item.parentId && map[item.parentId]) {
      map[item.parentId].children.push(node)
    } else {
      roots.push(node)
    }
  })
  // 移除空的 children 和 hasChildren 标记
  const clean = (nodes) => {
    nodes.forEach(n => {
      n.hasChildren = n.children && n.children.length > 0
      if (n.children.length === 0) delete n.children
      else clean(n.children)
    })
  }
  clean(roots)
  return roots
})

const fetchList = async () => {
  loading.value = true
  try {
    const res = await http.get('/comment/list', { params: { page: page.value, pageSize: pageSize.value, keyword: keyword.value } })
    if (res.code === 200) { list.value = res.data?.records || []; total.value = res.data?.total || 0 }
  } finally { loading.value = false }
}

const onSelectChange = (rows) => {
  const collectIds = (nodes) => {
    nodes.forEach(n => {
      selectedIds.value.push(n.id)
      if (n.children) collectIds(n.children)
    })
  }
  selectedIds.value = []
  collectIds(rows)
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除「${row.fromName}」的评论？`, '提示', { type: 'warning' })
  const res = await http.delete(`/comment/${row.id}`)
  if (res.code === 200) { ElMessage.success('删除成功'); fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条评论？\n（含子回复）`, '批量删除', { type: 'warning' })
  const res = await http.delete('/comment/batch', { data: { ids: selectedIds.value } })
  if (res.code === 200) { ElMessage.success('删除成功'); selectedIds.value = []; fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

watch(tableFontSize, (v) => { localStorage.setItem('tableFontSize', v) })
onMounted(fetchList)
</script>

<style lang="scss" scoped>
.comment-mgmt { padding: 16px; }

.search-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.font-size-switch { display: flex; align-items: center; gap: 6px; margin-left: auto; }
.fs-label { font-size: 13px; color: var(--el-text-color-secondary); white-space: nowrap; }

.cm-table.fs-large :deep(td), .cm-table.fs-large :deep(th) { font-size: 16px; }
.cm-table.fs-default :deep(td), .cm-table.fs-default :deep(th) { font-size: 14px; }
.cm-table.fs-small :deep(td), .cm-table.fs-small :deep(th) { font-size: 12px; }

.comment-user { display: inline-flex; align-items: center; gap: 2px; font-size: 13px; }
.cu-arrow { color: var(--el-text-color-placeholder); font-size: 12px; }
.cu-to { color: var(--el-text-color-secondary); }
.is-reply { color: var(--el-text-color-secondary); font-style: italic; }

// 树状缩进效果
.cm-table :deep(.el-table__row) {
  &[class*="level"] .el-table__expand-icon { margin-left: 0; }
}

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
