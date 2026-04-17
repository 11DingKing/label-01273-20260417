# 响应式设计说明文档

## 概述

本文档详细说明企业级招聘系统的响应式设计方案，确保系统在不同设备和屏幕尺寸上都能提供良好的用户体验。

## 1. 断点定义

### 1.1 屏幕尺寸断点

| 断点名称 | 尺寸范围 | 典型设备 |
|----------|----------|----------|
| `xs` | < 480px | 小型手机 |
| `sm` | 480px - 640px | 大型手机 |
| `md` | 640px - 768px | 平板竖屏 |
| `lg` | 768px - 1024px | 平板横屏、小型笔记本 |
| `xl` | 1024px - 1280px | 笔记本 |
| `2xl` | ≥ 1280px | 台式机显示器 |

### 1.2 SCSS 变量定义

```scss
// 响应式断点
$breakpoint-xs: 480px;
$breakpoint-sm: 640px;
$breakpoint-md: 768px;
$breakpoint-lg: 1024px;
$breakpoint-xl: 1280px;

// 媒体查询混入
@mixin xs {
  @media (max-width: #{$breakpoint-xs - 1px}) { @content; }
}

@mixin sm {
  @media (min-width: $breakpoint-xs) and (max-width: #{$breakpoint-sm - 1px}) { @content; }
}

@mixin md {
  @media (min-width: $breakpoint-sm) and (max-width: #{$breakpoint-md - 1px}) { @content; }
}

@mixin lg {
  @media (min-width: $breakpoint-md) and (max-width: #{$breakpoint-lg - 1px}) { @content; }
}

@mixin xl {
  @media (min-width: $breakpoint-lg) { @content; }
}

// 常用组合
@mixin mobile {
  @media (max-width: #{$breakpoint-md - 1px}) { @content; }
}

@mixin tablet {
  @media (min-width: $breakpoint-md) and (max-width: #{$breakpoint-lg - 1px}) { @content; }
}

@mixin desktop {
  @media (min-width: $breakpoint-lg) { @content; }
}
```

## 2. 布局策略

### 2.1 侧边栏布局

**桌面端（≥ 1024px）**
- 固定侧边栏宽度：220px
- 主内容区自适应
- 侧边栏始终可见

**平板端（768px - 1024px）**
- 侧边栏收起为图标模式：64px
- 点击展开完整菜单
- 支持悬停展开

**移动端（< 768px）**
- 侧边栏默认隐藏
- 通过汉堡菜单按钮打开
- 打开时覆盖在内容上方
- 支持滑动关闭

### 2.2 网格系统

```scss
// 12 列网格系统
.row {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -12px;
}

.col {
  padding: 0 12px;
  flex: 0 0 auto;
}

// 列宽定义
@for $i from 1 through 12 {
  .col-#{$i} { width: percentage($i / 12); }
  .col-xs-#{$i} { @include xs { width: percentage($i / 12); } }
  .col-sm-#{$i} { @include sm { width: percentage($i / 12); } }
  .col-md-#{$i} { @include md { width: percentage($i / 12); } }
  .col-lg-#{$i} { @include lg { width: percentage($i / 12); } }
  .col-xl-#{$i} { @include xl { width: percentage($i / 12); } }
}
```

### 2.3 统计卡片布局

| 屏幕尺寸 | 每行卡片数 | 卡片间距 |
|----------|------------|----------|
| 移动端 | 1 | 12px |
| 平板端 | 2 | 16px |
| 桌面端 | 4 | 20px |

```scss
.stat-cards {
  display: grid;
  gap: 20px;
  
  // 默认 4 列
  grid-template-columns: repeat(4, 1fr);
  
  @include mobile {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  @include tablet {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}
```

## 3. 组件响应式规范

### 3.1 表格组件

**桌面端**
- 完整表格展示
- 固定操作列
- 支持列排序

**移动端**
- 转换为卡片列表
- 或使用横向滚动
- 隐藏次要列

```vue
<template>
  <!-- 桌面端：表格 -->
  <el-table v-if="!isMobile" :data="data">
    <el-table-column prop="name" label="姓名" />
    <el-table-column prop="position" label="职位" />
    <el-table-column prop="status" label="状态" />
    <el-table-column label="操作" fixed="right" />
  </el-table>
  
  <!-- 移动端：卡片列表 -->
  <div v-else class="card-list">
    <div v-for="item in data" :key="item.id" class="card-item">
      <div class="card-header">{{ item.name }}</div>
      <div class="card-body">{{ item.position }}</div>
      <div class="card-footer">
        <el-tag>{{ item.status }}</el-tag>
        <el-button size="small">操作</el-button>
      </div>
    </div>
  </div>
</template>
```

### 3.2 表单组件

**桌面端**
- 多列布局（2-3列）
- 标签左对齐
- 按钮组右对齐

**移动端**
- 单列布局
- 标签上对齐
- 按钮组垂直堆叠

```scss
.form-container {
  .el-form-item {
    @include desktop {
      display: inline-block;
      width: 50%;
    }
    
    @include mobile {
      display: block;
      width: 100%;
      
      :deep(.el-form-item__label) {
        float: none;
        text-align: left;
        padding-bottom: 8px;
      }
      
      :deep(.el-form-item__content) {
        margin-left: 0 !important;
      }
    }
  }
  
  .form-actions {
    @include mobile {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .el-button {
        width: 100%;
        margin-left: 0;
      }
    }
  }
}
```

### 3.3 对话框组件

| 屏幕尺寸 | 宽度 | 全屏 |
|----------|------|------|
| 移动端 | 90% | 是 |
| 平板端 | 70% | 否 |
| 桌面端 | 50% 或固定宽度 | 否 |

```scss
.el-dialog {
  @include mobile {
    width: 90% !important;
    margin-top: 5vh !important;
    
    .el-dialog__body {
      max-height: 70vh;
      overflow-y: auto;
    }
  }
}
```

### 3.4 导航菜单

**桌面端**
- 水平导航栏
- 下拉子菜单

**移动端**
- 汉堡菜单
- 抽屉式导航
- 全屏菜单覆盖

## 4. 字体响应式

### 4.1 字号缩放

```scss
// 基础字号（使用 rem）
html {
  font-size: 16px;
  
  @include mobile {
    font-size: 14px;
  }
}

// 字号变量
$font-size-xs: 0.75rem;   // 12px / 10.5px
$font-size-sm: 0.8125rem; // 13px / 11.375px
$font-size-base: 0.875rem; // 14px / 12.25px
$font-size-md: 0.9375rem; // 15px / 13.125px
$font-size-lg: 1rem;      // 16px / 14px
$font-size-xl: 1.125rem;  // 18px / 15.75px
$font-size-2xl: 1.25rem;  // 20px / 17.5px
$font-size-3xl: 1.5rem;   // 24px / 21px
```

### 4.2 标题缩放

```scss
.page-title {
  font-size: 1.5rem;  // 24px
  
  @include mobile {
    font-size: 1.25rem; // 20px
  }
}

.card-title {
  font-size: 1.125rem; // 18px
  
  @include mobile {
    font-size: 1rem; // 16px
  }
}
```

## 5. 间距响应式

### 5.1 容器内边距

```scss
.app-container {
  padding: 24px;
  
  @include tablet {
    padding: 20px;
  }
  
  @include mobile {
    padding: 16px;
  }
}

.card-box {
  padding: 24px;
  
  @include mobile {
    padding: 16px;
  }
}
```

### 5.2 组件间距

```scss
.section + .section {
  margin-top: 24px;
  
  @include mobile {
    margin-top: 16px;
  }
}

.form-group {
  gap: 16px;
  
  @include mobile {
    gap: 12px;
  }
}
```

## 6. 图片和媒体

### 6.1 响应式图片

```scss
img {
  max-width: 100%;
  height: auto;
}

.avatar {
  width: 48px;
  height: 48px;
  
  @include mobile {
    width: 40px;
    height: 40px;
  }
}

.company-logo {
  width: 60px;
  height: 60px;
  
  @include mobile {
    width: 48px;
    height: 48px;
  }
}
```

### 6.2 图表响应式

```javascript
// ECharts 响应式配置
const chartOptions = {
  grid: {
    left: isMobile ? '10%' : '3%',
    right: isMobile ? '10%' : '4%',
    bottom: isMobile ? '15%' : '3%',
    containLabel: true
  },
  legend: {
    orient: isMobile ? 'horizontal' : 'vertical',
    bottom: isMobile ? 0 : 'auto',
    right: isMobile ? 'center' : 10
  }
}
```

## 7. 触摸优化

### 7.1 触摸目标尺寸

移动端所有可点击元素最小尺寸为 44px × 44px：

```scss
@include mobile {
  .el-button--small {
    min-height: 44px;
    padding: 10px 16px;
  }
  
  .clickable-item {
    min-height: 44px;
    padding: 12px;
  }
}
```

### 7.2 滑动手势

```javascript
// 使用 touch 事件实现滑动关闭
let startX = 0
let currentX = 0

element.addEventListener('touchstart', (e) => {
  startX = e.touches[0].clientX
})

element.addEventListener('touchmove', (e) => {
  currentX = e.touches[0].clientX
  const diff = currentX - startX
  // 实现滑动效果
})

element.addEventListener('touchend', () => {
  const diff = currentX - startX
  if (diff > 100) {
    // 触发关闭
    closeSidebar()
  }
})
```

## 8. 性能优化

### 8.1 图片懒加载

```vue
<img v-lazy="imageUrl" alt="图片" />
```

### 8.2 组件按需加载

```javascript
// 移动端特定组件懒加载
const MobileMenu = defineAsyncComponent(() => 
  import('./MobileMenu.vue')
)
```

### 8.3 CSS 媒体查询优化

```css
/* 移动端优先，逐步增强 */
.element {
  /* 基础样式（移动端） */
  padding: 16px;
}

@media (min-width: 768px) {
  .element {
    /* 平板及以上 */
    padding: 20px;
  }
}

@media (min-width: 1024px) {
  .element {
    /* 桌面端 */
    padding: 24px;
  }
}
```

## 9. 测试检查清单

### 9.1 设备测试

- [ ] iPhone SE (375px)
- [ ] iPhone 12/13 (390px)
- [ ] iPhone 12/13 Pro Max (428px)
- [ ] iPad Mini (768px)
- [ ] iPad Pro (1024px)
- [ ] 笔记本 (1366px)
- [ ] 桌面显示器 (1920px)

### 9.2 功能测试

- [ ] 侧边栏展开/收起
- [ ] 表格/卡片切换
- [ ] 表单布局适配
- [ ] 对话框尺寸适配
- [ ] 图表响应式
- [ ] 触摸手势支持

### 9.3 浏览器测试

- [ ] Chrome (最新版)
- [ ] Safari (iOS/macOS)
- [ ] Firefox
- [ ] Edge

## 10. 常见问题

### Q1: 移动端表格数据过多如何展示？

**方案 A**: 使用卡片列表替代表格
**方案 B**: 启用横向滚动，提示用户可滑动
**方案 C**: 隐藏次要列，保留核心信息

### Q2: 移动端输入表单体验不佳？

**解决方案**:
1. 使用适合的 input type（tel, email, number）
2. 放大输入框字号到 16px 以上（防止 iOS 缩放）
3. 使用 inputmode 属性优化键盘
4. 合理利用 autocomplete 属性

### Q3: 弹窗在移动端被键盘遮挡？

**解决方案**:
1. 使用 `position: fixed` 并调整位置
2. 监听 `resize` 事件动态调整
3. 使用 `visualViewport` API
