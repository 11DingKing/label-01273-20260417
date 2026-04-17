/**
 * useLoading Hook - 加载状态管理
 * 
 * 提供统一的加载状态管理，支持多个加载状态的追踪
 * 
 * @example
 * ```javascript
 * const { loading, startLoading, stopLoading, withLoading } = useLoading()
 * 
 * // 手动控制
 * startLoading()
 * await fetchData()
 * stopLoading()
 * 
 * // 自动控制
 * await withLoading(async () => {
 *   await fetchData()
 * })
 * ```
 */
import { ref, computed } from 'vue'

/**
 * 创建加载状态管理 Hook
 * @param {boolean} initialState - 初始加载状态
 * @returns {Object} 加载状态管理对象
 */
export function useLoading(initialState = false) {
  /** 加载状态 */
  const loading = ref(initialState)
  
  /** 加载计数（支持嵌套加载） */
  const loadingCount = ref(0)
  
  /**
   * 开始加载
   */
  const startLoading = () => {
    loadingCount.value++
    loading.value = true
  }
  
  /**
   * 停止加载
   */
  const stopLoading = () => {
    loadingCount.value = Math.max(0, loadingCount.value - 1)
    if (loadingCount.value === 0) {
      loading.value = false
    }
  }
  
  /**
   * 包装异步函数，自动管理加载状态
   * @param {Function} fn - 异步函数
   * @returns {Promise<any>} 异步函数结果
   */
  const withLoading = async (fn) => {
    startLoading()
    try {
      return await fn()
    } finally {
      stopLoading()
    }
  }
  
  /**
   * 重置加载状态
   */
  const resetLoading = () => {
    loadingCount.value = 0
    loading.value = false
  }
  
  return {
    loading: computed(() => loading.value),
    startLoading,
    stopLoading,
    withLoading,
    resetLoading
  }
}

/**
 * 创建多加载状态管理 Hook
 * @returns {Object} 多加载状态管理对象
 */
export function useMultiLoading() {
  /** 加载状态映射 */
  const loadingMap = ref(new Map())
  
  /**
   * 获取指定 key 的加载状态
   * @param {string} key - 加载状态标识
   */
  const isLoading = (key) => {
    return loadingMap.value.get(key) || false
  }
  
  /**
   * 设置指定 key 的加载状态
   * @param {string} key - 加载状态标识
   * @param {boolean} value - 加载状态值
   */
  const setLoading = (key, value) => {
    loadingMap.value.set(key, value)
  }
  
  /**
   * 开始指定 key 的加载
   * @param {string} key - 加载状态标识
   */
  const startLoading = (key) => {
    setLoading(key, true)
  }
  
  /**
   * 停止指定 key 的加载
   * @param {string} key - 加载状态标识
   */
  const stopLoading = (key) => {
    setLoading(key, false)
  }
  
  /**
   * 包装异步函数，自动管理指定 key 的加载状态
   * @param {string} key - 加载状态标识
   * @param {Function} fn - 异步函数
   */
  const withLoading = async (key, fn) => {
    startLoading(key)
    try {
      return await fn()
    } finally {
      stopLoading(key)
    }
  }
  
  /**
   * 检查是否有任何加载中的状态
   */
  const anyLoading = computed(() => {
    for (const value of loadingMap.value.values()) {
      if (value) return true
    }
    return false
  })
  
  /**
   * 重置所有加载状态
   */
  const resetAll = () => {
    loadingMap.value.clear()
  }
  
  return {
    isLoading,
    setLoading,
    startLoading,
    stopLoading,
    withLoading,
    anyLoading,
    resetAll
  }
}

export default useLoading
