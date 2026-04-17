<!-- 
  PageHeader 组件 - 页面标题头部
  用于统一管理页面标题、面包屑和操作按钮区域
  
  Props:
    - title: String, 页面标题
    - subtitle: String, 副标题（可选）
    - showBack: Boolean, 是否显示返回按钮
    
  Slots:
    - extra: 右侧额外操作区域
    - breadcrumb: 自定义面包屑
-->
<template>
  <div class="page-header-component">
    <!-- 面包屑导航 -->
    <div v-if="showBreadcrumb" class="breadcrumb-wrapper">
      <slot name="breadcrumb">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-for="(item, index) in breadcrumbItems" :key="index">
            <span v-if="index === breadcrumbItems.length - 1">{{ item.title }}</span>
            <router-link v-else :to="item.path">{{ item.title }}</router-link>
          </el-breadcrumb-item>
        </el-breadcrumb>
      </slot>
    </div>
    
    <!-- 标题区域 -->
    <div class="header-content">
      <div class="title-section">
        <el-button 
          v-if="showBack" 
          class="back-btn" 
          :icon="ArrowLeft" 
          circle 
          @click="handleBack"
        />
        <div class="title-wrapper">
          <h1 class="page-title">{{ title }}</h1>
          <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
        </div>
      </div>
      
      <!-- 操作区域 -->
      <div class="extra-section">
        <slot name="extra"></slot>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 页面标题 */
  title: {
    type: String,
    required: true
  },
  /** 页面副标题 */
  subtitle: {
    type: String,
    default: ''
  },
  /** 是否显示返回按钮 */
  showBack: {
    type: Boolean,
    default: false
  },
  /** 是否显示面包屑 */
  showBreadcrumb: {
    type: Boolean,
    default: true
  },
  /** 自定义返回路径 */
  backPath: {
    type: String,
    default: ''
  }
})

const route = useRoute()
const router = useRouter()

/**
 * 根据路由自动生成面包屑项
 */
const breadcrumbItems = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched.map(item => ({
    title: item.meta.title,
    path: item.path
  }))
})

/**
 * 处理返回按钮点击
 */
const handleBack = () => {
  if (props.backPath) {
    router.push(props.backPath)
  } else {
    router.back()
  }
}
</script>

<style lang="scss" scoped>
.page-header-component {
  margin-bottom: 24px;
  
  .breadcrumb-wrapper {
    margin-bottom: 16px;
  }
  
  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding-bottom: 16px;
    border-bottom: 1px solid #f3f4f6;
  }
  
  .title-section {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .back-btn {
      flex-shrink: 0;
    }
    
    .title-wrapper {
      .page-title {
        font-size: 20px;
        font-weight: 600;
        color: #1f2937;
        margin: 0;
        position: relative;
        padding-left: 12px;
        
        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 4px;
          height: 20px;
          background: linear-gradient(180deg, #00a6a6, #00c9b1);
          border-radius: 2px;
        }
      }
      
      .page-subtitle {
        font-size: 14px;
        color: #6b7280;
        margin: 4px 0 0 12px;
      }
    }
  }
  
  .extra-section {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

/* 响应式布局 */
@media (max-width: 768px) {
  .page-header-component {
    .header-content {
      flex-direction: column;
      gap: 16px;
    }
    
    .title-section {
      .title-wrapper {
        .page-title {
          font-size: 18px;
        }
      }
    }
    
    .extra-section {
      width: 100%;
      justify-content: flex-start;
    }
  }
}
</style>
