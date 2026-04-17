<!-- 
  ConfirmDialog 组件 - 确认对话框
  用于危险操作的二次确认，提供更好的交互反馈
  
  Props:
    - visible: Boolean, 是否显示
    - title: String, 标题
    - message: String, 提示消息
    - type: String, 类型 (warning/danger/info)
    - confirmText: String, 确认按钮文字
    - cancelText: String, 取消按钮文字
    - loading: Boolean, 确认按钮加载状态
    
  Events:
    - confirm: 确认事件
    - cancel: 取消事件
    - update:visible: 显示状态更新
-->
<template>
  <el-dialog
    v-model="dialogVisible"
    :title="title"
    width="420px"
    :close-on-click-modal="false"
    :close-on-press-escape="!loading"
    :show-close="!loading"
    class="confirm-dialog"
    @close="handleCancel"
  >
    <div class="confirm-content">
      <!-- 图标 -->
      <div class="confirm-icon" :class="type">
        <el-icon v-if="type === 'warning'"><Warning /></el-icon>
        <el-icon v-else-if="type === 'danger'"><CircleClose /></el-icon>
        <el-icon v-else><InfoFilled /></el-icon>
      </div>
      
      <!-- 消息内容 -->
      <div class="confirm-message">
        <p class="main-message">{{ message }}</p>
        <p v-if="subMessage" class="sub-message">{{ subMessage }}</p>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button 
          :disabled="loading"
          @click="handleCancel"
        >
          {{ cancelText }}
        </el-button>
        <el-button 
          :type="type === 'danger' ? 'danger' : 'primary'"
          :loading="loading"
          @click="handleConfirm"
        >
          {{ confirmText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'
import { Warning, CircleClose, InfoFilled } from '@element-plus/icons-vue'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 是否显示 */
  visible: {
    type: Boolean,
    default: false
  },
  /** 标题 */
  title: {
    type: String,
    default: '确认操作'
  },
  /** 提示消息 */
  message: {
    type: String,
    required: true
  },
  /** 副消息 */
  subMessage: {
    type: String,
    default: ''
  },
  /** 类型 */
  type: {
    type: String,
    default: 'warning',
    validator: (val) => ['warning', 'danger', 'info'].includes(val)
  },
  /** 确认按钮文字 */
  confirmText: {
    type: String,
    default: '确认'
  },
  /** 取消按钮文字 */
  cancelText: {
    type: String,
    default: '取消'
  },
  /** 加载状态 */
  loading: {
    type: Boolean,
    default: false
  }
})

/**
 * 事件定义
 */
const emit = defineEmits(['confirm', 'cancel', 'update:visible'])

/**
 * 对话框显示状态（双向绑定）
 */
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

/**
 * 处理确认
 */
const handleConfirm = () => {
  emit('confirm')
}

/**
 * 处理取消
 */
const handleCancel = () => {
  if (!props.loading) {
    emit('cancel')
    emit('update:visible', false)
  }
}
</script>

<style lang="scss" scoped>
.confirm-dialog {
  :deep(.el-dialog__header) {
    padding: 20px 24px 16px;
    border-bottom: 1px solid #f3f4f6;
  }
  
  :deep(.el-dialog__body) {
    padding: 24px;
  }
  
  :deep(.el-dialog__footer) {
    padding: 16px 24px 20px;
    border-top: 1px solid #f3f4f6;
  }
}

.confirm-content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.confirm-icon {
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .el-icon {
    font-size: 24px;
  }
  
  &.warning {
    background: rgba(250, 173, 20, 0.1);
    color: #faad14;
  }
  
  &.danger {
    background: rgba(255, 77, 79, 0.1);
    color: #ff4d4f;
  }
  
  &.info {
    background: rgba(24, 144, 255, 0.1);
    color: #1890ff;
  }
}

.confirm-message {
  flex: 1;
  padding-top: 4px;
  
  .main-message {
    font-size: 15px;
    color: #1f2937;
    line-height: 1.6;
    margin: 0;
  }
  
  .sub-message {
    font-size: 13px;
    color: #6b7280;
    line-height: 1.5;
    margin: 8px 0 0;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .confirm-dialog {
    :deep(.el-dialog) {
      width: 90% !important;
    }
  }
  
  .confirm-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .dialog-footer {
    flex-direction: column;
    
    .el-button {
      width: 100%;
      margin-left: 0;
    }
  }
}
</style>
