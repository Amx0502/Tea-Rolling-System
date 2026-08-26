<template>
  <div class="login-wrapper">
    <div class="login-left">
      <div class="brand-section">
        <div class="logo-row">
          <img src="/icon/logo.png" class="login-logo-img" />
          <div class="logo-text">
            <h1>
              <span class="brand-primary">茶揉智策</span>
              <span class="brand-product">工艺参数优化与追溯系统</span>
            </h1>
            <p>Tea Rolling Optimization &amp; Traceability System</p>
          </div>
        </div>
        <div class="divider-line"></div>
        <div class="intro-text">
          <h2>揉捻 · 成型 · 提香</h2>
          <p>精准控制每一道工序，传承百年制茶技艺</p>
        </div>
        <div class="process-flow">
          <div class="flow-item" v-for="(item, idx) in flowSteps" :key="idx">
            <div class="flow-dot" :style="{animationDelay: idx*0.2+'s'}"></div>
            <span>{{ item }}</span>
          </div>
        </div>
        <div class="partner-info">
          <p>安溪永兴机械有限公司 · 福建理工大学</p>
          <p class="sub">Yongxing Machinery · Fujian University of Technology</p>
        </div>
      </div>
      <div class="wave-decoration">
        <svg viewBox="0 0 1440 320" preserveAspectRatio="none">
          <path fill="rgba(255,255,255,0.1)" d="M0,192L48,197.3C96,203,192,213,288,229.3C384,245,480,267,576,250.7C672,235,768,181,864,181.3C960,181,1056,235,1152,234.7C1248,235,1344,181,1392,154.7L1440,128L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"></path>
        </svg>
      </div>
    </div>
    <div class="login-right">
      <div class="login-card">
        <div class="card-header">
          <h3>欢迎登录</h3>
          <p>Welcome Back</p>
        </div>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="0">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" class="login-btn" @click="handleLogin" :loading="loading">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="card-footer">
          <el-link type="primary" @click="$router.push('/register')">还没有账号？立即注册</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api/api'
import { useUserStore } from '../store'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const flowSteps = ['萎凋', '杀青', '揉捻', '解块', '干燥']

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await authApi.login(form)
    userStore.setToken(res.data.token)
    userStore.setUserInfo({ username: res.data.username, realName: res.data.realName, role: res.data.role })
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrapper {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.login-left {
  flex: 1.2;
  background: linear-gradient(135deg, #1b5e20 0%, #2e7d32 40%, #4caf50 80%, #81c784 100%);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: white;
  overflow: hidden;
}

.login-left::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 80%;
  height: 150%;
  background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 60%);
  pointer-events: none;
}

.brand-section {
  position: relative;
  z-index: 1;
  max-width: 520px;
}

.logo-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.login-logo-img {
  width: 64px;
  height: 64px;
  object-fit: contain;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  padding: 6px;
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255,255,255,0.3);
}

.logo-text { min-width: 0; }
.logo-text h1 { margin: 0 0 6px; line-height: 1.15; }
.brand-primary {
  display: block;
  font-size: 31px;
  font-weight: 800;
  letter-spacing: 4px;
}
.brand-product {
  display: block;
  margin-top: 5px;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 1.5px;
  white-space: nowrap;
  opacity: 0.94;
}

.logo-text p {
  font-size: 13px;
  opacity: 0.85;
  letter-spacing: 1px;
}

.divider-line {
  width: 60px;
  height: 3px;
  background: rgba(255,255,255,0.6);
  border-radius: 2px;
  margin-bottom: 24px;
}

.intro-text h2 {
  font-size: 36px;
  font-weight: 300;
  margin-bottom: 12px;
  letter-spacing: 4px;
}

.intro-text p {
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.6;
  margin-bottom: 32px;
}

.process-flow {
  display: flex;
  gap: 12px;
  margin-bottom: 48px;
  flex-wrap: wrap;
}

.flow-item {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255,255,255,0.15);
  padding: 8px 16px;
  border-radius: 20px;
  backdrop-filter: blur(4px);
  font-size: 14px;
}

.flow-dot {
  width: 8px;
  height: 8px;
  background: #fff;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.3); }
}

.partner-info {
  border-top: 1px solid rgba(255,255,255,0.2);
  padding-top: 20px;
}

.partner-info p {
  font-size: 14px;
  opacity: 0.85;
}

.partner-info .sub {
  font-size: 12px;
  opacity: 0.6;
  margin-top: 4px;
}

.wave-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 120px;
  pointer-events: none;
}

.wave-decoration svg {
  width: 100%;
  height: 100%;
}

.login-right {
  flex: 0.8;
  background: #f0f7ee;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
}

.login-right::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(129,199,132,0.15) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(76,175,80,0.1) 0%, transparent 50%);
  pointer-events: none;
}

.login-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 400px;
  background: rgba(255,255,255,0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(46,125,50,0.12);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(200,230,201,0.5);
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.card-header h3 {
  font-size: 24px;
  color: #1b5e20;
  margin-bottom: 6px;
  font-weight: 600;
}

.card-header p {
  font-size: 13px;
  color: #81c784;
  letter-spacing: 2px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #2e7d32, #4caf50) !important;
  border: none !important;
  border-radius: 12px !important;
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(46,125,50,0.35) !important;
}

.card-footer {
  text-align: center;
  margin-top: 20px;
}

:deep(.el-input__wrapper) {
  border-radius: 12px !important;
  box-shadow: 0 2px 8px rgba(46,125,50,0.08) !important;
  border: 1px solid #e8f5e9 !important;
  padding: 4px 12px !important;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(76,175,80,0.15) !important;
  border-color: #81c784 !important;
}

@media (max-width: 900px) {
  .login-wrapper { flex-direction: column; }
  .login-left { flex: none; padding: 40px 30px; min-height: 40vh; }
  .login-right { flex: none; padding: 30px; }
  .intro-text h2 { font-size: 24px; }
  .process-flow { gap: 8px; }
  .flow-item { padding: 6px 12px; font-size: 12px; }
}

@media (max-width: 520px) {
  .login-logo-img { width: 54px; height: 54px; }
  .brand-primary { font-size: 25px; }
  .brand-product { font-size: 16px; white-space: normal; }
}
</style>
