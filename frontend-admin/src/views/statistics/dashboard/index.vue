<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">数据看板</span>
      </div>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-card">
            <h4>投递状态分布</h4>
            <div class="chart" ref="statusChartRef"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <h4>投递趋势</h4>
            <div class="chart" ref="trendChartRef"></div>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <div class="chart-card">
            <h4>职位数据统计</h4>
            <el-table :data="positionStats" border>
              <el-table-column prop="title" label="职位名称" />
              <el-table-column prop="viewCount" label="浏览量" width="100" align="center" />
              <el-table-column prop="applyCount" label="投递量" width="100" align="center" />
              <el-table-column label="转化率" width="100" align="center">
                <template #default="{ row }">
                  {{ row.viewCount > 0 ? ((row.applyCount / row.viewCount) * 100).toFixed(1) + '%' : '0%' }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getPositionStats, getApplicationStats } from '@/api/recruit'

const statusChartRef = ref()
const trendChartRef = ref()
const positionStats = ref([])

let statusChart = null
let trendChart = null

function initStatusChart() {
  if (!statusChartRef.value) return
  
  statusChart = echarts.init(statusChartRef.value)
  statusChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 10, name: '待处理', itemStyle: { color: '#909399' } },
        { value: 8, name: '初筛通过', itemStyle: { color: '#409EFF' } },
        { value: 5, name: '面试中', itemStyle: { color: '#E6A23C' } },
        { value: 3, name: '已录用', itemStyle: { color: '#67C23A' } },
        { value: 4, name: '不合适', itemStyle: { color: '#F56C6C' } }
      ]
    }]
  })
}

function initTrendChart() {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '投递量',
      type: 'bar',
      data: [20, 35, 45, 30, 55, 40],
      itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] }
    }]
  })
}

async function loadStats() {
  try {
    const res = await getPositionStats()
    positionStats.value = res.data?.topViews || []
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  setTimeout(() => {
    initStatusChart()
    initTrendChart()
  }, 100)
  loadStats()
})
</script>

<style lang="scss" scoped>
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  h4 {
    margin: 0 0 16px 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
  
  .chart {
    height: 300px;
  }
}
</style>
