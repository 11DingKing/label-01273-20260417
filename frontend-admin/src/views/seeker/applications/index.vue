<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">投递记录</span>
      </div>
      
      <!-- 状态筛选 -->
      <div class="filter-tabs">
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '' }"
          @click="filterByStatus('')"
        >全部</span>
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '0' }"
          @click="filterByStatus('0')"
        >待处理</span>
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '1' }"
          @click="filterByStatus('1')"
        >初筛通过</span>
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '2' }"
          @click="filterByStatus('2')"
        >面试邀请</span>
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '3' }"
          @click="filterByStatus('3')"
        >面试中</span>
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '4' }"
          @click="filterByStatus('4')"
        >已录用</span>
        <span 
          class="filter-tab" 
          :class="{ active: queryParams.status === '5' }"
          @click="filterByStatus('5')"
        >不合适</span>
      </div>
      
      <el-table v-loading="loading" :data="applicationList" border>
        <el-table-column label="职位信息" min-width="200">
          <template #default="{ row }">
            <div class="job-info">
              <h4>{{ row.position?.title }}</h4>
              <p>{{ row.position?.city }} · {{ row.position?.salaryRange }}</p>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="企业" min-width="150">
          <template #default="{ row }">
            <span>{{ row.position?.company?.companyName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="投递时间" width="160" />
        <el-table-column label="状态" min-width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" class="status-tag">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="100" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @change="getList"
        />
      </div>
    </div>
    
    <!-- 投递详情弹窗 -->
    <el-dialog v-model="detailVisible" title="投递详情" width="600px" destroy-on-close>
      <div v-if="currentApplication" class="application-detail">
        <!-- 职位信息 -->
        <div class="detail-section">
          <h4 class="section-title">职位信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <label>职位名称</label>
              <span>{{ currentApplication.position?.title || '-' }}</span>
            </div>
            <div class="info-item">
              <label>薪资范围</label>
              <span class="salary">{{ currentApplication.position?.salaryRange || '-' }}</span>
            </div>
            <div class="info-item">
              <label>工作城市</label>
              <span>{{ currentApplication.position?.city || '-' }}</span>
            </div>
            <div class="info-item">
              <label>学历要求</label>
              <span>{{ currentApplication.position?.educationReq || '-' }}</span>
            </div>
            <div class="info-item">
              <label>经验要求</label>
              <span>{{ currentApplication.position?.experienceReq || '-' }}</span>
            </div>
            <div class="info-item">
              <label>招聘企业</label>
              <span>{{ currentApplication.position?.company?.companyName || '-' }}</span>
            </div>
          </div>
        </div>
        
        <!-- 投递状态 -->
        <div class="detail-section">
          <h4 class="section-title">投递状态</h4>
          <div class="info-grid">
            <div class="info-item">
              <label>当前状态</label>
              <el-tag :type="getStatusType(currentApplication.status)">
                {{ getStatusText(currentApplication.status) }}
              </el-tag>
            </div>
            <div class="info-item">
              <label>投递时间</label>
              <span>{{ currentApplication.applyTime || '-' }}</span>
            </div>
            <div class="info-item" v-if="currentApplication.remark">
              <label>备注</label>
              <span>{{ currentApplication.remark }}</span>
            </div>
          </div>
        </div>
        
        <!-- 状态流程 -->
        <div class="detail-section">
          <h4 class="section-title">进度跟踪</h4>
          <el-steps :active="getStepActive(currentApplication.status)" finish-status="success" align-center>
            <el-step title="已投递" />
            <el-step title="简历筛选" />
            <el-step title="面试" />
            <el-step title="录用结果" />
          </el-steps>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { myApplications } from '@/api/seeker'

const loading = ref(false)
const applicationList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const currentApplication = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: ''
})

function getStatusType(status) {
  const types = { '0': 'info', '1': 'primary', '2': 'warning', '3': '', '4': 'success', '5': 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { '0': '待处理', '1': '初筛通过', '2': '面试邀请', '3': '面试中', '4': '已录用', '5': '不合适' }
  return texts[status] || '未知'
}

function getStepActive(status) {
  const stepMap = { '0': 1, '1': 2, '2': 3, '3': 3, '4': 4, '5': 4 }
  return stepMap[status] || 0
}

async function getList() {
  loading.value = true
  try {
    const res = await myApplications(queryParams)
    applicationList.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function filterByStatus(status) {
  queryParams.status = status
  queryParams.pageNum = 1
  getList()
}

function handleView(row) {
  currentApplication.value = row
  detailVisible.value = true
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.filter-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 8px;
  
  .filter-tab {
    padding: 6px 16px;
    border-radius: 6px;
    font-size: 14px;
    color: #606266;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      background: #e8f8f5;
      color: #00a6a6;
    }
    
    &.active {
      background: #00a6a6;
      color: #fff;
    }
  }
}

.job-info {
  h4 {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 4px 0;
  }
  
  p {
    font-size: 12px;
    color: #909399;
    margin: 0;
  }
}

.status-tag {
  min-width: 70px;
  text-align: center;
}

.application-detail {
  .detail-section {
    margin-bottom: 24px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 16px 0;
      padding-left: 10px;
      border-left: 3px solid #00a6a6;
    }
  }
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    
    .info-item {
      display: flex;
      flex-direction: column;
      gap: 6px;
      
      label {
        font-size: 13px;
        color: #909399;
      }
      
      span {
        font-size: 14px;
        color: #303133;
        
        &.salary {
          color: #ff6b35;
          font-weight: 600;
        }
      }
    }
  }
}
</style>
