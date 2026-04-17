import request from '@/utils/request'

// ==================== 个人资料 ====================

// 获取个人资料
export function getSeekerProfile() {
  return request({
    url: '/recruit/seeker/profile',
    method: 'get'
  })
}

// 更新个人资料
export function updateSeekerProfile(data) {
  return request({
    url: '/recruit/seeker/profile',
    method: 'put',
    data
  })
}

// ==================== 简历管理 ====================

// 获取简历列表
export function listResume() {
  return request({
    url: '/recruit/seeker/resume/list',
    method: 'get'
  })
}

// 获取简历详情
export function getResume(resumeId) {
  return request({
    url: `/recruit/seeker/resume/${resumeId}`,
    method: 'get'
  })
}

// 创建简历
export function addResume(data) {
  return request({
    url: '/recruit/seeker/resume',
    method: 'post',
    data
  })
}

// 更新简历
export function updateResume(data) {
  return request({
    url: '/recruit/seeker/resume',
    method: 'put',
    data
  })
}

// 设置默认简历
export function setDefaultResume(resumeId) {
  return request({
    url: `/recruit/seeker/resume/default/${resumeId}`,
    method: 'put'
  })
}

// 删除简历
export function delResume(resumeIds) {
  return request({
    url: `/recruit/seeker/resume/${resumeIds}`,
    method: 'delete'
  })
}

// ==================== 投递管理 ====================

// 投递简历
export function applyPosition(positionId, resumeId) {
  return request({
    url: '/recruit/seeker/apply',
    method: 'post',
    params: { positionId, resumeId }
  })
}

// 我的投递列表
export function myApplications(query) {
  return request({
    url: '/recruit/seeker/applications',
    method: 'get',
    params: query
  })
}

// 检查是否已投递
export function checkApplied(positionId) {
  return request({
    url: `/recruit/seeker/check-applied/${positionId}`,
    method: 'get'
  })
}
