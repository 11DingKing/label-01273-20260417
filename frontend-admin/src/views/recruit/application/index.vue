<template>
  <div class="application-page">
    <!-- 页面头部 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-info">
          <h1 class="page-title">简历筛选</h1>
          <p class="page-desc">筛选和处理候选人投递的简历，安排面试</p>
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
          <span class="tab-label">待处理</span>
          <span class="tab-count">{{ stats.pending }}</span>
        </span>
        <span 
          class="filter-tab passed" 
          :class="{ active: queryParams.status === '1' }"
          @click="filterByStatus('1')"
        >
          <span class="tab-label">初筛通过</span>
          <span class="tab-count">{{ stats.passed }}</span>
        </span>
        <span 
          class="filter-tab interviewing" 
          :class="{ active: queryParams.status === '3' }"
          @click="filterByStatus('3')"
        >
          <span class="tab-label">面试中</span>
          <span class="tab-count">{{ stats.interviewing }}</span>
        </span>
        <span 
          class="filter-tab hired" 
          :class="{ active: queryParams.status === '4' }"
          @click="filterByStatus('4')"
        >
          <span class="tab-label">已录用</span>
          <span class="tab-count">{{ stats.hired }}</span>
        </span>
        <span 
          class="filter-tab rejected" 
          :class="{ active: queryParams.status === '5' }"
          @click="filterByStatus('5')"
        >
          <span class="tab-label">不合适</span>
          <span class="tab-count">{{ stats.rejected }}</span>
        </span>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-card">
      <!-- 搜索栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <el-input 
            v-model="queryParams.seekerName" 
            placeholder="搜索求职者姓名" 
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <div class="filter-right">
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </div>
      </div>
      
      <!-- 数据表格 -->
      <el-table 
        v-loading="loading" 
        :data="applicationList" 
        class="modern-table"
        row-class-name="table-row"
      >
        <el-table-column label="求职者" min-width="180">
          <template #default="{ row }">
            <div class="candidate-info">
              <el-avatar :size="40" class="avatar">{{ row.seeker?.realName?.charAt(0) || 'U' }}</el-avatar>
              <div class="info">
                <div class="name">{{ row.seeker?.realName || '未填写' }}</div>
                <div class="meta">{{ row.seeker?.education || '学历未知' }} · {{ row.seeker?.workYears || 0 }}年经验</div>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="投递职位" min-width="150">
          <template #default="{ row }">
            <div class="position-info">
              <span class="position-title">{{ row.position?.title || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="期望薪资" width="120">
          <template #default="{ row }">
            <span class="salary-text">{{ row.seeker?.expectedSalary || '面议' }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="投递时间" width="120">
          <template #default="{ row }">
            <el-tooltip :content="formatFullDate(row.applyTime)" placement="top">
              <span class="time-text">{{ formatDate(row.applyTime) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <span class="status-badge" :class="getStatusClass(row.status)">
              <span class="status-dot"></span>
              {{ getStatusText(row.status) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
              <el-button v-if="row.status === '0'" type="success" link size="small" @click="handlePass(row)">通过</el-button>
              <el-button v-if="row.status === '1'" type="warning" link size="small" @click="handleArrangeInterview(row)">面试</el-button>
              <el-button v-if="row.status === '0'" type="danger" link size="small" @click="handleReject(row)">不合适</el-button>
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
    
    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="投递详情" width="700px" destroy-on-close>
      <div v-if="detailData" class="application-detail">
        <!-- 求职者信息 -->
        <div class="detail-section">
          <h4 class="section-title">求职者信息</h4>
          <div class="seeker-card">
            <el-avatar :size="60">{{ detailData.seeker?.realName?.charAt(0) || 'U' }}</el-avatar>
            <div class="seeker-main">
              <div class="seeker-name">{{ detailData.seeker?.realName || '未填写' }}</div>
              <div class="seeker-meta">
                <span v-if="detailData.seeker?.gender">{{ detailData.seeker.gender === '0' ? '男' : '女' }}</span>
                <span v-if="detailData.seeker?.age">{{ detailData.seeker.age }}岁</span>
                <span v-if="detailData.seeker?.education">{{ detailData.seeker.education }}</span>
                <span v-if="detailData.seeker?.workYears">{{ detailData.seeker.workYears }}年经验</span>
              </div>
            </div>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <label>手机号</label>
              <span>{{ detailData.seeker?.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <label>邮箱</label>
              <span>{{ detailData.seeker?.email || '-' }}</span>
            </div>
            <div class="info-item">
              <label>期望薪资</label>
              <span class="salary">{{ detailData.seeker?.expectedSalary || '-' }}</span>
            </div>
            <div class="info-item">
              <label>期望城市</label>
              <span>{{ detailData.seeker?.expectedCity || '-' }}</span>
            </div>
          </div>
        </div>
        
        <!-- 投递职位 -->
        <div class="detail-section">
          <h4 class="section-title">投递职位</h4>
          <div class="info-grid">
            <div class="info-item">
              <label>职位名称</label>
              <span>{{ detailData.position?.title || '-' }}</span>
            </div>
            <div class="info-item">
              <label>薪资范围</label>
              <span class="salary">{{ detailData.position?.salaryRange || '-' }}</span>
            </div>
            <div class="info-item">
              <label>工作城市</label>
              <span>{{ detailData.position?.city || '-' }}</span>
            </div>
            <div class="info-item">
              <label>学历要求</label>
              <span>{{ detailData.position?.educationReq || '-' }}</span>
            </div>
          </div>
        </div>
        
        <!-- 投递状态 -->
        <div class="detail-section">
          <h4 class="section-title">投递状态</h4>
          <div class="info-grid">
            <div class="info-item">
              <label>当前状态</label>
              <el-tag :type="getStatusType(detailData.status)">{{ getStatusText(detailData.status) }}</el-tag>
            </div>
            <div class="info-item">
              <label>投递时间</label>
              <span>{{ detailData.applyTime || '-' }}</span>
            </div>
            <div class="info-item full-width" v-if="detailData.remark">
              <label>处理备注</label>
              <span>{{ detailData.remark }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="detailData?.status === '0'" type="success" @click="handlePassFromDetail">通过初筛</el-button>
        <el-button v-if="detailData?.status === '1'" type="warning" @click="handleArrangeFromDetail">安排面试</el-button>
      </template>
    </el-dialog>
    
    <!-- 安排面试对话框 -->
    <el-dialog v-model="interviewDialogVisible" title="安排面试" width="500px">
      <el-form ref="interviewFormRef" :model="interviewForm" :rules="interviewRules" label-width="100px">
        <el-form-item label="面试时间" prop="interviewTime">
          <el-date-picker v-model="interviewForm.interviewTime" type="datetime" placeholder="选择面试时间" />
        </el-form-item>
        <el-form-item label="面试地点" prop="location">
          <el-input v-model="interviewForm.location" placeholder="请输入面试地点" />
        </el-form-item>
        <el-form-item label="面试官" prop="interviewer">
          <el-input v-model="interviewForm.interviewer" placeholder="请输入面试官姓名" />
        </el-form-item>
        <el-form-item label="面试类型" prop="interviewType">
          <el-radio-group v-model="interviewForm.interviewType">
            <el-radio value="0">现场面试</el-radio>
            <el-radio value="1">视频面试</el-radio>
            <el-radio value="2">电话面试</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="interviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInterview">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { listApplication, updateApplicationStatus } from '@/api/recruit'
import { addInterview } from '@/api/recruit'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const applicationList = ref([])
const allApplications = ref([])
const total = ref(0)
const interviewDialogVisible = ref(false)
const interviewFormRef = ref()
const currentApplication = ref(null)
const detailVisible = ref(false)
const detailData = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: '',
  seekerName: ''
})

const interviewForm = reactive({
  applicationId: null,
  interviewTime: '',
  location: '',
  interviewer: '',
  interviewType: '0'
})

const interviewRules = {
  interviewTime: [{ required: true, message: '请选择面试时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入面试地点', trigger: 'blur' }]
}

// 统计数据
const stats = computed(() => {
  const list = allApplications.value
  return {
    total: list.length,
    pending: list.filter(a => a.status === '0').length,
    passed: list.filter(a => a.status === '1').length,
    interviewing: list.filter(a => a.status === '3').length,
    hired: list.filter(a => a.status === '4').length,
    rejected: list.filter(a => a.status === '5').length
  }
})

function getStatusClass(status) {
  const classes = { '0': 'pending', '1': 'passed', '2': 'interview', '3': 'interviewing', '4': 'hired', '5': 'rejected' }
  return classes[status] || 'pending'
}

function getStatusText(status) {
  const texts = { '0': '待处理', '1': '初筛通过', '2': '面试邀请', '3': '面试中', '4': '已录用', '5': '不合适' }
  return texts[status] || '未知'
}

function formatDate(time) {
  if (!time) return '-'
  const date = new Date(time)
  return `${date.getMonth() + 1}/${date.getDate()} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatFullDate(time) {
  if (!time) return '-'
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

async function getList() {
  loading.value = true
  try {
    // 先获取全部数据用于统计
    const allRes = await listApplication({ pageNum: 1, pageSize: 999 })
    allApplications.value = allRes.rows || []
    
    // 获取当前筛选的数据
    const res = await listApplication(queryParams)
    applicationList.value = res.rows || []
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

function handleSearch() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.status = ''
  queryParams.seekerName = ''
  getList()
}

function handleView(row) {
  detailData.value = row
  detailVisible.value = true
}

async function handlePassFromDetail() {
  await updateApplicationStatus(detailData.value.applicationId, '1', '')
  ElMessage.success('操作成功')
  detailVisible.value = false
  getList()
}

function handleArrangeFromDetail() {
  currentApplication.value = detailData.value
  interviewForm.applicationId = detailData.value.applicationId
  detailVisible.value = false
  interviewDialogVisible.value = true
}

async function handlePass(row) {
  await updateApplicationStatus(row.applicationId, '1', '')
  ElMessage.success('操作成功')
  getList()
}

function handleArrangeInterview(row) {
  currentApplication.value = row
  interviewForm.applicationId = row.applicationId
  interviewDialogVisible.value = true
}

async function submitInterview() {
  const valid = await interviewFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  await addInterview(interviewForm)
  ElMessage.success('面试安排成功')
  interviewDialogVisible.value = false
  getList()
}

async function handleReject(row) {
  await ElMessageBox.confirm('确定将该候选人标记为不合适吗？', '提示', { type: 'warning' })
  await updateApplicationStatus(row.applicationId, '5', '')
  ElMessage.success('操作成功')
  getList()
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
$salary-color: #FF6B35;

// 状态颜色
$pending-color: #F59E0B;
$passed-color: #3B82F6;
$interviewing-color: #8B5CF6;
$hired-color: #10B981;
$rejected-color: #EF4444;

.application-page {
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
  &.passed.active {
    background: $passed-color;
    border-color: $passed-color;
  }
  &.interviewing.active {
    background: $interviewing-color;
    border-color: $interviewing-color;
  }
  &.hired.active {
    background: $hired-color;
    border-color: $hired-color;
  }
  &.rejected.active {
    background: $rejected-color;
    border-color: $rejected-color;
  }
}

// 主内容卡片
.main-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  border: 1px solid $border-color;
}

// 搜索栏
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid $border-color;
}

.filter-left {
  display: flex;
  gap: 12px;
  
  .search-input {
    width: 280px;
  }
}

.filter-right {
  display: flex;
  gap: 8px;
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
    
    .meta {
      font-size: 12px;
      color: $text-secondary;
    }
  }
}

// 职位信息
.position-info {
  .position-title {
    font-size: 14px;
    color: $text-primary;
  }
}

// 薪资
.salary-text {
  font-size: 14px;
  font-weight: 600;
  color: $salary-color;
}

// 时间
.time-text {
  font-size: 13px;
  color: $text-secondary;
  white-space: nowrap;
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
  
  &.passed {
    background: rgba($passed-color, 0.1);
    color: $passed-color;
    .status-dot { background: $passed-color; }
  }
  
  &.interview, &.interviewing {
    background: rgba($interviewing-color, 0.1);
    color: $interviewing-color;
    .status-dot { background: $interviewing-color; }
  }
  
  &.hired {
    background: rgba($hired-color, 0.1);
    color: $hired-color;
    .status-dot { background: $hired-color; }
  }
  
  &.rejected {
    background: rgba($rejected-color, 0.1);
    color: $rejected-color;
    .status-dot { background: $rejected-color; }
  }
}

// 操作按钮
.action-buttons {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 0;
  
  .el-button {
    padding: 4px 8px;
    white-space: nowrap;
    position: relative;
    
    &:not(:last-child)::after {
      content: '';
      position: absolute;
      right: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 1px;
      height: 12px;
      background: $border-color;
    }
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

// 详情弹窗样式
.application-detail {
  .detail-section {
    margin-bottom: 24px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
      margin: 0 0 16px 0;
      padding-left: 10px;
      border-left: 3px solid $primary-color;
    }
  }
  
  .seeker-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: $bg-page;
    border-radius: 10px;
    margin-bottom: 16px;
    
    .seeker-main {
      .seeker-name {
        font-size: 18px;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 6px;
      }
      
      .seeker-meta {
        display: flex;
        gap: 12px;
        font-size: 13px;
        color: $text-secondary;
        
        span {
          &:not(:last-child)::after {
            content: '·';
            margin-left: 12px;
          }
        }
      }
    }
  }
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    
    .info-item {
      display: flex;
      flex-direction: column;
      gap: 6px;
      
      &.full-width {
        grid-column: 1 / -1;
      }
      
      label {
        font-size: 13px;
        color: $text-secondary;
      }
      
      span {
        font-size: 14px;
        color: $text-primary;
        
        &.salary {
          color: $salary-color;
          font-weight: 600;
        }
      }
    }
  }
}

// 响应式
@media (max-width: 1024px) {
  .filter-tabs {
    gap: 8px;
  }
  
  .filter-tab {
    padding: 8px 14px;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .filter-left {
    width: 100%;
    
    .search-input {
      width: 100%;
    }
  }
}

@media (max-width: 768px) {
  .filter-tab .tab-count {
    display: none;
  }
}
</style>
