<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">消息中心</span>
        <el-button @click="handleReadAll">全部已读</el-button>
      </div>
      
      <el-table v-loading="loading" :data="messageList" border>
        <el-table-column label="消息" min-width="300">
          <template #default="{ row }">
            <div class="message-item" :class="{ unread: row.isRead === '0' }">
              <h4>{{ row.title }}</h4>
              <p>{{ row.content }}</p>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sendTime" label="时间" width="160" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isRead === '0' ? 'danger' : 'info'" size="small">
              {{ row.isRead === '0' ? '未读' : '已读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button v-if="row.isRead === '0'" type="primary" link @click="handleRead(row)">
              标记已读
            </el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const messageList = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

async function getList() {
  loading.value = true
  try {
    const res = await request({ url: '/system/message/list', method: 'get', params: queryParams })
    messageList.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function handleRead(row) {
  await request({ url: `/system/message/read/${row.messageId}`, method: 'put' })
  ElMessage.success('已标记为已读')
  getList()
}

async function handleReadAll() {
  await request({ url: '/system/message/read/all', method: 'put' })
  ElMessage.success('全部标记为已读')
  getList()
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.message-item {
  &.unread h4 {
    font-weight: 700;
  }
  
  h4 {
    font-size: 14px;
    color: #303133;
    margin: 0 0 4px 0;
  }
  
  p {
    font-size: 13px;
    color: #909399;
    margin: 0;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    max-width: 400px;
  }
}
</style>
