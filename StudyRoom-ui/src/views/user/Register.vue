<template>
  <div class="register-page">
    <!-- 左侧装饰区域 -->
    <div class="register-decoration">
      <div class="decoration-bg">
        <div class="gradient-circle circle-1"></div>
        <div class="gradient-circle circle-2"></div>
        <div class="gradient-circle circle-3"></div>
      </div>

      <div class="decoration-content">
        <div class="decoration-logo">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M16 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
            <circle cx="8.5" cy="7" r="4"/>
            <line x1="20" y1="8" x2="20" y2="14"/>
            <line x1="23" y1="11" x2="17" y2="11"/>
          </svg>
        </div>
        <h1 class="decoration-title">加入 StudyRoom</h1>
        <p class="decoration-desc">创建账户，开启高效学习之旅</p>

        <div class="decoration-steps">
          <div class="step-item">
            <div class="step-number">1</div>
            <div class="step-text">
              <h3>填写信息</h3>
              <p>完善基本资料</p>
            </div>
          </div>

          <div class="step-item">
            <div class="step-number">2</div>
            <div class="step-text">
              <h3>设置密码</h3>
              <p>保护账户安全</p>
            </div>
          </div>

          <div class="step-item">
            <div class="step-number">3</div>
            <div class="step-text">
              <h3>开始使用</h3>
              <p>预约座位学习</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单 -->
    <div class="register-form-section">
      <div class="form-container">
        <!-- 返回登录 -->
        <router-link to="/login" class="back-link">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 12H5M12 19l-7-7 7-7"/>
          </svg>
          <span>返回登录</span>
        </router-link>

        <!-- 进度指示器 -->
        <div class="progress-indicator">
          <div class="progress-steps">
            <div :class="['progress-step', { active: currentStep >= 1, completed: currentStep > 1 }]">
              <span class="step-number">1</span>
            </div>
            <div :class="['progress-line', { active: currentStep > 1 }]"></div>
            <div :class="['progress-step', { active: currentStep >= 2, completed: currentStep > 2 }]">
              <span class="step-number">2</span>
            </div>
          </div>
          <div class="progress-text">
            <span v-if="currentStep === 1">基本信息</span>
            <span v-else>安全设置</span>
          </div>
        </div>

        <!-- Logo 和标题 -->
        <div class="form-header">
          <h1 class="form-title">创建账户</h1>
          <p class="form-subtitle">{{ currentStep === 1 ? '填写基本信息' : '设置账户安全' }}</p>
        </div>

        <!-- 注册表单 -->
        <form @submit.prevent="currentStep === 1 ? nextStep() : handleRegister()" class="register-form">
          <!-- 第一步：基本信息 -->
          <div v-show="currentStep === 1" class="step-content">
            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
                <span>用户名</span>
              </label>
              <div class="input-group">
                <input
                  v-model="registerForm.username"
                  type="text"
                  class="form-input"
                  placeholder="请输入用户名"
                  required
                  autocomplete="username"
                />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                  <polyline points="22,6 12,13 2,6"/>
                </svg>
                <span>邮箱地址</span>
              </label>
              <div class="input-group">
                <input
                  v-model="registerForm.email"
                  type="email"
                  class="form-input"
                  placeholder="your@email.com"
                  required
                  autocomplete="email"
                />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
                </svg>
                <span>手机号码</span>
              </label>
              <div class="input-group">
                <input
                  v-model="registerForm.phone"
                  type="tel"
                  class="form-input"
                  placeholder="请输入手机号码"
                  required
                  autocomplete="tel"
                />
              </div>
            </div>

            <button type="button" @click="nextStep" class="submit-btn">
              <span>下一步</span>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M5 12h14M12 5l7 7-7 7"/>
              </svg>
            </button>
          </div>

          <!-- 第二步：安全设置 -->
          <div v-show="currentStep === 2" class="step-content">
            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0110 0v4"/>
                </svg>
                <span>密码</span>
              </label>
              <div class="input-group">
                <input
                  v-model="registerForm.password"
                  :type="showPassword ? 'text' : 'password'"
                  class="form-input"
                  placeholder="至少8位，含大小写字母和特殊字符"
                  required
                  autocomplete="new-password"
                />
                <button
                  type="button"
                  @click="showPassword = !showPassword"
                  class="input-toggle"
                >
                  <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                    <line x1="1" y1="1" x2="23" y2="23"/>
                  </svg>
                </button>
              </div>
              <!-- 密码强度指示器 -->
              <div v-if="registerForm.password" class="password-strength">
                <div class="strength-rules">
                  <div :class="['rule-item', { passed: pwdRules.minLength }]">
                    <span class="rule-icon">{{ pwdRules.minLength ? '✓' : '○' }}</span>
                    <span>至少8位字符</span>
                  </div>
                  <div :class="['rule-item', { passed: pwdRules.uppercase }]">
                    <span class="rule-icon">{{ pwdRules.uppercase ? '✓' : '○' }}</span>
                    <span>包含大写字母</span>
                  </div>
                  <div :class="['rule-item', { passed: pwdRules.lowercase }]">
                    <span class="rule-icon">{{ pwdRules.lowercase ? '✓' : '○' }}</span>
                    <span>包含小写字母</span>
                  </div>
                  <div :class="['rule-item', { passed: pwdRules.special }]">
                    <span class="rule-icon">{{ pwdRules.special ? '✓' : '○' }}</span>
                    <span>包含特殊字符</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                <span>确认密码</span>
              </label>
              <div class="input-group">
                <input
                  v-model="registerForm.confirmPassword"
                  :type="showConfirmPassword ? 'text' : 'password'"
                  class="form-input"
                  placeholder="再次输入密码"
                  required
                  autocomplete="new-password"
                />
                <button
                  type="button"
                  @click="showConfirmPassword = !showConfirmPassword"
                  class="input-toggle"
                >
                  <svg v-if="!showConfirmPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                    <line x1="1" y1="1" x2="23" y2="23"/>
                  </svg>
                </button>
              </div>
            </div>

            <div class="form-actions">
              <button type="button" @click="prevStep" class="back-btn">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M19 12H5M12 19l-7-7 7-7"/>
                </svg>
                <span>上一步</span>
              </button>

              <button type="submit" :disabled="loading" class="submit-btn">
                <span v-if="loading" class="spinner"></span>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M16 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
                  <circle cx="8.5" cy="7" r="4"/>
                  <line x1="20" y1="8" x2="20" y2="14"/>
                  <line x1="23" y1="11" x2="17" y2="11"/>
                </svg>
                <span>{{ loading ? '注册中...' : '创建账户' }}</span>
              </button>
            </div>
          </div>
        </form>

        <!-- 服务条款 -->
        <div class="terms-section">
          <p class="terms-text">
            注册即表示您同意我们的
            <a href="#" class="terms-link">服务条款</a>
            和
            <a href="#" class="terms-link">隐私政策</a>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user.js'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const currentStep = ref(1)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const registerForm = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const pwdRules = computed(() => ({
  minLength: registerForm.password.length >= 8,
  uppercase: /[A-Z]/.test(registerForm.password),
  lowercase: /[a-z]/.test(registerForm.password),
  special: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>/?]/.test(registerForm.password)
}))

const isPasswordValid = computed(() =>
  pwdRules.value.minLength && pwdRules.value.uppercase && pwdRules.value.lowercase && pwdRules.value.special
)

const nextStep = () => {
  if (!registerForm.username || !registerForm.email || !registerForm.phone) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(registerForm.email)) {
    ElMessage.warning('请输入有效的邮箱地址')
    return
  }

  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(registerForm.phone)) {
    ElMessage.warning('请输入有效的手机号码')
    return
  }

  currentStep.value = 2
}

const prevStep = () => {
  currentStep.value = 1
}

const handleRegister = async () => {
  if (!registerForm.password || !registerForm.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }

  if (!isPasswordValid.value) {
    ElMessage.warning('密码需至少8位，包含大写字母、小写字母和特殊字符')
    return
  }

  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  try {
    loading.value = true
    const response = await userStore.register(registerForm)

    if (response.success) {
      ElMessage.success('注册成功！请登录')
      router.push('/login')
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error(error.message || '注册失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* === 基础布局 === */
.register-page {
  min-height: 100vh;
  display: flex;
  background: #f8fafc;
}

/* === 左侧装饰区 === */
.register-decoration {
  flex: 1;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
}

.decoration-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.gradient-circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
  animation: float 25s infinite ease-in-out;
}

.circle-1 {
  width: 500px;
  height: 500px;
  background: rgba(236, 72, 153, 0.4);
  top: -150px;
  left: -150px;
  animation-delay: 0s;
}

.circle-2 {
  width: 400px;
  height: 400px;
  background: rgba(244, 114, 182, 0.4);
  bottom: -100px;
  right: -100px;
  animation-delay: -8s;
}

.circle-3 {
  width: 300px;
  height: 300px;
  background: rgba(251, 146, 60, 0.4);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -16s;
}

.decoration-content {
  position: relative;
  z-index: 1;
  max-width: 480px;
  color: white;
}

.decoration-logo {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 2rem;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.decoration-logo svg {
  width: 40px;
  height: 40px;
  color: white;
}

.decoration-title {
  font-size: 2.5rem;
  font-weight: 800;
  margin-bottom: 1rem;
  line-height: 1.2;
}

.decoration-desc {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 3rem;
}

.decoration-steps {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.step-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.step-number {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
  font-weight: 700;
  flex-shrink: 0;
}

.step-text h3 {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.25rem;
}

.step-text p {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.8);
}

/* === 右侧表单区 === */
.register-form-section {
  width: 100%;
  max-width: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: white;
}

.form-container {
  width: 100%;
  max-width: 440px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  color: #64748b;
  text-decoration: none;
  font-size: 0.875rem;
  margin-bottom: 2rem;
  transition: all 0.3s ease;
}

.back-link:hover {
  color: #f5576c;
  transform: translateX(-4px);
}

.back-link svg {
  width: 18px;
  height: 18px;
}

/* === 进度指示器 === */
.progress-indicator {
  margin-bottom: 2rem;
}

.progress-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.progress-step {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.progress-step.active {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.progress-step.completed {
  background: #10b981;
}

.progress-step .step-number {
  font-size: 0.875rem;
  font-weight: 700;
  color: #64748b;
}

.progress-step.active .step-number,
.progress-step.completed .step-number {
  color: white;
}

.progress-line {
  width: 60px;
  height: 3px;
  background: #e2e8f0;
  border-radius: 50px;
  transition: all 0.3s ease;
}

.progress-line.active {
  background: #10b981;
}

.progress-text {
  text-align: center;
  font-size: 0.875rem;
  font-weight: 600;
  color: #64748b;
}

/* === 表单头部 === */
.form-header {
  text-align: center;
  margin-bottom: 2rem;
}

.form-title {
  font-size: 2rem;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 0.75rem;
}

.form-subtitle {
  color: #64748b;
  font-size: 1rem;
}

/* === 表单样式 === */
.register-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  margin-bottom: 2rem;
}

.step-content {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  animation: slideIn 0.4s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  font-weight: 600;
  color: #475569;
}

.form-label svg {
  width: 18px;
  height: 18px;
  color: #f5576c;
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
}

.form-input {
  width: 100%;
  padding: 0.875rem 1rem;
  padding-right: 3rem;
  font-size: 1rem;
  color: #1e293b;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.form-input:focus {
  outline: none;
  border-color: #f5576c;
  background: white;
  box-shadow: 0 0 0 4px rgba(245, 87, 108, 0.1);
}

.form-input::placeholder {
  color: #94a3b8;
}

.input-toggle {
  position: absolute;
  right: 0.75rem;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  color: #94a3b8;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.input-toggle:hover {
  color: #f5576c;
  background: rgba(245, 87, 108, 0.1);
}

.input-toggle svg {
  width: 20px;
  height: 20px;
}

.form-actions {
  display: flex;
  gap: 1rem;
}

.back-btn {
  flex: 1;
  padding: 1rem;
  background: #f8fafc;
  color: #64748b;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.625rem;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: white;
  border-color: #f5576c;
  color: #f5576c;
  transform: translateY(-1px);
}

.back-btn svg {
  width: 20px;
  height: 20px;
}

.submit-btn {
  flex: 2;
  padding: 1rem;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.625rem;
  transition: all 0.3s ease;
  box-shadow: 0 4px 14px rgba(245, 87, 108, 0.4);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(245, 87, 108, 0.5);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.submit-btn svg {
  width: 20px;
  height: 20px;
}

.spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* === 密码强度指示器 === */
.password-strength {
  margin-top: 0.25rem;
}

.strength-rules {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.25rem 1rem;
}

.rule-item {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  font-size: 0.75rem;
  color: #94a3b8;
  transition: color 0.2s ease;
}

.rule-item.passed {
  color: #10b981;
}

.rule-icon {
  font-size: 0.7rem;
  width: 14px;
  text-align: center;
  flex-shrink: 0;
}

/* === 服务条款 === */
.terms-section {
  text-align: center;
  padding-top: 1.5rem;
  border-top: 1px solid #e2e8f0;
}

.terms-text {
  color: #64748b;
  font-size: 0.875rem;
}

.terms-link {
  color: #f5576c;
  text-decoration: none;
  font-weight: 500;
}

.terms-link:hover {
  text-decoration: underline;
}

/* === 动画 === */
@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
  }
}

/* === 响应式 === */
@media (max-width: 968px) {
  .register-decoration {
    display: none;
  }

  .register-form-section {
    max-width: 100%;
  }

  .form-container {
    max-width: 100%;
  }
}

@media (max-width: 480px) {
  .register-form-section {
    padding: 1.5rem;
  }

  .form-title {
    font-size: 1.75rem;
  }

  .form-actions {
    flex-direction: column;
  }

  .progress-line {
    width: 40px;
  }
}
</style>
