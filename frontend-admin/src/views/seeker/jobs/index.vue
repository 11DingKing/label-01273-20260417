<template>
  <div class="jobs-page">
    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-container">
        <div class="search-main">
          <el-input 
            v-model="queryParams.title" 
            placeholder="搜索职位、公司、关键词" 
            size="large"
            class="search-input"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon class="search-icon"><Search /></el-icon>
            </template>
          </el-input>
          <el-input 
            v-model="queryParams.city" 
            placeholder="城市" 
            size="large"
            class="city-input"
            clearable
          >
            <template #prefix>
              <el-icon><Location /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
            搜索职位
          </el-button>
        </div>
        
        <!-- 热门搜索 -->
        <div class="hot-keywords">
          <span class="hot-label">热门搜索：</span>
          <el-tag 
            v-for="keyword in hotKeywords" 
            :key="keyword"
            class="hot-tag"
            @click="searchByKeyword(keyword)"
          >
            {{ keyword }}
          </el-tag>
        </div>
      </div>
    </div>
    
    <!-- 筛选条件 -->
    <div class="filter-section">
      <div class="filter-group">
        <span class="filter-label">工作经验：</span>
        <div class="filter-options">
          <span 
            v-for="exp in experienceOptions" 
            :key="exp.value"
            class="filter-option"
            :class="{ active: queryParams.experienceReq === exp.value }"
            @click="selectFilter('experienceReq', exp.value)"
          >
            {{ exp.label }}
          </span>
        </div>
      </div>
      <div class="filter-group">
        <span class="filter-label">学历要求：</span>
        <div class="filter-options">
          <span 
            v-for="edu in educationOptions" 
            :key="edu.value"
            class="filter-option"
            :class="{ active: queryParams.educationReq === edu.value }"
            @click="selectFilter('educationReq', edu.value)"
          >
            {{ edu.label }}
          </span>
        </div>
      </div>
      <div class="filter-group">
        <span class="filter-label">薪资范围：</span>
        <div class="filter-options">
          <span 
            v-for="salary in salaryOptions" 
            :key="salary.value"
            class="filter-option"
            :class="{ active: currentSalary === salary.value }"
            @click="selectSalaryFilter(salary.value)"
          >
            {{ salary.label }}
          </span>
        </div>
      </div>
    </div>
    
    <!-- 结果区域 -->
    <div class="result-section">
      <div class="result-header">
        <div class="result-count">
          共找到 <span class="count-number">{{ total }}</span> 个职位
        </div>
        <div class="sort-options">
          <span 
            v-for="sort in sortOptions" 
            :key="sort.value"
            class="sort-option"
            :class="{ active: currentSort === sort.value }"
            @click="selectSort(sort.value)"
          >
            {{ sort.label }}
          </span>
        </div>
      </div>
      
      <!-- 职位列表 -->
      <div class="job-list" v-loading="loading">
        <div 
          v-for="job in jobList" 
          :key="job.positionId" 
          class="job-card"
          @click="handleView(job)"
        >
          <div class="job-content">
            <div class="job-header">
              <div class="job-info">
                <h3 class="job-title">{{ job.title }}</h3>
                <span class="job-salary">{{ job.salaryRange }}</span>
              </div>
              <div class="job-tags">
                <span class="tag city">{{ job.city }}</span>
                <span class="tag">{{ job.experienceReq }}</span>
                <span class="tag">{{ job.educationReq }}</span>
              </div>
            </div>
            
            <div class="job-company">
              <el-avatar :size="48" class="company-logo">
                {{ job.company?.companyName?.charAt(0) || 'C' }}
              </el-avatar>
              <div class="company-details">
                <span class="company-name">{{ job.company?.companyName }}</span>
                <span class="company-meta">
                  {{ job.company?.industry }} 
                  <template v-if="job.company?.scale">· {{ job.company?.scale }}</template>
                </span>
              </div>
            </div>
            
            <div class="job-footer">
              <div class="job-benefits" v-if="job.benefits">
                <span class="benefit" v-for="benefit in job.benefits?.slice(0, 4)" :key="benefit">
                  {{ benefit }}
                </span>
              </div>
              <div class="job-actions">
                <span class="publish-time">{{ formatTime(job.publishTime) }}</span>
                <el-button 
                  type="primary" 
                  class="apply-btn"
                  @click.stop="handleApply(job)"
                >
                  立即沟通
                </el-button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 空状态 -->
        <el-empty v-if="!loading && jobList.length === 0" description="暂无匹配的职位">
          <template #image>
            <svg width="150" height="150" viewBox="0 0 150 150" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="75" cy="75" r="60" fill="#F8FAFC" stroke="#E5E7EB" stroke-width="2"/>
              <path d="M60 80C60 80 67.5 90 75 90C82.5 90 90 80 90 80" stroke="#9CA3AF" stroke-width="3" stroke-linecap="round"/>
              <circle cx="60" cy="65" r="5" fill="#9CA3AF"/>
              <circle cx="90" cy="65" r="5" fill="#9CA3AF"/>
            </svg>
          </template>
          <el-button type="primary" @click="resetQuery">清除筛选条件</el-button>
        </el-empty>
      </div>
      
      <!-- 分页 -->
      <div class="pagination-section" v-if="total > 0">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          @change="getList"
        />
      </div>
    </div>
    
    <!-- 职位详情对话框 -->
    <el-dialog 
      v-model="detailVisible" 
      :title="currentJob?.title" 
      width="800px"
      class="job-detail-dialog"
      destroy-on-close
    >
      <div v-if="currentJob" class="job-detail">
        <!-- 顶部信息 -->
        <div class="detail-header">
          <div class="detail-main">
            <h2 class="detail-title">{{ currentJob.title }}</h2>
            <div class="detail-salary">{{ currentJob.salaryRange }}</div>
          </div>
          <div class="detail-tags">
            <el-tag>{{ currentJob.city }}</el-tag>
            <el-tag type="info">{{ currentJob.experienceReq }}</el-tag>
            <el-tag type="info">{{ currentJob.educationReq }}</el-tag>
          </div>
        </div>
        
        <!-- 公司信息 -->
        <div class="detail-company">
          <el-avatar :size="56" class="company-avatar">
            {{ currentJob.company?.companyName?.charAt(0) || 'C' }}
          </el-avatar>
          <div class="company-info">
            <h3>{{ currentJob.company?.companyName }}</h3>
            <p>{{ currentJob.company?.industry }} · {{ currentJob.company?.scale }}</p>
            <p class="company-address">
              <el-icon><Location /></el-icon>
              {{ currentJob.company?.city }} {{ currentJob.company?.address }}
            </p>
          </div>
        </div>
        
        <el-divider />
        
        <!-- 职位描述 -->
        <div class="detail-section">
          <h4>
            <el-icon><Document /></el-icon>
            职位描述
          </h4>
          <div class="detail-content">{{ currentJob.description || '暂无职位描述' }}</div>
        </div>
        
        <!-- 任职要求 -->
        <div class="detail-section">
          <h4>
            <el-icon><List /></el-icon>
            任职要求
          </h4>
          <div class="detail-content">{{ currentJob.requirements || '暂无任职要求' }}</div>
        </div>
        
        <!-- 福利待遇 -->
        <div class="detail-section" v-if="currentJob.benefits?.length">
          <h4>
            <el-icon><Present /></el-icon>
            福利待遇
          </h4>
          <div class="benefit-tags">
            <span class="benefit-tag" v-for="benefit in currentJob.benefits" :key="benefit">
              {{ benefit }}
            </span>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailVisible = false">关闭</el-button>
          <el-button type="primary" size="large" @click="handleApply(currentJob)">
            <el-icon><ChatDotRound /></el-icon>
            投递简历
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { searchPositions, getPublicPosition } from '@/api/recruit'
import { applyPosition } from '@/api/seeker'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const jobList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const currentJob = ref(null)
const currentSort = ref('latest')
const currentSalary = ref('')

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  city: '',
  experienceReq: '',
  educationReq: '',
  salaryMin: null,
  salaryMax: null,
  orderBy: 'latest'
})

const hotKeywords = ['前端开发', 'Java', '产品经理', 'UI设计', '数据分析', '运营']

const experienceOptions = [
  { label: '不限', value: '' },
  { label: '应届生', value: '应届生' },
  { label: '1-3年', value: '1-3年' },
  { label: '3-5年', value: '3-5年' },
  { label: '5-10年', value: '5-10年' },
  { label: '10年以上', value: '10年以上' }
]

const educationOptions = [
  { label: '不限', value: '' },
  { label: '大专', value: '大专' },
  { label: '本科', value: '本科' },
  { label: '硕士', value: '硕士' },
  { label: '博士', value: '博士' }
]

const salaryOptions = [
  { label: '不限', value: '' },
  { label: '10K以下', value: '0-10K' },
  { label: '10-20K', value: '10-20K' },
  { label: '20-30K', value: '20-30K' },
  { label: '30-50K', value: '30-50K' },
  { label: '50K以上', value: '50K+' }
]

const sortOptions = [
  { label: '最新发布', value: 'latest' },
  { label: '薪资最高', value: 'salary' },
  { label: '离我最近', value: 'distance' }
]

async function getList() {
  loading.value = true
  try {
    const res = await searchPositions(queryParams)
    jobList.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  getList()
}

function searchByKeyword(keyword) {
  queryParams.title = keyword
  handleSearch()
}

function selectFilter(type, value) {
  queryParams[type] = value
  handleSearch()
}

// 薪资筛选需要特殊处理，将字符串转换为数值范围
function selectSalaryFilter(value) {
  currentSalary.value = value
  
  // 解析薪资范围为 salaryMin 和 salaryMax
  if (!value) {
    queryParams.salaryMin = null
    queryParams.salaryMax = null
  } else if (value === '0-10K') {
    queryParams.salaryMin = 0
    queryParams.salaryMax = 10
  } else if (value === '10-20K') {
    queryParams.salaryMin = 10
    queryParams.salaryMax = 20
  } else if (value === '20-30K') {
    queryParams.salaryMin = 20
    queryParams.salaryMax = 30
  } else if (value === '30-50K') {
    queryParams.salaryMin = 30
    queryParams.salaryMax = 50
  } else if (value === '50K+') {
    queryParams.salaryMin = 50
    queryParams.salaryMax = null
  }
  
  handleSearch()
}

// 排序切换
function selectSort(value) {
  currentSort.value = value
  queryParams.orderBy = value
  handleSearch()
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.title = ''
  queryParams.city = ''
  queryParams.experienceReq = ''
  queryParams.educationReq = ''
  queryParams.salaryMin = null
  queryParams.salaryMax = null
  queryParams.orderBy = 'latest'
  currentSort.value = 'latest'
  currentSalary.value = ''
  getList()
}

async function handleView(job) {
  try {
    const res = await getPublicPosition(job.positionId)
    currentJob.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

async function handleApply(job) {
  try {
    await applyPosition(job.positionId)
    ElMessage.success('投递成功！HR会尽快与您联系')
    detailVisible.value = false
  } catch (error) {
    // 错误已在拦截器处理
  }
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  return `${Math.floor(days / 30)}月前`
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

.jobs-page {
  max-width: 1200px;
  margin: 0 auto;
}

// 搜索区域
.search-section {
  background: linear-gradient(135deg, $primary-color 0%, #00796B 100%);
  border-radius: 16px;
  padding: 40px;
  margin-bottom: 24px;
}

.search-container {
  max-width: 900px;
  margin: 0 auto;
}

.search-main {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  
  .search-input {
    flex: 1;
    
    :deep(.el-input__wrapper) {
      height: 52px;
      border-radius: 10px;
      box-shadow: none;
      padding-left: 16px;
    }
    
    .search-icon {
      font-size: 20px;
      color: $text-placeholder;
    }
  }
  
  .city-input {
    width: 180px;
    
    :deep(.el-input__wrapper) {
      height: 52px;
      border-radius: 10px;
      box-shadow: none;
    }
  }
  
  .search-btn {
    width: 140px;
    height: 52px;
    font-size: 16px;
    font-weight: 600;
    border-radius: 10px;
    background: #fff;
    color: $primary-color;
    border: none;
    
    &:hover {
      background: #f0fafa;
    }
  }
}

.hot-keywords {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  
  .hot-label {
    color: rgba(255, 255, 255, 0.8);
    font-size: 14px;
  }
  
  .hot-tag {
    background: rgba(255, 255, 255, 0.15);
    border: none;
    color: #fff;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      background: rgba(255, 255, 255, 0.25);
    }
  }
}

// 筛选区域
.filter-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 20px;
  border: 1px solid $border-color;
}

.filter-group {
  display: flex;
  align-items: center;
  padding: 12px 0;
  
  &:not(:last-child) {
    border-bottom: 1px solid $border-color;
  }
  
  .filter-label {
    width: 80px;
    font-size: 14px;
    color: $text-secondary;
    flex-shrink: 0;
  }
  
  .filter-options {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .filter-option {
    padding: 6px 16px;
    border-radius: 6px;
    font-size: 14px;
    color: $text-secondary;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      background: $bg-page;
      color: $text-primary;
    }
    
    &.active {
      background: $primary-lighter;
      color: $primary-color;
      font-weight: 500;
    }
  }
}

// 结果区域
.result-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  border: 1px solid $border-color;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid $border-color;
  
  .result-count {
    font-size: 14px;
    color: $text-secondary;
    
    .count-number {
      color: $primary-color;
      font-weight: 600;
      font-size: 18px;
      margin: 0 4px;
    }
  }
  
  .sort-options {
    display: flex;
    gap: 4px;
  }
  
  .sort-option {
    padding: 6px 14px;
    border-radius: 6px;
    font-size: 14px;
    color: $text-secondary;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      background: $bg-page;
    }
    
    &.active {
      background: $primary-lighter;
      color: $primary-color;
      font-weight: 500;
    }
  }
}

// 职位列表
.job-list {
  min-height: 400px;
}

.job-card {
  padding: 24px;
  border: 1px solid $border-color;
  border-radius: 12px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.25s ease;
  
  &:hover {
    border-color: $primary-light;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    transform: translateY(-2px);
    
    .job-title {
      color: $primary-color;
    }
  }
  
  &:last-child {
    margin-bottom: 0;
  }
}

.job-header {
  margin-bottom: 20px;
  
  .job-info {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
  }
  
  .job-title {
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    transition: color 0.2s ease;
    margin: 0;
  }
  
  .job-salary {
    font-size: 20px;
    font-weight: 700;
    color: $salary-color;
  }
  
  .job-tags {
    display: flex;
    gap: 8px;
    
    .tag {
      padding: 4px 12px;
      background: $bg-page;
      border-radius: 6px;
      font-size: 13px;
      color: $text-secondary;
      
      &.city {
        background: $primary-lighter;
        color: $primary-color;
      }
    }
  }
}

.job-company {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: $bg-page;
  border-radius: 10px;
  margin-bottom: 16px;
  
  .company-logo {
    background: linear-gradient(135deg, $primary-color, $primary-light);
    font-weight: 600;
    flex-shrink: 0;
  }
  
  .company-details {
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .company-name {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
    }
    
    .company-meta {
      font-size: 13px;
      color: $text-secondary;
    }
  }
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .job-benefits {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    
    .benefit {
      padding: 4px 10px;
      background: rgba($primary-color, 0.08);
      border-radius: 4px;
      font-size: 12px;
      color: $primary-color;
    }
  }
  
  .job-actions {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .publish-time {
      font-size: 13px;
      color: $text-placeholder;
    }
    
    .apply-btn {
      border-radius: 8px;
      font-weight: 500;
    }
  }
}

// 分页
.pagination-section {
  display: flex;
  justify-content: center;
  padding-top: 24px;
  border-top: 1px solid $border-color;
  margin-top: 24px;
}

// 职位详情弹窗
.job-detail-dialog {
  :deep(.el-dialog) {
    border-radius: 16px;
  }
  
  :deep(.el-dialog__header) {
    display: none;
  }
  
  :deep(.el-dialog__body) {
    padding: 0;
  }
}

.job-detail {
  padding: 32px;
  
  .detail-header {
    margin-bottom: 24px;
    
    .detail-main {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 16px;
    }
    
    .detail-title {
      font-size: 24px;
      font-weight: 700;
      color: $text-primary;
      margin: 0;
    }
    
    .detail-salary {
      font-size: 26px;
      font-weight: 700;
      color: $salary-color;
    }
    
    .detail-tags {
      display: flex;
      gap: 8px;
      
      .el-tag {
        padding: 6px 14px;
        border-radius: 6px;
      }
    }
  }
  
  .detail-company {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 20px;
    background: $bg-page;
    border-radius: 12px;
    
    .company-avatar {
      background: linear-gradient(135deg, $primary-color, $primary-light);
      font-size: 22px;
      font-weight: 600;
    }
    
    .company-info {
      h3 {
        font-size: 18px;
        font-weight: 600;
        color: $text-primary;
        margin: 0 0 6px;
      }
      
      p {
        font-size: 14px;
        color: $text-secondary;
        margin: 0;
        
        &.company-address {
          display: flex;
          align-items: center;
          gap: 4px;
          margin-top: 8px;
        }
      }
    }
  }
  
  .detail-section {
    margin-bottom: 24px;
    
    h4 {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 12px;
      
      .el-icon {
        color: $primary-color;
      }
    }
    
    .detail-content {
      font-size: 15px;
      color: $text-secondary;
      line-height: 1.8;
      white-space: pre-wrap;
    }
  }
  
  .benefit-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    
    .benefit-tag {
      padding: 8px 16px;
      background: $primary-lighter;
      border-radius: 6px;
      font-size: 14px;
      color: $primary-color;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 32px 24px;
  border-top: 1px solid $border-color;
  
  .el-button--primary {
    padding: 12px 32px;
    font-size: 16px;
    
    .el-icon {
      margin-right: 6px;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .search-section {
    padding: 24px;
  }
  
  .search-main {
    flex-direction: column;
    
    .city-input, .search-btn {
      width: 100%;
    }
  }
  
  .filter-group {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    
    .filter-label {
      width: auto;
    }
  }
  
  .job-header .job-info {
    flex-direction: column;
    gap: 8px;
  }
  
  .job-footer {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
    
    .job-actions {
      width: 100%;
      justify-content: space-between;
    }
  }
}
</style>
