<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">我的简历</span>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新建简历
        </el-button>
      </div>
      
      <div class="resume-list">
        <div v-for="resume in resumeList" :key="resume.resumeId" class="resume-card">
          <div class="resume-header">
            <el-icon class="resume-icon"><Document /></el-icon>
            <div class="resume-info">
              <h4 class="resume-title">{{ resume.title }}</h4>
              <p class="resume-time">更新于 {{ resume.lastUpdateTime }}</p>
            </div>
            <el-tag v-if="resume.isDefault === '1'" type="success" size="small">默认</el-tag>
          </div>
          <div class="resume-actions">
            <el-button type="primary" link @click="handleEdit(resume)">编辑</el-button>
            <el-button v-if="resume.isDefault !== '1'" type="success" link @click="handleSetDefault(resume)">
              设为默认
            </el-button>
            <el-button type="danger" link @click="handleDelete(resume)">删除</el-button>
          </div>
        </div>
        
        <el-empty v-if="resumeList.length === 0" description="暂无简历，快去创建吧" />
      </div>
    </div>
    
    <!-- 简历编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="简历标题" prop="title">
          <el-input v-model="form.title" placeholder="如：前端开发工程师简历" />
        </el-form-item>
        <el-form-item label="简历内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="15" placeholder="请输入简历内容" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" active-value="1" inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listResume, addResume, updateResume, setDefaultResume, delResume } from '@/api/seeker'
import { ElMessage, ElMessageBox } from 'element-plus'

const resumeList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const formRef = ref()

const form = reactive({
  resumeId: null,
  title: '',
  content: '',
  isDefault: '0'
})

const rules = {
  title: [{ required: true, message: '请输入简历标题', trigger: 'blur' }]
}

async function getList() {
  try {
    const res = await listResume()
    resumeList.value = res.data || []
  } catch (error) {
    console.error('加载简历列表失败:', error)
  }
}

function handleAdd() {
  dialogTitle.value = '新建简历'
  form.resumeId = null
  form.title = ''
  form.content = ''
  form.isDefault = '0'
  dialogVisible.value = true
}

function handleEdit(resume) {
  dialogTitle.value = '编辑简历'
  Object.assign(form, resume)
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (form.resumeId) {
      await updateResume(form)
      ElMessage.success('修改成功')
    } else {
      await addResume(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

async function handleSetDefault(resume) {
  await setDefaultResume(resume.resumeId)
  ElMessage.success('设置成功')
  getList()
}

async function handleDelete(resume) {
  await ElMessageBox.confirm('确定删除该简历吗？', '提示', { type: 'warning' })
  await delResume(resume.resumeId)
  ElMessage.success('删除成功')
  getList()
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.resume-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.resume-card {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  
  .resume-header {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    margin-bottom: 16px;
    
    .resume-icon {
      font-size: 40px;
      color: #409EFF;
    }
    
    .resume-info {
      flex: 1;
      
      .resume-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 8px 0;
      }
      
      .resume-time {
        font-size: 12px;
        color: #909399;
        margin: 0;
      }
    }
  }
  
  .resume-actions {
    display: flex;
    gap: 12px;
  }
}
</style>
