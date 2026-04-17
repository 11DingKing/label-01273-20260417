import request from '@/utils/request'

// ==================== 职位管理 ====================

// 搜索职位
export function searchPositions(query) {
  return request({
    url: '/recruit/position/search',
    method: 'get',
    params: query
  })
}

// 获取职位列表
export function listPosition(query) {
  return request({
    url: '/recruit/position/list',
    method: 'get',
    params: query
  })
}

// 获取职位详情
export function getPosition(positionId) {
  return request({
    url: `/recruit/position/${positionId}`,
    method: 'get'
  })
}

// 获取职位详情（公开）
export function getPublicPosition(positionId) {
  return request({
    url: `/recruit/position/public/${positionId}`,
    method: 'get'
  })
}

// 发布职位
export function addPosition(data) {
  return request({
    url: '/recruit/position',
    method: 'post',
    data
  })
}

// 修改职位
export function updatePosition(data) {
  return request({
    url: '/recruit/position',
    method: 'put',
    data
  })
}

// 修改职位状态
export function changePositionStatus(positionId, status) {
  return request({
    url: '/recruit/position/status',
    method: 'put',
    params: { positionId, status }
  })
}

// 删除职位
export function delPosition(positionIds) {
  return request({
    url: `/recruit/position/${positionIds}`,
    method: 'delete'
  })
}

// ==================== 企业管理 ====================

// 获取企业信息
export function getCompanyProfile() {
  return request({
    url: '/recruit/company/profile',
    method: 'get'
  })
}

// 更新企业信息
export function updateCompanyProfile(data) {
  return request({
    url: '/recruit/company/profile',
    method: 'put',
    data
  })
}

// 获取企业列表（管理员）
export function getCompanyList(query) {
  return request({
    url: '/recruit/company/list',
    method: 'get',
    params: query
  })
}

// 提交企业认证
export function submitCompanyVerify(companyId) {
  return request({
    url: `/recruit/company/verify/submit/${companyId}`,
    method: 'post'
  })
}

// 审核企业（管理员）
export function verifyCompany(data) {
  return request({
    url: '/recruit/company/verify',
    method: 'put',
    data
  })
}

// ==================== 投递管理 ====================

// 获取投递列表
export function listApplication(query) {
  return request({
    url: '/recruit/application/list',
    method: 'get',
    params: query
  })
}

// 获取投递详情
export function getApplication(applicationId) {
  return request({
    url: `/recruit/application/${applicationId}`,
    method: 'get'
  })
}

// 更新投递状态
export function updateApplicationStatus(applicationId, status, remark) {
  return request({
    url: '/recruit/application/status',
    method: 'put',
    params: { applicationId, status, remark }
  })
}

// 收藏/取消收藏
export function collectApplication(applicationId, collected) {
  return request({
    url: `/recruit/application/collect/${applicationId}`,
    method: 'post',
    params: { collected }
  })
}

// ==================== 面试管理 ====================

// 获取面试列表
export function listInterview(query) {
  return request({
    url: '/recruit/interview/list',
    method: 'get',
    params: query
  })
}

// 获取面试详情
export function getInterview(interviewId) {
  return request({
    url: `/recruit/interview/${interviewId}`,
    method: 'get'
  })
}

// 安排面试
export function addInterview(data) {
  return request({
    url: '/recruit/interview',
    method: 'post',
    data
  })
}

// 修改面试
export function updateInterview(data) {
  return request({
    url: '/recruit/interview',
    method: 'put',
    data
  })
}

// 提交面试反馈
export function submitFeedback(data) {
  return request({
    url: '/recruit/interview/feedback',
    method: 'post',
    data
  })
}

// 录用结果
export function handleResult(applicationId, result) {
  return request({
    url: '/recruit/interview/result',
    method: 'put',
    params: { applicationId, result }
  })
}

// ==================== 统计分析 ====================

// 获取仪表盘数据
export function getDashboard() {
  return request({
    url: '/recruit/statistics/dashboard',
    method: 'get'
  })
}

// 获取职位统计
export function getPositionStats() {
  return request({
    url: '/recruit/statistics/position',
    method: 'get'
  })
}

// 获取投递统计
export function getApplicationStats() {
  return request({
    url: '/recruit/statistics/application',
    method: 'get'
  })
}

// 获取求职者仪表盘数据
export function getSeekerDashboard() {
  return request({
    url: '/recruit/statistics/seeker/dashboard',
    method: 'get'
  })
}

// 获取趋势分析
export function getTrendAnalysis(type = 'application', days = 7) {
  return request({
    url: '/recruit/statistics/trend',
    method: 'get',
    params: { type, days }
  })
}
