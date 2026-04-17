<!-- 
  ApplicationCard 组件 - 投递记录卡片
  用于展示求职者的投递记录信息
  
  Props:
    - application: Object, 投递记录对象
    - showActions: Boolean, 是否显示操作按钮
    
  Events:
    - click: 卡片点击事件
    - view-detail: 查看详情事件
-->
<template>
  <div class="application-card-component" @click="handleClick">
    <!-- 职位信息 -->
    <div class="card-header">
      <div class="job-info">
        <h3 class="job-title">{{ application.positionTitle || application.title }}</h3>
        <span class="job-salary">{{ formatSalary(application.salaryMin, application.salaryMax) }}</span>
      </div>
      <el-tag :type="statusConfig.type" size="small">
        {{ statusConfig.label }}
      </el-tag>
    </div>
    
    <!-- 企业信息 -->
    <div class="company-info">
      <el-avatar :size="36" :src="application.companyLogo">
        {{ application.companyName?.charAt(0) }}
      </el-avatar>
      <div class="company-detail">
        <span class="company-name">{{ application.companyName }}</span>
        <span class="company-meta">
          <span v-if="application.city">{{ application.city }}</span>
          <span v-if="application.industry"> · {{ application.industry }}</span>
        </span>
      </div>
    </div>
    
    <!-- 投递信息 -->
    <div class="application-info">
      <div class="info-item">
        <span class="label">投递时间</span>
        <span class="value">{{ formatDate(application.applyTime || application.createTime) }}</span>
      </div>
      <div v-if="application.interviewTime" class="info-item">
        <span class="label">面试时间</span>
        <span class="value highlight">{{ formatDate(application.interviewTime) }}</span>
      </div>
      <div v-if="application.hrRemark" class="info-item">
        <span class="label">HR备注</span>
        <span class="value">{{ application.hrRemark }}</span>
      </div>
    </div>
    
    <!-- 进度条 -->
    <div class="progress-bar">
      <div 
        v-for="(step, index) in progressSteps" 
        :key="index"
        class="progress-step"
        :class="{ 
          active: index <= currentStepIndex,
          current: index === currentStepIndex
        }"
      >
        <div class="step-dot"></div>
        <span class="step-label">{{ step.label }}</span>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div v-if="showActions" class="card-actions">
      <el-button link type="primary" @click.stop="handleViewDetail">
        查看详情
      </el-button>
      <el-button 
        v-if="canWithdraw" 
        link 
        type="danger"
        @click.stop="handleWithdraw"
      >
        撤回投递
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { dayjs } from 'element-plus'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 投递记录对象 */
  application: {
    type: Object,
    required: true
  },
  /** 是否显示操作按钮 */
  showActions: {
    type: Boolean,
    default: true
  }
})

/**
 * 事件定义
 */
const emit = defineEmits(['click', 'view-detail', 'withdraw'])

/**
 * 投递状态配置
 */
const statusConfig = computed(() => {
  const statusMap = {
    0: { type: 'info', label: '待处理', step: 0 },
    1: { type: 'warning', label: '初筛通过', step: 1 },
    2: { type: 'primary', label: '面试邀请', step: 2 },
    3: { type: 'primary', label: '面试中', step: 2 },
    4: { type: 'success', label: '已录用', step: 3 },
    5: { type: 'danger', label: '不合适', step: -1 }
  }
  return statusMap[props.application.status] || { type: 'info', label: '未知', step: 0 }
})

/**
 * 进度步骤
 */
const progressSteps = [
  { label: '已投递', value: 0 },
  { label: '初筛', value: 1 },
  { label: '面试', value: 2 },
  { label: '录用', value: 3 }
]

/**
 * 当前步骤索引
 */
const currentStepIndex = computed(() => {
  return statusConfig.value.step
})

/**
 * 是否可以撤回
 */
const canWithdraw = computed(() => {
  return props.application.status === 0 || props.application.status === 1
})

/**
 * 格式化薪资
 */
const formatSalary = (min, max) => {
  if (!min && !max) return '面议'
  if (min && max) return `${min/1000}K-${max/1000}K`
  if (min) return `${min/1000}K起`
  return `最高${max/1000}K`
}

/**
 * 格式化日期
 */
const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

/**
 * 处理卡片点击
 */
const handleClick = () => {
  emit('click', props.application)
}

/**
 * 处理查看详情
 */
const handleViewDetail = () => {
  emit('view-detail', props.application)
}

/**
 * 处理撤回投递
 */
const handleWithdraw = () => {
  emit('withdraw', props.application)
}
</script>

<style lang="scss" scoped>
.application-card-component {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #f3f4f6;
  transition: all 0.3s ease;
  cursor: pointer;
  
  &:hover {
    border-color: #00c9b1;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;
    
    .job-info {
      flex: 1;
      
      .job-title {
        font-size: 16px;
        font-weight: 600;
        color: #1f2937;
        margin: 0 0 4px;
      }
      
      .job-salary {
        font-size: 15px;
        font-weight: 700;
        color: #ff6b35;
      }
    }
  }
  
  .company-info {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f3f4f6;
    
    .company-detail {
      display: flex;
      flex-direction: column;
      
      .company-name {
        font-weight: 500;
        color: #1f2937;
      }
      
      .company-meta {
        font-size: 12px;
        color: #6b7280;
        margin-top: 2px;
      }
    }
  }
  
  .application-info {
    margin-bottom: 16px;
    
    .info-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 8px 0;
      
      &:not(:last-child) {
        border-bottom: 1px dashed #f3f4f6;
      }
      
      .label {
        font-size: 13px;
        color: #6b7280;
      }
      
      .value {
        font-size: 13px;
        color: #1f2937;
        
        &.highlight {
          color: #00a6a6;
          font-weight: 500;
        }
      }
    }
  }
  
  .progress-bar {
    display: flex;
    justify-content: space-between;
    margin-bottom: 16px;
    padding: 16px 0;
    position: relative;
    
    &::before {
      content: '';
      position: absolute;
      top: 24px;
      left: 20px;
      right: 20px;
      height: 2px;
      background: #e5e7eb;
    }
    
    .progress-step {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      position: relative;
      z-index: 1;
      
      .step-dot {
        width: 12px;
        height: 12px;
        border-radius: 50%;
        background: #e5e7eb;
        transition: all 0.3s ease;
      }
      
      .step-label {
        font-size: 12px;
        color: #9ca3af;
      }
      
      &.active {
        .step-dot {
          background: #00a6a6;
        }
        
        .step-label {
          color: #00a6a6;
        }
      }
      
      &.current {
        .step-dot {
          box-shadow: 0 0 0 4px rgba(0, 166, 166, 0.2);
        }
        
        .step-label {
          font-weight: 500;
        }
      }
    }
  }
  
  .card-actions {
    display: flex;
    justify-content: flex-end;
    gap: 16px;
    padding-top: 16px;
    border-top: 1px solid #f3f4f6;
  }
}

/* 响应式布局 */
@media (max-width: 768px) {
  .application-card-component {
    padding: 16px;
    
    .progress-bar {
      .step-label {
        font-size: 11px;
      }
    }
  }
}
</style>
