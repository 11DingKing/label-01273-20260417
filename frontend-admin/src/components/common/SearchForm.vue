<!-- 
  SearchForm 组件 - 通用搜索表单
  用于表格数据的筛选搜索，支持展开/收起高级搜索
  
  Props:
    - model: Object, 表单数据模型
    - loading: Boolean, 搜索加载状态
    
  Events:
    - search: 搜索事件
    - reset: 重置事件
    
  Slots:
    - default: 基础搜索项
    - advanced: 高级搜索项（展开后显示）
-->
<template>
  <div class="search-form-component">
    <el-form 
      ref="formRef"
      :model="model" 
      :inline="true" 
      class="search-form"
      @submit.prevent="handleSearch"
    >
      <!-- 基础搜索项 -->
      <div class="search-items">
        <slot></slot>
        
        <!-- 高级搜索项（展开后显示） -->
        <transition name="fade">
          <div v-if="showAdvanced" class="advanced-items">
            <slot name="advanced"></slot>
          </div>
        </transition>
      </div>
      
      <!-- 操作按钮 -->
      <div class="search-actions">
        <el-button 
          type="primary" 
          :icon="Search" 
          :loading="loading"
          @click="handleSearch"
        >
          搜索
        </el-button>
        <el-button :icon="Refresh" @click="handleReset">
          重置
        </el-button>
        <el-button 
          v-if="$slots.advanced" 
          link 
          type="primary"
          @click="toggleAdvanced"
        >
          {{ showAdvanced ? '收起' : '展开' }}
          <el-icon class="expand-icon" :class="{ expanded: showAdvanced }">
            <ArrowDown />
          </el-icon>
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search, Refresh, ArrowDown } from '@element-plus/icons-vue'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 表单数据模型 */
  model: {
    type: Object,
    required: true
  },
  /** 搜索加载状态 */
  loading: {
    type: Boolean,
    default: false
  }
})

/**
 * 事件定义
 */
const emit = defineEmits(['search', 'reset'])

/** 表单引用 */
const formRef = ref(null)
/** 是否显示高级搜索 */
const showAdvanced = ref(false)

/**
 * 切换高级搜索显示状态
 */
const toggleAdvanced = () => {
  showAdvanced.value = !showAdvanced.value
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  emit('search')
}

/**
 * 处理重置
 */
const handleReset = () => {
  formRef.value?.resetFields()
  emit('reset')
}

// 暴露方法供父组件调用
defineExpose({
  resetFields: () => formRef.value?.resetFields()
})
</script>

<style lang="scss" scoped>
.search-form-component {
  .search-form {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px;
    background: #f1f5f9;
    border-radius: 8px;
    margin-bottom: 16px;
  }
  
  .search-items {
    flex: 1;
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    
    :deep(.el-form-item) {
      margin-bottom: 0;
      margin-right: 0;
    }
    
    :deep(.el-input),
    :deep(.el-select) {
      width: 200px;
    }
  }
  
  .advanced-items {
    width: 100%;
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 8px;
    padding-top: 12px;
    border-top: 1px dashed #e5e7eb;
  }
  
  .search-actions {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;
    
    .expand-icon {
      margin-left: 4px;
      transition: transform 0.3s;
      
      &.expanded {
        transform: rotate(180deg);
      }
    }
  }
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .search-form-component {
    .search-form {
      flex-direction: column;
    }
    
    .search-items {
      :deep(.el-input),
      :deep(.el-select) {
        width: 100%;
      }
    }
    
    .search-actions {
      width: 100%;
      justify-content: flex-start;
    }
  }
}
</style>
