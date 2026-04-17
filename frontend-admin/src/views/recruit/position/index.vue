<template>
  <div class="position-page">
    <!-- 页面头部 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-info">
          <h1 class="page-title">职位管理</h1>
          <p class="page-desc">管理企业招聘职位，发布新职位，编辑或下架现有职位</p>
        </div>
        <el-button type="primary" size="large" class="create-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          发布新职位
        </el-button>
      </div>
      
      <!-- 统计概览 -->
      <div class="stat-overview">
        <div class="overview-item">
          <span class="overview-value">{{ stats.total }}</span>
          <span class="overview-label">全部职位</span>
        </div>
        <div class="overview-divider"></div>
        <div class="overview-item">
          <span class="overview-value text-success">{{ stats.published }}</span>
          <span class="overview-label">招聘中</span>
        </div>
        <div class="overview-divider"></div>
        <div class="overview-item">
          <span class="overview-value text-warning">{{ stats.draft }}</span>
          <span class="overview-label">草稿</span>
        </div>
        <div class="overview-divider"></div>
        <div class="overview-item">
          <span class="overview-value text-info">{{ stats.offline }}</span>
          <span class="overview-label">已下架</span>
        </div>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-card">
      <!-- 搜索筛选 -->
      <div class="filter-bar">
        <div class="filter-left">
          <el-input 
            v-model="queryParams.title" 
            placeholder="搜索职位名称" 
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="queryParams.status" placeholder="状态" clearable class="status-select">
            <el-option label="草稿" value="0" />
            <el-option label="招聘中" value="1" />
            <el-option label="已下架" value="2" />
            <el-option label="已关闭" value="3" />
          </el-select>
          <el-select v-model="queryParams.category" placeholder="职位类别" clearable class="category-select">
            <el-option label="技术" value="技术" />
            <el-option label="产品" value="产品" />
            <el-option label="设计" value="设计" />
            <el-option label="运营" value="运营" />
            <el-option label="市场" value="市场" />
            <el-option label="销售" value="销售" />
            <el-option label="人事" value="人事" />
            <el-option label="财务" value="财务" />
          </el-select>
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
        :data="positionList" 
        class="modern-table"
        row-class-name="table-row"
      >
        <el-table-column prop="title" label="职位信息" min-width="260">
          <template #default="{ row }">
            <div class="position-info">
              <div class="position-title">{{ row.title }}</div>
              <div class="position-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>{{ row.city }}
                </span>
                <span class="meta-item">{{ row.category }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="薪资范围" width="130">
          <template #default="{ row }">
            <span class="salary-text">{{ row.salaryRange || '面议' }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="要求" width="160">
          <template #default="{ row }">
            <div class="requirement-tags">
              <el-tag size="small" type="info">{{ row.educationReq || '不限' }}</el-tag>
              <el-tag size="small" type="info">{{ row.experienceReq || '不限' }}</el-tag>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" min-width="110" align="center">
          <template #default="{ row }">
            <span class="status-badge" :class="getStatusClass(row.status)">
              <span class="status-dot"></span>
              {{ getStatusText(row.status) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="数据" width="140" align="center">
          <template #default="{ row }">
            <div class="data-stats">
              <div class="data-item">
                <el-icon><View /></el-icon>
                <span>{{ row.viewCount || 0 }}</span>
              </div>
              <div class="data-item">
                <el-icon><Tickets /></el-icon>
                <span>{{ row.applyCount || 0 }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="发布时间" width="120" align="center">
          <template #default="{ row }">
            <el-tooltip :content="formatFullDate(row.publishTime)" placement="top">
              <span class="time-text">{{ formatDate(row.publishTime) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button 
                v-if="row.status === '0' || row.status === '2'" 
                type="success" 
                link 
                size="small" 
                @click="handlePublish(row)"
              >
                <el-icon><CircleCheck /></el-icon>发布
              </el-button>
              <el-button 
                v-if="row.status === '1'" 
                type="warning" 
                link 
                size="small" 
                @click="handleOffline(row)"
              >
                <el-icon><Remove /></el-icon>下架
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </div>
    
    <!-- 编辑/新增对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="780px" 
      destroy-on-close
      class="position-dialog"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="position-form">
        <div class="form-section">
          <h4 class="section-title">
            <el-icon><Document /></el-icon>
            基本信息
          </h4>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="职位名称" prop="title">
                <el-input v-model="form.title" placeholder="如：高级前端工程师" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="职位类别" prop="category">
                <el-select v-model="form.category" placeholder="请选择职位类别" style="width: 100%;">
                  <el-option label="技术" value="技术" />
                  <el-option label="产品" value="产品" />
                  <el-option label="设计" value="设计" />
                  <el-option label="运营" value="运营" />
                  <el-option label="市场" value="市场" />
                  <el-option label="销售" value="销售" />
                  <el-option label="人事" value="人事" />
                  <el-option label="财务" value="财务" />
                  <el-option label="行政" value="行政" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="工作城市" prop="city">
                <el-input v-model="form.city" placeholder="如：北京" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="薪资范围" prop="salaryRange">
                <el-input v-model="form.salaryRange" placeholder="如：20-35K·15薪" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        
        <div class="form-section">
          <h4 class="section-title">
            <el-icon><User /></el-icon>
            职位要求
          </h4>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="学历要求" prop="educationReq">
                <el-select v-model="form.educationReq" placeholder="请选择" style="width: 100%;">
                  <el-option label="不限" value="不限" />
                  <el-option label="大专" value="大专" />
                  <el-option label="本科" value="本科" />
                  <el-option label="硕士" value="硕士" />
                  <el-option label="博士" value="博士" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="经验要求" prop="experienceReq">
                <el-select v-model="form.experienceReq" placeholder="请选择" style="width: 100%;">
                  <el-option label="不限" value="不限" />
                  <el-option label="应届生" value="应届生" />
                  <el-option label="1-3年" value="1-3年" />
                  <el-option label="3-5年" value="3-5年" />
                  <el-option label="5-10年" value="5-10年" />
                  <el-option label="10年以上" value="10年以上" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        
        <div class="form-section">
          <h4 class="section-title">
            <el-icon><Edit /></el-icon>
            职位详情
          </h4>
          <el-form-item label="职位描述" prop="description">
            <el-input 
              v-model="form.description" 
              type="textarea" 
              :rows="5" 
              placeholder="请详细描述职位的工作内容和职责..."
            />
          </el-form-item>
          <el-form-item label="任职要求" prop="requirements">
            <el-input 
              v-model="form.requirements" 
              type="textarea" 
              :rows="5" 
              placeholder="请详细描述对候选人的能力和技能要求..."
            />
          </el-form-item>
        </div>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            {{ form.positionId ? '保存修改' : '发布职位' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listPosition, addPosition, updatePosition, changePositionStatus, delPosition } from '@/api/recruit'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const positionList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const stats = reactive({
  total: 0,
  published: 0,
  draft: 0,
  offline: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  status: '',
  category: ''
})

const form = reactive({
  positionId: null,
  title: '',
  category: '',
  city: '',
  salaryRange: '',
  educationReq: '',
  experienceReq: '',
  description: '',
  requirements: ''
})

const rules = {
  title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择职位类别', trigger: 'change' }],
  city: [{ required: true, message: '请输入工作城市', trigger: 'blur' }]
}

function getStatusClass(status) {
  const classes = { '0': 'draft', '1': 'published', '2': 'offline', '3': 'closed' }
  return classes[status] || 'draft'
}

function getStatusText(status) {
  const texts = { '0': '草稿', '1': '招聘中', '2': '已下架', '3': '已关闭' }
  return texts[status] || '未知'
}

function formatDate(time) {
  if (!time) return '-'
  const date = new Date(time)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

function formatFullDate(time) {
  if (!time) return '-'
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

async function getList() {
  loading.value = true
  try {
    const res = await listPosition(queryParams)
    positionList.value = res.rows || []
    total.value = res.total || 0
    
    // 更新统计
    stats.total = total.value
    stats.published = positionList.value.filter(p => p.status === '1').length
    stats.draft = positionList.value.filter(p => p.status === '0').length
    stats.offline = positionList.value.filter(p => p.status === '2').length
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.title = ''
  queryParams.status = ''
  queryParams.category = ''
  getList()
}

function handleAdd() {
  dialogTitle.value = '发布新职位'
  Object.keys(form).forEach(key => form[key] = key === 'positionId' ? null : '')
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑职位'
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (form.positionId) {
      await updatePosition(form)
      ElMessage.success('职位修改成功')
    } else {
      await addPosition(form)
      ElMessage.success('职位发布成功')
    }
    dialogVisible.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

async function handlePublish(row) {
  try {
    await ElMessageBox.confirm('确定要发布该职位吗？', '发布确认', { type: 'info' })
    await changePositionStatus(row.positionId, '1')
    ElMessage.success('职位已发布')
    getList()
  } catch {}
}

async function handleOffline(row) {
  try {
    await ElMessageBox.confirm('下架后该职位将不再展示给求职者，确定要下架吗？', '下架确认', { type: 'warning' })
    await changePositionStatus(row.positionId, '2')
    ElMessage.success('职位已下架')
    getList()
  } catch {}
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('删除后数据无法恢复，确定要删除该职位吗？', '删除确认', { type: 'error' })
    await delPosition(row.positionId)
    ElMessage.success('职位已删除')
    getList()
  } catch {}
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
// 变量
$primary-color: #00A6A6;
$primary-light: #00C9B1;
$primary-lighter: #E8F8F5;
$salary-color: #FF6B35;
$text-primary: #1F2937;
$text-secondary: #6B7280;
$text-placeholder: #9CA3AF;
$border-color: #E5E7EB;
$bg-page: #F8FAFC;

$success-color: #52C41A;
$warning-color: #FAAD14;
$info-color: #1890FF;
$danger-color: #FF4D4F;

.position-page {
  max-width: 1400px;
  margin: 0 auto;
}

// 页面头部卡片
.page-header-card {
  background: #fff;
  border-radius: 16px;
  padding: 28px 32px;
  margin-bottom: 20px;
  border: 1px solid $border-color;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 28px;
}

.header-info {
  .page-title {
    font-size: 24px;
    font-weight: 700;
    color: $text-primary;
    margin: 0 0 8px;
  }
  
  .page-desc {
    font-size: 14px;
    color: $text-secondary;
    margin: 0;
  }
}

.create-btn {
  height: 44px;
  padding: 0 24px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px;
  
  .el-icon {
    margin-right: 6px;
  }
}

// 统计概览
.stat-overview {
  display: flex;
  align-items: center;
  gap: 32px;
  padding: 20px 24px;
  background: $bg-page;
  border-radius: 12px;
}

.overview-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  
  .overview-value {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    
    &.text-success { color: $success-color; }
    &.text-warning { color: $warning-color; }
    &.text-info { color: $text-secondary; }
  }
  
  .overview-label {
    font-size: 13px;
    color: $text-secondary;
  }
}

.overview-divider {
  width: 1px;
  height: 40px;
  background: $border-color;
}

// 主内容卡片
.main-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  border: 1px solid $border-color;
}

// 筛选栏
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
  
  .status-select, .category-select {
    width: 140px;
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
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }
  }
  
  :deep(.table-row) {
    transition: background-color 0.2s ease;
    
    &:hover {
      td {
        background: $primary-lighter !important;
      }
    }
  }
  
  :deep(td) {
    padding: 16px 12px;
  }
}

// 职位信息
.position-info {
  .position-title {
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 6px;
  }
  
  .position-meta {
    display: flex;
    gap: 12px;
    
    .meta-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      color: $text-secondary;
      
      .el-icon {
        font-size: 14px;
      }
    }
  }
}

// 薪资
.salary-text {
  font-size: 15px;
  font-weight: 600;
  color: $salary-color;
}

// 要求标签
.requirement-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

// 状态徽章
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  white-space: nowrap;
  
  .status-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    flex-shrink: 0;
  }
  
  &.draft {
    background: rgba($text-secondary, 0.1);
    color: $text-secondary;
    .status-dot { background: $text-secondary; }
  }
  
  &.published {
    background: rgba($success-color, 0.1);
    color: $success-color;
    .status-dot { background: $success-color; }
  }
  
  &.offline {
    background: rgba($warning-color, 0.1);
    color: darken($warning-color, 10%);
    .status-dot { background: $warning-color; }
  }
  
  &.closed {
    background: rgba($danger-color, 0.1);
    color: $danger-color;
    .status-dot { background: $danger-color; }
  }
}

// 数据统计
.data-stats {
  display: flex;
  justify-content: center;
  gap: 16px;
  
  .data-item {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: $text-secondary;
    
    .el-icon {
      font-size: 14px;
    }
  }
}

// 时间
.time-text {
  font-size: 13px;
  color: $text-secondary;
  white-space: nowrap;
}

// 操作按钮
.action-buttons {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 0;
  
  .el-button {
    padding: 4px 6px;
    white-space: nowrap;
    position: relative;
    
    .el-icon {
      margin-right: 2px;
    }
    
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
  border-top: 1px solid $border-color;
  margin-top: 20px;
}

// 对话框样式
.position-dialog {
  :deep(.el-dialog) {
    border-radius: 16px;
  }
  
  :deep(.el-dialog__header) {
    padding: 20px 24px;
    border-bottom: 1px solid $border-color;
    
    .el-dialog__title {
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  :deep(.el-dialog__body) {
    padding: 24px;
    max-height: 65vh;
    overflow-y: auto;
  }
}

.position-form {
  .form-section {
    margin-bottom: 28px;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
  
  .section-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
    margin: 0 0 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid $border-color;
    
    .el-icon {
      color: $primary-color;
    }
  }
  
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) {
    border-radius: 8px;
  }
  
  :deep(.el-form-item__label) {
    font-weight: 500;
    color: $text-secondary;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid $border-color;
  margin: 0 -24px -24px;
  background: $bg-page;
  border-radius: 0 0 16px 16px;
}

// 响应式
@media (max-width: 1024px) {
  .stat-overview {
    flex-wrap: wrap;
    gap: 20px;
  }
  
  .overview-divider {
    display: none;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .filter-left {
    flex-wrap: wrap;
    width: 100%;
    
    .search-input {
      width: 100%;
    }
  }
}
</style>
