/**
 * useMessage Hook - 消息提示管理
 * 
 * 提供统一的消息提示接口，封装 Element Plus 的消息组件
 * 
 * @example
 * ```javascript
 * const { success, error, warning, info, confirm } = useMessage()
 * 
 * // 成功提示
 * success('操作成功')
 * 
 * // 错误提示
 * error('操作失败')
 * 
 * // 确认对话框
 * const confirmed = await confirm('确定要删除吗？')
 * if (confirmed) {
 *   // 执行删除
 * }
 * ```
 */
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'

/**
 * 创建消息提示管理 Hook
 * @returns {Object} 消息提示管理对象
 */
export function useMessage() {
  /**
   * 成功消息
   * @param {string} message - 消息内容
   * @param {Object} options - 配置选项
   */
  const success = (message, options = {}) => {
    ElMessage({
      type: 'success',
      message,
      duration: 3000,
      ...options
    })
  }
  
  /**
   * 错误消息
   * @param {string} message - 消息内容
   * @param {Object} options - 配置选项
   */
  const error = (message, options = {}) => {
    ElMessage({
      type: 'error',
      message,
      duration: 5000,
      showClose: true,
      ...options
    })
  }
  
  /**
   * 警告消息
   * @param {string} message - 消息内容
   * @param {Object} options - 配置选项
   */
  const warning = (message, options = {}) => {
    ElMessage({
      type: 'warning',
      message,
      duration: 4000,
      ...options
    })
  }
  
  /**
   * 信息消息
   * @param {string} message - 消息内容
   * @param {Object} options - 配置选项
   */
  const info = (message, options = {}) => {
    ElMessage({
      type: 'info',
      message,
      duration: 3000,
      ...options
    })
  }
  
  /**
   * 确认对话框
   * @param {string} message - 确认消息
   * @param {string} title - 标题
   * @param {Object} options - 配置选项
   * @returns {Promise<boolean>} 是否确认
   */
  const confirm = async (message, title = '提示', options = {}) => {
    try {
      await ElMessageBox.confirm(message, title, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        ...options
      })
      return true
    } catch {
      return false
    }
  }
  
  /**
   * 危险确认对话框
   * @param {string} message - 确认消息
   * @param {string} title - 标题
   * @returns {Promise<boolean>} 是否确认
   */
  const confirmDanger = async (message, title = '警告') => {
    return confirm(message, title, {
      type: 'error',
      confirmButtonClass: 'el-button--danger'
    })
  }
  
  /**
   * 输入对话框
   * @param {string} message - 提示消息
   * @param {string} title - 标题
   * @param {Object} options - 配置选项
   * @returns {Promise<string|null>} 输入值或 null
   */
  const prompt = async (message, title = '请输入', options = {}) => {
    try {
      const { value } = await ElMessageBox.prompt(message, title, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        ...options
      })
      return value
    } catch {
      return null
    }
  }
  
  /**
   * 通知消息
   * @param {string} title - 标题
   * @param {string} message - 消息内容
   * @param {string} type - 类型
   * @param {Object} options - 配置选项
   */
  const notify = (title, message, type = 'info', options = {}) => {
    ElNotification({
      title,
      message,
      type,
      duration: 4500,
      ...options
    })
  }
  
  /**
   * 成功通知
   */
  const notifySuccess = (title, message) => {
    notify(title, message, 'success')
  }
  
  /**
   * 错误通知
   */
  const notifyError = (title, message) => {
    notify(title, message, 'error', { duration: 0 })
  }
  
  /**
   * 警告通知
   */
  const notifyWarning = (title, message) => {
    notify(title, message, 'warning')
  }
  
  return {
    success,
    error,
    warning,
    info,
    confirm,
    confirmDanger,
    prompt,
    notify,
    notifySuccess,
    notifyError,
    notifyWarning
  }
}

export default useMessage
