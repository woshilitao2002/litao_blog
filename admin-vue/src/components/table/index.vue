<template>
  <div class="common-table-container">
    <el-table
      v-loading="loading"
      :data="tableData"
      style="width: 100%"
      :height="height"
      :max-height="maxHeight"
      :stripe="stripe"
      :border="border"
      :size="size"
      :fit="fit"
      :show-header="showHeader"
      :highlight-current-row="highlightCurrentRow"
      :current-row-key="currentRowKey"
      :row-key="rowKey"
      :empty-text="emptyText"
      :default-expand-all="defaultExpandAll"
      :expand-row-keys="expandRowKeys"
      :default-sort="defaultSort"
      :tooltip-effect="tooltipEffect"
      :show-summary="showSummary"
      :sum-text="sumText"
      :summary-method="summaryMethod"
      :span-method="spanMethod"
      :select-on-indeterminate="selectOnIndeterminate"
      :indent="indent"
      :lazy="lazy"
      :load="load"
      :tree-props="treeProps"
      @select="handleSelect"
      @select-all="handleSelectAll"
      @selection-change="handleSelectionChange"
      @cell-mouse-enter="handleCellMouseEnter"
      @cell-mouse-leave="handleCellMouseLeave"
      @cell-click="handleCellClick"
      @cell-dblclick="handleCellDblclick"
      @row-click="handleRowClick"
      @row-contextmenu="handleRowContextmenu"
      @row-dblclick="handleRowDblclick"
      @header-click="handleHeaderClick"
      @header-contextmenu="handleHeaderContextmenu"
      @sort-change="handleSortChange"
      @filter-change="handleFilterChange"
      @current-change="handleCurrentChange"
      @header-dragend="handleHeaderDragend"
      @expand-change="handleExpandChange"
    >
      <!-- 动态生成列 -->
      <template v-for="column in columns" :key="column.prop || column.type">
        <!-- 选择列 -->
        <el-table-column
          v-if="column.type === 'selection'"
          :type="column.type"
          :width="column.width || 55"
          :fixed="column.fixed"
          :resizable="column.resizable"
          :formatter="column.formatter"
          :show-overflow-tooltip="column.showOverflowTooltip"
          :align="column.align || 'center'"
          :header-align="column.headerAlign"
          :class-name="column.className"
          :label-class-name="column.labelClassName"
          :selectable="column.selectable"
          :reserve-selection="column.reserveSelection"
        />
        
        <!-- 索引列 -->
        <el-table-column
          v-else-if="column.type === 'index'"
          :type="column.type"
          :label="column.label || '序号'"
          :width="column.width || 60"
          :fixed="column.fixed"
          :resizable="column.resizable"
          :formatter="column.formatter"
          :show-overflow-tooltip="column.showOverflowTooltip"
          :align="column.align || 'center'"
          :header-align="column.headerAlign"
          :class-name="column.className"
          :label-class-name="column.labelClassName"
          :index="column.index"
        />
        
        <!-- 自定义插槽列 -->
        <el-table-column
          v-else-if="column.slot"
          :prop="column.prop"
          :label="column.label"
          :width="column.width"
          :min-width="column.minWidth"
          :fixed="column.fixed"
          :render-header="column.renderHeader"
          :sortable="column.sortable"
          :sort-method="column.sortMethod"
          :sort-by="column.sortBy"
          :sort-orders="column.sortOrders"
          :resizable="column.resizable"
          :formatter="column.formatter"
          :show-overflow-tooltip="column.showOverflowTooltip"
          :align="column.align || 'center'"
          :header-align="column.headerAlign"
          :class-name="column.className"
          :label-class-name="column.labelClassName"
          :filters="column.filters"
          :filter-placement="column.filterPlacement"
          :filter-multiple="column.filterMultiple"
          :filter-method="column.filterMethod"
          :filtered-value="column.filteredValue"
        >
          <template #default="scope">
            <slot :name="column.slot" :row="scope.row" :column="scope.column" :$index="scope.$index"></slot>
          </template>
        </el-table-column>
        
        <!-- 普通列 -->
        <el-table-column
          v-else
          :prop="column.prop"
          :label="column.label"
          :width="column.width"
          :min-width="column.minWidth"
          :fixed="column.fixed"
          :render-header="column.renderHeader"
          :sortable="column.sortable"
          :sort-method="column.sortMethod"
          :sort-by="column.sortBy"
          :sort-orders="column.sortOrders"
          :resizable="column.resizable"
          :formatter="column.formatter"
          :show-overflow-tooltip="column.showOverflowTooltip"
          :align="column.align || 'center'"
          :header-align="column.headerAlign"
          :class-name="column.className"
          :label-class-name="column.labelClassName"
          :filters="column.filters"
          :filter-placement="column.filterPlacement"
          :filter-multiple="column.filterMultiple"
          :filter-method="column.filterMethod"
          :filtered-value="column.filteredValue"
        />
      </template>
      
      <!-- 操作列 -->
      <el-table-column
        v-if="showActions"
        :label="actionConfig.label || '操作'"
        :width="actionConfig.width || 180"
        :fixed="actionConfig.fixed || 'right'"
        :align="actionConfig.align || 'center'"
      >
        <template #default="scope">
          <div class="action-buttons">
            <template v-for="(action, index) in getVisibleActions(scope.row)" :key="index">
              <el-tooltip
                v-if="action.tooltip"
                :content="action.tooltip"
                :placement="action.placement || 'top'"
                :effect="action.effect || 'dark'"
              >
                <el-button
                  :type="action.type || 'primary'"
                  :size="action.size || 'small'"
                  :icon="action.icon"
                  :disabled="action.disabled ? action.disabled(scope.row) : false"
                  :loading="action.loading ? action.loading(scope.row) : false"
                  link
                  @click="handleAction(action, scope.row, scope.$index)"
                >
                  {{ action.text }}
                </el-button>
              </el-tooltip>
              <el-button
                v-else
                :type="action.type || 'primary'"
                :size="action.size || 'small'"
                :icon="action.icon"
                :disabled="action.disabled ? action.disabled(scope.row) : false"
                :loading="action.loading ? action.loading(scope.row) : false"
                link
                @click="handleAction(action, scope.row, scope.$index)"
              >
                {{ action.text }}
              </el-button>
            </template>
          </div>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div v-if="showPagination" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :small="paginationSmall"
        :disabled="paginationDisabled"
        :background="paginationBackground"
        :layout="paginationLayout"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentPageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';

// 定义组件属性
const props = defineProps({
  // 表格数据
  tableData: {
    type: Array,
    default: () => []
  },
  // 表格列配置
  columns: {
    type: Array,
    required: true
  },
  // 是否显示加载状态
  loading: {
    type: Boolean,
    default: false
  },
  // 表格高度
  height: {
    type: [String, Number],
    default: undefined
  },
  // 表格最大高度
  maxHeight: {
    type: [String, Number],
    default: undefined
  },
  // 是否为斑马纹
  stripe: {
    type: Boolean,
    default: false
  },
  // 是否带有纵向边框
  border: {
    type: Boolean,
    default: true
  },
  // Table 的尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 列的宽度是否自撑开
  fit: {
    type: Boolean,
    default: true
  },
  // 是否显示表头
  showHeader: {
    type: Boolean,
    default: true
  },
  // 是否要高亮当前行
  highlightCurrentRow: {
    type: Boolean,
    default: false
  },
  // 当前行的 key
  currentRowKey: {
    type: [String, Number],
    default: undefined
  },
  // 行数据的 Key
  rowKey: {
    type: [String, Function],
    default: undefined
  },
  // 空数据时显示的文本内容
  emptyText: {
    type: String,
    default: '暂无数据'
  },
  // 是否默认展开所有行
  defaultExpandAll: {
    type: Boolean,
    default: false
  },
  // 可以通过该属性设置 Table 目前的展开行
  expandRowKeys: {
    type: Array,
    default: () => []
  },
  // 默认的排序列的 prop 和顺序
  defaultSort: {
    type: Object,
    default: () => ({})
  },
  // tooltip effect 属性
  tooltipEffect: {
    type: String,
    default: 'dark'
  },
  // 是否在表尾显示合计行
  showSummary: {
    type: Boolean,
    default: false
  },
  // 合计行第一列的文本
  sumText: {
    type: String,
    default: '合计'
  },
  // 自定义的合计计算方法
  summaryMethod: {
    type: Function,
    default: undefined
  },
  // 合并行或列的计算方法
  spanMethod: {
    type: Function,
    default: undefined
  },
  // 在多选表格中，当仅有部分行被选中时的行为
  selectOnIndeterminate: {
    type: Boolean,
    default: true
  },
  // 展示树形数据时，树节点的缩进
  indent: {
    type: Number,
    default: 16
  },
  // 是否懒加载子节点数据
  lazy: {
    type: Boolean,
    default: false
  },
  // 加载子节点数据的函数
  load: {
    type: Function,
    default: undefined
  },
  // 渲染嵌套数据的配置选项
  treeProps: {
    type: Object,
    default: () => ({
      hasChildren: 'hasChildren',
      children: 'children'
    })
  },
  
  // 操作列配置
  showActions: {
    type: Boolean,
    default: false
  },
  actionConfig: {
    type: Object,
    default: () => ({})
  },
  actions: {
    type: Array,
    default: () => []
  },
  
  // 分页配置
  showPagination: {
    type: Boolean,
    default: false
  },
  total: {
    type: Number,
    default: 0
  },
  page: {
    type: Number,
    default: 1
  },
  limit: {
    type: Number,
    default: 10
  },
  pageSizes: {
    type: Array,
    default: () => [10, 20, 30, 50, 100]
  },
  paginationSmall: {
    type: Boolean,
    default: false
  },
  paginationDisabled: {
    type: Boolean,
    default: false
  },
  paginationBackground: {
    type: Boolean,
    default: true
  },
  paginationLayout: {
    type: String,
    default: 'total, sizes, prev, pager, next, jumper'
  }
});

// 定义事件
const emit = defineEmits([
  'select',
  'select-all',
  'selection-change',
  'cell-mouse-enter',
  'cell-mouse-leave',
  'cell-click',
  'cell-dblclick',
  'row-click',
  'row-contextmenu',
  'row-dblclick',
  'header-click',
  'header-contextmenu',
  'sort-change',
  'filter-change',
  'current-change',
  'header-dragend',
  'expand-change',
  'action',
  'size-change',
  'page-change'
]);

// 计算当前页和每页条数
const currentPage = computed({
  get: () => props.page,
  set: (val) => {
    emit('page-change', val, props.pageSize);
  }
});

const pageSize = computed({
  get: () => props.limit,
  set: (val) => {
    emit('size-change', val);
  }
});

// 处理表格事件
const handleSelect = (selection, row) => {
  emit('select', selection, row);
};

const handleSelectAll = (selection) => {
  emit('select-all', selection);
};

const handleSelectionChange = (selection) => {
  emit('selection-change', selection);
};

const handleCellMouseEnter = (row, column, cell, event) => {
  emit('cell-mouse-enter', row, column, cell, event);
};

const handleCellMouseLeave = (row, column, cell, event) => {
  emit('cell-mouse-leave', row, column, cell, event);
};

const handleCellClick = (row, column, cell, event) => {
  emit('cell-click', row, column, cell, event);
};

const handleCellDblclick = (row, column, cell, event) => {
  emit('cell-dblclick', row, column, cell, event);
};

const handleRowClick = (row, column, event) => {
  emit('row-click', row, column, event);
};

const handleRowContextmenu = (row, column, event) => {
  emit('row-contextmenu', row, column, event);
};

const handleRowDblclick = (row, column, event) => {
  emit('row-dblclick', row, column, event);
};

const handleHeaderClick = (column, event) => {
  emit('header-click', column, event);
};

const handleHeaderContextmenu = (column, event) => {
  emit('header-contextmenu', column, event);
};

const handleSortChange = (sort) => {
  emit('sort-change', sort);
};

const handleFilterChange = (filters) => {
  emit('filter-change', filters);
};

const handleCurrentChange = (currentRow, oldCurrentRow) => {
  emit('current-change', currentRow, oldCurrentRow);
};

const handleHeaderDragend = (newWidth, oldWidth, column, event) => {
  emit('header-dragend', newWidth, oldWidth, column, event);
};

const handleExpandChange = (row, expandedRows) => {
  emit('expand-change', row, expandedRows);
};

// 处理操作按钮
const getVisibleActions = (row) => {
  if (!props.actions) return [];
  
  return props.actions.filter(action => {
    if (action.show === false) return false;
    if (typeof action.show === 'function') {
      return action.show(row);
    }
    return true;
  });
};

const handleAction = (action, row, index) => {
  if (typeof action.handler === 'function') {
    action.handler(row, index);
  } else {
    emit('action', action, row, index);
  }
};

// 处理分页事件
const handleSizeChange = (size) => {
  emit('size-change', size);
};

const handleCurrentPageChange = (page) => {
  emit('page-change', page, pageSize.value);
};
</script>

<style lang="scss" scoped>
.common-table-container {
  margin-bottom: 20px;
  
  .action-buttons {
    display: flex;
    gap: 6px;
    justify-content: center;
    flex-wrap: wrap;
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>