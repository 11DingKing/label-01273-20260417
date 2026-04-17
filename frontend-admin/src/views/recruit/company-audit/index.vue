<template>
  <div class="company-page">
    <!-- 页面头部 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-info">
          <h1 class="page-title">企业列表</h1>
          <p class="page-desc">管理和审核平台上的企业信息</p>
        </div>
      </div>
      
      <!-- 认证状态筛选标签 -->
      <div class="filter-tabs">
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.verifyStatus === '' }"
          @click="filterByStatus('')"
        >
          <span class="tab-label">全部企业</span>
          <span class="tab-count">{{ stats.total }}</span>
        </span>
        <span 
          class="filter-tab pending" 
          :class="{ active: queryParams.verifyStatus === '1' }"
          @click="filterByStatus('1')"
        >
          <span class="tab-label">待审核</span>
          <span class="tab-count">{{ stats.pending }}</span>
        </span>
        <span 
          class="filter-tab verified" 
          :class="{ active: queryParams.verifyStatus === '2' }"
          @click="filterByStatus('2')"
        >
          <span class="tab-label">已认证</span>
          <span class="tab-count">{{ stats.verified }}</span>
        </span>
        <span 
          class="filter-tab unverified" 
          :class="{ active: queryParams.verifyStatus === '0' }"
          @click="filterByStatus('0')"
        >
          <span class="tab-label">未认证</span>
          <span class="tab-count">{{ stats.unverified }}</span>
        </span>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-card">
      <!-- 搜索栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <el-input 
            v-model="queryParams.companyName" 
            placeholder="搜索企业名称" 
            clearable
            class="search-input"
            @keyup.enter="handleQuery"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="queryParams.industry" placeholder="行业" clearable class="industry-select">
            <el-option label="互联网" value="互联网" />
            <el-option label="金融" value="金融" />
            <el-option label="教育" value="教育" />
            <el-option label="电商" value="电商" />
            <el-option label="游戏" value="游戏" />
            <el-option label="其他" value="其他" />
          </el-select>
        </div>
        <div class="filter-right">
          <el-button @click="handleQuery">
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
        :data="companyList" 
        class="modern-table"
        row-class-name="table-row"
      >
        <el-table-column label="企业信息" min-width="240">
          <template #default="{ row }">
            <div class="company-info">
              <div class="company-avatar">
                {{ row.companyName?.charAt(0) || 'C' }}
              </div>
              <div class="info">
                <div class="name">{{ row.companyName }}</div>
                <div class="meta">
                  <span v-if="row.industry">{{ row.industry }}</span>
                  <span v-if="row.scale">{{ row.scale }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="所在城市" width="100">
          <template #default="{ row }">
            <span class="city-text">{{ row.city || '-' }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="联系方式" min-width="160">
          <template #default="{ row }">
            <div class="contact-info">
              <div class="contact-item" v-if="row.contactPerson">
                <el-icon><User /></el-icon>
                <span>{{ row.contactPerson }}</span>
              </div>
              <div class="contact-item" v-if="row.contactPhone">
                <el-icon><Phone /></el-icon>
                <span>{{ row.contactPhone }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="认证状态" width="110" align="center">
          <template #default="{ row }">
            <span class="status-badge" :class="getStatusClass(row.verifyStatus)">
              <span class="status-dot"></span>
              {{ getStatusText(row.verifyStatus) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="创建时间" width="110" align="center">
          <template #default="{ row }">
            <el-tooltip :content="formatFullDate(row.createTime)" placement="top">
              <span class="time-text">{{ formatDate(row.createTime) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
              <el-button v-if="row.verifyStatus === '1'" type="success" link size="small" @click="handleVerify(row, '2')">通过</el-button>
              <el-button v-if="row.verifyStatus === '1'" type="danger" link size="small" @click="handleVerify(row, '0')">拒绝</el-button>
              <el-button v-if="row.verifyStatus === '2'" type="warning" link size="small" @click="handleVerify(row, '0')">撤销</el-button>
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
    <el-dialog v-model="dialogVisible" title="企业详情" width="700px" class="company-dialog">
      <div class="company-detail">
        <!-- 企业基本信息 -->
        <div class="detail-section">
          <h4 class="section-title">基本信息</h4>
          <div class="company-header">
            <div class="company-avatar large">
              {{ currentCompany.companyName?.charAt(0) || 'C' }}
            </div>
            <div class="company-main">
              <div class="company-name">{{ currentCompany.companyName }}</div>
              <div class="company-tags">
                <el-tag size="small" type="info">{{ currentCompany.industry || '未知行业' }}</el-tag>
                <el-tag size="small" type="info">{{ currentCompany.scale || '未知规模' }}</el-tag>
                <el-tag size="small" :type="verifyStatusMap[currentCompany.verifyStatus]?.type">
                  {{ verifyStatusMap[currentCompany.verifyStatus]?.label }}
                </el-tag>
              </div>
            </div>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <label>企业简称</label>
              <span>{{ currentCompany.shortName || '-' }}</span>
            </div>
            <div class="info-item">
              <label>融资阶段</label>
              <span>{{ currentCompany.financingStage || '-' }}</span>
            </div>
            <div class="info-item">
              <label>企业类型</label>
              <span>{{ currentCompany.companyType || '-' }}</span>
            </div>
            <div class="info-item">
              <label>所在城市</label>
              <span>{{ currentCompany.city || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <label>详细地址</label>
              <span>{{ currentCompany.address || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <label>统一信用代码</label>
              <span>{{ currentCompany.businessLicense || '-' }}</span>
            </div>
          </div>
        </div>
        
        <!-- 企业简介 -->
        <div class="detail-section" v-if="currentCompany.description">
          <h4 class="section-title">企业简介</h4>
          <div class="description-text">{{ currentCompany.description }}</div>
        </div>
        
        <!-- 联系方式 -->
        <div class="detail-section">
          <h4 class="section-title">联系方式</h4>
          <div class="info-grid">
            <div class="info-item">
              <label>联系人</label>
              <span>{{ currentCompany.contactPerson || '-' }}</span>
            </div>
            <div class="info-item">
              <label>联系电话</label>
              <span>{{ currentCompany.contactPhone || '-' }}</span>
            </div>
            <div class="info-item">
              <label>联系邮箱</label>
              <span>{{ currentCompany.contactEmail || '-' }}</span>
            </div>
            <div class="info-item">
              <label>企业官网</label>
              <el-link v-if="currentCompany.website" :href="currentCompany.website" target="_blank" type="primary">
                {{ currentCompany.website }}
              </el-link>
              <span v-else>-</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="currentCompany.verifyStatus === '1'" type="success" @click="handleVerify(currentCompany, '2'); dialogVisible = false">
          通过认证
        </el-button>
        <el-button v-if="currentCompany.verifyStatus === '1'" type="danger" @click="handleVerify(currentCompany, '0'); dialogVisible = false">
          拒绝认证
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Search, Refresh, User, Phone } from '@element-plus/icons-vue'
import { getCompanyList, verifyCompany } from '@/api/recruit'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const companyList = ref([])
const allCompanies = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const currentCompany = ref({})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  companyName: '',
  verifyStatus: '',
  industry: ''
})

const verifyStatusMap = {
  '0': { label: '未认证', type: 'info' },
  '1': { label: '认证中', type: 'warning' },
  '2': { label: '已认证', type: 'success' }
}

// 统计数据
const stats = computed(() => {
  const list = allCompanies.value
  return {
    total: list.length,
    pending: list.filter(c => c.verifyStatus === '1').length,
    verified: list.filter(c => c.verifyStatus === '2').length,
    unverified: list.filter(c => c.verifyStatus === '0').length
  }
})

function getStatusClass(status) {
  const classes = { '0': 'unverified', '1': 'pending', '2': 'verified' }
  return classes[status] || 'unverified'
}

function getStatusText(status) {
  const texts = { '0': '未认证', '1': '认证中', '2': '已认证' }
  return texts[status] || '未知'
}

function formatDate(date) {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

function formatFullDate(date) {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

async function getList() {
  loading.value = true
  try {
    // 先获取全部数据用于统计
    const allRes = await getCompanyList({ pageNum: 1, pageSize: 999 })
    allCompanies.value = allRes.rows || []
    
    // 获取当前筛选的数据
    const res = await getCompanyList(queryParams)
    companyList.value = res.rows || []
    total.value = res.total || 0
  } catch (error) {
    console.error('获取企业列表失败:', error)
  } finally {
    loading.value = false
  }
}

function filterByStatus(status) {
  queryParams.verifyStatus = status
  queryParams.pageNum = 1
  getList()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.companyName = ''
  queryParams.verifyStatus = ''
  queryParams.industry = ''
  handleQuery()
}

function handleView(row) {
  currentCompany.value = { ...row }
  dialogVisible.value = true
}

async function handleVerify(row, status) {
  const statusText = status === '2' ? '通过认证' : status === '0' ? '拒绝/撤销认证' : ''
  
  let reason = ''
  if (status === '0' && row.verifyStatus === '1') {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝认证', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入拒绝原因'
    }).catch(() => ({ value: null }))
    
    if (value === null) return
    reason = value
  } else {
    await ElMessageBox.confirm(`确认要${statusText}该企业吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  }
  
  try {
    await verifyCompany({
      companyId: row.companyId,
      verifyStatus: status,
      verifyRemark: reason
    })
    ElMessage.success('操作成功')
    getList()
  } catch (error) {
    console.error('审核操作失败:', error)
  }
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
$verified-color: #10B981;
$unverified-color: #9CA3AF;

.company-page {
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
  
  &.pending.active {
    background: $pending-color;
    border-color: $pending-color;
  }
  &.verified.active {
    background: $verified-color;
    border-color: $verified-color;
  }
  &.unverified.active {
    background: $unverified-color;
    border-color: $unverified-color;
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
    width: 240px;
  }
  
  .industry-select {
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

// 企业信息
.company-info {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .company-avatar {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background: linear-gradient(135deg, $primary-color, #00C9B1);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    font-size: 16px;
    flex-shrink: 0;
    
    &.large {
      width: 56px;
      height: 56px;
      font-size: 22px;
      border-radius: 14px;
    }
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
      display: flex;
      gap: 8px;
      font-size: 12px;
      color: $text-secondary;
      
      span:not(:last-child)::after {
        content: '·';
        margin-left: 8px;
      }
    }
  }
}

// 城市
.city-text {
  font-size: 14px;
  color: $text-primary;
  white-space: nowrap;
}

// 联系方式
.contact-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  
  .contact-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: $text-secondary;
    white-space: nowrap;
    
    .el-icon {
      font-size: 14px;
      color: $text-secondary;
      flex-shrink: 0;
    }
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
  
  &.verified {
    background: rgba($verified-color, 0.1);
    color: $verified-color;
    .status-dot { background: $verified-color; }
  }
  
  &.unverified {
    background: rgba($unverified-color, 0.15);
    color: darken($unverified-color, 15%);
    .status-dot { background: $unverified-color; }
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

// 详情弹窗
.company-detail {
  .detail-section {
    margin-bottom: 24px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
      margin: 0 0 16px;
      padding-left: 10px;
      border-left: 3px solid $primary-color;
    }
  }
  
  .company-header {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: $bg-page;
    border-radius: 12px;
    margin-bottom: 16px;
    
    .company-main {
      .company-name {
        font-size: 18px;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 8px;
      }
      
      .company-tags {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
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
      }
    }
  }
  
  .description-text {
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.6;
    white-space: pre-wrap;
    word-break: break-word;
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
    flex-wrap: wrap;
    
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
