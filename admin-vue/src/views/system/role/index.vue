<template>
  <div>
    <el-card>
      <el-row>
        <el-col :span="6">
          <el-button v-permission="'system:role:add'" @click="openAdd" type="primary" :icon="Plus">新增角色</el-button>
        </el-col>
      </el-row>
      <el-table v-loading="loading" :data="tableData" style="margin-top:15px">
        <el-table-column align="center" label="序号" type="index" width="80" />
        <el-table-column align="center" prop="roleCode" label="角色编码" />
        <el-table-column align="center" prop="roleName" label="角色名称" />
        <el-table-column align="center" prop="description" label="描述" />
        <el-table-column align="center" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === '1' ? 'success' : 'danger'">
              {{ scope.row.status === '1' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" label="操作" width="300">
          <template #default="scope">
            <el-button v-permission="'system:role:assign'" type="warning" size="small" @click="openAssign(scope.row)">分配菜单</el-button>
            <el-button v-permission="'system:role:edit'" type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-popconfirm v-permission="'system:role:delete'" title="确定删除？" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑角色 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="角色编码"><el-input v-model="form.roleCode" /></el-form-item>
        <el-form-item label="角色名称"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="1">启用</el-radio>
            <el-radio value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单 -->
    <el-dialog v-model="menuVisible" title="分配菜单权限" width="480px" @opened="onDialogOpened">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        default-expand-all
        check-strictly
        @check="handleTreeCheck"
      >
        <template #default="{ data }">
          <span class="tree-node">
            <span>{{ data.menuName }}</span>
            <el-tag v-if="data.menuType === 'B'" size="small" type="warning" effect="plain" style="margin-left:6px">按钮</el-tag>
            <el-tag v-if="data.menuType === 'C'" size="small" type="success" effect="plain" style="margin-left:6px">页面</el-tag>
            <el-tag v-if="data.menuType === 'M'" size="small" effect="plain" style="margin-left:6px">目录</el-tag>
            <span v-if="data.perms" style="margin-left:6px;color:#909399;font-size:12px">{{ data.perms }}</span>
          </span>
        </template>
      </el-tree>
      <template #footer>
        <el-button @click="menuVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import http from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const menuVisible = ref(false)
const isEdit = ref(false)
const form = ref({ roleCode: '', roleName: '', description: '', status: '1' })
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)
const menuTreeRef = ref(null)

const fetchList = async () => {
  loading.value = true
  const res = await http.get('/sys/role/list')
  tableData.value = res.code === 200 ? res.data : []
  loading.value = false
}

const fetchMenuTree = async () => {
  const res = await http.get('/sys/menu/tree')
  menuTree.value = res.code === 200 ? res.data : []
}

const openAdd = () => {
  isEdit.value = false
  form.value = { roleCode: '', roleName: '', description: '', status: '1' }
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  const api = isEdit.value ? http.put('/sys/role', form.value) : http.post('/sys/role', form.value)
  const res = await api
  if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; fetchList() }
  else ElMessage.error(res.msg || '保存失败')
}

const handleDelete = async (id) => {
  const res = await http.delete(`/sys/role/${id}`)
  if (res.code === 200) { ElMessage.success('删除成功'); fetchList() }
  else ElMessage.error(res.msg || '删除失败')
}

const openAssign = async (row) => {
  currentRoleId.value = row.id
  const res = await http.get(`/sys/role/menuIds/${row.id}`)
  checkedMenuIds.value = res.code === 200 ? res.data : []
  await fetchMenuTree()
  menuVisible.value = true
  // 弹窗打开后手动回显选中状态
  await nextTick()
  menuTreeRef.value?.setCheckedKeys(checkedMenuIds.value)
}

const onDialogOpened = () => {
  // 确保回显
  menuTreeRef.value?.setCheckedKeys(checkedMenuIds.value)
}

// 勾选父节点时联动所有子节点（check-strictly 模式下需手动联动）
const handleTreeCheck = (node, checked) => {
  if (node.children?.length) {
    setChildrenChecked(node, checked)
  }
  // 如果有子节点全选，也自动勾选父节点
  if (node.parent && node.parent.id) {
    syncParentState(node.parent)
  }
}

const setChildrenChecked = (node, checked) => {
  node.children?.forEach(child => {
    checked
      ? menuTreeRef.value.setChecked(child.id, true)
      : menuTreeRef.value.setChecked(child.id, false)
    if (child.children?.length) setChildrenChecked(child, checked)
  })
}

const syncParentState = (parentNode) => {
  const allChecked = parentNode.children?.every(c => menuTreeRef.value.getCheckedKeys().includes(c.id))
  menuTreeRef.value.setChecked(parentNode.id, allChecked)
  if (parentNode.parent?.id) syncParentState(parentNode.parent)
}

const handleAssignMenus = async () => {
  const checked = menuTreeRef.value.getCheckedKeys()
  const res = await http.post('/sys/role/assignMenus', { roleId: currentRoleId.value, menuIds: checked })
  if (res.code === 200) {
    ElMessage.success('分配成功')
    menuVisible.value = false
    checkedMenuIds.value = checked
    fetchList()
  } else {
    ElMessage.error(res.msg || '分配失败')
  }
}

onMounted(() => { fetchList() })
</script>
