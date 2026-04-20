<template>

  <el-card>

    <div>
      <el-form :model="form" :inline="true">
        <el-form-item label="分类名称:">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称"></el-input>
        </el-form-item>

        <el-form-item>
          <el-button @click="search" type="primary" :icon="Search">搜索</el-button>
          <el-button @click="cSearch" :icon="Refresh">重置</el-button>

        </el-form-item>
      </el-form>
    </div>
    <el-row :gutter="10">
      <el-col :span="2" :xs="12" :sm="6" :md="3" :lg="2" :xl="1">
        <el-button v-role="['1']" @click="add" :icon="Plus" type="primary" plain>新增</el-button>
      </el-col>
      <el-col :span="2" :xs="12" :sm="6" :md="3" :lg="2" :xl="1">
          <el-button v-role="['1']" @click="batchDelete" type="danger" plain :disabled="selectedRows.length === 0" :icon="Delete">批量删除</el-button>
        </el-col>
    </el-row>
    <div style="margin-top: 15px;">

      <el-table v-loading="loading" :data="tableData" style="width: 100%;height: 100%;" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column align="center" label="编号" prop="id" width="80" />
        <el-table-column align="center" prop="categoryName" label="分类名称" min-width="180" />
        <el-table-column align="center" prop="createTime" label="创建日期">
          <template #default="scope">
              {{ dateFormatYmd(scope.row.createTime, 'YYYY-MM-DD HH:mm:ss') }}
          </template>
        </el-table-column>
        <el-table-column align="center" prop="updateTime" label="修改日期">
          <template #default="scope">
           {{ scope.row.updateTime && dateFormatYmd(scope.row.updateTime, 'YYYY-MM-DD HH:mm:ss') }}
          </template>
        </el-table-column>
        <el-table-column align="center" v-role="['1']" fixed="right" label="操作" width="120">
          <template #default="scope">
            <el-button  @click="update(scope.row)" type="text" size="small" style="margin-right: 5px;" :icon="Edit">
              修改
            </el-button>
            <el-button @click="handleClick(scope.row)" type="text" size="small" :icon="Delete" style="color: var(--el-color-danger);">
              删除
            </el-button>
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
            <el-form-item label="分类名称:" prop="categoryName">
          <el-input v-model="formList.categoryName" placeholder="请输入分类名称"></el-input>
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

</template>

<script setup>
import { ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ref, onMounted, getCurrentInstance, reactive, watch } from 'vue'
import {getCategoryList,addCategoryList,deleteCategoryList,getCategoryById,updateCategoryById} from '@/api/ArticleCategory'
const loading = ref(false)
const formRef = ref('')
const rules = reactive({
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
})
const dialogVisible = ref(false)
const title = ref('')
const { proxy } = getCurrentInstance()

const formList = ref({
  id: null,
  categoryName: null,
  createTime: '',
  updateTime: ''
})
const reset = () => {
  formList.value = {
    id: null,
    categoryName: null,
    createTime: '',
    updateTime: ''
  }
}
const form = ref({
  categoryName:'',

  pageNum: 1,
  pageSize: 10
})
const total = ref(0)

const tableData = ref([

      ])
const selectedRows = ref([])

// 处理选中行变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}
const cal = () => {
  dialogVisible.value = false
}
const add = () => {
  reset()
  dialogVisible.value = true
  title.value = "新增分类"
}
const search = () => {
  getList()
}
const update = (row) => {
  getCategoryById(row.id).then(res=>{
      title.value = "修改分类"
      dialogVisible.value = true
    formList.value = res.data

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
 getCategoryList(form.value).then(res=>{
console.log("获取分类列表",res);
total.value=res.data.total
tableData.value=res.data.records
loading.value = false
 })

}

const onSub = () => {
  formRef.value.validate(valid => {
    if (valid) {
      const data = formList.value
      if (data.id) {
      console.log("修改分类",data.id);
        updateCategoryById(data).then(res=>{
          console.log("修改成功",res);
             proxy.msgSuccess('修改成功')
               dialogVisible.value = false
                getList()
          getList()
        })

      } else {
        addCategoryList(formList.value).then(res=>{
          console.log("新增成功",res);
             proxy.msgSuccess('新增成功')
               dialogVisible.value = false
          getList()
        })

      }
    }
  })
}

const handleClick = (row) => {
  ElMessageBox.confirm(
    `确定要删除「${row.categoryName}」分类吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
      // 这里应该调用实际的批量删除API
      // 模拟API调用
      console.log("删除",row.id);

      deleteCategoryList(row.id).then(res=>{
        console.log("删除成功",res);
        proxy.msgSuccess('删除成功')
        getList()
      })

    }).catch(() => {
      proxy.msgInfo('已取消删除')
    })
}

// 批量删除函数
const batchDelete = () => {
  if (selectedRows.value.length === 0) {
    proxy.msgWarning('请先选择要删除的分类')
    return
  }

  // 存储要删除的分类ID
  const ids = selectedRows.value.map(row => row.id)
  const idList = selectedRows.value.map(row => row.id).join('、')
  const categoryList = selectedRows.value.map(row => row.categoryName).join('、')

  // 确认对话框
  ElMessageBox.confirm(
    `确定要删除选中的${selectedRows.value.length}个分类吗？\n删除的分类序号: ${idList}\n删除的分类名称: ${categoryList}`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 这里应该调用实际的批量删除API
    // 模拟API调用

    deleteCategoryList(ids).then(res=>{
      console.log("删除成功",res);
      proxy.msgSuccess('删除成功')
      getList()
    })

  }).catch(() => {
    proxy.msgInfo('已取消删除')
  })
}
const cSearch = () => {
  form.value = {
    categoryName: '',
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
@import url('../../assets/style/card.scss');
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