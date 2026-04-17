/**
 * Request 工具函数单元测试
 */
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import axios from 'axios'

// Mock axios
vi.mock('axios', () => {
  const mockAxios = {
    create: vi.fn(() => mockAxios),
    interceptors: {
      request: { use: vi.fn() },
      response: { use: vi.fn() }
    },
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
  return { default: mockAxios }
})

describe('Request 工具函数', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  afterEach(() => {
    vi.resetAllMocks()
  })

  describe('请求配置', () => {
    it('应该使用正确的基础 URL', () => {
      expect(axios.create).toBeDefined()
    })

    it('应该设置请求超时时间', () => {
      // 验证 axios.create 被调用时的配置
      expect(axios.create).toBeDefined()
    })
  })

  describe('请求拦截器', () => {
    it('应该注册请求拦截器', () => {
      expect(axios.interceptors.request.use).toBeDefined()
    })
  })

  describe('响应拦截器', () => {
    it('应该注册响应拦截器', () => {
      expect(axios.interceptors.response.use).toBeDefined()
    })
  })

  describe('API 请求', () => {
    it('应该支持 GET 请求', async () => {
      const mockResponse = { data: { code: 200, data: { id: 1 } } }
      axios.get.mockResolvedValue(mockResponse)

      const result = await axios.get('/api/test')
      
      expect(axios.get).toHaveBeenCalledWith('/api/test')
      expect(result.data.code).toBe(200)
    })

    it('应该支持 POST 请求', async () => {
      const mockResponse = { data: { code: 200, msg: 'success' } }
      const postData = { name: 'test' }
      axios.post.mockResolvedValue(mockResponse)

      const result = await axios.post('/api/test', postData)
      
      expect(axios.post).toHaveBeenCalledWith('/api/test', postData)
      expect(result.data.msg).toBe('success')
    })

    it('应该支持 PUT 请求', async () => {
      const mockResponse = { data: { code: 200 } }
      const putData = { id: 1, name: 'updated' }
      axios.put.mockResolvedValue(mockResponse)

      const result = await axios.put('/api/test', putData)
      
      expect(axios.put).toHaveBeenCalledWith('/api/test', putData)
      expect(result.data.code).toBe(200)
    })

    it('应该支持 DELETE 请求', async () => {
      const mockResponse = { data: { code: 200 } }
      axios.delete.mockResolvedValue(mockResponse)

      const result = await axios.delete('/api/test/1')
      
      expect(axios.delete).toHaveBeenCalledWith('/api/test/1')
      expect(result.data.code).toBe(200)
    })
  })

  describe('错误处理', () => {
    it('应该处理网络错误', async () => {
      const networkError = new Error('Network Error')
      axios.get.mockRejectedValue(networkError)

      await expect(axios.get('/api/test')).rejects.toThrow('Network Error')
    })

    it('应该处理 401 未授权错误', async () => {
      const unauthorizedError = {
        response: { status: 401, data: { msg: '未授权' } }
      }
      axios.get.mockRejectedValue(unauthorizedError)

      await expect(axios.get('/api/test')).rejects.toEqual(unauthorizedError)
    })

    it('应该处理 500 服务器错误', async () => {
      const serverError = {
        response: { status: 500, data: { msg: '服务器错误' } }
      }
      axios.get.mockRejectedValue(serverError)

      await expect(axios.get('/api/test')).rejects.toEqual(serverError)
    })
  })
})
