<template>
  <div class="online-page">
    <div class="action-row">
      <el-button @click="fetchList" :icon="Refresh" type="primary" plain>刷新</el-button>
    </div>

    <div class="table-wrap">
      <el-table v-loading="loading" :data="tableData" stripe size="default" highlight-current-row>
        <el-table-column align="center" label="#" type="index" width="60" />
        <el-table-column align="center" prop="username" label="用户名" min-width="120" />
        <el-table-column align="center" prop="ip" label="IP 地址" min-width="140" />
        <el-table-column align="center" label="浏览器" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.browser || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" label="操作系统" width="110">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" type="success">{{ row.os || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" prop="loginTime" label="登录时间" min-width="160" />
        <el-table-column align="center" label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-permission="'monitor:online:kick'"
              type="danger"
              size="small"
              :icon="SwitchButton"
              @click="handleKick(row)"
            >
              踢出
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'


import { getOnlineUsers, kickUser } from '@/api/monitor'

const loading = ref(false)
const tableData = ref([])

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getOnlineUsers()
    if (res?.code === 200) tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleKick = (row) => {
  ElMessageBox.confirm(`确定强制踢出用户「${row.username}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await kickUser(row.userId)
    if (res?.code === 200) {
      ElMessage.success('已踢出')
      fetchList()
    } else {
      ElMessage.error(res?.msg || '操作失败')
    }
  }).catch(() => {})
}

onMounted(fetchList)
</script>

<style lang="scss" scoped>
.online-page { padding: 16px; }
.action-row { margin-bottom: 16px; }
.table-wrap { background: var(--el-bg-color, #fff); border-radius: 6px; padding: 16px; }
</style>
