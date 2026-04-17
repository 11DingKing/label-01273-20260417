/**
 * PageHeader 组件单元测试
 */
import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import PageHeader from './PageHeader.vue'

// 创建测试路由
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', meta: { title: '首页' } },
    { path: '/test', name: 'test', meta: { title: '测试页面' } }
  ]
})

describe('PageHeader 组件', () => {
  /**
   * 创建组件挂载
   */
  const createWrapper = (props = {}) => {
    return mount(PageHeader, {
      props: {
        title: '测试标题',
        ...props
      },
      global: {
        plugins: [router]
      }
    })
  }

  it('应该正确渲染标题', () => {
    const wrapper = createWrapper({ title: '页面标题' })
    expect(wrapper.find('.page-title').text()).toBe('页面标题')
  })

  it('应该正确渲染副标题', () => {
    const wrapper = createWrapper({ 
      title: '标题', 
      subtitle: '副标题内容' 
    })
    expect(wrapper.find('.page-subtitle').text()).toBe('副标题内容')
  })

  it('没有副标题时不应该渲染副标题元素', () => {
    const wrapper = createWrapper({ title: '标题' })
    expect(wrapper.find('.page-subtitle').exists()).toBe(false)
  })

  it('showBack 为 true 时应该显示返回按钮', () => {
    const wrapper = createWrapper({ 
      title: '标题', 
      showBack: true 
    })
    expect(wrapper.find('.back-btn').exists()).toBe(true)
  })

  it('showBack 为 false 时不应该显示返回按钮', () => {
    const wrapper = createWrapper({ 
      title: '标题', 
      showBack: false 
    })
    expect(wrapper.find('.back-btn').exists()).toBe(false)
  })

  it('showBreadcrumb 为 false 时不应该显示面包屑', () => {
    const wrapper = createWrapper({ 
      title: '标题', 
      showBreadcrumb: false 
    })
    expect(wrapper.find('.breadcrumb-wrapper').exists()).toBe(false)
  })

  it('点击返回按钮应该触发路由返回', async () => {
    const wrapper = createWrapper({ 
      title: '标题', 
      showBack: true 
    })
    
    // Mock router.back
    const backSpy = vi.spyOn(router, 'back')
    
    await wrapper.find('.back-btn').trigger('click')
    
    expect(backSpy).toHaveBeenCalled()
  })

  it('设置 backPath 时点击返回应该跳转到指定路径', async () => {
    const wrapper = createWrapper({ 
      title: '标题', 
      showBack: true,
      backPath: '/dashboard'
    })
    
    const pushSpy = vi.spyOn(router, 'push')
    
    await wrapper.find('.back-btn').trigger('click')
    
    expect(pushSpy).toHaveBeenCalledWith('/dashboard')
  })

  it('应该正确渲染额外操作插槽内容', () => {
    const wrapper = mount(PageHeader, {
      props: { title: '标题' },
      slots: {
        extra: '<button class="test-btn">操作按钮</button>'
      },
      global: {
        plugins: [router]
      }
    })
    
    expect(wrapper.find('.test-btn').exists()).toBe(true)
    expect(wrapper.find('.test-btn').text()).toBe('操作按钮')
  })
})
