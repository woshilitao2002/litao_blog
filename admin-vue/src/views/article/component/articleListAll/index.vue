<template>
  <div class="table-wrapper">
    <el-table
      v-loading="loading"
      :data="tableData"
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column label="序号" prop="id" width="55" />

          <el-table-column label="文章标题" prop="articleTitle" />

           <el-table-column label="文章描述" prop="articleDescription" />
      <el-table-column label="分类" width="120" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.category.categoryName" size="small">{{ scope.row.category.categoryName }}</el-tag>
          <span v-else class="no-data">-</span>
        </template>
      </el-table-column>

      <el-table-column label="标签" width="180" align="center">
        <template #default="{ row }">
          <div v-if="row.tagLists && row.tagLists.length > 0" class="tags-container">
            <el-tag
              v-for="(tag, index) in row.tagLists.slice(0, 2)"
              :key="tag.id"
              size="small"
              class="tag-item"
              :type="index % 2 === 0 ? 'primary' : 'success'"
            >
              {{ tag.tagName }}
            </el-tag>
            <el-tooltip
              v-if="row.tagLists.length > 2"
              :content="getTooltipContent(row.tagLists)"
              placement="top"
            >
              <el-tag size="small" class="tag-item">...</el-tag>
            </el-tooltip>
          </div>
          <span v-else class="no-data">-</span>
        </template>
      </el-table-column>

      <el-table-column label="作者" width="120" align="center">
        <template #default="{ row }">
          <div class="author-info">
            <el-avatar v-if="row.author.avatar" :src="minioUrl+row.author.avatar" size="small" />
            <el-avatar v-else size="small">{{ row.author.username ? row.author.username.charAt(0) : 'A' }}</el-avatar>
            <span class="author-name">{{ row.author.username || '-' }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="是否顶置" width="100" align="center">
        <template #default="{ row }">

          <div class="status-info">

            <el-icon v-if="row.isTop === 1" class="top-icon" color="#f56c6c">
              <StarFilled />
            </el-icon>
            <el-icon v-else class="top-icon" color="#c0c4cc">
              <Star />
            </el-icon>
            <el-switch
              v-model="row.isTop"
              :active-value="1"
              :inactive-value="2"
              @change="handleTopChange(row)"
            />
          </div>
        </template>
      </el-table-column>
      <el-table-column  label="状态" >
        <template #default="{ row }">
            <span v-if="row.status === 1">公开</span>
             <span v-else-if="row.status === 2">私密</span>
              <span v-else>草稿箱</span>
            </template>

      </el-table-column>
        <el-table-column  label="类型" >
        <template #default="{ row }">
            <span v-if="row.type === 1">原创</span>
             <span v-else-if="row.type === 2">转载</span>
              <span v-else>翻译</span>
            </template>

      </el-table-column>
      <el-table-column label="统计" width="120" align="center">
        <template #default="{ row }">
          <div class="stats-info">
            <div class="stat-item">
              <el-icon><View /></el-icon>
              <span>{{ row.viewCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <el-icon><Star /></el-icon>
              <span>{{ row.likeCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <span>评论: {{ row.commentCount || 0 }}</span>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="发布时间" width="160" align="center">
        <template #default="{ row }">
          <div class="time-info">
            <div>{{ formatDate(row.createTime) }}</div>
            <div class="time-ago">{{ getRelativeTime(row.createTime) }}</div>
          </div>
        </template>
      </el-table-column>
   <el-table-column label="修改时间" width="160" align="center">
        <template #default="{ row }">
          <div class="time-info">
            <div>{{ formatDate(row.updateTime) }}</div>
            <div class="time-ago">{{ getRelativeTime(row.updateTime) }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="180" align="center">
        <template #default="{ row }">
          <div class="action-buttons">
            <el-button
              type="primary"
              size="small"
              link
              @click="view(row)"
              v-if="row.status === '1'"
            >
              查看
            </el-button>
            <el-button
              type="warning"
              size="small"
              link
              @click="update(row)"
              v-if="row.status !== '3'"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { View, Star, StarFilled, Picture } from '@element-plus/icons-vue';
import { ref, onMounted } from 'vue';

const props = defineProps({
  tableData: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  minioUrl: {
    type: String,
    default: ''
  }
});

const emit = defineEmits([
  'selection-change',
  'view',
  'update',
  'delete',
  'top-change'
]);

// 处理选中行变化
const handleSelectionChange = (selection) => {
  emit('selection-change', selection);
};

// 查看文章
const view = (row) => {
  emit('view', row);
};

// 编辑文章
const update = (row) => {
  emit('update', row);
};

// 删除文章
const handleDelete = (row) => {
  emit('delete', row);
};

// 初始化标记，防止初始化时触发change事件
let isInitialized = ref(false);

// 处理置顶状态变化
const handleTopChange = (row) => {
  // 如果组件还未初始化完成，不触发事件
  if (!isInitialized.value) {
    return;
  }
  emit('top-change', row);
};

// 日期格式化
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
};

// 获取相对时间
const getRelativeTime = (date) => {
  if (!date) return '';
  const now = new Date();
  const target = new Date(date);
  const diff = now - target;

  const days = Math.floor(diff / (1000 * 60 * 60 * 24));
  const hours = Math.floor(diff / (1000 * 60 * 60));
  const minutes = Math.floor(diff / (1000 * 60));

  if (days > 0) return `${days}天前`;
  if (hours > 0) return `${hours}小时前`;
  if (minutes > 0) return `${minutes}分钟前`;
  return '刚刚';
};

// 获取所有标签内容用于tooltip
const getTooltipContent = (tags) => {
  return tags.map(tag => tag.tagName).join('、');
};

// 组件挂载后设置初始化标记
onMounted(() => {
  // 延迟设置初始化标记，确保所有子组件都已渲染完成
  setTimeout(() => {
    isInitialized.value = true;
  }, 100);
});
</script>

<style lang="scss" scoped>
.table-wrapper {
  margin-bottom: 20px;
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
      display: box;
      -webkit-box-orient: vertical;
      box-orient: vertical;
      -webkit-line-clamp: 2;
      line-clamp: 2;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .article-meta {
      .description {
        font-size: 12px;
        color: var(--el-text-color-secondary);
        line-height: 1.4;
        display: -webkit-box;
        display: box;
        -webkit-box-orient: vertical;
        box-orient: vertical;
        -webkit-line-clamp: 2;
        line-clamp: 2;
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

// 响应式布局
@media (max-width: 768px) {
  .article-info {
    flex-direction: column;

    .article-cover {
      width: 100%;
      height: 120px;
    }
  }
}
</style>