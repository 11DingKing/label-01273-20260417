<!-- 
  StatCard 组件 - 统计卡片
  用于展示数据统计指标，支持多种主题色和趋势展示
  
  Props:
    - title: String, 统计项标题
    - value: Number|String, 统计值
    - icon: String, 图标名称
    - color: String, 主题色 (blue/green/orange/purple/primary)
    - trend: Object, 趋势数据 { value: Number, type: 'up'|'down' }
    - suffix: String, 值后缀
    - loading: Boolean, 加载状态
-->
<template>
  <div class="stat-card-component" :class="[`stat-card-${color}`]">
    <div v-if="loading" class="stat-loading">
      <el-skeleton :rows="2" animated />
    </div>
    <template v-else>
      <!-- 图标 -->
      <div class="stat-icon">
        <el-icon>
          <component :is="icon" />
        </el-icon>
      </div>
      
      <!-- 数值 -->
      <div class="stat-value">
        <span class="value">{{ formattedValue }}</span>
        <span v-if="suffix" class="suffix">{{ suffix }}</span>
      </div>
      
      <!-- 标题 -->
      <div class="stat-label">{{ title }}</div>
      
      <!-- 趋势 -->
      <div v-if="trend" class="stat-trend" :class="trend.type">
        <el-icon v-if="trend.type === 'up'"><Top /></el-icon>
        <el-icon v-else><Bottom /></el-icon>
        <span>{{ trend.value }}%</span>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Top, Bottom } from '@element-plus/icons-vue'

/**
 * 组件属性定义
 */
const props = defineProps({
  /** 统计项标题 */
  title: {
    type: String,
    required: true
  },
  /** 统计值 */
  value: {
    type: [Number, String],
    default: 0
  },
  /** 图标名称 */
  icon: {
    type: String,
    default: 'DataAnalysis'
  },
  /** 主题色 */
  color: {
    type: String,
    default: 'primary',
    validator: (val) => ['blue', 'green', 'orange', 'purple', 'primary'].includes(val)
  },
  /** 趋势数据 */
  trend: {
    type: Object,
    default: null
  },
  /** 值后缀 */
  suffix: {
    type: String,
    default: ''
  },
  /** 加载状态 */
  loading: {
    type: Boolean,
    default: false
  }
})

/**
 * 格式化数值，千分位展示
 */
const formattedValue = computed(() => {
  if (typeof props.value === 'number') {
    return props.value.toLocaleString()
  }
  return props.value
})
</script>

<style lang="scss" scoped>
.stat-card-component {
  position: relative;
  overflow: hidden;
  text-align: left;
  padding: 24px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08), 0 1px 2px rgba(0, 0, 0, 0.04);
  border: 1px solid #f3f4f6;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.08), 0 4px 6px -2px rgba(0, 0, 0, 0.04);
  }
  
  /* 顶部装饰条 */
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4px;
  }
  
  /* 主题色 */
  &.stat-card-blue::before { background: linear-gradient(90deg, #1890ff, #69b1ff); }
  &.stat-card-green::before { background: linear-gradient(90deg, #52c41a, #95de64); }
  &.stat-card-orange::before { background: linear-gradient(90deg, #faad14, #ffc53d); }
  &.stat-card-purple::before { background: linear-gradient(90deg, #722ed1, #b37feb); }
  &.stat-card-primary::before { background: linear-gradient(90deg, #00a6a6, #00c9b1); }
  
  .stat-loading {
    min-height: 80px;
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 12px;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
  }
  
  &.stat-card-blue .stat-icon { background: linear-gradient(135deg, #1890ff, #69b1ff); }
  &.stat-card-green .stat-icon { background: linear-gradient(135deg, #52c41a, #95de64); }
  &.stat-card-orange .stat-icon { background: linear-gradient(135deg, #faad14, #ffc53d); }
  &.stat-card-purple .stat-icon { background: linear-gradient(135deg, #722ed1, #b37feb); }
  &.stat-card-primary .stat-icon { background: linear-gradient(135deg, #00a6a6, #00c9b1); }
  
  .stat-value {
    margin-bottom: 4px;
    
    .value {
      font-size: 30px;
      font-weight: 700;
      color: #1f2937;
      line-height: 1.2;
    }
    
    .suffix {
      font-size: 14px;
      color: #6b7280;
      margin-left: 4px;
    }
  }
  
  .stat-label {
    font-size: 13px;
    color: #6b7280;
  }
  
  .stat-trend {
    position: absolute;
    top: 20px;
    right: 20px;
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 9999px;
    display: flex;
    align-items: center;
    gap: 2px;
    
    &.up {
      color: #52c41a;
      background: rgba(82, 196, 26, 0.1);
    }
    
    &.down {
      color: #ff4d4f;
      background: rgba(255, 77, 79, 0.1);
    }
  }
}

/* 响应式布局 */
@media (max-width: 768px) {
  .stat-card-component {
    padding: 16px;
    
    .stat-icon {
      width: 40px;
      height: 40px;
      
      .el-icon {
        font-size: 20px;
      }
    }
    
    .stat-value .value {
      font-size: 24px;
    }
  }
}
</style>
