<template>
  <div class="login-page">
    <!-- 左侧品牌区域 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <svg class="logo-icon" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="48" height="48" rx="12" fill="currentColor" fill-opacity="0.1"/>
            <path d="M24 14C18.48 14 14 18.48 14 24C14 29.52 18.48 34 24 34C29.52 34 34 29.52 34 24C34 18.48 29.52 14 24 14ZM27 25H25V27C25 27.55 24.55 28 24 28C23.45 28 23 27.55 23 27V25H21C20.45 25 20 24.55 20 24C20 23.45 20.45 23 21 23H23V21C23 20.45 23.45 20 24 20C24.55 20 25 20.45 25 21V23H27C27.55 23 28 23.45 28 24C28 24.55 27.55 25 27 25Z" fill="currentColor"/>
          </svg>
          <span class="logo-text">招聘管理系统</span>
        </div>
        
        <h1 class="brand-title">智能招聘，高效匹配</h1>
        <p class="brand-desc">为企业提供一站式招聘解决方案，智能匹配人才，提升招聘效率</p>
        
        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="feature-text">
              <span class="feature-title">智能简历筛选</span>
              <span class="feature-desc">AI驱动的简历分析与匹配</span>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="feature-text">
              <span class="feature-title">数据化招聘</span>
              <span class="feature-desc">实时数据分析与决策支持</span>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><Connection /></el-icon>
            </div>
            <div class="feature-text">
              <span class="feature-title">高效协作</span>
              <span class="feature-desc">团队协同面试管理</span>
            </div>
          </div>
        </div>
        
        <div class="brand-stats">
          <div class="stat-item">
            <span class="stat-number">10K+</span>
            <span class="stat-label">企业用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">500K+</span>
            <span class="stat-label">人才库</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">98%</span>
            <span class="stat-label">满意度</span>
          </div>
        </div>
      </div>
      
      <!-- 装饰图形 -->
      <div class="brand-decoration">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
        <div class="circle circle-3"></div>
      </div>
    </div>
    
    <!-- 右侧登录区域 -->
    <div class="login-main">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>登录您的账户以继续</p>
        </div>
        
        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
          <el-form-item prop="username">
            <el-input 
              v-model="loginForm.username" 
              placeholder="请输入用户名" 
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              class="custom-input"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <div class="login-options">
              <el-link type="primary" :underline="false" class="forget-link" @click="showForgotPassword = true">忘记密码？</el-link>
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
          
          <div class="login-footer">
            <span class="footer-text">还没有账号？</span>
            <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
          </div>
        </el-form>
        
        <div class="demo-section">
          <div class="divider">
            <span>体验账号</span>
          </div>
          <div class="demo-accounts">
            <div 
              v-for="account in demoAccounts" 
              :key="account.username"
              class="demo-account" 
              @click="fillAccount(account.username, account.password)"
            >
              <div class="account-avatar" :class="account.type">
                <el-icon><component :is="account.icon" /></el-icon>
              </div>
              <div class="account-info">
                <span class="account-role">{{ account.role }}</span>
                <span class="account-credentials">{{ account.username }}</span>
              </div>
              <el-icon class="account-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
      
      <div class="login-copyright">
        <span>© 2026 招聘管理系统 · 保留所有权利</span>
      </div>
    </div>
    
    <!-- 忘记密码弹窗 -->
    <el-dialog
      v-model="showForgotPassword"
      :show-close="false"
      width="440px"
      class="forgot-dialog"
      :close-on-click-modal="false"
      align-center
    >
      <template #header>
        <div class="forgot-header">
          <div class="header-title">
            <el-icon class="back-icon" v-if="forgotStep > 1 && forgotStep < 4" @click="forgotStep--">
              <ArrowLeft />
            </el-icon>
            <span>{{ forgotStep === 4 ? '重置成功' : '找回密码' }}</span>
          </div>
          <el-icon class="close-icon" @click="closeForgotDialog"><Close /></el-icon>
        </div>
      </template>
      
      <!-- 步骤指示器 -->
      <div class="forgot-steps" v-if="forgotStep < 4">
        <div class="step" :class="{ active: forgotStep >= 1, done: forgotStep > 1 }">
          <div class="step-dot">
            <el-icon v-if="forgotStep > 1"><Check /></el-icon>
            <span v-else>1</span>
          </div>
          <span class="step-label">验证账号</span>
        </div>
        <div class="step-line" :class="{ active: forgotStep > 1 }"></div>
        <div class="step" :class="{ active: forgotStep >= 2, done: forgotStep > 2 }">
          <div class="step-dot">
            <el-icon v-if="forgotStep > 2"><Check /></el-icon>
            <span v-else>2</span>
          </div>
          <span class="step-label">输入验证码</span>
        </div>
        <div class="step-line" :class="{ active: forgotStep > 2 }"></div>
        <div class="step" :class="{ active: forgotStep >= 3 }">
          <div class="step-dot">3</div>
          <span class="step-label">设置新密码</span>
        </div>
      </div>
      
      <!-- 步骤1: 输入账号和邮箱 -->
      <div class="forgot-content" v-if="forgotStep === 1">
        <p class="forgot-desc">请输入您的账号和注册邮箱，我们将发送验证码至您的邮箱</p>
        <el-form ref="forgotFormRef" :model="forgotForm" :rules="forgotRules">
          <el-form-item prop="username">
            <el-input 
              v-model="forgotForm.username" 
              placeholder="请输入用户名"
              size="large"
              class="forgot-input"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="email">
            <el-input 
              v-model="forgotForm.email" 
              placeholder="请输入注册邮箱"
              size="large"
              class="forgot-input"
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 步骤2: 输入验证码 -->
      <div class="forgot-content" v-if="forgotStep === 2">
        <div class="verify-info">
          <el-icon class="verify-icon"><Message /></el-icon>
          <p>验证码已发送至</p>
          <p class="verify-email">{{ forgotForm.email }}</p>
        </div>
        <div class="verify-code-input">
          <el-input
            v-model="forgotForm.verifyCode"
            placeholder="请输入6位验证码"
            size="large"
            maxlength="6"
            class="forgot-input code-input"
          />
        </div>
        <div class="resend-tip">
          <span>没有收到验证码？</span>
          <el-link type="primary" :underline="false" @click="resendCode">重新发送</el-link>
        </div>
        <div class="demo-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>演示验证码：123456</span>
        </div>
      </div>
      
      <!-- 步骤3: 设置新密码 -->
      <div class="forgot-content" v-if="forgotStep === 3">
        <p class="forgot-desc">请设置您的新密码，密码长度不少于6位</p>
        <el-form ref="resetFormRef" :model="resetForm" :rules="resetRules">
          <el-form-item prop="newPassword">
            <el-input
              v-model="resetForm.newPassword"
              type="password"
              placeholder="请输入新密码"
              size="large"
              show-password
              class="forgot-input"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="resetForm.confirmPassword"
              type="password"
              placeholder="请确认新密码"
              size="large"
              show-password
              class="forgot-input"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 步骤4: 完成 -->
      <div class="forgot-content success-content" v-if="forgotStep === 4">
        <div class="success-icon">
          <el-icon><CircleCheckFilled /></el-icon>
        </div>
        <h3>密码重置成功</h3>
        <p>您的密码已成功重置，请使用新密码登录</p>
      </div>
      
      <template #footer>
        <div class="forgot-footer">
          <el-button 
            v-if="forgotStep < 4"
            type="primary" 
            size="large" 
            class="forgot-btn"
            :loading="forgotLoading"
            @click="handleForgotNext"
          >
            {{ forgotStep === 3 ? '确认重置' : '下一步' }}
          </el-button>
          <el-button 
            v-else
            type="primary" 
            size="large" 
            class="forgot-btn"
            @click="closeForgotDialog"
          >
            返回登录
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)

// 忘记密码相关
const showForgotPassword = ref(false)
const forgotStep = ref(1) // 1: 输入账号, 2: 验证身份, 3: 重置密码, 4: 完成
const forgotLoading = ref(false)
const forgotFormRef = ref()
const resetFormRef = ref()

const forgotForm = reactive({
  username: '',
  email: '',
  verifyCode: ''
})

const resetForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const forgotRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  verifyCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== resetForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demoAccounts = [
  { 
    username: 'admin', 
    password: 'admin123', 
    role: '系统管理员', 
    type: 'admin',
    icon: 'Setting'
  },
  { 
    username: 'hr001', 
    password: 'admin123', 
    role: '企业HR', 
    type: 'hr',
    icon: 'OfficeBuilding'
  },
  { 
    username: 'seeker001', 
    password: 'admin123', 
    role: '求职者', 
    type: 'seeker',
    icon: 'User'
  }
]

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await userStore.loginAction(loginForm)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

function fillAccount(username, password) {
  loginForm.username = username
  loginForm.password = password
}

// 忘记密码相关函数
function closeForgotDialog() {
  showForgotPassword.value = false
  setTimeout(() => {
    forgotStep.value = 1
    forgotForm.username = ''
    forgotForm.email = ''
    forgotForm.verifyCode = ''
    resetForm.newPassword = ''
    resetForm.confirmPassword = ''
  }, 300)
}

async function handleForgotNext() {
  if (forgotStep.value === 1) {
    const valid = await forgotFormRef.value.validate().catch(() => false)
    if (!valid) return
    
    forgotLoading.value = true
    // 模拟发送验证码
    setTimeout(() => {
      forgotLoading.value = false
      forgotStep.value = 2
      ElMessage.success('验证码已发送至您的邮箱')
    }, 1000)
  } else if (forgotStep.value === 2) {
    if (!forgotForm.verifyCode) {
      ElMessage.warning('请输入验证码')
      return
    }
    
    forgotLoading.value = true
    // 模拟验证验证码
    setTimeout(() => {
      forgotLoading.value = false
      if (forgotForm.verifyCode === '123456') {
        forgotStep.value = 3
      } else {
        ElMessage.error('验证码错误，请重新输入')
      }
    }, 800)
  } else if (forgotStep.value === 3) {
    const valid = await resetFormRef.value.validate().catch(() => false)
    if (!valid) return
    
    forgotLoading.value = true
    // 模拟重置密码
    setTimeout(() => {
      forgotLoading.value = false
      forgotStep.value = 4
      ElMessage.success('密码重置成功')
    }, 1000)
  }
}

function resendCode() {
  forgotLoading.value = true
  setTimeout(() => {
    forgotLoading.value = false
    ElMessage.success('验证码已重新发送')
  }, 1000)
}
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

.login-page {
  display: flex;
  min-height: 100vh;
  background: $bg-page;
}

// 左侧品牌区域
.login-brand {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #00A6A6 0%, #00796B 50%, #004D40 100%);
  padding: 60px;
  position: relative;
  overflow: hidden;
  
  @media (max-width: 1024px) {
    display: none;
  }
}

.brand-content {
  position: relative;
  z-index: 2;
  max-width: 520px;
  color: #fff;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 48px;
  
  .logo-icon {
    width: 48px;
    height: 48px;
    color: #fff;
  }
  
  .logo-text {
    font-size: 22px;
    font-weight: 700;
    letter-spacing: 1px;
  }
}

.brand-title {
  font-size: 42px;
  font-weight: 700;
  line-height: 1.3;
  margin-bottom: 16px;
  letter-spacing: -0.5px;
}

.brand-desc {
  font-size: 17px;
  line-height: 1.7;
  opacity: 0.9;
  margin-bottom: 48px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 24px;
  margin-bottom: 48px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .feature-icon {
    width: 48px;
    height: 48px;
    background: rgba(255, 255, 255, 0.15);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    backdrop-filter: blur(10px);
    
    .el-icon {
      font-size: 24px;
    }
  }
  
  .feature-text {
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .feature-title {
      font-size: 16px;
      font-weight: 600;
    }
    
    .feature-desc {
      font-size: 14px;
      opacity: 0.8;
    }
  }
}

.brand-stats {
  display: flex;
  gap: 48px;
  padding-top: 32px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  
  .stat-number {
    font-size: 32px;
    font-weight: 700;
  }
  
  .stat-label {
    font-size: 14px;
    opacity: 0.8;
  }
}

// 装饰元素
.brand-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  
  .circle {
    position: absolute;
    border-radius: 50%;
    border: 1px solid rgba(255, 255, 255, 0.1);
    
    &.circle-1 {
      width: 400px;
      height: 400px;
      top: -100px;
      right: -100px;
      background: radial-gradient(circle, rgba(255,255,255,0.05) 0%, transparent 70%);
    }
    
    &.circle-2 {
      width: 300px;
      height: 300px;
      bottom: -50px;
      left: -50px;
      background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 70%);
    }
    
    &.circle-3 {
      width: 200px;
      height: 200px;
      top: 50%;
      right: 10%;
      background: radial-gradient(circle, rgba(255,255,255,0.04) 0%, transparent 70%);
    }
  }
}

// 右侧登录区域
.login-main {
  flex: 0 0 520px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
  
  @media (max-width: 1024px) {
    flex: 1;
    max-width: 100%;
  }
}

.login-card {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  
  h2 {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8px;
  }
  
  p {
    color: $text-secondary;
    font-size: 15px;
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 24px;
  }
  
  .custom-input {
    :deep(.el-input__wrapper) {
      padding: 0 16px;
      height: 52px;
      border-radius: 12px;
      box-shadow: 0 0 0 1px $border-color inset;
      transition: all 0.2s ease;
      
      &:hover {
        box-shadow: 0 0 0 1px $primary-light inset;
      }
      
      &.is-focus {
        box-shadow: 0 0 0 2px $primary-color inset;
      }
    }
    
    .input-icon {
      font-size: 18px;
      color: $text-placeholder;
    }
  }
  
  .login-options {
    width: 100%;
    display: flex;
    justify-content: flex-end;
    align-items: center;
    
    .forget-link {
      font-size: 14px;
      font-weight: 500;
      
      &:hover {
        opacity: 0.8;
      }
    }
  }
  
  .login-btn {
    width: 100%;
    height: 52px;
    font-size: 16px;
    font-weight: 600;
    border-radius: 12px;
    background: linear-gradient(135deg, $primary-color, $primary-light);
    border: none;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba($primary-color, 0.35);
    }
    
    &:active {
      transform: translateY(0);
    }
  }
}

.login-footer {
  text-align: center;
  margin-top: 8px;
  
  .footer-text {
    color: $text-secondary;
    font-size: 14px;
  }
  
  .el-link {
    font-size: 14px;
    font-weight: 500;
  }
}

// 体验账号区域
.demo-section {
  margin-top: 40px;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  
  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: $border-color;
  }
  
  span {
    padding: 0 16px;
    color: $text-placeholder;
    font-size: 13px;
    white-space: nowrap;
  }
}

.demo-accounts {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.demo-account {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  background: $bg-page;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid transparent;
  
  &:hover {
    background: $primary-lighter;
    border-color: $primary-light;
    
    .account-arrow {
      transform: translateX(4px);
      color: $primary-color;
    }
  }
  
  .account-avatar {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 20px;
      color: #fff;
    }
    
    &.admin {
      background: linear-gradient(135deg, #722ED1, #B37FEB);
    }
    &.hr {
      background: linear-gradient(135deg, $primary-color, $primary-light);
    }
    &.seeker {
      background: linear-gradient(135deg, #1890FF, #69B1FF);
    }
  }
  
  .account-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
    
    .account-role {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
    }
    
    .account-credentials {
      font-size: 13px;
      color: $text-secondary;
    }
  }
  
  .account-arrow {
    color: $text-placeholder;
    transition: all 0.2s ease;
  }
}

// 版权信息
.login-copyright {
  margin-top: 40px;
  text-align: center;
  
  span {
    font-size: 13px;
    color: $text-placeholder;
  }
}

// 忘记密码弹窗样式
:deep(.forgot-dialog) {
  .el-dialog {
    border-radius: 20px;
    overflow: hidden;
  }
  
  .el-dialog__header {
    padding: 0;
    margin: 0;
  }
  
  .el-dialog__body {
    padding: 0 32px;
  }
  
  .el-dialog__footer {
    padding: 24px 32px 32px;
  }
}

.forgot-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid $border-color;
  
  .header-title {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    
    .back-icon {
      font-size: 18px;
      color: $text-secondary;
      cursor: pointer;
      padding: 4px;
      border-radius: 6px;
      transition: all 0.2s;
      
      &:hover {
        background: $bg-page;
        color: $primary-color;
      }
    }
  }
  
  .close-icon {
    font-size: 20px;
    color: $text-placeholder;
    cursor: pointer;
    padding: 4px;
    border-radius: 6px;
    transition: all 0.2s;
    
    &:hover {
      background: $bg-page;
      color: $text-primary;
    }
  }
}

// 步骤指示器
.forgot-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px 0;
  
  .step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    
    .step-dot {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      background: $border-color;
      color: $text-placeholder;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 14px;
      font-weight: 600;
      transition: all 0.3s;
    }
    
    .step-label {
      font-size: 12px;
      color: $text-placeholder;
      white-space: nowrap;
      transition: all 0.3s;
    }
    
    &.active {
      .step-dot {
        background: $primary-color;
        color: #fff;
      }
      
      .step-label {
        color: $primary-color;
        font-weight: 500;
      }
    }
    
    &.done {
      .step-dot {
        background: $primary-color;
        color: #fff;
      }
    }
  }
  
  .step-line {
    width: 48px;
    height: 2px;
    background: $border-color;
    margin: 0 8px 20px;
    transition: all 0.3s;
    
    &.active {
      background: $primary-color;
    }
  }
}

// 忘记密码内容区
.forgot-content {
  padding-bottom: 8px;
  
  .forgot-desc {
    color: $text-secondary;
    font-size: 14px;
    line-height: 1.6;
    margin-bottom: 24px;
    text-align: center;
  }
  
  .forgot-input {
    :deep(.el-input__wrapper) {
      padding: 0 16px;
      height: 48px;
      border-radius: 12px;
      box-shadow: 0 0 0 1px $border-color inset;
      
      &:hover {
        box-shadow: 0 0 0 1px $primary-light inset;
      }
      
      &.is-focus {
        box-shadow: 0 0 0 2px $primary-color inset;
      }
    }
    
    .el-icon {
      font-size: 18px;
      color: $text-placeholder;
    }
  }
}

// 验证码页面
.verify-info {
  text-align: center;
  margin-bottom: 24px;
  
  .verify-icon {
    font-size: 48px;
    color: $primary-color;
    margin-bottom: 16px;
  }
  
  p {
    color: $text-secondary;
    font-size: 14px;
    margin: 4px 0;
  }
  
  .verify-email {
    color: $text-primary;
    font-weight: 600;
    font-size: 15px;
  }
}

.verify-code-input {
  margin-bottom: 16px;
  
  .code-input {
    :deep(.el-input__inner) {
      text-align: center;
      font-size: 20px;
      letter-spacing: 8px;
      font-weight: 600;
    }
  }
}

.resend-tip {
  text-align: center;
  font-size: 14px;
  color: $text-secondary;
  margin-bottom: 16px;
  
  .el-link {
    font-size: 14px;
    margin-left: 4px;
  }
}

.demo-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px;
  background: rgba($primary-color, 0.08);
  border-radius: 8px;
  font-size: 13px;
  color: $primary-color;
  
  .el-icon {
    font-size: 16px;
  }
}

// 成功页面
.success-content {
  text-align: center;
  padding: 32px 0;
  
  .success-icon {
    .el-icon {
      font-size: 72px;
      color: #52C41A;
    }
  }
  
  h3 {
    font-size: 20px;
    font-weight: 600;
    color: $text-primary;
    margin: 20px 0 12px;
  }
  
  p {
    color: $text-secondary;
    font-size: 14px;
  }
}

// 弹窗底部按钮
.forgot-footer {
  .forgot-btn {
    width: 100%;
    height: 48px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 12px;
    background: linear-gradient(135deg, $primary-color, $primary-light);
    border: none;
    
    &:hover {
      opacity: 0.9;
    }
  }
}
</style>
