<!-- 
  EmptyState 组件 - 空状态展示
  用于列表无数据、搜索无结果等场景的友好提示
  
  Props:
    - type: String, 类型 (default/search/error/network)
    - title: String, 标题
    - description: String, 描述
    - showAction: Boolean, 是否显示操作按钮
    - actionText: String, 操作按钮文字
    
  Events:
    - action: 操作按钮点击事件
-->
<template>
  <div class="empty-state-component">
    <!-- 图标 -->
    <div class="empty-icon" :class="type">
      <el-icon v-if="type === 'default'"><Folder /></el-icon>
      <el-icon v-else-if="type === 'search'"><Search /></el-icon>
      <el-icon v-else-if="type === 'error'"><WarningFilled /></el-icon>
      <el-icon v-else-if="type === 'network'"><Connection /></el-icon>
      <el-icon v-else><Document /></el-icon>
    </div>
    
    <!-- 标题 -->
    <h3 class="empty-title">{{ displayTitle }}</h3>
    
    <!-- 描述 -->
    <p class="empty-description">{{ displayDescription }}</p>
    
    <!-- 操作按钮 -->
    <el-button 
      v-if="showAction" 
      type="primary"
      @click="$emit('action')"
    >
      {{ actionText }}
    </el-button>
    
    <!-- 额外内容插槽 -->
    <div v-if="$slots.extra" class="empty-extra">
      <slot name="extra"></slot>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Folder, Search, WarningFilled, Connection, Document } from '@element-plus/icons-vue'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 类型 */
  type: {
    type: String,
    default: 'default',
    validator: (val) => ['default', 'search', 'error', 'network'].includes(val)
  },
  /** 标题 */
  title: {
    type: String,
    default: ''
  },
  /** 描述 */
  description: {
    type: String,
    default: ''
  },
  /** 是否显示操作按钮 */
  showAction: {
    type: Boolean,
    default: false
  },
  /** 操作按钮文字 */
  actionText: {
    type: String,
    default: '刷新页面'
  }
})

/**
 * 事件定义
 */
defineEmits(['action'])

/**
 * 默认标题配置
 */
const defaultTitles = {
  default: '暂无数据',
  search: '未找到结果',
  error: '出错了',
  network: '网络异常'
}

/**
 * 默认描述配置
 */
const defaultDescriptions = {
  default: '当前列表为空，请稍后再试',
  search: '尝试修改搜索条件或清除筛选',
  error: '系统发生了一些问题，请稍后重试',
  network: '请检查您的网络连接后重试'
}

/**
 * 显示的标题
 */
const displayTitle = computed(() => {
  return props.title || defaultTitles[props.type]
})

/**
 * 显示的描述
 */
const displayDescription = computed(() => {
  return props.description || defaultDescriptions[props.type]
})
</script>

<style lang="scss" scoped>
.empty-state-component {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 24px;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  
  .el-icon {
    font-size: 40px;
  }
  
  &.default {
    background: #f3f4f6;
    color: #9ca3af;
  }
  
  &.search {
    background: #e0f2fe;
    color: #0284c7;
  }
  
  &.error {
    background: #fee2e2;
    color: #dc2626;
  }
  
  &.network {
    background: #fef3c7;
    color: #d97706;
  }
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px;
}

.empty-description {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 24px;
  max-width: 300px;
  line-height: 1.6;
}

.empty-extra {
  margin-top: 16px;
}
</style>
