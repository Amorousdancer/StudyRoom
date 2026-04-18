<template>
  <div class="alipay-page">
    <!-- 顶部导航 -->
    <div class="alipay-header">
      <div class="header-content">
        <button @click="goBack" class="close-btn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 6L6 18M6 6l12 12"/>
          </svg>
        </button>
        <span class="header-title">支付宝</span>
        <span class="header-placeholder"></span>
      </div>
    </div>

    <!-- 商户与金额 -->
    <div class="merchant-section">
      <div class="merchant-icon">
        <svg viewBox="0 0 48 48" fill="none">
          <rect width="48" height="48" rx="10" fill="#1677FF"/>
          <text x="24" y="30" text-anchor="middle" fill="white" font-size="18" font-weight="bold">学</text>
        </svg>
      </div>
      <div class="merchant-name">数字化自习室</div>
      <div class="pay-amount">
        <span class="amount-symbol">¥</span>
        <span class="amount-number">{{ amount }}</span>
      </div>
    </div>

    <!-- 支付方式 -->
    <div class="payment-detail">
      <div class="detail-row">
        <span class="detail-label">付款方式</span>
        <span class="detail-value">
          <svg class="alipay-mini-icon" viewBox="0 0 24 24" fill="none">
            <rect width="24" height="24" rx="4" fill="#1677FF"/>
            <path d="M7 9h4v1.5H7V9zm0 3h4v1.5H7V12zm6-3h4v1.5h-4V9zm0 3h4v1.5h-4V12z" fill="white"/>
          </svg>
          模拟支付宝
        </span>
      </div>
      <div class="detail-row" v-if="alipayBalance !== null">
        <span class="detail-label">付款账号</span>
        <span class="detail-value">{{ maskedAccount }}</span>
      </div>
      <div class="detail-row" v-if="alipayBalance !== null">
        <span class="detail-label">账户余额</span>
        <span class="detail-value">¥{{ alipayBalance }}</span>
      </div>
    </div>

    <!-- 密码输入区域 -->
    <div class="password-section" v-if="!isProcessing && !paymentFailed">
      <div class="password-prompt">请输入支付密码</div>
      <div class="password-boxes" @click="focusInput">
        <div
          v-for="i in 6"
          :key="i"
          :class="['password-dot', { filled: i <= password.length, current: i === password.length + 1 }]"
        >
          <span v-if="i <= password.length" class="dot"></span>
        </div>
      </div>
      <input
        ref="passwordInput"
        v-model="password"
        type="tel"
        maxlength="6"
        class="hidden-input"
        @input="onPasswordInput"
        inputmode="numeric"
      />
      <div class="password-hint">模拟支付密码：123456</div>
    </div>

    <!-- 处理中 -->
    <div class="processing-section" v-if="isProcessing">
      <div class="spinner-ring"></div>
      <div class="processing-text">支付处理中...</div>
    </div>

    <!-- 支付失败 -->
    <div class="failed-section" v-if="paymentFailed">
      <div class="failed-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="2">
          <circle cx="12" cy="12" r="10"/>
          <path d="M15 9l-6 6M9 9l6 6"/>
        </svg>
      </div>
      <div class="failed-text">{{ failedMessage }}</div>
      <button @click="retryPayment" class="retry-btn">重新输入密码</button>
      <button @click="goBack" class="cancel-btn">取消支付</button>
    </div>

    <!-- 底部 -->
    <div class="alipay-footer">
      <div class="footer-security">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
          <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
        </svg>
        <span>安全支付</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store/user.js'
import { alipayApi } from '../../api/alipay.js'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const amount = ref(0)
const account = ref('')
const password = ref('')
const isProcessing = ref(false)
const paymentFailed = ref(false)
const failedMessage = ref('')
const alipayBalance = ref(null)
const passwordInput = ref(null)

const maskedAccount = computed(() => {
  const a = account.value
  if (!a || a.length < 7) return a
  return a.substring(0, 3) + '****' + a.substring(7)
})

onMounted(async () => {
  amount.value = parseFloat(route.query.amount) || 0
  account.value = route.query.account || ''
  if (!amount.value || amount.value <= 0) {
    ElMessage.warning('支付金额无效')
    router.push('/profile')
    return
  }
  if (!account.value) {
    ElMessage.warning('支付宝账号无效')
    router.replace('/payment')
    return
  }

  // 加载该支付宝账户余额
  try {
    const res = await alipayApi.getAccountInfo(account.value)
    if (res.success && res.data) {
      alipayBalance.value = res.data.balance
    }
  } catch {
    // 余额加载失败不影响支付流程
  }

  // 自动聚焦密码输入
  await nextTick()
  focusInput()
})

const focusInput = () => {
  if (passwordInput.value) {
    passwordInput.value.focus()
  }
}

const onPasswordInput = () => {
  // 只保留数字
  password.value = password.value.replace(/\D/g, '')

  // 输入满6位自动提交
  if (password.value.length === 6) {
    submitPayment()
  }
}

const submitPayment = async () => {
  isProcessing.value = true
  paymentFailed.value = false

  try {
    const response = await alipayApi.pay(account.value, password.value, amount.value)

    if (response.success) {
      // 更新用户信息
      const userStore = useUserStore()
      if (response.data) {
        userStore.currentUser = response.data
      }

      // 将支付结果存入 sessionStorage，跳转回 Payment 页面显示成功
      sessionStorage.setItem('alipayPaymentResult', JSON.stringify({
        success: true,
        amount: amount.value,
        orderNumber: 'PAY' + Date.now().toString().slice(-10),
        paymentTime: new Date().toLocaleString('zh-CN'),
        paymentMethod: '支付宝'
      }))

      router.replace('/payment?fromAlipay=1')
    } else {
      paymentFailed.value = true
      failedMessage.value = response.message || '支付失败'
    }
  } catch (error) {
    paymentFailed.value = true
    failedMessage.value = error?.message || '支付处理失败'
  } finally {
    isProcessing.value = false
  }
}

const retryPayment = () => {
  password.value = ''
  paymentFailed.value = false
  failedMessage.value = ''
  nextTick(() => focusInput())
}

const goBack = () => {
  router.replace('/payment')
}
</script>

<style scoped>
.alipay-page {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
}

/* 顶部 */
.alipay-header {
  background: #1677FF;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 10;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  max-width: 600px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}

.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255,255,255,0.2);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: background 0.2s;
}

.close-btn:hover {
  background: rgba(255,255,255,0.3);
}

.close-btn svg {
  width: 16px;
  height: 16px;
  color: white;
}

.header-title {
  color: white;
  font-size: 1.1rem;
  font-weight: 600;
}

.header-placeholder {
  width: 32px;
}

/* 商户信息 */
.merchant-section {
  background: white;
  padding: 2rem 1.5rem;
  text-align: center;
  margin-bottom: 8px;
}

.merchant-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 0.75rem;
  border-radius: 12px;
  overflow: hidden;
}

.merchant-icon svg {
  width: 100%;
  height: 100%;
}

.merchant-name {
  font-size: 1rem;
  color: #333;
  margin-bottom: 1rem;
}

.pay-amount {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.amount-symbol {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
}

.amount-number {
  font-size: 2.5rem;
  font-weight: 700;
  color: #333;
  line-height: 1;
}

/* 支付详情 */
.payment-detail {
  background: white;
  padding: 0.75rem 1.5rem;
  margin-bottom: 8px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.625rem 0;
}

.detail-row + .detail-row {
  border-top: 1px solid #f0f0f0;
}

.detail-label {
  font-size: 0.875rem;
  color: #999;
}

.detail-value {
  font-size: 0.875rem;
  color: #333;
  display: flex;
  align-items: center;
  gap: 4px;
}

.alipay-mini-icon {
  width: 20px;
  height: 20px;
  border-radius: 3px;
}

/* 密码输入 */
.password-section {
  background: white;
  padding: 2rem 1.5rem;
  text-align: center;
}

.password-prompt {
  font-size: 1rem;
  color: #333;
  margin-bottom: 1.5rem;
  font-weight: 500;
}

.password-boxes {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-bottom: 1rem;
  cursor: pointer;
}

.password-dot {
  width: 44px;
  height: 50px;
  border: 1.5px solid #ddd;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  transition: all 0.15s;
}

.password-dot.current {
  border-color: #1677FF;
  background: white;
}

.password-dot .dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #333;
}

.hidden-input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
  pointer-events: none;
}

.password-hint {
  font-size: 0.8rem;
  color: #bbb;
  margin-top: 0.5rem;
}

/* 处理中 */
.processing-section {
  background: white;
  padding: 3rem 1.5rem;
  text-align: center;
}

.spinner-ring {
  width: 40px;
  height: 40px;
  margin: 0 auto 1rem;
  border: 3px solid #e0e0e0;
  border-top-color: #1677FF;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.processing-text {
  font-size: 1rem;
  color: #666;
}

/* 失败 */
.failed-section {
  background: white;
  padding: 2rem 1.5rem;
  text-align: center;
}

.failed-icon {
  width: 60px;
  height: 60px;
  margin: 0 auto 1rem;
}

.failed-icon svg {
  width: 100%;
  height: 100%;
}

.failed-text {
  font-size: 1rem;
  color: #ef4444;
  margin-bottom: 1.5rem;
}

.retry-btn {
  width: 100%;
  padding: 0.875rem;
  background: #1677FF;
  color: white;
  border: none;
  border-radius: 24px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  margin-bottom: 0.75rem;
  transition: background 0.2s;
}

.retry-btn:hover {
  background: #0e5fd8;
}

.cancel-btn {
  width: 100%;
  padding: 0.875rem;
  background: transparent;
  color: #999;
  border: none;
  border-radius: 24px;
  font-size: 1rem;
  cursor: pointer;
}

.cancel-btn:hover {
  color: #666;
}

/* 底部 */
.alipay-footer {
  margin-top: auto;
  padding: 1.5rem;
  text-align: center;
}

.footer-security {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 0.75rem;
  color: #bbb;
}

@media (max-width: 640px) {
  .amount-number {
    font-size: 2rem;
  }
  .password-dot {
    width: 38px;
    height: 44px;
  }
  .password-boxes {
    gap: 8px;
  }
}
</style>
