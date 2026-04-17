<template>
  <div class="interview-page">
    <!-- 页面头部 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-info">
          <h1 class="page-title">面试管理</h1>
          <p class="page-desc">管理和跟踪所有候选人的面试安排</p>
        </div>
      </div>
      
      <!-- 状态筛选标签 -->
      <div class="filter-tabs">
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '' }"
          @click="filterByStatus('')"
        >
          <span class="tab-label">全部</span>
          <span class="tab-count">{{ stats.total }}</span>
        </span>
        <span 
          class="filter-tab pending" 
          :class="{ active: queryParams.status === '0' }"
          @click="filterByStatus('0')"
        >
          <span class="tab-label">待确认</span>
          <span class="tab-count">{{ stats.pending }}</span>
        </span>
        <span 
          class="filter-tab confirmed" 
          :class="{ active: queryParams.status === '1' }"
          @click="filterByStatus('1')"
        >
          <span class="tab-label">已确认</span>
          <span class="tab-count">{{ stats.confirmed }}</span>
        </span>
        <span 
          class="filter-tab ongoing" 
          :class="{ active: queryParams.status === '2' }"
          @click="filterByStatus('2')"
        >
          <span class="tab-label">进行中</span>
          <span class="tab-count">{{ stats.ongoing }}</span>
        </span>
        <span 
          class="filter-tab completed" 
          :class="{ active: queryParams.status === '3' }"
          @click="filterByStatus('3')"
        >
          <span class="tab-label">已完成</span>
          <span class="tab-count">{{ stats.completed }}</span>
        </span>
        <span 
          class="filter-tab cancelled" 
          :class="{ active: queryParams.status === '4' }"
          @click="filterByStatus('4')"
        >
          <span class="tab-label">已取消</span>
          <span class="tab-count">{{ stats.cancelled }}</span>
        </span>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-card">
      <el-table 
        v-loading="loading" 
        :data="interviewList" 
        class="modern-table"
        row-class-name="table-row"
      >
        <!-- 候选人信息 -->
        <el-table-column label="候选人" min-width="180">
          <template #default="{ row }">
            <div class="candidate-info">
              <el-avatar :size="40" class="avatar">
                {{ row.application?.seeker?.realName?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="info">
                <div class="name">{{ row.application?.seeker?.realName || '未知' }}</div>
                <div class="position">{{ row.application?.position?.title || '-' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <!-- 面试时间 -->
        <el-table-column label="面试时间" min-width="160">
          <template #default="{ row }">
            <el-tooltip :content="formatFullDate(row.interviewTime)" placement="top">
              <div class="time-info">
                <div class="date">
                  <el-icon><Calendar /></el-icon>
                  {{ formatDate(row.interviewTime) }}
                </div>
                <div class="time">
                  <el-icon><Clock /></el-icon>
                  {{ formatTime(row.interviewTime) }}
                </div>
              </div>
            </el-tooltip>
          </template>
        </el-table-column>
        
        <!-- 面试地点 -->
        <el-table-column label="面试地点" min-width="180">
          <template #default="{ row }">
            <div class="location-info">
              <el-icon><Location /></el-icon>
              <span>{{ row.location || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        
        <!-- 面试官 -->
        <el-table-column label="面试官" min-width="100">
          <template #default="{ row }">
            <span class="interviewer">{{ row.interviewer || '-' }}</span>
          </template>
        </el-table-column>
        
        <!-- 面试类型 -->
        <el-table-column label="面试类型" min-width="110" align="center">
          <template #default="{ row }">
            <span class="type-badge" :class="getTypeClass(row.interviewType)">
              <el-icon class="type-icon">
                <component :is="getTypeIcon(row.interviewType)" />
              </el-icon>
              {{ getInterviewType(row.interviewType) }}
            </span>
          </template>
        </el-table-column>
        
        <!-- 状态 -->
        <el-table-column label="状态" min-width="100" align="center">
          <template #default="{ row }">
            <span class="status-badge" :class="getStatusClass(row.status)">
              <span class="status-dot"></span>
              {{ getStatusText(row.status) }}
            </span>
          </template>
        </el-table-column>
        
        <!-- 操作 -->
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button 
                v-if="row.status === '0'" 
                type="primary" 
                size="small"
                @click="handleConfirm(row)"
              >
                确认
              </el-button>
              <el-button 
                v-if="row.status === '3'" 
                type="primary" 
                size="small"
                @click="handleFeedback(row)"
              >
                填写反馈
              </el-button>
              <el-button 
                v-if="['0','1'].includes(row.status)" 
                type="danger" 
                size="small"
                plain
                @click="handleCancel(row)"
              >
                取消
              </el-button>
              <span v-if="row.status === '4'" class="cancelled-text">已取消</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="getList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { listInterview, updateInterview } from '@/api/recruit'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Clock, Location, OfficeBuilding, VideoCamera, Phone } from '@element-plus/icons-vue'

const loading = ref(false)
const interviewList = ref([])
const total = ref(0)
const allInterviews = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: ''
})

// 统计数据
const stats = computed(() => {
  const list = allInterviews.value
  return {
    total: list.length,
    pending: list.filter(i => i.status === '0').length,
    confirmed: list.filter(i => i.status === '1').length,
    ongoing: list.filter(i => i.status === '2').length,
    completed: list.filter(i => i.status === '3').length,
    cancelled: list.filter(i => i.status === '4').length
  }
})

function getInterviewType(type) {
  const types = { '0': '现场面试', '1': '视频面试', '2': '电话面试' }
  return types[type] || '未知'
}

function getTypeClass(type) {
  const classes = { '0': 'onsite', '1': 'video', '2': 'phone' }
  return classes[type] || 'onsite'
}

function getTypeIcon(type) {
  const icons = { '0': OfficeBuilding, '1': VideoCamera, '2': Phone }
  return icons[type] || OfficeBuilding
}

function getStatusClass(status) {
  const classes = { '0': 'pending', '1': 'confirmed', '2': 'ongoing', '3': 'completed', '4': 'cancelled' }
  return classes[status] || 'pending'
}

function getStatusText(status) {
  const texts = { '0': '待确认', '1': '已确认', '2': '进行中', '3': '已完成', '4': '已取消' }
  return texts[status] || '未知'
}

function formatDate(datetime) {
  if (!datetime) return '-'
  const date = new Date(datetime)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

function formatTime(datetime) {
  if (!datetime) return ''
  const date = new Date(datetime)
  return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatFullDate(datetime) {
  if (!datetime) return '-'
  const d = new Date(datetime)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

async function getList() {
  loading.value = true
  try {
    // 先获取全部数据用于统计
    const allRes = await listInterview({ pageNum: 1, pageSize: 999 })
    allInterviews.value = allRes.rows || []
    
    // 获取当前筛选的数据
    const res = await listInterview(queryParams)
    interviewList.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function filterByStatus(status) {
  queryParams.status = status
  queryParams.pageNum = 1
  getList()
}

async function handleConfirm(row) {
  await updateInterview({ interviewId: row.interviewId, status: '1' })
  ElMessage.success('面试已确认')
  getList()
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定取消该面试吗？取消后将通知候选人。', '取消面试', { 
    type: 'warning',
    confirmButtonText: '确定取消',
    cancelButtonText: '再想想'
  })
  await updateInterview({ interviewId: row.interviewId, status: '4' })
  ElMessage.success('面试已取消')
  getList()
}

function handleFeedback(row) {
  ElMessage.info('反馈功能开发中')
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
// 变量
$primary-color: #00A6A6;
$primary-light: #E8F8F5;
$text-primary: #1F2937;
$text-secondary: #6B7280;
$border-color: #E5E7EB;
$bg-page: #F8FAFC;

// 状态颜色
$pending-color: #F59E0B;
$confirmed-color: #3B82F6;
$ongoing-color: #8B5CF6;
$completed-color: #10B981;
$cancelled-color: #9CA3AF;

// 面试类型颜色
$onsite-color: #6366F1;
$video-color: #06B6D4;
$phone-color: #F97316;

.interview-page {
  max-width: 1400px;
  margin: 0 auto;
}

// 页面头部
.page-header-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px 28px;
  margin-bottom: 20px;
  border: 1px solid $border-color;
}

.header-content {
  margin-bottom: 24px;
}

.header-info {
  .page-title {
    font-size: 22px;
    font-weight: 700;
    color: $text-primary;
    margin: 0 0 6px;
  }
  
  .page-desc {
    font-size: 14px;
    color: $text-secondary;
    margin: 0;
  }
}

// 筛选标签
.filter-tabs {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: 10px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  background: $bg-page;
  border: 1px solid transparent;
  white-space: nowrap;
  
  .tab-label {
    color: $text-secondary;
    font-weight: 500;
  }
  
  .tab-count {
    background: #E5E7EB;
    color: $text-secondary;
    padding: 2px 8px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 600;
  }
  
  &:hover {
    background: #fff;
    border-color: $border-color;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  }
  
  &.active {
    background: $primary-color;
    border-color: $primary-color;
    
    .tab-label {
      color: #fff;
    }
    
    .tab-count {
      background: rgba(255, 255, 255, 0.2);
      color: #fff;
    }
  }
  
  // 各状态的激活颜色
  &.pending.active {
    background: $pending-color;
    border-color: $pending-color;
  }
  &.confirmed.active {
    background: $confirmed-color;
    border-color: $confirmed-color;
  }
  &.ongoing.active {
    background: $ongoing-color;
    border-color: $ongoing-color;
  }
  &.completed.active {
    background: $completed-color;
    border-color: $completed-color;
  }
  &.cancelled.active {
    background: $cancelled-color;
    border-color: $cancelled-color;
  }
}

// 主内容卡片
.main-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  border: 1px solid $border-color;
}

// 表格样式
.modern-table {
  --el-table-border-color: #{$border-color};
  
  :deep(.el-table__header) {
    th {
      background: $bg-page !important;
      font-weight: 600;
      font-size: 13px;
      color: $text-secondary;
      padding: 14px 12px;
    }
  }
  
  :deep(.table-row) {
    transition: background-color 0.2s ease;
    
    &:hover td {
      background: $primary-light !important;
    }
  }
  
  :deep(td) {
    padding: 16px 12px;
    border-bottom: 1px solid $border-color;
  }
}

// 候选人信息
.candidate-info {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .avatar {
    background: linear-gradient(135deg, $primary-color, #00C9B1);
    color: #fff;
    font-weight: 600;
    flex-shrink: 0;
  }
  
  .info {
    min-width: 0;
    
    .name {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 4px;
    }
    
    .position {
      font-size: 12px;
      color: $text-secondary;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
}

// 时间信息
.time-info {
  .date, .time {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    
    .el-icon {
      font-size: 14px;
      color: $text-secondary;
    }
  }
  
  .date {
    color: $text-primary;
    font-weight: 500;
    margin-bottom: 4px;
  }
  
  .time {
    color: $text-secondary;
  }
}

// 地点信息
.location-info {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 13px;
  color: $text-secondary;
  line-height: 1.5;
  
  .el-icon {
    font-size: 14px;
    margin-top: 2px;
    flex-shrink: 0;
  }
}

// 面试官
.interviewer {
  font-size: 14px;
  color: $text-primary;
}

// 面试类型徽章
.type-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
  
  .type-icon {
    font-size: 14px;
    flex-shrink: 0;
  }
  
  &.onsite {
    background: rgba($onsite-color, 0.1);
    color: $onsite-color;
  }
  
  &.video {
    background: rgba($video-color, 0.1);
    color: $video-color;
  }
  
  &.phone {
    background: rgba($phone-color, 0.1);
    color: $phone-color;
  }
}

// 状态徽章
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
  
  .status-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    flex-shrink: 0;
  }
  
  &.pending {
    background: rgba($pending-color, 0.1);
    color: darken($pending-color, 10%);
    .status-dot { background: $pending-color; }
  }
  
  &.confirmed {
    background: rgba($confirmed-color, 0.1);
    color: $confirmed-color;
    .status-dot { background: $confirmed-color; }
  }
  
  &.ongoing {
    background: rgba($ongoing-color, 0.1);
    color: $ongoing-color;
    .status-dot { background: $ongoing-color; }
  }
  
  &.completed {
    background: rgba($completed-color, 0.1);
    color: $completed-color;
    .status-dot { background: $completed-color; }
  }
  
  &.cancelled {
    background: rgba($cancelled-color, 0.15);
    color: darken($cancelled-color, 15%);
    .status-dot { background: $cancelled-color; }
  }
}

// 操作按钮
.action-buttons {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  
  .el-button {
    border-radius: 6px;
    font-weight: 500;
    padding: 6px 12px;
    
    &--primary {
      background: $primary-color;
      border-color: $primary-color;
      
      &:hover {
        background: darken($primary-color, 5%);
        border-color: darken($primary-color, 5%);
      }
    }
    
    &--danger.is-plain {
      color: #EF4444;
      border-color: #FEE2E2;
      background: #FEF2F2;
      
      &:hover {
        background: #FEE2E2;
        border-color: #FECACA;
      }
    }
  }
  
  .cancelled-text {
    font-size: 13px;
    color: $cancelled-color;
  }
}

// 分页
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 20px;
  margin-top: 20px;
  border-top: 1px solid $border-color;
}

// 响应式
@media (max-width: 1024px) {
  .filter-tabs {
    gap: 8px;
  }
  
  .filter-tab {
    padding: 8px 14px;
  }
}

@media (max-width: 768px) {
  .filter-tab .tab-count {
    display: none;
  }
}
</style>
