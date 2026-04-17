import request from '@/utils/request'

// 登录
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 注册
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 登出
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 获取验证码
export function getCaptcha() {
  return request({
    url: '/auth/captcha',
    method: 'get'
  })
}

// 获取用户信息
export function getInfo() {
  return request({
    url: '/system/user/profile',
    method: 'get'
  })
}

// 获取路由
export function getRouters() {
  return request({
    url: '/system/menu/routers',
    method: 'get'
  })
}
