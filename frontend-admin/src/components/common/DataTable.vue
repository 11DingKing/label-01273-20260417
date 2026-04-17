<!-- 
  DataTable 组件 - 通用数据表格
  封装 Element Plus 表格，提供统一的表格展示和分页功能
  
  Props:
    - data: Array, 表格数据
    - columns: Array, 列配置
    - loading: Boolean, 加载状态
    - total: Number, 总条数
    - pageSize: Number, 每页条数
    - currentPage: Number, 当前页码
    - showSelection: Boolean, 是否显示多选列
    - showIndex: Boolean, 是否显示序号列
    
  Events:
    - page-change: 页码变化
    - size-change: 每页条数变化
    - selection-change: 选择项变化
    - row-click: 行点击
-->
<template>
  <div class="data-table-component">
    <!-- 表格 -->
    <el-table
      ref="tableRef"
      v-loading="loading"
      :data="data"
      :border="border"
      :stripe="stripe"
      :highlight-current-row="highlightCurrentRow"
      style="width: 100%"
      @selection-change="handleSelectionChange"
      @row-click="handleRowClick"
    >
      <!-- 多选列 -->
      <el-table-column 
        v-if="showSelection" 
        type="selection" 
        width="55" 
        align="center"
      />
      
      <!-- 序号列 -->
      <el-table-column 
        v-if="showIndex" 
        type="index" 
        label="序号" 
        width="60" 
        align="center"
        :index="indexMethod"
      />
      
      <!-- 动态列 -->
      <el-table-column
        v-for="column in columns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :width="column.width"
        :min-width="column.minWidth"
        :align="column.align || 'left'"
        :fixed="column.fixed"
        :sortable="column.sortable"
        :show-overflow-tooltip="column.showOverflowTooltip !== false"
      >
        <template #default="scope">
          <!-- 自定义插槽 -->
          <slot 
            v-if="column.slot" 
            :name="column.slot" 
            :row="scope.row" 
            :index="scope.$index"
          ></slot>
          
          <!-- 标签类型 -->
          <template v-else-if="column.type === 'tag'">
            <el-tag 
              :type="getTagType(scope.row[column.prop], column.tagMap)"
              size="small"
            >
              {{ getTagLabel(scope.row[column.prop], column.tagMap) }}
            </el-tag>
          </template>
          
          <!-- 日期类型 -->
          <template v-else-if="column.type === 'date'">
            {{ formatDate(scope.row[column.prop], column.format) }}
          </template>
          
          <!-- 金额类型 -->
          <template v-else-if="column.type === 'money'">
            <span class="text-salary">{{ formatMoney(scope.row[column.prop]) }}</span>
          </template>
          
          <!-- 默认展示 -->
          <template v-else>
            {{ scope.row[column.prop] ?? '-' }}
          </template>
        </template>
      </el-table-column>
      
      <!-- 操作列 -->
      <el-table-column 
        v-if="$slots.operation" 
        label="操作" 
        :width="operationWidth"
        :fixed="operationFixed"
        align="center"
      >
        <template #default="scope">
          <div class="table-operations">
            <slot name="operation" :row="scope.row" :index="scope.$index"></slot>
          </div>
        </template>
      </el-table-column>
      
      <!-- 空状态 -->
      <template #empty>
        <div class="empty-state">
          <el-empty description="暂无数据" />
        </div>
      </template>
    </el-table>
    
    <!-- 分页 -->
    <div v-if="showPagination && total > 0" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPageValue"
        v-model:page-size="pageSizeValue"
        :page-sizes="pageSizes"
        :total="total"
        :background="true"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { dayjs } from 'element-plus'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 表格数据 */
  data: {
    type: Array,
    default: () => []
  },
  /** 列配置 */
  columns: {
    type: Array,
    required: true
  },
  /** 加载状态 */
  loading: {
    type: Boolean,
    default: false
  },
  /** 总条数 */
  total: {
    type: Number,
    default: 0
  },
  /** 每页条数 */
  pageSize: {
    type: Number,
    default: 10
  },
  /** 当前页码 */
  currentPage: {
    type: Number,
    default: 1
  },
  /** 每页条数选项 */
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50, 100]
  },
  /** 是否显示多选列 */
  showSelection: {
    type: Boolean,
    default: false
  },
  /** 是否显示序号列 */
  showIndex: {
    type: Boolean,
    default: false
  },
  /** 是否显示分页 */
  showPagination: {
    type: Boolean,
    default: true
  },
  /** 是否显示边框 */
  border: {
    type: Boolean,
    default: false
  },
  /** 是否显示斑马纹 */
  stripe: {
    type: Boolean,
    default: true
  },
  /** 是否高亮当前行 */
  highlightCurrentRow: {
    type: Boolean,
    default: true
  },
  /** 操作列宽度 */
  operationWidth: {
    type: [String, Number],
    default: 'auto'
  },
  /** 操作列是否固定 */
  operationFixed: {
    type: [Boolean, String],
    default: 'right'
  }
})

/**
 * 事件定义
 */
const emit = defineEmits([
  'page-change', 
  'size-change', 
  'selection-change', 
  'row-click',
  'update:currentPage',
  'update:pageSize'
])

/** 表格引用 */
const tableRef = ref(null)

/** 当前页码（支持v-model） */
const currentPageValue = computed({
  get: () => props.currentPage,
  set: (val) => emit('update:currentPage', val)
})

/** 每页条数（支持v-model） */
const pageSizeValue = computed({
  get: () => props.pageSize,
  set: (val) => emit('update:pageSize', val)
})

/**
 * 序号计算方法
 * @param {number} index - 当前行索引
 */
const indexMethod = (index) => {
  return (props.currentPage - 1) * props.pageSize + index + 1
}

/**
 * 获取标签类型
 * @param {any} value - 值
 * @param {Object} tagMap - 标签映射
 */
const getTagType = (value, tagMap) => {
  return tagMap?.[value]?.type || 'info'
}

/**
 * 获取标签文本
 * @param {any} value - 值
 * @param {Object} tagMap - 标签映射
 */
const getTagLabel = (value, tagMap) => {
  return tagMap?.[value]?.label || value
}

/**
 * 格式化日期
 * @param {string} value - 日期值
 * @param {string} format - 格式
 */
const formatDate = (value, format = 'YYYY-MM-DD HH:mm:ss') => {
  if (!value) return '-'
  return dayjs(value).format(format)
}

/**
 * 格式化金额
 * @param {number} value - 金额
 */
const formatMoney = (value) => {
  if (value === null || value === undefined) return '-'
  return `¥${Number(value).toLocaleString()}`
}

/**
 * 处理选择项变化
 */
const handleSelectionChange = (selection) => {
  emit('selection-change', selection)
}

/**
 * 处理行点击
 */
const handleRowClick = (row, column, event) => {
  emit('row-click', row, column, event)
}

/**
 * 处理页码变化
 */
const handlePageChange = (page) => {
  emit('page-change', page)
}

/**
 * 处理每页条数变化
 */
const handleSizeChange = (size) => {
  emit('size-change', size)
}

// 暴露方法供父组件调用
defineExpose({
  /** 清除选择 */
  clearSelection: () => tableRef.value?.clearSelection(),
  /** 切换行选择状态 */
  toggleRowSelection: (row, selected) => tableRef.value?.toggleRowSelection(row, selected),
  /** 获取表格引用 */
  getTableRef: () => tableRef.value
})
</script>

<style lang="scss" scoped>
.data-table-component {
  .empty-state {
    padding: 40px 0;
  }
  
  .table-operations {
    display: flex;
    justify-content: center;
    gap: 8px;
    flex-wrap: wrap;
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    padding: 20px 0 0;
  }
  
  .text-salary {
    color: #ff6b35;
    font-weight: 600;
  }
}
</style>
