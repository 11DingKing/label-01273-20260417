<!-- 
  JobCard 组件 - 职位卡片
  用于展示职位信息，包括职位标题、薪资、标签、企业信息等
  
  Props:
    - job: Object, 职位信息对象
    - showApply: Boolean, 是否显示申请按钮
    - showStatus: Boolean, 是否显示职位状态
    
  Events:
    - click: 卡片点击事件
    - apply: 申请按钮点击事件
-->
<template>
  <div class="job-card-component" @click="handleClick">
    <!-- 职位标题和薪资 -->
    <div class="job-header">
      <div class="job-title-wrapper">
        <h3 class="job-title">{{ job.title }}</h3>
        <el-tag 
          v-if="showStatus" 
          :type="statusConfig.type"
          size="small"
          class="job-status"
        >
          {{ statusConfig.label }}
        </el-tag>
      </div>
      <div class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax) }}</div>
    </div>
    
    <!-- 职位标签 -->
    <div class="job-tags">
      <span v-if="job.city" class="tag-item">
        <el-icon><Location /></el-icon>
        {{ job.city }}
      </span>
      <span v-if="job.experienceReq" class="tag-item">
        <el-icon><Timer /></el-icon>
        {{ job.experienceReq }}
      </span>
      <span v-if="job.educationReq" class="tag-item">
        <el-icon><Reading /></el-icon>
        {{ job.educationReq }}
      </span>
      <span v-if="job.category" class="tag-item">
        <el-icon><Briefcase /></el-icon>
        {{ job.category }}
      </span>
    </div>
    
    <!-- 职位描述 -->
    <p v-if="job.description" class="job-desc">{{ truncateText(job.description, 80) }}</p>
    
    <!-- 企业信息 -->
    <div class="company-info">
      <div class="company-left">
        <el-avatar 
          :size="40" 
          :src="job.companyLogo"
          class="company-logo"
        >
          {{ job.companyName?.charAt(0) }}
        </el-avatar>
        <div class="company-detail">
          <span class="company-name">{{ job.companyName }}</span>
          <span class="company-meta">
            <template v-if="job.industry">{{ job.industry }}</template>
            <template v-if="job.industry && job.scale"> · </template>
            <template v-if="job.scale">{{ job.scale }}</template>
          </span>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div v-if="showApply" class="job-actions">
        <el-button 
          type="primary" 
          size="small"
          @click.stop="handleApply"
        >
          立即投递
        </el-button>
      </div>
    </div>
    
    <!-- 底部信息 -->
    <div class="job-footer">
      <span class="publish-time">
        <el-icon><Clock /></el-icon>
        {{ formatTime(job.publishTime || job.createTime) }}
      </span>
      <div class="job-stats">
        <span v-if="job.viewCount !== undefined">
          <el-icon><View /></el-icon>
          {{ job.viewCount }}
        </span>
        <span v-if="job.applicationCount !== undefined">
          <el-icon><Document /></el-icon>
          {{ job.applicationCount }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { 
  Location, Timer, Reading, Briefcase, 
  Clock, View, Document 
} from '@element-plus/icons-vue'
import { dayjs } from 'element-plus'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 职位信息对象 */
  job: {
    type: Object,
    required: true
  },
  /** 是否显示申请按钮 */
  showApply: {
    type: Boolean,
    default: false
  },
  /** 是否显示职位状态 */
  showStatus: {
    type: Boolean,
    default: false
  }
})

/**
 * 事件定义
 */
const emit = defineEmits(['click', 'apply'])

/**
 * 职位状态配置
 */
const statusConfig = computed(() => {
  const statusMap = {
    0: { type: 'info', label: '草稿' },
    1: { type: 'success', label: '招聘中' },
    2: { type: 'warning', label: '已下架' },
    3: { type: 'danger', label: '已关闭' }
  }
  return statusMap[props.job.status] || { type: 'info', label: '未知' }
})

/**
 * 格式化薪资范围
 * @param {number} min - 最低薪资
 * @param {number} max - 最高薪资
 */
const formatSalary = (min, max) => {
  if (!min && !max) return '面议'
  if (min && max) return `${min/1000}K-${max/1000}K`
  if (min) return `${min/1000}K起`
  return `最高${max/1000}K`
}

/**
 * 截断文本
 * @param {string} text - 原文本
 * @param {number} length - 最大长度
 */
const truncateText = (text, length) => {
  if (!text) return ''
  return text.length > length ? text.substring(0, length) + '...' : text
}

/**
 * 格式化时间为相对时间
 * @param {string} time - 时间字符串
 */
const formatTime = (time) => {
  if (!time) return ''
  const now = dayjs()
  const target = dayjs(time)
  const diffDays = now.diff(target, 'day')
  
  if (diffDays === 0) return '今天发布'
  if (diffDays === 1) return '昨天发布'
  if (diffDays < 7) return `${diffDays}天前发布`
  if (diffDays < 30) return `${Math.floor(diffDays / 7)}周前发布`
  return target.format('MM-DD') + '发布'
}

/**
 * 处理卡片点击
 */
const handleClick = () => {
  emit('click', props.job)
}

/**
 * 处理申请点击
 */
const handleApply = () => {
  emit('apply', props.job)
}
</script>

<style lang="scss" scoped>
.job-card-component {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #f3f4f6;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  
  &:hover {
    border-color: #00c9b1;
    box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.08), 0 4px 6px -2px rgba(0, 0, 0, 0.04);
    transform: translateY(-2px);
  }
  
  .job-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
    
    .job-title-wrapper {
      display: flex;
      align-items: center;
      gap: 8px;
      flex: 1;
    }
    
    .job-title {
      font-size: 16px;
      font-weight: 600;
      color: #1f2937;
      margin: 0;
      
      &:hover {
        color: #00a6a6;
      }
    }
    
    .job-status {
      flex-shrink: 0;
    }
    
    .job-salary {
      font-size: 16px;
      font-weight: 700;
      color: #ff6b35;
      flex-shrink: 0;
      margin-left: 16px;
    }
  }
  
  .job-tags {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    margin-bottom: 12px;
    
    .tag-item {
      display: inline-flex;
      align-items: center;
      gap: 4px;
      padding: 4px 10px;
      background: #f1f5f9;
      color: #6b7280;
      border-radius: 6px;
      font-size: 12px;
      
      .el-icon {
        font-size: 14px;
      }
    }
  }
  
  .job-desc {
    font-size: 13px;
    color: #6b7280;
    line-height: 1.6;
    margin: 0 0 16px;
  }
  
  .company-info {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 16px;
    border-top: 1px solid #f3f4f6;
    
    .company-left {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    
    .company-logo {
      flex-shrink: 0;
    }
    
    .company-detail {
      display: flex;
      flex-direction: column;
      
      .company-name {
        font-weight: 500;
        color: #1f2937;
        font-size: 14px;
      }
      
      .company-meta {
        font-size: 12px;
        color: #6b7280;
        margin-top: 2px;
      }
    }
  }
  
  .job-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px dashed #f3f4f6;
    
    .publish-time {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: #9ca3af;
      
      .el-icon {
        font-size: 14px;
      }
    }
    
    .job-stats {
      display: flex;
      gap: 16px;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: #9ca3af;
        
        .el-icon {
          font-size: 14px;
        }
      }
    }
  }
}

/* 响应式布局 */
@media (max-width: 768px) {
  .job-card-component {
    padding: 16px;
    
    .job-header {
      flex-direction: column;
      gap: 8px;
      
      .job-salary {
        margin-left: 0;
      }
    }
    
    .company-info {
      flex-direction: column;
      gap: 12px;
      
      .company-left {
        width: 100%;
      }
      
      .job-actions {
        width: 100%;
        
        .el-button {
          width: 100%;
        }
      }
    }
  }
}
</style>
