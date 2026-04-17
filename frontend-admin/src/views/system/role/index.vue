<template>
  <div class="role-page">
    <!-- 页面头部 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-info">
          <h1 class="page-title">角色管理</h1>
          <p class="page-desc">管理系统角色，配置不同角色的权限</p>
        </div>
      </div>
      
      <!-- 统计概览 -->
      <div class="stat-overview">
        <div class="overview-item">
          <span class="overview-value">{{ roleList.length }}</span>
          <span class="overview-label">全部角色</span>
        </div>
        <div class="overview-divider"></div>
        <div class="overview-item">
          <span class="overview-value text-success">{{ activeCount }}</span>
          <span class="overview-label">启用中</span>
        </div>
        <div class="overview-divider"></div>
        <div class="overview-item">
          <span class="overview-value text-danger">{{ disabledCount }}</span>
          <span class="overview-label">已停用</span>
        </div>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-card">
      <!-- 数据表格 -->
      <el-table 
        v-loading="loading"
        :data="roleList" 
        class="modern-table"
        row-class-name="table-row"
      >
        <el-table-column label="角色信息" min-width="220">
          <template #default="{ row }">
            <div class="role-info">
              <div class="role-icon" :class="getRoleIconClass(row.roleKey)">
                <el-icon><component :is="getRoleIcon(row.roleKey)" /></el-icon>
              </div>
              <div class="info">
                <div class="name">{{ row.roleName }}</div>
                <div class="key">{{ row.roleKey }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="权限范围" min-width="200">
          <template #default="{ row }">
            <div class="permission-tags">
              <el-tag 
                v-for="perm in getPermissionTags(row.roleKey)" 
                :key="perm" 
                size="small" 
                type="info"
                class="perm-tag"
              >
                {{ perm }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="排序" width="80" align="center">
          <template #default="{ row }">
            <span class="sort-badge">{{ row.roleSort }}</span>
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
        
        <el-table-column label="备注" min-width="150">
          <template #default="{ row }">
            <span class="remark-text">{{ row.remark || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { UserFilled, Avatar, User } from '@element-plus/icons-vue'

const loading = ref(false)
const roleList = ref([])

// 统计数据
const activeCount = computed(() => roleList.value.filter(r => r.status === '0').length)
const disabledCount = computed(() => roleList.value.filter(r => r.status === '1').length)

function getRoleIcon(roleKey) {
  const icons = {
    'admin': UserFilled,
    'hr': Avatar,
    'seeker': User
  }
  return icons[roleKey] || User
}

function getRoleIconClass(roleKey) {
  const classes = {
    'admin': 'admin',
    'hr': 'hr',
    'seeker': 'seeker'
  }
  return classes[roleKey] || 'default'
}

function getPermissionTags(roleKey) {
  const permissions = {
    'admin': ['全部权限', '系统管理', '用户管理', '数据统计'],
    'hr': ['职位管理', '简历筛选', '面试安排', '企业管理'],
    'seeker': ['职位浏览', '简历投递', '个人中心']
  }
  return permissions[roleKey] || ['基础权限']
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
    const res = await request({ url: '/system/role/all', method: 'get' })
    roleList.value = res.data || []
  } catch (error) {
    console.error('加载角色列表失败:', error)
  } finally {
    loading.value = false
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

// 角色颜色
$admin-color: #722ED1;
$hr-color: #1890FF;
$seeker-color: #52C41A;

// 状态颜色
$success-color: #10B981;
$danger-color: #EF4444;

.role-page {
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
    &.text-danger { color: $danger-color; }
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
    padding: 20px 12px;
    border-bottom: 1px solid $border-color;
  }
}

// 角色信息
.role-info {
  display: flex;
  align-items: center;
  gap: 14px;
  
  .role-icon {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    
    .el-icon {
      font-size: 22px;
      color: #fff;
    }
    
    &.admin {
      background: linear-gradient(135deg, $admin-color, lighten($admin-color, 15%));
    }
    
    &.hr {
      background: linear-gradient(135deg, $hr-color, lighten($hr-color, 15%));
    }
    
    &.seeker {
      background: linear-gradient(135deg, $seeker-color, lighten($seeker-color, 15%));
    }
    
    &.default {
      background: linear-gradient(135deg, $text-secondary, lighten($text-secondary, 15%));
    }
  }
  
  .info {
    min-width: 0;
    
    .name {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 4px;
    }
    
    .key {
      font-size: 13px;
      color: $text-secondary;
      font-family: 'Monaco', 'Menlo', monospace;
    }
  }
}

// 权限标签
.permission-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  
  .perm-tag {
    border-radius: 6px;
    font-size: 12px;
  }
}

// 排序徽章
.sort-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: $bg-page;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  color: $text-secondary;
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
    background: rgba($success-color, 0.1);
    color: $success-color;
    .status-dot { background: $success-color; }
  }
  
  &.disabled {
    background: rgba($danger-color, 0.1);
    color: $danger-color;
    .status-dot { background: $danger-color; }
  }
}

// 时间
.time-text {
  font-size: 13px;
  color: $text-secondary;
  white-space: nowrap;
}

// 备注
.remark-text {
  font-size: 13px;
  color: $text-secondary;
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
}

@media (max-width: 768px) {
  .page-header-card {
    padding: 20px;
  }
  
  .header-info .page-title {
    font-size: 20px;
  }
}
</style>
