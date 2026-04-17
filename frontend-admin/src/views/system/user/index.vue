<template>
  <div class="user-page">
    <!-- 页面头部 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-info">
          <h1 class="page-title">用户管理</h1>
          <p class="page-desc">管理系统用户，包括管理员、HR和求职者账户</p>
        </div>
      </div>
      
      <!-- 用户类型筛选标签 -->
      <div class="filter-tabs">
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.userType === '' }"
          @click="filterByType('')"
        >
          <span class="tab-label">全部用户</span>
          <span class="tab-count">{{ stats.total }}</span>
        </span>
        <span 
          class="filter-tab admin" 
          :class="{ active: queryParams.userType === '00' }"
          @click="filterByType('00')"
        >
          <span class="tab-label">管理员</span>
          <span class="tab-count">{{ stats.admin }}</span>
        </span>
        <span 
          class="filter-tab hr" 
          :class="{ active: queryParams.userType === '01' }"
          @click="filterByType('01')"
        >
          <span class="tab-label">HR</span>
          <span class="tab-count">{{ stats.hr }}</span>
        </span>
        <span 
          class="filter-tab seeker" 
          :class="{ active: queryParams.userType === '02' }"
          @click="filterByType('02')"
        >
          <span class="tab-label">求职者</span>
          <span class="tab-count">{{ stats.seeker }}</span>
        </span>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-card">
      <!-- 搜索栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <el-input 
            v-model="queryParams.userName" 
            placeholder="搜索用户名/昵称" 
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="queryParams.status" placeholder="状态" clearable class="status-select">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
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
        :data="userList" 
        class="modern-table"
        row-class-name="table-row"
      >
        <el-table-column label="用户信息" min-width="200">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="40" class="avatar">{{ row.nickName?.charAt(0) || row.userName?.charAt(0) || 'U' }}</el-avatar>
              <div class="info">
                <div class="name">{{ row.nickName || row.userName }}</div>
                <div class="username">@{{ row.userName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="用户类型" width="110" align="center">
          <template #default="{ row }">
            <span class="type-badge" :class="getTypeClass(row.userType)">
              {{ getUserType(row.userType) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="联系方式" min-width="180">
          <template #default="{ row }">
            <div class="contact-info">
              <div class="contact-item" v-if="row.phonenumber">
                <el-icon><Phone /></el-icon>
                <span>{{ row.phonenumber }}</span>
              </div>
              <div class="contact-item" v-if="row.email">
                <el-icon><Message /></el-icon>
                <span>{{ row.email }}</span>
              </div>
              <span v-if="!row.phonenumber && !row.email" class="no-contact">未填写</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <span class="status-badge" :class="row.status === '0' ? 'active' : 'disabled'">
              <span class="status-dot"></span>
              {{ row.status === '0' ? '正常' : '停用' }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="创建时间" width="120" align="center">
          <template #default="{ row }">
            <el-tooltip :content="formatFullDate(row.createTime)" placement="top">
              <span class="time-text">{{ formatDate(row.createTime) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button type="warning" link size="small" @click="handleResetPwd(row)">重置</el-button>
              <el-button v-if="row.userId !== 1" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { listUser, delUser, resetUserPwd } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const userList = ref([])
const allUsers = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  userType: '',
  status: ''
})

// 统计数据
const stats = computed(() => {
  const list = allUsers.value
  return {
    total: list.length,
    admin: list.filter(u => u.userType === '00').length,
    hr: list.filter(u => u.userType === '01').length,
    seeker: list.filter(u => u.userType === '02').length
  }
})

function getUserType(type) {
  const types = { '00': '管理员', '01': 'HR', '02': '求职者' }
  return types[type] || '未知'
}

function getTypeClass(type) {
  const classes = { '00': 'admin', '01': 'hr', '02': 'seeker' }
  return classes[type] || 'default'
}

function formatDate(time) {
  if (!time) return '-'
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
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
    const allRes = await listUser({ pageNum: 1, pageSize: 999 })
    allUsers.value = allRes.rows || []
    
    // 获取当前筛选的数据
    const res = await listUser(queryParams)
    userList.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function filterByType(type) {
  queryParams.userType = type
  queryParams.pageNum = 1
  getList()
}

function handleSearch() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.userName = ''
  queryParams.userType = ''
  queryParams.status = ''
  getList()
}

function handleEdit(row) {
  ElMessage.info('编辑功能开发中')
}

async function handleResetPwd(row) {
  const { value } = await ElMessageBox.prompt('请输入新密码', '重置密码', {
    inputPattern: /^.{5,20}$/,
    inputErrorMessage: '密码长度5-20位'
  })
  await resetUserPwd(row.userId, value)
  ElMessage.success('重置成功')
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该用户吗？', '提示', { type: 'warning' })
  await delUser(row.userId)
  ElMessage.success('删除成功')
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

// 用户类型颜色
$admin-color: #722ED1;
$hr-color: #1890FF;
$seeker-color: #52C41A;

// 状态颜色
$active-color: #10B981;
$disabled-color: #EF4444;

.user-page {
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
  
  // 各类型的激活颜色
  &.admin.active {
    background: $admin-color;
    border-color: $admin-color;
  }
  &.hr.active {
    background: $hr-color;
    border-color: $hr-color;
  }
  &.seeker.active {
    background: $seeker-color;
    border-color: $seeker-color;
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
  
  .status-select {
    width: 120px;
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

// 用户信息
.user-info {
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
      margin-bottom: 2px;
    }
    
    .username {
      font-size: 12px;
      color: $text-secondary;
    }
  }
}

// 用户类型徽章
.type-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
  
  &.admin {
    background: rgba($admin-color, 0.1);
    color: $admin-color;
  }
  
  &.hr {
    background: rgba($hr-color, 0.1);
    color: $hr-color;
  }
  
  &.seeker {
    background: rgba($seeker-color, 0.1);
    color: $seeker-color;
  }
  
  &.default {
    background: rgba($text-secondary, 0.1);
    color: $text-secondary;
  }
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
  
  .no-contact {
    font-size: 13px;
    color: #C0C4CC;
    white-space: nowrap;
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
  
  &.active {
    background: rgba($active-color, 0.1);
    color: $active-color;
    .status-dot { background: $active-color; }
  }
  
  &.disabled {
    background: rgba($disabled-color, 0.1);
    color: $disabled-color;
    .status-dot { background: $disabled-color; }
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
