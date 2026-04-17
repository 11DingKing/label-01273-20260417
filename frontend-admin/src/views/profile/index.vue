<template>
  <div class="app-container">
    <div class="card-box">
      <div class="page-header">
        <span class="title">个人中心</span>
      </div>
      
      <el-tabs>
        <el-tab-pane label="基本信息">
          <el-form :model="userForm" label-width="100px" style="max-width: 500px;">
            <el-form-item label="用户名">
              <el-input v-model="userForm.userName" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="userForm.nickName" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userForm.phonenumber" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px;">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { updateProfile, updatePwd } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const pwdFormRef = ref()

const userForm = reactive({
  userName: '',
  nickName: '',
  phonenumber: '',
  email: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPass = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 5, max: 20, message: '长度在 5 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPass, trigger: 'blur' }
  ]
}

function loadUserInfo() {
  const info = userStore.userInfo
  Object.assign(userForm, info)
}

async function handleUpdateProfile() {
  await updateProfile(userForm)
  ElMessage.success('修改成功')
  await userStore.getUserInfo()
}

async function handleUpdatePwd() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  await updatePwd(pwdForm.oldPassword, pwdForm.newPassword)
  ElMessage.success('密码修改成功，请重新登录')
  userStore.logoutAction()
}

onMounted(() => {
  loadUserInfo()
})
</script>
