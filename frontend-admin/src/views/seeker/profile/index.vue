<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">个人资料</span>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 700px;">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="0">男</el-radio>
                <el-radio value="1">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker v-model="form.birthDate" type="date" placeholder="选择日期" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最高学历" prop="education">
              <el-select v-model="form.education" placeholder="请选择">
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作年限" prop="workYears">
              <el-input-number v-model="form.workYears" :min="0" :max="50" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="当前城市" prop="currentCity">
              <el-input v-model="form.currentCity" placeholder="请输入当前城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望城市" prop="expectedCity">
              <el-input v-model="form.expectedCity" placeholder="请输入期望城市" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望职位" prop="expectedPosition">
              <el-input v-model="form.expectedPosition" placeholder="请输入期望职位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望薪资" prop="expectedSalary">
              <el-input v-model="form.expectedSalary" placeholder="如：15-25K" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="求职状态" prop="jobStatus">
          <el-radio-group v-model="form.jobStatus">
            <el-radio value="0">离职随时到岗</el-radio>
            <el-radio value="1">在职考虑机会</el-radio>
            <el-radio value="2">在职不考虑</el-radio>
            <el-radio value="3">应届毕业生</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="个人优势" prop="selfIntro">
          <el-input v-model="form.selfIntro" type="textarea" :rows="5" placeholder="请介绍您的专业技能和优势" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存资料</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSeekerProfile, updateSeekerProfile } from '@/api/seeker'
import { ElMessage } from 'element-plus'

const formRef = ref()
const submitLoading = ref(false)

const form = reactive({
  seekerId: null,
  realName: '',
  gender: '0',
  birthDate: '',
  education: '',
  workYears: 0,
  phone: '',
  email: '',
  currentCity: '',
  expectedCity: '',
  expectedPosition: '',
  expectedSalary: '',
  jobStatus: '0',
  selfIntro: ''
})

const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

async function loadProfile() {
  try {
    const res = await getSeekerProfile()
    if (res.data) {
      Object.assign(form, res.data)
    }
  } catch (error) {
    console.error('加载资料失败:', error)
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    await updateSeekerProfile(form)
    ElMessage.success('保存成功')
    loadProfile()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>
