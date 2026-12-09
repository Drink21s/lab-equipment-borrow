<template>
  <div class="login-wrapper">
    <el-card class="login-card">
      <h2 class="login-title">实验室设备借用管理系统</h2>
      <p class="login-subtitle">基于 Spring Boot + Vue 的实验室设备借用管理平台</p>
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="账号（学号或工号）" size="large">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="handleLogin">
          登 录
        </el-button>
      </el-form>
      <p class="login-tip">账号由管理员统一分配 · 密码均为 123456</p>
      <div class="demo-accounts">
        <span>演示账号一键填入：</span>
        <el-button link type="primary" v-for="a in demoAccounts" :key="a.username" @click="fill(a.username)">{{ a.label }}</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})
const demoAccounts = [
  { label: '学生·易同学', username: '2026316010068' },
  { label: '学生·廖同学', username: '2026316010069' },
  { label: '学生·杨同学', username: '2026316010090' },
  { label: '实验室管理员', username: 'admin' },
  { label: '系统管理员', username: 'superadmin' }
]
const fill = (username) => {
  form.username = username
  form.password = '123456'
}
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    // 错误已在拦截器提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrapper {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #409eff 0%, #1d6df0 100%);
}
.login-card {
  width: 420px;
  padding: 12px 8px;
}
.login-title {
  text-align: center;
  font-size: 22px;
  color: #303133;
  margin-bottom: 6px;
}
.login-subtitle {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin-bottom: 24px;
}
.login-tip {
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 16px;
}
.demo-accounts {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  text-align: center;
  line-height: 1.8;
}
</style>
