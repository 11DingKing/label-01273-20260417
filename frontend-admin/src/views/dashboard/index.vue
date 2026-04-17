<template>
  <div class="dashboard-page">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-content">
        <div class="welcome-text">
          <h1>{{ greeting }}，{{ userInfo.nickName || userInfo.userName }}</h1>
          <p>{{ motivationalText }}</p>
        </div>
        <div class="welcome-date">
          <span class="date-text">{{ currentDate }}</span>
          <span class="week-text">{{ currentWeek }}</span>
        </div>
      </div>
      <div class="welcome-decoration">
        <svg viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg">
          <path fill="currentColor" d="M44.7,-76.4C58.8,-69.2,71.8,-59.1,79.6,-45.8C87.4,-32.6,90,-16.3,88.5,-0.9C87,14.6,81.4,29.2,73.1,42.1C64.8,55,53.9,66.3,40.8,73.8C27.7,81.3,12.4,85.1,-2.4,88.8C-17.1,92.5,-31.3,96.1,-43.8,91.1C-56.4,86.1,-67.3,72.5,-75.2,57.7C-83.1,42.9,-88,26.9,-89.1,10.7C-90.2,-5.5,-87.5,-21.9,-80.6,-35.8C-73.7,-49.7,-62.6,-61.1,-49.4,-68.9C-36.2,-76.7,-20.9,-80.9,-4.8,-73.6C11.3,-66.3,30.5,-83.6,44.7,-76.4Z" transform="translate(100 100)" />
        </svg>
      </div>
    </div>
    
    <!-- HR/管理员看板 -->
    <template v-if="isHr || isAdmin">
      <!-- 统计卡片 -->
      <div class="stat-grid">
        <div class="stat-card-modern" v-for="stat in hrStats" :key="stat.key">
          <div class="stat-header">
            <div class="stat-icon" :class="stat.color">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-trend" :class="stat.trendType">
              <el-icon><component :is="stat.trendType === 'up' ? 'Top' : 'Bottom'" /></el-icon>
              <span>{{ stat.trendValue }}</span>
            </div>
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
          <div class="stat-footer">
            <span class="footer-text">{{ stat.footerText }}</span>
          </div>
        </div>
      </div>
      
      <!-- 图表区域 -->
      <div class="chart-section">
        <div class="chart-main">
          <div class="section-card">
            <div class="card-header">
              <h3>招聘趋势分析</h3>
              <div class="header-actions">
                <el-radio-group v-model="chartPeriod" size="small">
                  <el-radio-button label="week">本周</el-radio-button>
                  <el-radio-button label="month">本月</el-radio-button>
                </el-radio-group>
              </div>
            </div>
            <div class="chart-container" ref="trendChartRef"></div>
          </div>
        </div>
        
        <div class="chart-side">
          <div class="section-card position-distribution-card">
            <div class="card-header">
              <h3>职位分布</h3>
              <el-tag size="small" type="info">{{ totalPositions }} 个职位</el-tag>
            </div>
            <div class="distribution-content">
              <!-- 环形图 -->
              <div class="chart-wrapper">
                <div class="chart-container" ref="pieChartRef"></div>
                <div class="chart-center">
                  <div class="center-value">{{ totalPositions }}</div>
                  <div class="center-label">总职位</div>
                </div>
              </div>
              <!-- 数据列表 -->
              <div class="distribution-list">
                <div 
                  class="distribution-item" 
                  v-for="(item, index) in categoryData" 
                  :key="item.name"
                >
                  <div class="item-indicator" :style="{ background: distributionColors[index % distributionColors.length] }"></div>
                  <span class="item-name">{{ item.name }}</span>
                  <span class="item-value">{{ item.value }}</span>
                  <span class="item-percent">{{ getPercent(item.value) }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 快捷操作和待办事项 -->
      <div class="action-section">
        <div class="section-card quick-actions-card">
          <div class="card-header">
            <h3>快捷操作</h3>
          </div>
          <div class="quick-actions-grid">
            <div class="action-item" @click="$router.push('/recruit/position')">
              <div class="action-icon blue">
                <el-icon><Plus /></el-icon>
              </div>
              <span class="action-text">发布职位</span>
            </div>
            <div class="action-item" @click="$router.push('/recruit/application')">
              <div class="action-icon green">
                <el-icon><List /></el-icon>
              </div>
              <span class="action-text">筛选简历</span>
            </div>
            <div class="action-item" @click="$router.push('/recruit/interview')">
              <div class="action-icon orange">
                <el-icon><Calendar /></el-icon>
              </div>
              <span class="action-text">安排面试</span>
            </div>
            <div class="action-item" @click="$router.push('/statistics/dashboard')">
              <div class="action-icon purple">
                <el-icon><DataAnalysis /></el-icon>
              </div>
              <span class="action-text">数据报表</span>
            </div>
          </div>
        </div>
        
        <div class="section-card todo-card">
          <div class="card-header">
            <h3>待办事项</h3>
            <el-badge :value="todoList.length" type="primary" />
          </div>
          <div class="todo-list">
            <div class="todo-item" v-for="(todo, index) in todoList" :key="index">
              <div class="todo-indicator" :class="todo.priority"></div>
              <div class="todo-content">
                <span class="todo-title">{{ todo.title }}</span>
                <span class="todo-time">{{ todo.time }}</span>
              </div>
              <el-button type="primary" link size="small">处理</el-button>
            </div>
          </div>
        </div>
      </div>
    </template>
    
    <!-- 求职者看板 -->
    <template v-else>
      <!-- 统计卡片 -->
      <div class="stat-grid">
        <div class="stat-card-modern" v-for="stat in seekerStats" :key="stat.key">
          <div class="stat-header">
            <div class="stat-icon" :class="stat.color">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
          <div class="stat-progress" v-if="stat.progress">
            <el-progress :percentage="stat.progress" :show-text="false" :stroke-width="4" />
          </div>
        </div>
      </div>
      
      <!-- 求职者快捷操作 -->
      <div class="seeker-actions">
        <div class="section-card">
          <div class="card-header">
            <h3>开始求职</h3>
          </div>
          <div class="seeker-action-grid">
            <div class="seeker-action-item primary" @click="$router.push('/seeker/jobs')">
              <el-icon class="action-main-icon"><Search /></el-icon>
              <div class="action-info">
                <span class="action-title">搜索职位</span>
                <span class="action-desc">发现适合你的工作机会</span>
              </div>
              <el-icon class="action-arrow"><ArrowRight /></el-icon>
            </div>
            <div class="seeker-action-item" @click="$router.push('/seeker/resume')">
              <el-icon class="action-main-icon"><Document /></el-icon>
              <div class="action-info">
                <span class="action-title">完善简历</span>
                <span class="action-desc">提升简历竞争力</span>
              </div>
              <el-icon class="action-arrow"><ArrowRight /></el-icon>
            </div>
            <div class="seeker-action-item" @click="$router.push('/seeker/applications')">
              <el-icon class="action-main-icon"><Tickets /></el-icon>
              <div class="action-info">
                <span class="action-title">投递记录</span>
                <span class="action-desc">查看投递进度</span>
              </div>
              <el-icon class="action-arrow"><ArrowRight /></el-icon>
            </div>
            <div class="seeker-action-item" @click="$router.push('/seeker/profile')">
              <el-icon class="action-main-icon"><User /></el-icon>
              <div class="action-info">
                <span class="action-title">个人资料</span>
                <span class="action-desc">完善个人信息</span>
              </div>
              <el-icon class="action-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 推荐职位 -->
      <div class="section-card">
        <div class="card-header">
          <h3>为你推荐</h3>
          <el-link type="primary" :underline="false" @click="$router.push('/seeker/jobs')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-link>
        </div>
        <div class="recommend-jobs">
          <div class="job-item" v-for="job in recommendJobs" :key="job.id">
            <div class="job-main">
              <div class="job-title">{{ job.title }}</div>
              <div class="job-salary">{{ job.salary }}</div>
            </div>
            <div class="job-tags">
              <span class="tag">{{ job.city }}</span>
              <span class="tag">{{ job.experience }}</span>
              <span class="tag">{{ job.education }}</span>
            </div>
            <div class="job-company">
              <el-avatar :size="32" class="company-avatar">{{ job.company.charAt(0) }}</el-avatar>
              <div class="company-info">
                <span class="company-name">{{ job.company }}</span>
                <span class="company-meta">{{ job.industry }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useUserStore } from '@/store/user'
import { getDashboard, getSeekerDashboard, getTrendAnalysis, getPositionStats, searchPositions } from '@/api/recruit'
import * as echarts from 'echarts'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const isAdmin = computed(() => userStore.isAdmin)
const isHr = computed(() => userStore.isHr)

const trendChartRef = ref()
const pieChartRef = ref()
const chartPeriod = ref('week')
const loading = ref(false)

let trendChart = null
let pieChart = null

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

const motivationalText = computed(() => {
  if (isHr.value || isAdmin.value) {
    return '今天也要高效工作，找到优秀人才！'
  }
  return '好工作在等着你，加油！'
})

const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric' })
})

const currentWeek = computed(() => {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[new Date().getDay()]
})

// HR统计数据
const hrStats = ref([
  { 
    key: 'positions', 
    icon: 'Document', 
    label: '在招职位', 
    value: 0, 
    color: 'blue',
    trendType: 'up',
    trendValue: '-',
    footerText: '活跃招聘中'
  },
  { 
    key: 'applications', 
    icon: 'Tickets', 
    label: '待处理简历', 
    value: 0, 
    color: 'green',
    trendType: 'up',
    trendValue: '-',
    footerText: '等待您筛选'
  },
  { 
    key: 'interviews', 
    icon: 'Calendar', 
    label: '待面试', 
    value: 0, 
    color: 'orange',
    trendType: 'down',
    trendValue: '-',
    footerText: '安排面试中'
  },
  { 
    key: 'completed', 
    icon: 'CircleCheck', 
    label: '已完成面试', 
    value: 0, 
    color: 'purple',
    trendType: 'up',
    trendValue: '-',
    footerText: '面试已完成'
  }
])

// 求职者统计数据
const seekerStats = ref([
  { key: 'resume', icon: 'Document', label: '我的简历', value: 0, color: 'blue', progress: null },
  { key: 'applied', icon: 'Tickets', label: '已投递', value: 0, color: 'green', progress: null },
  { key: 'interview', icon: 'Calendar', label: '面试邀请', value: 0, color: 'orange', progress: null },
  { key: 'viewed', icon: 'View', label: '简历被查看', value: 0, color: 'purple', progress: null }
])

// 待办事项
const todoList = ref([])

// 推荐职位
const recommendJobs = ref([])

// 图表数据
const trendData = ref({ labels: [], applications: [], interviews: [] })
const categoryData = ref([])

// 职位分布颜色
const distributionColors = ['#00A6A6', '#1890FF', '#FAAD14', '#52C41A', '#722ED1']

// 总职位数
const totalPositions = computed(() => {
  return categoryData.value.reduce((sum, item) => sum + (item.value || 0), 0)
})

// 计算百分比
const getPercent = (value) => {
  if (totalPositions.value === 0) return 0
  return Math.round((value / totalPositions.value) * 100)
}

// 加载HR仪表盘数据
async function loadHrDashboard() {
  loading.value = true
  try {
    const res = await getDashboard()
    if (res.code === 200 && res.data) {
      const data = res.data
      hrStats.value[0].value = data.activePositions || 0
      hrStats.value[1].value = data.pendingApplications || 0
      hrStats.value[2].value = data.pendingInterviews || 0
      hrStats.value[3].value = data.completedInterviews || 0
      
      // 更新待办事项
      const todos = []
      if (data.pendingApplications > 0) {
        todos.push({ title: `待处理 ${data.pendingApplications} 份新简历`, time: '今天', priority: 'high' })
      }
      if (data.pendingInterviews > 0) {
        todos.push({ title: `${data.pendingInterviews} 场面试待安排`, time: '本周', priority: 'medium' })
      }
      if (data.activePositions === 0) {
        todos.push({ title: '暂无在招职位，发布新职位', time: '建议', priority: 'low' })
      }
      todoList.value = todos.length > 0 ? todos : [{ title: '暂无待办事项', time: '-', priority: 'low' }]
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载求职者仪表盘数据
async function loadSeekerDashboard() {
  loading.value = true
  try {
    const res = await getSeekerDashboard()
    if (res.code === 200 && res.data) {
      const data = res.data
      seekerStats.value[0].value = data.resumeCount || 0
      seekerStats.value[1].value = data.applicationCount || 0
      seekerStats.value[2].value = data.interviewCount || 0
      seekerStats.value[3].value = data.viewedCount || 0
      
      // 简历完善度进度
      if (data.resumeCount > 0) {
        seekerStats.value[0].progress = 100
      } else {
        seekerStats.value[0].progress = 0
      }
    }
    
    // 加载推荐职位
    const jobsRes = await searchPositions({ pageNum: 1, pageSize: 3 })
    if (jobsRes.rows) {
      recommendJobs.value = jobsRes.rows.map(job => ({
        id: job.positionId,
        title: job.title,
        salary: job.salaryRange || '面议',
        city: job.city || '不限',
        experience: job.experienceReq || '不限',
        education: job.educationReq || '不限',
        company: job.company?.companyName || '未知企业',
        industry: job.company?.industry || '其他'
      }))
    }
  } catch (error) {
    console.error('加载求职者数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载趋势数据
async function loadTrendData() {
  try {
    const days = chartPeriod.value === 'week' ? 7 : 30
    const res = await getTrendAnalysis('application', days)
    if (res.code === 200 && res.data) {
      const labels = res.data.map(item => {
        const date = new Date(item.date)
        return chartPeriod.value === 'week' 
          ? ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
          : `${date.getMonth() + 1}/${date.getDate()}`
      })
      const counts = res.data.map(item => item.count)
      
      trendData.value = { 
        labels, 
        applications: counts,
        interviews: counts.map(c => Math.floor(c * 0.3))
      }
      updateTrendChart()
    }
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

// 加载职位分类数据
async function loadCategoryData() {
  try {
    const res = await getPositionStats()
    if (res.code === 200 && res.data) {
      const statusCount = res.data.statusCount || {}
      categoryData.value = [
        { value: statusCount.published || 0, name: '招聘中' },
        { value: statusCount.draft || 0, name: '草稿' },
        { value: statusCount.offline || 0, name: '已下架' },
        { value: statusCount.closed || 0, name: '已关闭' }
      ].filter(item => item.value > 0)
      
      if (categoryData.value.length === 0) {
        categoryData.value = [{ value: 1, name: '暂无数据' }]
      }
      updatePieChart()
    }
  } catch (error) {
    console.error('加载分类数据失败:', error)
  }
}

// 监听图表周期变化
watch(chartPeriod, () => {
  loadTrendData()
})

// 初始化趋势图表
function initTrendChart() {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  updateTrendChart()
}

// 更新趋势图表
function updateTrendChart() {
  if (!trendChart) return
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#E5E7EB',
      borderWidth: 1,
      textStyle: { color: '#1F2937' },
      axisPointer: {
        type: 'shadow',
        shadowStyle: { color: 'rgba(0, 166, 166, 0.08)' }
      }
    },
    legend: {
      top: 0,
      right: 0,
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: '#6B7280', fontSize: 12 }
    },
    grid: {
      left: '3%',
      right: '3%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: trendData.value.labels.length > 0 ? trendData.value.labels : ['暂无数据'],
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisTick: { show: false },
      axisLabel: { color: '#6B7280' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } },
      axisLabel: { color: '#6B7280' }
    },
    series: [
      {
        name: '简历投递',
        type: 'bar',
        data: trendData.value.applications.length > 0 ? trendData.value.applications : [0],
        barWidth: 16,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#00A6A6' },
            { offset: 1, color: '#00C9B1' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '面试安排',
        type: 'line',
        data: trendData.value.interviews.length > 0 ? trendData.value.interviews : [0],
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#FAAD14' },
        itemStyle: { 
          color: '#FAAD14',
          borderWidth: 2,
          borderColor: '#fff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(250, 173, 20, 0.2)' },
            { offset: 1, color: 'rgba(250, 173, 20, 0)' }
          ])
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 初始化饼图
function initPieChart() {
  if (!pieChartRef.value) return
  
  pieChart = echarts.init(pieChartRef.value)
  updatePieChart()
}

// 更新饼图
function updatePieChart() {
  if (!pieChart) return
  
  const chartData = categoryData.value.length > 0 
    ? categoryData.value.map((item, index) => ({
        ...item,
        itemStyle: { 
          color: distributionColors[index % distributionColors.length],
          borderRadius: 4,
          borderColor: '#fff',
          borderWidth: 2
        }
      }))
    : [{ value: 1, name: '暂无数据', itemStyle: { color: '#E5E7EB' } }]
  
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: '#E5E7EB',
      borderWidth: 1,
      borderRadius: 8,
      padding: [12, 16],
      textStyle: { color: '#1F2937', fontSize: 13 },
      formatter: (params) => {
        const percent = totalPositions.value > 0 
          ? Math.round((params.value / totalPositions.value) * 100) 
          : 0
        return `<div style="font-weight:600;margin-bottom:4px">${params.name}</div>
                <div style="display:flex;align-items:center;gap:8px">
                  <span style="display:inline-block;width:10px;height:10px;border-radius:2px;background:${params.color}"></span>
                  <span>${params.value} 个</span>
                  <span style="color:#6B7280">(${percent}%)</span>
                </div>`
      }
    },
    legend: {
      show: false  // 使用自定义列表展示
    },
    series: [
      {
        type: 'pie',
        radius: ['58%', '80%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        padAngle: 2,
        label: { show: false },
        emphasis: {
          scale: true,
          scaleSize: 8,
          label: { show: false },
          itemStyle: {
            shadowBlur: 20,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.15)'
          }
        },
        animationType: 'scale',
        animationEasing: 'elasticOut',
        data: chartData
      }
    ]
  }
  
  pieChart.setOption(option)
}

onMounted(async () => {
  if (isHr.value || isAdmin.value) {
    // 加载HR/管理员数据
    await loadHrDashboard()
    
    await nextTick()
    setTimeout(() => {
      initTrendChart()
      initPieChart()
      // 加载图表数据
      loadTrendData()
      loadCategoryData()
    }, 100)
    
    window.addEventListener('resize', () => {
      trendChart?.resize()
      pieChart?.resize()
    })
  } else {
    // 加载求职者数据
    await loadSeekerDashboard()
  }
})
</script>

<style lang="scss" scoped>
// 变量
$primary-color: #00A6A6;
$primary-light: #00C9B1;
$primary-lighter: #E8F8F5;
$text-primary: #1F2937;
$text-secondary: #6B7280;
$border-color: #E5E7EB;
$bg-page: #F8FAFC;

.dashboard-page {
  max-width: 1400px;
  margin: 0 auto;
}

// 欢迎横幅
.welcome-banner {
  background: linear-gradient(135deg, $primary-color 0%, #00796B 100%);
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
  
  .welcome-content {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    position: relative;
    z-index: 2;
  }
  
  .welcome-text {
    h1 {
      font-size: 26px;
      font-weight: 700;
      color: #fff;
      margin-bottom: 8px;
    }
    
    p {
      font-size: 15px;
      color: rgba(255, 255, 255, 0.85);
    }
  }
  
  .welcome-date {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    
    .date-text {
      font-size: 20px;
      font-weight: 600;
      color: #fff;
    }
    
    .week-text {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.75);
      margin-top: 4px;
    }
  }
  
  .welcome-decoration {
    position: absolute;
    right: -40px;
    top: -40px;
    width: 200px;
    height: 200px;
    opacity: 0.1;
    
    svg {
      width: 100%;
      height: 100%;
      color: #fff;
    }
  }
}

// 统计卡片网格
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
  
  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  @media (max-width: 640px) {
    grid-template-columns: 1fr;
  }
}

// 现代统计卡片
.stat-card-modern {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  border: 1px solid $border-color;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
  }
  
  .stat-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;
  }
  
  .stat-icon {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 22px;
      color: #fff;
    }
    
    &.blue { background: linear-gradient(135deg, #1890FF, #69B1FF); }
    &.green { background: linear-gradient(135deg, #52C41A, #95DE64); }
    &.orange { background: linear-gradient(135deg, #FAAD14, #FFC53D); }
    &.purple { background: linear-gradient(135deg, #722ED1, #B37FEB); }
  }
  
  .stat-trend {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 4px 8px;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 600;
    
    &.up {
      background: rgba(#52C41A, 0.1);
      color: #52C41A;
    }
    
    &.down {
      background: rgba(#FF4D4F, 0.1);
      color: #FF4D4F;
    }
    
    .el-icon {
      font-size: 12px;
    }
  }
  
  .stat-body {
    .stat-value {
      font-size: 32px;
      font-weight: 700;
      color: $text-primary;
      line-height: 1.2;
    }
    
    .stat-label {
      font-size: 14px;
      color: $text-secondary;
      margin-top: 4px;
    }
  }
  
  .stat-footer {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px dashed $border-color;
    
    .footer-text {
      font-size: 13px;
      color: $text-secondary;
    }
  }
  
  .stat-progress {
    margin-top: 12px;
  }
}

// 图表区域
.chart-section {
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
  align-items: stretch;
  
  @media (max-width: 1200px) {
    grid-template-columns: 1.4fr 1fr;
  }
  
  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
    
    .chart-side .position-distribution-card {
      .distribution-content {
        flex-direction: row;
        align-items: center;
        
        .chart-wrapper {
          flex: 0 0 200px;
          min-height: 200px;
        }
        
        .distribution-list {
          flex: 1;
        }
      }
    }
  }
  
  @media (max-width: 640px) {
    .chart-side .position-distribution-card {
      .distribution-content {
        flex-direction: column;
        
        .chart-wrapper {
          flex: 0 0 auto;
          width: 100%;
        }
      }
    }
  }
}

.chart-main {
  .section-card {
    height: 100%;
    display: flex;
    flex-direction: column;
    
    .card-header {
      flex-shrink: 0;
    }
    
    .chart-container {
      flex: 1;
      min-height: 280px;
    }
  }
}

.chart-side {
  .position-distribution-card {
    height: 100%;
    display: flex;
    flex-direction: column;
    
    .card-header {
      flex-shrink: 0;
    }
    
    .distribution-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 16px;
      min-height: 0;
    }
    
    .chart-wrapper {
      position: relative;
      flex: 1;
      min-height: 180px;
      
      .chart-container {
        height: 100%;
        min-height: 180px;
      }
      
      .chart-center {
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        text-align: center;
        pointer-events: none;
        
        .center-value {
          font-size: 28px;
          font-weight: 700;
          color: $text-primary;
          line-height: 1.2;
        }
        
        .center-label {
          font-size: 12px;
          color: $text-secondary;
          margin-top: 2px;
        }
      }
    }
    
    .distribution-list {
      display: flex;
      flex-direction: column;
      gap: 10px;
      padding: 16px;
      background: $bg-page;
      border-radius: 10px;
      
      .distribution-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 8px 0;
        border-bottom: 1px dashed rgba($border-color, 0.6);
        
        &:last-child {
          border-bottom: none;
          padding-bottom: 0;
        }
        
        &:first-child {
          padding-top: 0;
        }
        
        .item-indicator {
          width: 12px;
          height: 12px;
          border-radius: 3px;
          flex-shrink: 0;
        }
        
        .item-name {
          flex: 1;
          font-size: 13px;
          color: $text-primary;
          font-weight: 500;
        }
        
        .item-value {
          font-size: 14px;
          font-weight: 600;
          color: $text-primary;
          min-width: 30px;
          text-align: right;
        }
        
        .item-percent {
          font-size: 12px;
          color: $text-secondary;
          min-width: 40px;
          text-align: right;
          background: rgba($primary-color, 0.08);
          padding: 2px 8px;
          border-radius: 10px;
        }
      }
    }
  }
}

// 通用卡片
.section-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  border: 1px solid $border-color;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: $text-primary;
      margin: 0;
    }
    
    .el-link {
      font-size: 14px;
    }
  }
}

// 操作区域
.action-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

// 快捷操作
.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px 16px;
  background: $bg-page;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  
  &:hover {
    background: $primary-lighter;
    transform: translateY(-2px);
    
    .action-icon {
      transform: scale(1.05);
    }
  }
  
  .action-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: transform 0.2s ease;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
    
    &.blue { background: linear-gradient(135deg, #1890FF, #69B1FF); }
    &.green { background: linear-gradient(135deg, #52C41A, #95DE64); }
    &.orange { background: linear-gradient(135deg, #FAAD14, #FFC53D); }
    &.purple { background: linear-gradient(135deg, #722ED1, #B37FEB); }
  }
  
  .action-text {
    font-size: 14px;
    font-weight: 500;
    color: $text-primary;
  }
}

// 待办事项
.todo-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: $bg-page;
  border-radius: 10px;
  
  .todo-indicator {
    width: 4px;
    height: 36px;
    border-radius: 2px;
    
    &.high { background: #FF4D4F; }
    &.medium { background: #FAAD14; }
    &.low { background: #52C41A; }
  }
  
  .todo-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
    
    .todo-title {
      font-size: 14px;
      font-weight: 500;
      color: $text-primary;
    }
    
    .todo-time {
      font-size: 12px;
      color: $text-secondary;
    }
  }
}

// 求职者操作
.seeker-actions {
  margin-bottom: 24px;
}

.seeker-action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.seeker-action-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: $bg-page;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid transparent;
  
  &:hover {
    background: #fff;
    border-color: $primary-light;
    
    .action-arrow {
      transform: translateX(4px);
      color: $primary-color;
    }
  }
  
  &.primary {
    background: linear-gradient(135deg, $primary-color, $primary-light);
    
    .action-main-icon, .action-info *, .action-arrow {
      color: #fff !important;
    }
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 24px rgba($primary-color, 0.3);
    }
  }
  
  .action-main-icon {
    font-size: 28px;
    color: $primary-color;
  }
  
  .action-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
    
    .action-title {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
    }
    
    .action-desc {
      font-size: 13px;
      color: $text-secondary;
    }
  }
  
  .action-arrow {
    font-size: 18px;
    color: $text-secondary;
    transition: all 0.2s ease;
  }
}

// 推荐职位
.recommend-jobs {
  display: grid;
  gap: 16px;
}

.job-item {
  padding: 20px;
  background: $bg-page;
  border-radius: 12px;
  transition: all 0.2s ease;
  cursor: pointer;
  
  &:hover {
    background: #fff;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  }
  
  .job-main {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
    
    .job-title {
      font-size: 16px;
      font-weight: 600;
      color: $text-primary;
    }
    
    .job-salary {
      font-size: 16px;
      font-weight: 700;
      color: #FF6B35;
    }
  }
  
  .job-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 16px;
    
    .tag {
      padding: 4px 10px;
      background: #fff;
      border-radius: 6px;
      font-size: 12px;
      color: $text-secondary;
    }
  }
  
  .job-company {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .company-avatar {
      background: linear-gradient(135deg, $primary-color, $primary-light);
      font-weight: 600;
    }
    
    .company-info {
      display: flex;
      flex-direction: column;
      
      .company-name {
        font-size: 14px;
        font-weight: 500;
        color: $text-primary;
      }
      
      .company-meta {
        font-size: 12px;
        color: $text-secondary;
      }
    }
  }
}
</style>
