import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import Cookies from 'js-cookie'
import { login, logout, getInfo } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(Cookies.get('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  // 从 localStorage 恢复 roles 和 permissions
  const roles = ref(JSON.parse(localStorage.getItem('roles') || '[]'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  const isLogin = computed(() => !!token.value)
  const isAdmin = computed(() => roles.value.includes('admin'))
  const isHr = computed(() => roles.value.includes('hr'))
  const isSeeker = computed(() => roles.value.includes('seeker'))

  // 登录
  async function loginAction(loginForm) {
    const res = await login(loginForm)
    const { token: tk, roles: r, permissions: p, ...info } = res.data
    
    token.value = tk
    roles.value = r || []
    permissions.value = p || []
    userInfo.value = info
    
    Cookies.set('token', tk, { expires: 7 })
    localStorage.setItem('userInfo', JSON.stringify(info))
    // 持久化存储 roles 和 permissions
    localStorage.setItem('roles', JSON.stringify(r || []))
    localStorage.setItem('permissions', JSON.stringify(p || []))
    
    return res
  }

  // 获取用户信息
  async function getUserInfo() {
    try {
      const res = await getInfo()
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res.data
    } catch (error) {
      return Promise.reject(error)
    }
  }

  // 登出
  async function logoutAction() {
    try {
      await logout()
    } finally {
      resetToken()
      router.push('/login')
    }
  }

  // 重置Token
  function resetToken() {
    token.value = ''
    roles.value = []
    permissions.value = []
    userInfo.value = {}
    Cookies.remove('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('roles')
    localStorage.removeItem('permissions')
  }

  // 检查权限
  function hasPermission(perm) {
    if (permissions.value.includes('*:*:*')) return true
    return permissions.value.includes(perm)
  }

  // 检查角色
  function hasRole(role) {
    return roles.value.includes(role)
  }

  return {
    token,
    userInfo,
    roles,
    permissions,
    isLogin,
    isAdmin,
    isHr,
    isSeeker,
    loginAction,
    getUserInfo,
    logoutAction,
    resetToken,
    hasPermission,
    hasRole
  }
})
