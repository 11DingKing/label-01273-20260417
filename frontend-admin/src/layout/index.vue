<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '72px' : '240px'" class="layout-aside">
      <!-- Logo区域 -->
      <div class="logo-container">
        <div class="logo-icon">
          <svg viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="32" height="32" rx="8" fill="currentColor" fill-opacity="0.15"/>
            <path d="M16 8C11.58 8 8 11.58 8 16C8 20.42 11.58 24 16 24C20.42 24 24 20.42 24 16C24 11.58 20.42 8 16 8ZM18 17H17V18C17 18.55 16.55 19 16 19C15.45 19 15 18.55 15 18V17H14C13.45 17 13 16.55 13 16C13 15.45 13.45 15 14 15H15V14C15 13.45 15.45 13 16 13C16.55 13 17 13.45 17 14V15H18C18.55 15 19 15.45 19 16C19 16.55 18.55 17 18 17Z" fill="currentColor"/>
          </svg>
        </div>
        <transition name="fade">
          <span v-show="!isCollapse" class="logo-title">招聘系统</span>
        </transition>
      </div>
      
      <!-- 用户快捷信息 -->
      <div v-show="!isCollapse" class="user-quick-info">
        <el-avatar :size="36" class="user-avatar">
          {{ userInfo.nickName?.charAt(0) || 'U' }}
        </el-avatar>
        <div class="user-details">
          <span class="user-name">{{ userInfo.nickName || userInfo.userName }}</span>
          <span class="user-role">{{ roleText }}</span>
        </div>
      </div>
      
      <!-- 菜单导航 -->
      <div class="menu-wrapper">
        <el-menu
          :default-active="currentRoute"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="sidebar-menu"
        >
          <template v-for="menu in menuList" :key="menu.path">
            <!-- 有子菜单 -->
            <el-sub-menu v-if="menu.children" :index="menu.path" class="menu-submenu">
              <template #title>
                <el-icon class="menu-icon"><component :is="menu.icon" /></el-icon>
                <span class="menu-title">{{ menu.title }}</span>
              </template>
              <el-menu-item 
                v-for="child in menu.children" 
                :key="child.path" 
                :index="child.path"
                class="submenu-item"
              >
                <el-icon class="menu-icon"><component :is="child.icon" /></el-icon>
                <span class="menu-title">{{ child.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            
            <!-- 无子菜单 -->
            <el-menu-item v-else :index="menu.path" class="menu-item">
              <el-icon class="menu-icon"><component :is="menu.icon" /></el-icon>
              <span class="menu-title">{{ menu.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </div>
      
      <!-- 折叠按钮 -->
      <div class="collapse-trigger" @click="isCollapse = !isCollapse">
        <el-icon :size="18">
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
        <span v-show="!isCollapse" class="collapse-text">收起菜单</span>
      </div>
    </el-aside>
    
    <el-container class="layout-main">
      <!-- 头部 -->
      <el-header class="layout-header">
        <div class="header-left">
          <!-- 面包屑 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">
              <el-icon><HomeFilled /></el-icon>
            </el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentMeta.title">{{ currentMeta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- HR企业信息完善提示 -->
          <div v-if="showCompanyAlert" class="company-alert" @click="goToCompany">
            <el-icon class="alert-icon"><WarningFilled /></el-icon>
            <span class="alert-text">请先完善企业信息</span>
          </div>
          
          <!-- 用户下拉菜单 -->
          <el-dropdown @command="handleCommand" trigger="click" popper-class="user-dropdown-popper">
            <div class="user-dropdown-trigger">
              <el-avatar :size="40" class="trigger-avatar">
                {{ userInfo.nickName?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="trigger-name">{{ userInfo.nickName || userInfo.userName }}</span>
              <el-icon class="trigger-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="user-dropdown-menu">
                <el-dropdown-item command="profile" class="dropdown-menu-item">
                  <el-icon class="menu-item-icon"><Document /></el-icon>
                  <span class="menu-item-text">个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="logout" class="dropdown-menu-item">
                  <el-icon class="menu-item-icon"><SwitchButton /></el-icon>
                  <span class="menu-item-text">退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区 -->
      <el-main class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <keep-alive>
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'
import { getCompanyProfile } from '@/api/recruit'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const companyInfo = ref(null)
const companyLoaded = ref(false)

const userInfo = computed(() => userStore.userInfo)
const currentRoute = computed(() => route.path)
const currentMeta = computed(() => route.meta || {})

// 是否显示企业信息完善提示（仅HR用户且企业信息不完整时显示）
const showCompanyAlert = computed(() => {
  if (!userStore.isHr || !companyLoaded.value) return false
  if (!companyInfo.value) return true
  // 检查企业关键信息是否完善
  const info = companyInfo.value
  return !info.companyName || !info.industry || !info.scale || !info.city || !info.contactPerson || !info.contactPhone
})

// 跳转到企业信息页面
function goToCompany() {
  router.push('/recruit/my-company')
}

// 加载企业信息
async function loadCompanyInfo() {
  if (!userStore.isHr) return
  try {
    const res = await getCompanyProfile()
    if (res.code === 200) {
      companyInfo.value = res.data
    }
  } catch (error) {
    console.error('加载企业信息失败:', error)
  } finally {
    companyLoaded.value = true
  }
}

const roleText = computed(() => {
  if (userStore.isAdmin) return '系统管理员'
  if (userStore.isHr) return '企业HR'
  return '求职者'
})

// 根据用户类型生成菜单
const menuList = computed(() => {
  const baseMenu = [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' }
  ]
  
  if (userStore.isAdmin) {
    return [
      ...baseMenu,
      {
        path: '/system',
        title: '系统管理',
        icon: 'Setting',
        children: [
          { path: '/system/user', title: '用户管理', icon: 'User' },
          { path: '/system/role', title: '角色管理', icon: 'UserFilled' }
        ]
      },
      {
        path: '/recruit',
        title: '招聘管理',
        icon: 'Briefcase',
        children: [
          { path: '/recruit/company-audit', title: '企业列表', icon: 'OfficeBuilding' },
          { path: '/recruit/position', title: '职位管理', icon: 'Document' },
          { path: '/recruit/application', title: '简历筛选', icon: 'List' },
          { path: '/recruit/interview', title: '面试管理', icon: 'Calendar' }
        ]
      },
      { path: '/statistics/dashboard', title: '数据分析', icon: 'DataAnalysis' }
    ]
  } else if (userStore.isHr) {
    return [
      ...baseMenu,
      { path: '/recruit/my-company', title: '企业信息', icon: 'OfficeBuilding' },
      { path: '/recruit/position', title: '职位管理', icon: 'Document' },
      { path: '/recruit/application', title: '简历筛选', icon: 'List' },
      { path: '/recruit/interview', title: '面试管理', icon: 'Calendar' },
      { path: '/statistics/dashboard', title: '数据分析', icon: 'DataAnalysis' }
    ]
  } else {
    return [
      ...baseMenu,
      { path: '/seeker/profile', title: '个人资料', icon: 'User' },
      { path: '/seeker/resume', title: '我的简历', icon: 'Document' },
      { path: '/seeker/jobs', title: '职位搜索', icon: 'Search' },
      { path: '/seeker/applications', title: '投递记录', icon: 'Tickets' }
    ]
  }
})

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'logout-confirm-dialog'
    }).then(() => {
      userStore.logoutAction()
    })
  }
}

onMounted(() => {
  // 获取未读消息数量
  // 加载HR用户的企业信息
  loadCompanyInfo()
})
</script>

<style lang="scss" scoped>
// 变量定义
$primary-color: #00A6A6;
$primary-light: #00C9B1;
$primary-lighter: #E8F8F5;
$text-primary: #1F2937;
$text-secondary: #6B7280;
$text-placeholder: #9CA3AF;
$border-color: #E5E7EB;
$bg-page: #F8FAFC;
$bg-sidebar: #1E293B;
$bg-sidebar-hover: #334155;
$bg-sidebar-active: rgba($primary-color, 0.15);

.layout-container {
  height: 100vh;
  overflow: hidden;
}

// 侧边栏样式
.layout-aside {
  display: flex;
  flex-direction: column;
  background: $bg-sidebar;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  box-shadow: 4px 0 12px rgba(0, 0, 0, 0.08);
}

// Logo区域
.logo-container {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  
  .logo-icon {
    width: 32px;
    height: 32px;
    flex-shrink: 0;
    color: $primary-color;
    
    svg {
      width: 100%;
      height: 100%;
    }
  }
  
  .logo-title {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
    letter-spacing: 0.5px;
  }
}

// 用户快捷信息
.user-quick-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  margin: 12px 12px 8px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  
  .user-avatar {
    background: linear-gradient(135deg, $primary-color, $primary-light);
    font-weight: 600;
    flex-shrink: 0;
  }
  
  .user-details {
    display: flex;
    flex-direction: column;
    overflow: hidden;
    
    .user-name {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    
    .user-role {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.6);
      margin-top: 2px;
    }
  }
}

// 菜单包装器
.menu-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 0;
  
  // 自定义滚动条
  &::-webkit-scrollbar {
    width: 4px;
  }
  
  &::-webkit-scrollbar-track {
    background: transparent;
  }
  
  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.1);
    border-radius: 4px;
  }
}

// 侧边栏菜单
.sidebar-menu {
  border-right: none;
  background: transparent;
  
  --el-menu-bg-color: transparent;
  --el-menu-hover-bg-color: #{$bg-sidebar-hover};
  --el-menu-active-color: #{$primary-color};
  --el-menu-text-color: rgba(255, 255, 255, 0.7);
  --el-menu-hover-text-color: #fff;
  --el-menu-item-height: 48px;
  --el-menu-sub-item-height: 44px;
  
  .menu-item,
  .submenu-item {
    margin: 4px 12px;
    border-radius: 10px;
    transition: all 0.2s ease;
    
    &.is-active {
      background: $bg-sidebar-active !important;
      color: $primary-color !important;
      
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 20px;
        background: $primary-color;
        border-radius: 0 3px 3px 0;
      }
    }
    
    &:hover:not(.is-active) {
      background: $bg-sidebar-hover;
    }
  }
  
  .menu-submenu {
    margin: 4px 12px;
    
    :deep(.el-sub-menu__title) {
      border-radius: 10px;
      padding-left: 20px !important;
      
      &:hover {
        background: $bg-sidebar-hover;
      }
    }
    
    :deep(.el-menu--inline) {
      background: transparent;
      
      .el-menu-item {
        padding-left: 52px !important;
        margin: 2px 0;
      }
    }
  }
  
  .menu-icon {
    font-size: 18px;
    margin-right: 12px;
  }
  
  .menu-title {
    font-size: 14px;
    font-weight: 500;
  }
  
  // 折叠状态
  &.el-menu--collapse {
    .menu-item,
    .menu-submenu :deep(.el-sub-menu__title) {
      padding: 0 !important;
      justify-content: center;
      
      .menu-icon {
        margin-right: 0;
      }
    }
  }
}

// 折叠按钮
.collapse-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  cursor: pointer;
  transition: all 0.2s ease;
  color: rgba(255, 255, 255, 0.6);
  
  &:hover {
    color: #fff;
    background: rgba(255, 255, 255, 0.05);
  }
  
  .collapse-text {
    font-size: 13px;
    white-space: nowrap;
  }
}

// 主内容区
.layout-main {
  flex-direction: column;
  overflow: hidden;
  background: $bg-page;
}

// 头部样式
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  background: #fff;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  z-index: 10;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .el-breadcrumb {
      font-size: 14px;
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }
}

// 企业信息完善提示
.company-alert {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(#FF4D4F, 0.08);
  border: 1px solid rgba(#FF4D4F, 0.2);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  
  &:hover {
    background: rgba(#FF4D4F, 0.12);
    border-color: rgba(#FF4D4F, 0.3);
  }
  
  .alert-icon {
    color: #FF4D4F;
    font-size: 16px;
  }
  
  .alert-text {
    color: #FF4D4F;
    font-size: 14px;
    font-weight: 500;
  }
}

// 用户下拉菜单触发器
.user-dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 6px;
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: rgba($primary-color, 0.08);
  
  &:hover {
    background: rgba($primary-color, 0.12);
  }
  
  .trigger-avatar {
    background: $primary-color;
    color: #fff;
    font-weight: 600;
    font-size: 16px;
  }
  
  .trigger-name {
    font-size: 15px;
    font-weight: 500;
    color: $text-primary;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .trigger-arrow {
    font-size: 14px;
    color: $text-secondary;
    transition: transform 0.2s ease;
  }
  
  &:hover .trigger-arrow {
    transform: rotate(180deg);
  }
}

// 内容区
.layout-content {
  padding: 24px;
  overflow: auto;
  background: $bg-page;
}

// 用户下拉菜单弹出层
:global(.user-dropdown-popper) {
  .el-dropdown-menu {
    padding: 8px 0 !important;
    border-radius: 12px !important;
    min-width: 160px !important;
    overflow: hidden;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12) !important;
    border: none !important;
    animation: dropdownSlideIn 0.15s ease-out;
  }
}

@keyframes dropdownSlideIn {
  from {
    opacity: 0;
    transform: translateY(-4px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 用户下拉菜单样式
:deep(.user-dropdown-menu) {
  padding: 8px 0 !important;
  
  .dropdown-menu-item {
    display: flex !important;
    align-items: center;
    gap: 12px;
    padding: 12px 20px !important;
    margin: 0 !important;
    transition: background-color 0.15s ease;
    
    .menu-item-icon {
      font-size: 18px;
      color: $text-secondary;
    }
    
    .menu-item-text {
      font-size: 15px;
      color: $text-primary;
    }
    
    &:hover {
      background: #f5f5f5 !important;
    }
  }
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: all 0.25s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>
