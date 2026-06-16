<template>
  <div>
    <el-card>
      <el-row>
        <el-col :span="6">
          <el-button v-permission="'system:menu:add'" @click="openAdd(0)" type="primary" :icon="Plus">新增顶级菜单</el-button>
        </el-col>
      </el-row>
      <el-table v-loading="loading" :data="tableData" row-key="id" style="margin-top:15px" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column align="center" label="菜单名称" prop="menuName" width="200" />
        <el-table-column align="center" label="图标" prop="icon" width="100" />
        <el-table-column align="center" label="路由" prop="path" />
        <el-table-column align="center" label="权限标识" prop="perms" width="180" />
        <el-table-column align="center" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.menuType === 'M' ? '' : scope.row.menuType === 'C' ? 'success' : 'warning'" size="small">
              {{ scope.row.menuType === 'M' ? '目录' : scope.row.menuType === 'C' ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" label="排序" prop="sort" width="80" />
        <el-table-column align="center" label="操作" width="300">
          <template #default="scope">
            <el-button v-if="scope.row.menuType === 'M'" v-permission="'system:menu:add'" type="success" size="small" @click="openAdd(scope.row.id)">添加子菜单</el-button>
            <el-button v-permission="'system:menu:edit'" type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-popconfirm v-permission="'system:menu:delete'" title="确定删除？" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="菜单类型">
          <el-radio-group v-model="form.menuType" :disabled="isEdit">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="B">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'M'" label="父级菜单">
          <el-tree-select v-model="form.parentId" :data="parentOptions" :props="{ label: 'menuName', value: 'id' }" check-strictly placeholder="选择父菜单" style="width:100%" />
        </el-form-item>
        <el-form-item label="菜单名称"><el-input v-model="form.menuName" /></el-form-item>
        <el-form-item v-if="form.menuType !== 'B'" label="路由路径"><el-input v-model="form.path" /></el-form-item>
        <el-form-item v-if="form.menuType !== 'B'" label="图标"><el-input v-model="form.icon" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.perms" placeholder="如 article:delete" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import http from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ parentId: 0, menuName: '', path: '', icon: '', perms: '', menuType: 'C', sort: 0 })
const parentOptions = ref([])

const fetchList = async () => {
  loading.value = true
  const res = await http.get('/sys/menu/tree')
  tableData.value = res.code === 200 ? res.data : []
  loading.value = false
}

const fetchParents = async () => {
  const res = await http.get('/sys/menu/list')
  parentOptions.value = (res.code === 200 ? res.data : [])
}

const openAdd = (parentId) => {
  isEdit.value = false
  form.value = { parentId, menuName: '', path: '', icon: '', perms: '', menuType: 'C', sort: 0 }
  fetchParents()
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  fetchParents()
  dialogVisible.value = true
}

const handleSave = async () => {
  const api = isEdit.value ? http.put('/sys/menu', form.value) : http.post('/sys/menu', form.value)
  const res = await api
  if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; fetchList() }
  else ElMessage.error(res.msg || '保存失败')
}

const handleDelete = async (id) => {
  const res = await http.delete(`/sys/menu/${id}`)
  if (res.code === 200) { ElMessage.success('删除成功'); fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

onMounted(() => { fetchList() })
</script>
