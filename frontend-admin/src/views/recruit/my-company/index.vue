<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">我的企业</span>
        <el-tag v-if="verifyStatus !== null" :type="verifyStatusMap[verifyStatus]?.type" class="verify-tag">
          {{ verifyStatusMap[verifyStatus]?.label }}
        </el-tag>
      </div>
      
      <!-- 未认证提示 -->
      <el-alert
        v-if="verifyStatus === '0'"
        title="您的企业尚未提交认证，完善信息后请提交认证申请"
        type="warning"
        show-icon
        :closable="false"
        style="margin-bottom: 20px;"
      />
      <el-alert
        v-else-if="verifyStatus === '1'"
        title="您的企业认证正在审核中，请耐心等待"
        type="info"
        show-icon
        :closable="false"
        style="margin-bottom: 20px;"
      />
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 800px;">
        <el-form-item label="企业名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入企业全称" :disabled="verifyStatus === '2'" />
        </el-form-item>
        
        <el-form-item label="企业简称" prop="shortName">
          <el-input v-model="form.shortName" placeholder="请输入企业简称" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属行业" prop="industry">
              <el-select v-model="form.industry" placeholder="请选择" style="width: 100%;">
                <el-option label="互联网" value="互联网" />
                <el-option label="金融" value="金融" />
                <el-option label="教育" value="教育" />
                <el-option label="医疗健康" value="医疗健康" />
                <el-option label="电商" value="电商" />
                <el-option label="电子商务" value="电子商务" />
                <el-option label="游戏" value="游戏" />
                <el-option label="企业服务" value="企业服务" />
                <el-option label="本地生活" value="本地生活" />
                <el-option label="通信/硬件" value="通信/硬件" />
                <el-option label="智能硬件" value="智能硬件" />
                <el-option label="互联网/AI" value="互联网/AI" />
                <el-option label="出行服务" value="出行服务" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="企业规模" prop="scale">
              <el-select v-model="form.scale" placeholder="请选择" style="width: 100%;">
                <el-option label="0-20人" value="0-20人" />
                <el-option label="15-50人" value="15-50人" />
                <el-option label="50-150人" value="50-150人" />
                <el-option label="150-500人" value="150-500人" />
                <el-option label="500-2000人" value="500-2000人" />
                <el-option label="2000-5000人" value="2000-5000人" />
                <el-option label="5000-10000人" value="5000-10000人" />
                <el-option label="10000人以上" value="10000人以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="form.city" placeholder="请输入城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="融资阶段" prop="financingStage">
              <el-select v-model="form.financingStage" placeholder="请选择" style="width: 100%;">
                <el-option label="未融资" value="未融资" />
                <el-option label="天使轮" value="天使轮" />
                <el-option label="A轮" value="A轮" />
                <el-option label="B轮" value="B轮" />
                <el-option label="C轮" value="C轮" />
                <el-option label="D轮及以上" value="D轮及以上" />
                <el-option label="已上市" value="已上市" />
                <el-option label="不需要融资" value="不需要融资" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业类型" prop="companyType">
              <el-select v-model="form.companyType" placeholder="请选择" style="width: 100%;">
                <el-option label="民营企业" value="民营企业" />
                <el-option label="国有企业" value="国有企业" />
                <el-option label="外资企业" value="外资企业" />
                <el-option label="合资企业" value="合资企业" />
                <el-option label="事业单位" value="事业单位" />
                <el-option label="政府机关" value="政府机关" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="统一信用代码" prop="businessLicense">
              <el-input v-model="form.businessLicense" placeholder="请输入统一社会信用代码" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        
        <el-form-item label="企业简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="请输入企业简介，介绍企业的发展历程、业务范围、企业文化等" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        
        <el-form-item label="企业官网" prop="website">
          <el-input v-model="form.website" placeholder="请输入企业官网地址（如：https://www.example.com）" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            保存信息
          </el-button>
          <el-button 
            v-if="verifyStatus === '0' && form.companyId" 
            type="success" 
            :loading="submitLoading" 
            @click="handleSubmitVerify"
          >
            提交认证
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCompanyProfile, updateCompanyProfile, submitCompanyVerify } from '@/api/recruit'
import { ElMessage, ElMessageBox } from 'element-plus'

const formRef = ref()
const submitLoading = ref(false)
const verifyStatus = ref(null)

const verifyStatusMap = {
  '0': { label: '未认证', type: 'info' },
  '1': { label: '认证中', type: 'warning' },
  '2': { label: '已认证', type: 'success' }
}

const form = reactive({
  companyId: null,
  companyName: '',
  shortName: '',
  industry: '',
  scale: '',
  city: '',
  financingStage: '',
  companyType: '',
  address: '',
  description: '',
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  website: '',
  businessLicense: ''
})

const rules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  industry: [{ required: true, message: '请选择所属行业', trigger: 'change' }],
  city: [{ required: true, message: '请输入所在城市', trigger: 'blur' }],
  contactPerson: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

async function loadProfile() {
  try {
    const res = await getCompanyProfile()
    if (res.data) {
      Object.assign(form, res.data)
      verifyStatus.value = res.data.verifyStatus || '0'
    }
  } catch (error) {
    console.error('加载企业信息失败:', error)
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    await updateCompanyProfile(form)
    ElMessage.success('保存成功')
    loadProfile()
  } finally {
    submitLoading.value = false
  }
}

async function handleSubmitVerify() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    ElMessage.warning('请先完善企业信息')
    return
  }
  
  await ElMessageBox.confirm(
    '提交认证后，企业名称等关键信息将不可修改，是否确认提交？',
    '提交认证',
    { confirmButtonText: '确认提交', cancelButtonText: '取消', type: 'warning' }
  )
  
  submitLoading.value = true
  try {
    // 先保存，再提交认证
    await updateCompanyProfile(form)
    await submitCompanyVerify(form.companyId)
    ElMessage.success('认证申请已提交，请等待审核')
    loadProfile()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  
  .title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
  }
  
  .verify-tag {
    font-size: 12px;
  }
}
</style>
