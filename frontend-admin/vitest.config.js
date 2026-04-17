/**
 * Vitest 测试配置
 * 
 * 功能：
 * 1. Vue 组件单元测试
 * 2. 工具函数测试
 * 3. API 测试
 * 4. 测试覆盖率报告
 */
import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  
  test: {
    // 测试环境
    environment: 'jsdom',
    
    // 全局 API
    globals: true,
    
    // 测试文件匹配
    include: ['src/**/*.{test,spec}.{js,mjs,cjs,ts,mts,cts,jsx,tsx}'],
    
    // 排除目录
    exclude: ['node_modules', 'dist', '.idea', '.git', '.cache'],
    
    // 覆盖率配置
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      reportsDirectory: './coverage',
      exclude: [
        'node_modules/',
        'src/**/*.d.ts',
        'src/main.js',
        'src/**/*.spec.{js,ts}',
        'src/**/*.test.{js,ts}'
      ],
      // 覆盖率阈值
      thresholds: {
        lines: 60,
        functions: 60,
        branches: 60,
        statements: 60
      }
    },
    
    // 设置文件
    setupFiles: ['./src/test/setup.js'],
    
    // 测试超时
    testTimeout: 10000,
    
    // 模拟 CSS
    css: {
      modules: {
        classNameStrategy: 'non-scoped'
      }
    }
  },
  
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  }
})
