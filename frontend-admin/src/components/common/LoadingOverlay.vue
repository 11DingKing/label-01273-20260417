<!-- 
  LoadingOverlay 组件 - 全局加载遮罩
  用于页面或区域加载时的状态展示，提供更好的用户体验
  
  Props:
    - visible: Boolean, 是否显示
    - text: String, 加载提示文字
    - fullscreen: Boolean, 是否全屏
    - background: String, 背景颜色
    
  使用示例:
    <LoadingOverlay :visible="loading" text="数据加载中..." />
-->
<template>
  <Transition name="fade">
    <div 
      v-show="visible" 
      class="loading-overlay"
      :class="{ fullscreen: fullscreen }"
      :style="{ background: background }"
    >
      <div class="loading-content">
        <!-- 加载动画 -->
        <div class="loading-spinner">
          <div class="spinner-ring"></div>
          <div class="spinner-ring"></div>
          <div class="spinner-ring"></div>
        </div>
        
        <!-- 加载文字 -->
        <p v-if="text" class="loading-text">{{ text }}</p>
        
        <!-- 加载进度（可选） -->
        <div v-if="showProgress" class="loading-progress">
          <div class="progress-bar" :style="{ width: progress + '%' }"></div>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup>
/**
 * 组件属性定义
 */
defineProps({
  /** 是否显示 */
  visible: {
    type: Boolean,
    default: false
  },
  /** 加载提示文字 */
  text: {
    type: String,
    default: '加载中...'
  },
  /** 是否全屏 */
  fullscreen: {
    type: Boolean,
    default: false
  },
  /** 背景颜色 */
  background: {
    type: String,
    default: 'rgba(255, 255, 255, 0.9)'
  },
  /** 是否显示进度 */
  showProgress: {
    type: Boolean,
    default: false
  },
  /** 进度值 (0-100) */
  progress: {
    type: Number,
    default: 0
  }
})
</script>

<style lang="scss" scoped>
.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  
  &.fullscreen {
    position: fixed;
    z-index: 9999;
  }
}

.loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

/* 三环加载动画 */
.loading-spinner {
  position: relative;
  width: 48px;
  height: 48px;
  
  .spinner-ring {
    position: absolute;
    border-radius: 50%;
    border: 3px solid transparent;
    animation: spin 1.2s cubic-bezier(0.5, 0, 0.5, 1) infinite;
    
    &:nth-child(1) {
      width: 48px;
      height: 48px;
      border-top-color: #00a6a6;
      animation-delay: -0.45s;
    }
    
    &:nth-child(2) {
      width: 36px;
      height: 36px;
      top: 6px;
      left: 6px;
      border-top-color: #00c9b1;
      animation-delay: -0.3s;
    }
    
    &:nth-child(3) {
      width: 24px;
      height: 24px;
      top: 12px;
      left: 12px;
      border-top-color: #52c41a;
      animation-delay: -0.15s;
    }
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  color: #4b5563;
  font-size: 14px;
  margin: 0;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.loading-progress {
  width: 200px;
  height: 4px;
  background: #e5e7eb;
  border-radius: 2px;
  overflow: hidden;
  
  .progress-bar {
    height: 100%;
    background: linear-gradient(90deg, #00a6a6, #00c9b1);
    border-radius: 2px;
    transition: width 0.3s ease;
  }
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
