<template>
 <el-card class="content-card">
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :model="form" :inline="true" size="default">
          <el-form-item label="文章标题:">
            <el-input
              v-model="form.articleTitle"
              placeholder="搜索文章标题"
              style="width: 260px;"
              :prefix-icon="Search"
              clearable
            ></el-input>
          </el-form-item>
           <el-form-item label="文章分类:">
            <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 160px;" clearable>

              <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id">

              </el-option>
            </el-select>
          </el-form-item>


              <el-form-item label="是否顶置:">
            <el-select v-model="form.isTop" placeholder="是否顶置" style="width: 140px;" clearable>
              <el-option label="顶置" value="1"></el-option>
              <el-option label="取消顶置" value="2"></el-option>

            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="search" type="primary">搜索</el-button>
            <el-button @click="resetSearch" :icon="Refresh">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 操作按钮区域 -->
      <!-- <div class="action-bar">
        <div class="action-left">
          <el-button
            type="danger"
            plain
            :disabled="selectedRows.length === 0"
            :icon="Delete"
            @click="batchDelete"
          >
            批量删除 ({{ selectedRows.length }})
          </el-button>
        </div>

      </div> -->

      <!-- 文章列表表格 -->
      <div class="table-container">
        <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
    <el-tab-pane label="所有文章" :name="0">
      <article-list-all
        :table-data="tableData"
        :loading="loading"
        :minio-url="minioUrl"
        @selection-change="handleSelectionChange"
        @view="view"
        @update="update"
        @delete="handleDelete"
        @top-change="handleTopChange"
      />
    </el-tab-pane>
    <el-tab-pane label="公开文章" :name="1">
      <article-list-all
        :table-data="tableData"
        :loading="loading"
        :minio-url="minioUrl"
        @selection-change="handleSelectionChange"
        @view="view"
        @update="update"
        @delete="handleDelete"
        @top-change="handleTopChange"
      />
    </el-tab-pane>
    <el-tab-pane label="私密文章" :name="2">
      <article-list-all
        :table-data="tableData"
        :loading="loading"
        :minio-url="minioUrl"
        @selection-change="handleSelectionChange"
        @view="view"
        @update="update"
        @delete="handleDelete"
        @top-change="handleTopChange"
      />
    </el-tab-pane>
    <el-tab-pane label="草稿箱" :name="3">
      <article-list-all
        :table-data="tableData"
        :loading="loading"
        :minio-url="minioUrl"
        @selection-change="handleSelectionChange"
        @view="view"
        @update="update"
        @delete="handleDelete"
        @top-change="handleTopChange"
      />
    </el-tab-pane>
  </el-tabs>
      </div>

      <!-- 分页组件 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="form.pageNum"
          v-model:page-size="form.pageSize"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        ></el-pagination>
      </div>


    </el-card>
</template>

<script setup>
import ArticleListAll from './component/articleListAll/index.vue'
import { Search, Refresh } from '@element-plus/icons-vue';
import { ElMessageBox, ElMessage } from 'element-plus';
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getCategoryDict } from '@/api/ArticleCategory';
import { getTagDictionary } from '@/api/ArticleTag';
import { getArticleList, deleteArticle, updateArticleTop } from '@/api/article';
import { getMinioUrl } from '@/utils/resourceUtils';

const router = useRouter();
const minioUrl = getMinioUrl();
// 数据加载状态
const loading = ref(false);

// 表格数据
const tableData = ref([]);
const activeName = ref(0)
const handleClick = (tab, event) => {


form.status=tab.props.name


  // 切换选项卡时重置页码并重新获取数据

  getList();
}
// 分类和标签列表
const categoryList = ref([]);
const tagList = ref([]);

// 分页相关
const total = ref(0);

// 选中行数据
const selectedRows = ref([]);

// 搜索表单
const form = reactive({
  articleTitle: '',
  categoryId: '',

  status: 0,
  isTop:'',
  pageNum: 1,
  pageSize: 10
});

// 获取文章列表
const getList = async () => {
  loading.value = true;
const res = await getArticleList(form);


    total.value = res.data.total || 0;
    tableData.value = res.data.records || [];
     loading.value = false;
};

// 搜索
const search = () => {

  getList();
};

// 重置搜索
const resetSearch = () => {
  activeName.value = 0; // 重置到"所有文章"选项卡
  Object.assign(form, {
    articleTitle: '',
    categoryId: '',

    isTop: '',
    status: '',
    pageNum: 1
  });
  getList();
};

// 处理选中行变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection;
};

// 分页大小变化
const handleSizeChange = (size) => {
  form.pageSize = size;
  getList();
};



// 当前页码变化
const handleCurrentChange = (current) => {
  form.pageNum = current;
  getList();
};



// 查看文章
const view = (row) => {
  router.push(`/article/articleView/${row.id}`);
};

// 编辑文章
const update = (row) => {
  router.push(`/article/editArticle/?articleId=${row.id}`);
};

// 删除文章
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除文章「${row.articleTitle}」吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteArticle(row.id);
      ElMessage.success('删除成功');
      getList();
    } catch (error) {
      console.error('删除失败:', error);
      ElMessage.error('删除失败');
    }
  }).catch(() => {
    // 用户取消删除
  });
};



// 处理置顶状态变化
const handleTopChange = async (row) => {
  try {
    await updateArticleTop({
      id: row.id,
      isTop: row.isTop
    });
    ElMessage.success('更新成功');
  } catch (error) {
    console.error('更新置顶状态失败:', error);
    row.isTop = row.isTop === '1' ? '2' : '1'; // 回滚状态
    ElMessage.error('更新失败');
  }
};



// 初始化
onMounted( () => {
getList();
  Promise.all([getCategoryDict(), getTagDictionary()])
    .then(([categoryResponse,tagResponse]) => {
      // console.log("分类接口返回数据",categoryList);
      // console.log("标签接口返回数据",tagList);

      // 假设接口返回的数据结构是 {data: [...]}
      categoryList.value = categoryResponse.data || [];
      tagList.value = tagResponse.data || [];

    })
    .catch(error => {
      ElMessage.error('获取分类和标签数据失败');
    });
});
</script>

<style lang="scss" scoped>


.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  .header-title {
    h2 {
      margin: 0 0 4px 0;
      font-size: 24px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }

    .subtitle {
      color: var(--el-text-color-secondary);
      font-size: 14px;
    }
  }
}

.content-card {
  border-radius: 8px;
  box-shadow: var(--el-box-shadow-lighter);
  background-color: var(--el-bg-color);
  border: 1px solid var(--el-border-color-light);

  :deep(.el-card__body) {
    padding: 20px;
  }
}

.search-area {
  margin-bottom: 16px;

  .el-form {
    .el-form-item {
      margin-bottom: 16px;
      margin-right: 16px;
    }
  }
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background-color: var(--el-fill-color-lighter);
  border-radius: 4px;
  border: 1px solid var(--el-border-color-lighter);

  .action-left {
    .el-button {
      border-radius: 4px;
    }
  }

  .action-right {
    .total-info {
      font-size: 14px;
      color: var(--el-text-color-regular);
    }
  }
}

.table-container {
  .article-table {
    border-radius: 4px;
    overflow: scroll;

    :deep(.el-table__header-wrapper) {
      background-color: var(--el-fill-color-light);
    }

    :deep(.el-table__row) {
      &:hover {
        background-color: var(--el-fill-color-extra-light);
      }
    }

    :deep(.el-table__body-wrapper) {
      background-color: var(--el-bg-color);
    }
  }

  .article-info {
    display: flex;
    align-items: flex-start;
    gap: 12px;

    .article-cover {
      flex-shrink: 0;
      width: 80px;
      height: 60px;
      border-radius: 6px;
      overflow: hidden;
      background-color: var(--el-fill-color);
      border: 1px solid var(--el-border-color-lighter);

      .el-image {
        width: 100%;
        height: 100%;
        border-radius: 6px;
      }

      .image-placeholder {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: var(--el-text-color-placeholder);
      }
    }

    .article-details {
      flex: 1;
      min-width: 0;

      .article-title {
        font-weight: 500;
        font-size: 14px;
        color: var(--el-text-color-primary);
        margin-bottom: 4px;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-box-orient: vertical;
        -webkit-line-clamp: 2;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .article-meta {
        .description {
          font-size: 12px;
          color: var(--el-text-color-secondary);
          line-height: 1.4;
          display: -webkit-box;
          -webkit-box-orient: vertical;
          -webkit-line-clamp: 2;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }
    }
  }

  .tags-container {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
    justify-content: center;

    .tag-item {
      margin-bottom: 4px;
    }
  }

  .no-data {
    color: var(--el-text-color-placeholder);
    font-size: 13px;
  }

  .author-info {
    display: flex;
    align-items: center;
    gap: 6px;
    justify-content: center;

    .author-name {
      font-size: 13px;
      color: var(--el-text-color-regular);
      max-width: 60px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .status-info {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;

    .top-icon {
      font-size: 14px;
    }
  }

  .stats-info {
    .stat-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-bottom: 4px;
      justify-content: center;

      .el-icon {
        color: var(--el-text-color-placeholder);
      }
    }
  }

  .time-info {
    font-size: 12px;

    > div:first-child {
      color: var(--el-text-color-regular);
      margin-bottom: 2px;
    }

    .time-ago {
      color: var(--el-text-color-secondary);
    }
  }

  .action-buttons {
    display: flex;
    gap: 6px;
    justify-content: center;

    .el-button {
      padding: 5px;
    }
  }

  .all-tags {
    max-height: 200px;
    overflow-y: auto;

    .tag-item {
      margin-bottom: 6px;
    }
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

// 响应式布局
@media (max-width: 768px) {


  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    margin-bottom: 15px;

    .header-title h2 {
      font-size: 20px;
    }
  }

  .search-area {
    .el-form {
      flex-direction: column;
      align-items: stretch;

      .el-form-item {
        margin-right: 0;
        margin-bottom: 10px;

        .el-input,
        .el-select {
          width: 100% !important;
        }
      }
    }
  }

  .action-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }

  .table-container {
    .article-info {
      flex-direction: column;

      .article-cover {
        width: 100%;
        height: 120px;
      }
    }
  }
}
</style>