<template>
  <div class="sort-management">
    <el-card>

      <div>
        <el-form :model="form" :inline="true">
          <el-form-item :label="t('category.categoryName') + ':'">
            <el-input v-model="form.categoryName" :placeholder="t('category.inputCategoryName')"></el-input>
          </el-form-item>

          <el-form-item>
            <el-button @click="search" type="primary" :icon="Search">{{ t('btn.search') }}</el-button>
            <el-button @click="cSearch" :icon="Refresh">{{ t('btn.reset') }}</el-button>

          </el-form-item>
        </el-form>
      </div>
      <el-row :gutter="10">
        <el-col :span="2" :xs="12" :sm="6" :md="3" :lg="2" :xl="1">
          <el-button v-permission="'category:manage'" @click="add" :icon="Plus" type="primary" plain>{{ t('btn.add') }}</el-button>
        </el-col>
        <el-col :span="2" :xs="12" :sm="6" :md="3" :lg="2" :xl="1">
            <el-button v-permission="'category:delete'" @click="batchDelete" type="danger" plain :disabled="selectedRows.length === 0" :icon="Delete">{{ t('category.batchDelete') }}</el-button>
          </el-col>
      </el-row>
      <div style="margin-top: 15px;">

        <el-table v-loading="loading" :data="tableData" style="width: 100%;height: 100%;" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column align="center" label="ID" prop="id" width="80" />
          <el-table-column align="center" prop="categoryName" :label="t('category.categoryName')" min-width="180" />
          <el-table-column align="center" prop="createTime" :label="t('category.createTime')">
            <template #default="scope">
                {{ dateFormatYmd(scope.row.createTime, 'YYYY-MM-DD HH:mm:ss') }}
            </template>
          </el-table-column>
          <el-table-column align="center" prop="updateTime" :label="t('category.updateTime')">
            <template #default="scope">
             {{ scope.row.updateTime && dateFormatYmd(scope.row.updateTime, 'YYYY-MM-DD HH:mm:ss') }}
            </template>
          </el-table-column>
          <el-table-column align="center" v-permission="'category:delete'" fixed="right" :label="t('article.operation')" width="120">
            <template #default="scope">
              <el-button link @click="update(scope.row)" size="small" style="margin-right: 5px;" :icon="Edit">
                {{ t('btn.edit') }}
              </el-button>
              <el-button link @click="handleClick(scope.row)" size="small" :icon="Delete" style="color: var(--el-color-danger);">
                {{ t('btn.delete') }}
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
              <el-form-item :label="t('category.categoryName') + ':'" prop="categoryName">
            <el-input v-model="formList.categoryName" :placeholder="t('category.inputCategoryName')"></el-input>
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
import { ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ref, onMounted, getCurrentInstance, reactive, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import {getCategoryList,addCategoryList,deleteCategoryList,getCategoryById,updateCategoryById} from '@/api/ArticleCategory'
const { t } = useI18n()
const loading = ref(false)
const formRef = ref('')
const rules = reactive({
  categoryName: [
    { required: true, message: t('category.inputCategoryName'), trigger: 'blur' }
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
  title.value = t('category.addCategory')
}
const search = () => {
  getList()
}
const update = (row) => {
  getCategoryById(row.id).then(res=>{
      title.value = t('category.editCategory')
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
        updateCategoryById(data).then(res=>{
             proxy.msgSuccess(t('prompt.updateSuccess'))
               dialogVisible.value = false
                getList()
          getList()
        })

      } else {
        addCategoryList(formList.value).then(res=>{
             proxy.msgSuccess(t('prompt.createSuccess'))
               dialogVisible.value = false
          getList()
        })

      }
    }
  })
}

const handleClick = (row) => {
  ElMessageBox.confirm(
    `${t('category.deleteConfirm')}「${row.categoryName}」${t('category.deleteConfirmCategory')}`,
    t('article.deleteConfirmTitle'),
    {
      confirmButtonText: t('btn.confirmDelete'),
      cancelButtonText: t('btn.cancel'),
      type: 'warning'
    }
  ).then(() => {
      deleteCategoryList(row.id).then(res=>{
        proxy.msgSuccess(t('prompt.deleteSuccess'))
        getList()
      })

    }).catch(() => {
      proxy.msgInfo(t('category.cancelDelete'))
    })
}

// 批量删除函数
const batchDelete = () => {
  if (selectedRows.value.length === 0) {
    proxy.msgWarning(t('category.pleaseSelect'))
    return
  }

  // 存储要删除的分类ID
  const ids = selectedRows.value.map(row => row.id)
  const idList = selectedRows.value.map(row => row.id).join('、')
  const categoryList = selectedRows.value.map(row => row.categoryName).join('、')

  // 确认对话框
  ElMessageBox.confirm(
    `${t('category.deleteConfirm')}${selectedRows.value.length}${t('category.batchDelete')}？\n${t('category.categoryName')}: ${idList}\n${t('category.categoryName')}: ${categoryList}`,
    t('article.deleteConfirmTitle'),
    {
      confirmButtonText: t('btn.confirmDelete'),
      cancelButtonText: t('btn.cancel'),
      type: 'warning'
    }
  ).then(() => {
    // 这里应该调用实际的批量删除API
    // 模拟API调用

    deleteCategoryList(ids).then(res=>{
      proxy.msgSuccess(t('prompt.deleteSuccess'))
      getList()
    })

  }).catch(() => {
    proxy.msgInfo(t('category.cancelDelete'))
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