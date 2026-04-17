/**
 * 公共组件统一导出
 * 
 * 组件分类：
 * - common: 通用组件（PageHeader、SearchForm、DataTable、ConfirmDialog等）
 * - business: 业务组件（StatCard、JobCard、ApplicationCard等）
 * - charts: 图表组件（后续扩展）
 */

// 通用组件
export { default as PageHeader } from './common/PageHeader.vue'
export { default as SearchForm } from './common/SearchForm.vue'
export { default as DataTable } from './common/DataTable.vue'
export { default as ConfirmDialog } from './common/ConfirmDialog.vue'
export { default as LoadingOverlay } from './common/LoadingOverlay.vue'
export { default as EmptyState } from './common/EmptyState.vue'

// 业务组件
export { default as StatCard } from './business/StatCard.vue'
export { default as JobCard } from './business/JobCard.vue'
export { default as ApplicationCard } from './business/ApplicationCard.vue'

/**
 * 全局注册所有公共组件
 * @param {Object} app - Vue应用实例
 */
export function registerComponents(app) {
  // 通用组件
  app.component('PageHeader', () => import('./common/PageHeader.vue'))
  app.component('SearchForm', () => import('./common/SearchForm.vue'))
  app.component('DataTable', () => import('./common/DataTable.vue'))
  
  // 业务组件
  app.component('StatCard', () => import('./business/StatCard.vue'))
  app.component('JobCard', () => import('./business/JobCard.vue'))
  app.component('ApplicationCard', () => import('./business/ApplicationCard.vue'))
}

export default {
  install(app) {
    registerComponents(app)
  }
}
