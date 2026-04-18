<template>
  <div class="payment-page" :class="{ 'dark-mode': isDark }">
    <div class="payment-container">
      <div class="payment-header">
        <button @click="goBack" class="back-btn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 12H5M12 19l-7-7 7-7"/>
          </svg>
          <span>返回</span>
        </button>
        <h1 class="page-title">账户充值</h1>
        <div class="amount-display">
          <span class="amount-label">充值金额</span>
          <span class="amount-value">¥{{ amount }}</span>
        </div>
      </div>

      <div class="progress-bar">
        <div class="progress-step" :class="{ active: step >= 1, completed: step > 1 }">
          <div class="step-circle">1</div>
          <span class="step-label">选择支付方式</span>
        </div>
        <div class="progress-line" :class="{ active: step > 1 }"></div>
        <div class="progress-step" :class="{ active: step >= 2, completed: step > 2 }">
          <div class="step-circle">2</div>
          <span class="step-label">填写信息</span>
        </div>
        <div class="progress-line" :class="{ active: step > 2 }"></div>
        <div class="progress-step" :class="{ active: step >= 3, completed: step > 3 }">
          <div class="step-circle">3</div>
          <span class="step-label">确认支付</span>
        </div>
        <div class="progress-line" :class="{ active: step > 3 }"></div>
        <div class="progress-step" :class="{ active: step >= 4 }">
          <div class="step-circle">4</div>
          <span class="step-label">支付结果</span>
        </div>
      </div>

      <div class="payment-content">
        <transition name="fade" mode="out-in">
          <div v-if="step === 1" key="step1" class="step-content">
            <h2 class="section-title">选择支付方式</h2>
            <div class="payment-methods">
              <div
                v-for="method in paymentMethods"
                :key="method.id"
                @click="selectPaymentMethod(method)"
                :class="['payment-method-card', { selected: selectedMethod?.id === method.id }]"
              >
                <div class="method-icon">
                  <img :src="method.icon" :alt="method.name" />
                </div>
                <div class="method-info">
                  <span class="method-name">{{ method.name }}</span>
                  <span class="method-desc">{{ method.desc }}</span>
                </div>
                <div class="method-check" v-if="selectedMethod?.id === method.id">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                    <path d="M20 6L9 17l-5-5"/>
                  </svg>
                </div>
              </div>
            </div>
            <button
              @click="nextStep"
              :disabled="!selectedMethod"
              class="next-btn"
            >
              下一步
            </button>
          </div>

          <div v-else-if="step === 2" key="step2" class="step-content">
            <h2 class="section-title">填写支付信息</h2>
            
            <div v-if="selectedMethod?.id === 'credit'" class="form-section">
              <div class="card-preview">
                <div class="credit-card">
                  <div class="card-chip"></div>
                  <div class="card-number">{{ formatCardNumber(cardForm.cardNumber) || '**** **** **** ****' }}</div>
                  <div class="card-details">
                    <div class="card-holder">
                      <span class="label">持卡人</span>
                      <span class="value">{{ cardForm.cardHolder || '姓名' }}</span>
                    </div>
                    <div class="card-expiry">
                      <span class="label">有效期</span>
                      <span class="value">{{ cardForm.expiry || 'MM/YY' }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <form @submit.prevent="nextStep" class="payment-form">
                <div class="form-group">
                  <label>卡号</label>
                  <input
                    v-model="cardForm.cardNumber"
                    @input="formatCardNumberInput"
                    placeholder="请输入银行卡号"
                    maxlength="19"
                    required
                  />
                </div>
                <div class="form-group">
                  <label>持卡人姓名</label>
                  <input
                    v-model="cardForm.cardHolder"
                    placeholder="请输入持卡人姓名"
                    required
                  />
                </div>
                <div class="form-row">
                  <div class="form-group half">
                    <label>有效期</label>
                    <input
                      v-model="cardForm.expiry"
                      @input="formatExpiryInput"
                      placeholder="MM/YY"
                      maxlength="5"
                      required
                    />
                  </div>
                  <div class="form-group half">
                    <label>CVV</label>
                    <input
                      v-model="cardForm.cvv"
                      type="password"
                      placeholder="***"
                      maxlength="3"
                      required
                    />
                  </div>
                </div>
                <button type="submit" class="next-btn">下一步</button>
              </form>
            </div>

            <div v-else-if="selectedMethod?.id === 'alipay'" class="form-section">
              <div class="qrcode-section">
                <div class="qrcode-placeholder">
                  <div class="qrcode-box">
                    <img :src="alipayQrImage" alt="支付宝二维码" class="qr-image" />
                  </div>
                  <p class="qrcode-tip">确认后将跳转至支付宝支付页面</p>
                </div>
                <div class="alipay-form" style="max-width:100%;">
                  <div class="form-group">
                    <label>支付宝账号（手机号）</label>
                    <input
                      v-model="alipayAccount"
                      placeholder="请输入手机号确认支付宝账号"
                      maxlength="11"
                      required
                    />
                  </div>
                </div>
              </div>
              <button @click="nextStep" :disabled="!alipayAccount || !phoneRegex.test(alipayAccount)" class="next-btn">
                下一步
              </button>
            </div>

            <div v-else-if="selectedMethod?.id === 'wechat'" class="form-section">
              <div class="qrcode-section">
                <div class="qrcode-placeholder wechat">
                  <div class="qrcode-box">
                    <img :src="wechatQrImage" alt="微信二维码" class="qr-image" />
                  </div>
                  <p class="qrcode-tip">请使用微信扫码支付</p>
                </div>
                <div class="wechat-form">
                  <div class="form-group">
                    <label>微信账号</label>
                    <input
                      v-model="wechatForm.account"
                      placeholder="请输入微信绑定的手机号"
                      required
                    />
                  </div>
                </div>
              </div>
              <button @click="nextStep" :disabled="!wechatForm.account" class="next-btn">
                下一步
              </button>
            </div>
          </div>

          <div v-else-if="step === 3" key="step3" class="step-content">
            <h2 class="section-title">确认支付信息</h2>
            <div class="confirm-section">
              <div class="confirm-card">
                <div class="confirm-row">
                  <span class="confirm-label">支付方式</span>
                  <span class="confirm-value">
                    <img :src="selectedMethod?.icon" class="mini-icon" />
                    {{ selectedMethod?.name }}
                  </span>
                </div>
                <div class="confirm-row">
                  <span class="confirm-label">充值金额</span>
                  <span class="confirm-value highlight">¥{{ amount }}</span>
                </div>
                <div class="confirm-row" v-if="selectedMethod?.id === 'credit'">
                  <span class="confirm-label">银行卡号</span>
                  <span class="confirm-value">{{ maskCardNumber(cardForm.cardNumber) }}</span>
                </div>
                <div class="confirm-row" v-if="selectedMethod?.id === 'alipay'">
                  <span class="confirm-label">支付方式</span>
                  <span class="confirm-value">模拟支付宝（跳转支付）</span>
                </div>
                <div class="confirm-row" v-if="selectedMethod?.id === 'wechat'">
                  <span class="confirm-label">微信账号</span>
                  <span class="confirm-value">{{ maskAccount(wechatForm.account) }}</span>
                </div>
                <div class="confirm-divider"></div>
                <div class="confirm-row total">
                  <span class="confirm-label">应付金额</span>
                  <span class="confirm-value">¥{{ amount }}</span>
                </div>
              </div>
              <div class="security-notice">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                </svg>
                <span>您的支付信息已加密保护，请放心支付</span>
              </div>
              <button @click="handleConfirmPay" :disabled="isProcessing" class="pay-btn">
                <span v-if="!isProcessing">确认支付 ¥{{ amount }}</span>
                <span v-else class="processing">
                  <svg class="spinner" viewBox="0 0 24 24">
                    <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" fill="none" stroke-dasharray="31.4 31.4"/>
                  </svg>
                  支付处理中...
                </span>
              </button>
            </div>
          </div>

          <div v-else-if="step === 4" key="step4" class="step-content">
            <div class="result-section" :class="paymentResult">
              <div class="result-icon">
                <svg v-if="paymentResult === 'success'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M8 12l2 2 4-4"/>
                </svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M15 9l-6 6M9 9l6 6"/>
                </svg>
              </div>
              <h2 class="result-title">
                {{ paymentResult === 'success' ? '支付成功' : '支付失败' }}
              </h2>
              <p class="result-desc">
                {{ paymentResult === 'success' 
                  ? `您的账户已成功充值 ¥${amount}` 
                  : '支付遇到问题，请稍后重试' }}
              </p>
              <div class="result-details" v-if="paymentResult === 'success'">
                <div class="detail-row">
                  <span>订单号</span>
                  <span>{{ orderNumber }}</span>
                </div>
                <div class="detail-row">
                  <span>支付时间</span>
                  <span>{{ paymentTime }}</span>
                </div>
                <div class="detail-row">
                  <span>支付方式</span>
                  <span>{{ selectedMethod?.name }}</span>
                </div>
              </div>
              <div class="result-actions">
                <button v-if="paymentResult === 'success'" @click="completePayment" class="primary-btn">
                  完成
                </button>
                <template v-else>
                  <button @click="retryPayment" class="primary-btn">
                    重新支付
                  </button>
                  <button @click="goBack" class="secondary-btn">
                    返回
                  </button>
                </template>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store/user.js'
import { userApi } from '../../api/user.js'
import { ElMessage } from 'element-plus'
import { useTheme } from '../../composables/useTheme.js'
import alipayQrImage from '../../../images/pay/支付宝二维码.png'
import wechatQrImage from '../../../images/pay/微信二维码.png'

const router = useRouter()
const route = useRoute()
const { isDark } = useTheme()

const amount = ref(0)
const step = ref(1)
const selectedMethod = ref(null)
const isProcessing = ref(false)
const paymentResult = ref('')
const orderNumber = ref('')
const paymentTime = ref('')

const cardForm = reactive({
  cardNumber: '',
  cardHolder: '',
  expiry: '',
  cvv: ''
})

const alipayAccount = ref('')

const wechatForm = reactive({
  account: ''
})

const paymentMethods = [
  {
    id: 'credit',
    name: '银行卡支付',
    desc: '支持各大银行储蓄卡/信用卡',
    icon: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA0OCA0OCI+PHJlY3Qgd2lkdGg9IjQ4IiBoZWlnaHQ9IjQ4IiByeD0iOCIgZmlsbD0iIzY2NjZlYSIvPjxwYXRoIGQ9Ik04IDE4aDMydjRIOHoiIGZpbGw9IiNmZmYiLz48cmVjdCB4PSI4IiB5PSIyNiIgd2lkdGg9IjE2IiBoZWlnaHQ9IjIiIHJ4PSIxIiBmaWxsPSIjZmZmIiBvcGFjaXR5PSIwLjciLz48L3N2Zz4='
  },
  {
    id: 'alipay',
    name: '支付宝',
    desc: '推荐使用支付宝扫码支付',
    icon: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA0OCA0OCI+PHJlY3Qgd2lkdGg9IjQ4IiBoZWlnaHQ9IjQ4IiByeD0iOCIgZmlsbD0iIzE2NzdmZiIvPjxwYXRoIGQ9Ik0zMiAxOGMtMiAwLTMuNSAxLjUtMy41IDMuNXMxLjUgMy41IDMuNSAzLjUgMy41LTEuNSAzLjUtMy41LTEuNS0zLjUtMy41LTMuNXptLTEwIDBoLTZ2Mmg2di0yem0wIDRoLTZ2Mmg2di0yeiIgZmlsbD0iI2ZmZiIvPjxwYXRoIGQ9Ik0yNCAxOGMtMy4zIDAtNiAyLjctNiA2czIuNyA2IDYgNiA2LTIuNyA2LTYtMi43LTYtNi02em0wIDEwYy0yLjIgMC00LTEuOC00LTRzMS44LTQgNC00IDQgMS44IDQgNC0xLjggNC00IDR6IiBmaWxsPSIjZmZmIi8+PC9zdmc+'
  },
  {
    id: 'wechat',
    name: '微信支付',
    desc: '使用微信扫码快速支付',
    icon: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA0OCA0OCI+PHJlY3Qgd2lkdGg9IjQ4IiBoZWlnaHQ9IjQ4IiByeD0iOCIgZmlsbD0iIzA3YzE2MCIvPjxjaXJjbGUgY3g9IjE4IiBjeT0iMjAiIHI9IjQiIGZpbGw9IiNmZmYiLz48Y2lyY2xlIGN4PSIzMCIgY3k9IjIwIiByPSI0IiBmaWxsPSIjZmZmIi8+PGNpcmNsZSBjeD0iMTgiIGN5PSIzMiIgcj0iNCIgZmlsbD0iI2ZmZiIvPjxjaXJjbGUgY3g9IjMwIiBjeT0iMzIiIHI9IjQiIGZpbGw9IiNmZmYiLz48L3N2Zz4='
  }
]

onMounted(() => {
  amount.value = parseFloat(route.query.amount) || 0

  // 从支付宝支付页返回，读取支付结果
  if (route.query.fromAlipay === '1') {
    const resultStr = sessionStorage.getItem('alipayPaymentResult')
    if (resultStr) {
      const result = JSON.parse(resultStr)
      sessionStorage.removeItem('alipayPaymentResult')
      amount.value = result.amount
      paymentResult.value = 'success'
      orderNumber.value = result.orderNumber
      paymentTime.value = result.paymentTime
      selectedMethod.value = paymentMethods.find(m => m.id === 'alipay')
      step.value = 4
      return
    }
  }

  if (!amount.value || amount.value <= 0) {
    ElMessage.warning('充值金额无效')
    router.push('/profile')
  }
})

const selectPaymentMethod = (method) => {
  selectedMethod.value = method
}

const phoneRegex = /^1[3-9]\d{9}$/

const nextStep = () => {
  if (step.value === 1 && !selectedMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }
  if (step.value === 2) {
    if (selectedMethod.value?.id === 'credit') {
      if (!cardForm.cardNumber || !cardForm.cardHolder || !cardForm.expiry || !cardForm.cvv) {
        ElMessage.warning('请填写完整的银行卡信息')
        return
      }
      if (cardForm.cardNumber.replace(/\s/g, '').length < 16) {
        ElMessage.warning('请输入正确的银行卡号')
        return
      }
      if (cardForm.cvv.length < 3) {
        ElMessage.warning('请输入正确的CVV码')
        return
      }
    }
    if (selectedMethod.value?.id === 'wechat') {
      if (!wechatForm.account) {
        ElMessage.warning('请输入微信绑定的手机号')
        return
      }
      if (!phoneRegex.test(wechatForm.account)) {
        ElMessage.warning('请输入正确的手机号码（11位，以1开头）')
        return
      }
    }
    if (selectedMethod.value?.id === 'alipay') {
      if (!alipayAccount.value || !phoneRegex.test(alipayAccount.value)) {
        ElMessage.warning('请输入正确的手机号')
        return
      }
    }
  }
  step.value++
}

const formatCardNumber = (num) => {
  if (!num) return ''
  return num.replace(/(\d{4})(?=\d)/g, '$1 ')
}

const formatCardNumberInput = (e) => {
  let value = e.target.value.replace(/\D/g, '')
  value = value.substring(0, 16)
  cardForm.cardNumber = value
}

const formatExpiryInput = (e) => {
  let value = e.target.value.replace(/\D/g, '')
  if (value.length >= 2) {
    value = value.substring(0, 2) + '/' + value.substring(2, 4)
  }
  cardForm.expiry = value
}

const maskCardNumber = (num) => {
  if (!num || num.length < 8) return num
  return num.substring(0, 4) + ' **** **** ' + num.substring(num.length - 4)
}

const maskAccount = (account) => {
  if (!account || account.length < 4) return account
  if (account.includes('@')) {
    const [name, domain] = account.split('@')
    return name.substring(0, 2) + '***@' + domain
  }
  return account.substring(0, 3) + '****' + account.substring(account.length - 4)
}

const handleConfirmPay = () => {
  if (selectedMethod.value?.id === 'alipay') {
    // 支付宝：跳转到独立的支付宝支付页面
    router.push(`/alipay-payment?amount=${amount.value}&account=${alipayAccount.value}`)
    return
  }
  // 其他方式：在当前页面处理
  processPayment()
}

const processPayment = async () => {
  isProcessing.value = true

  try {
    let response

    // 银行卡/微信：模拟随机成功
    await new Promise(resolve => setTimeout(resolve, 2000))
    const mockSuccess = Math.random() > 0.1
    if (!mockSuccess) {
      paymentResult.value = 'failed'
      isProcessing.value = false
      step.value = 4
      return
    }
    response = await userApi.selfRecharge(amount.value)

    if (response.success) {
      // 更新本地用户信息中的余额
      const userStore = useUserStore()
      if (response.data) {
        userStore.currentUser = response.data
      }
      paymentResult.value = 'success'
      orderNumber.value = 'PAY' + Date.now().toString().slice(-10)
      paymentTime.value = new Date().toLocaleString('zh-CN')
    } else {
      paymentResult.value = 'failed'
      ElMessage.error(response.message || '充值失败')
    }
  } catch (error) {
    paymentResult.value = 'failed'
  }

  isProcessing.value = false
  step.value = 4
}

const completePayment = () => {
  ElMessage.success('充值成功！')
  router.push('/profile')
}

const retryPayment = () => {
  step.value = 3
  paymentResult.value = ''
}

const goBack = () => {
  if (step.value > 1 && step.value < 4) {
    step.value--
  } else {
    router.push('/profile')
  }
}
</script>

<style scoped>
.payment-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  padding: 1rem;
}

.payment-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.payment-container {
  max-width: 600px;
  margin: 0 auto;
}

.payment-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.dark-mode .back-btn {
  background: rgba(30, 30, 50, 0.8);
  border-color: rgba(102, 126, 234, 0.2);
  color: #f8fafc;
}

.back-btn:hover {
  background: #f3f4f6;
}

.dark-mode .back-btn:hover {
  background: rgba(40, 40, 60, 0.9);
}

.back-btn svg {
  width: 20px;
  height: 20px;
}

.page-title {
  flex: 1;
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
}

.dark-mode .page-title {
  color: #f8fafc;
}

.amount-display {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.amount-label {
  font-size: 0.75rem;
  color: #6b7280;
}

.dark-mode .amount-label {
  color: #94a3b8;
}

.amount-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #667eea;
}

.dark-mode .amount-value {
  color: #a78bfa;
}

.progress-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 2rem;
  padding: 1rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.dark-mode .progress-bar {
  background: rgba(30, 30, 50, 0.6);
  backdrop-filter: blur(10px);
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.step-circle {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e5e7eb;
  color: #9ca3af;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  font-weight: 600;
  transition: all 0.3s;
}

.dark-mode .step-circle {
  background: rgba(60, 60, 80, 0.8);
  color: #64748b;
}

.progress-step.active .step-circle {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.progress-step.completed .step-circle {
  background: #10b981;
  color: white;
}

.step-label {
  font-size: 0.75rem;
  color: #9ca3af;
  white-space: nowrap;
}

.dark-mode .step-label {
  color: #64748b;
}

.progress-step.active .step-label {
  color: #667eea;
}

.dark-mode .progress-step.active .step-label {
  color: #a78bfa;
}

.progress-line {
  width: 40px;
  height: 2px;
  background: #e5e7eb;
  margin: 0 0.5rem;
  margin-bottom: 1.5rem;
  transition: all 0.3s;
}

.dark-mode .progress-line {
  background: rgba(60, 60, 80, 0.8);
}

.progress-line.active {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.payment-content {
  background: white;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.dark-mode .payment-content {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.step-content {
  min-height: 400px;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 1.5rem;
  text-align: center;
}

.dark-mode .section-title {
  color: #f8fafc;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.payment-method-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem;
  background: #f9fafb;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.dark-mode .payment-method-card {
  background: rgba(40, 40, 60, 0.6);
  border-color: rgba(80, 80, 100, 0.3);
}

.payment-method-card:hover {
  border-color: #667eea;
  transform: translateY(-2px);
}

.dark-mode .payment-method-card:hover {
  border-color: #a78bfa;
}

.payment-method-card.selected {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.dark-mode .payment-method-card.selected {
  border-color: #a78bfa;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.2) 100%);
}

.method-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  overflow: hidden;
}

.method-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.method-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.method-name {
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
}

.dark-mode .method-name {
  color: #f8fafc;
}

.method-desc {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .method-desc {
  color: #94a3b8;
}

.method-check {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.method-check svg {
  width: 14px;
  height: 14px;
  color: white;
}

.next-btn, .pay-btn {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.next-btn:hover, .pay-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.next-btn:disabled, .pay-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.form-section {
  margin-bottom: 1.5rem;
}

.card-preview {
  margin-bottom: 2rem;
  perspective: 1000px;
}

.credit-card {
  width: 100%;
  max-width: 340px;
  height: 200px;
  margin: 0 auto;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 1.5rem;
  color: white;
  position: relative;
  box-shadow: 0 20px 40px rgba(102, 126, 234, 0.4);
}

.card-chip {
  width: 50px;
  height: 40px;
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  border-radius: 6px;
  margin-bottom: 1.5rem;
}

.card-number {
  font-size: 1.25rem;
  letter-spacing: 2px;
  margin-bottom: 1rem;
  font-family: 'Courier New', monospace;
}

.card-details {
  display: flex;
  justify-content: space-between;
}

.card-holder, .card-expiry {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.card-holder .label, .card-expiry .label {
  font-size: 0.625rem;
  text-transform: uppercase;
  opacity: 0.7;
}

.card-holder .value, .card-expiry .value {
  font-size: 0.875rem;
  text-transform: uppercase;
}

.payment-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
}

.dark-mode .form-group label {
  color: #cbd5e1;
}

.form-group input {
  padding: 0.875rem 1rem;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s;
}

.dark-mode .form-group input {
  background: rgba(40, 40, 60, 0.6);
  border-color: rgba(80, 80, 100, 0.3);
  color: #f8fafc;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.dark-mode .form-group input:focus {
  border-color: #a78bfa;
  box-shadow: 0 0 0 3px rgba(167, 139, 250, 0.2);
}

.form-row {
  display: flex;
  gap: 1rem;
}

.form-group.half {
  flex: 1;
}

.qrcode-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2rem;
}

.qrcode-placeholder {
  text-align: center;
}

.qrcode-box {
  width: 200px;
  height: 200px;
  margin: 0 auto 1rem;
  background: white;
  border-radius: 12px;
  padding: 1rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.qrcode-placeholder.wechat .qrcode-box {
  box-shadow: 0 4px 20px rgba(7, 193, 96, 0.2);
}

.qr-pattern {
  width: 100%;
  height: 100%;
}

.qr-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.qrcode-tip {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .qrcode-tip {
  color: #94a3b8;
}

.alipay-form, .wechat-form {
  width: 100%;
  max-width: 300px;
}

.alipay-balance-card {
  width: 100%;
  max-width: 300px;
  padding: 1rem 1.25rem;
  margin-bottom: 1rem;
  background: linear-gradient(135deg, #1677ff 0%, #4096ff 100%);
  border-radius: 10px;
  color: white;
}

.alipay-balance-card.error {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.balance-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.balance-label {
  font-size: 0.875rem;
  opacity: 0.9;
}

.balance-value {
  font-size: 1.25rem;
  font-weight: 700;
}

.confirm-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.confirm-card {
  background: #f9fafb;
  border-radius: 12px;
  padding: 1.5rem;
}

.dark-mode .confirm-card {
  background: rgba(40, 40, 60, 0.6);
}

.confirm-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 0;
}

.confirm-label {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .confirm-label {
  color: #94a3b8;
}

.confirm-value {
  font-size: 0.875rem;
  font-weight: 500;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.dark-mode .confirm-value {
  color: #f8fafc;
}

.confirm-value.highlight {
  font-size: 1.25rem;
  font-weight: 700;
  color: #667eea;
}

.dark-mode .confirm-value.highlight {
  color: #a78bfa;
}

.mini-icon {
  width: 24px;
  height: 24px;
  border-radius: 4px;
}

.confirm-divider {
  height: 1px;
  background: #e5e7eb;
  margin: 0.5rem 0;
}

.dark-mode .confirm-divider {
  background: rgba(80, 80, 100, 0.3);
}

.confirm-row.total .confirm-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #667eea;
}

.dark-mode .confirm-row.total .confirm-value {
  color: #a78bfa;
}

.security-notice {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 1rem;
  background: rgba(16, 185, 129, 0.1);
  border-radius: 8px;
  font-size: 0.875rem;
  color: #10b981;
}

.security-notice svg {
  width: 20px;
  height: 20px;
}

.processing {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.spinner {
  width: 20px;
  height: 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.result-section {
  text-align: center;
  padding: 2rem 0;
}

.result-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 1.5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-section.success .result-icon {
  background: rgba(16, 185, 129, 0.1);
}

.result-section.failed .result-icon {
  background: rgba(239, 68, 68, 0.1);
}

.result-icon svg {
  width: 48px;
  height: 48px;
}

.result-section.success .result-icon svg {
  color: #10b981;
}

.result-section.failed .result-icon svg {
  color: #ef4444;
}

.result-title {
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.result-section.success .result-title {
  color: #10b981;
}

.result-section.failed .result-title {
  color: #ef4444;
}

.result-desc {
  font-size: 1rem;
  color: #6b7280;
  margin-bottom: 2rem;
}

.dark-mode .result-desc {
  color: #94a3b8;
}

.result-details {
  background: #f9fafb;
  border-radius: 12px;
  padding: 1rem;
  margin-bottom: 2rem;
}

.dark-mode .result-details {
  background: rgba(40, 40, 60, 0.6);
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 0.5rem 0;
  font-size: 0.875rem;
}

.detail-row span:first-child {
  color: #6b7280;
}

.dark-mode .detail-row span:first-child {
  color: #94a3b8;
}

.detail-row span:last-child {
  color: #1f2937;
  font-weight: 500;
}

.dark-mode .detail-row span:last-child {
  color: #f8fafc;
}

.result-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.primary-btn {
  padding: 0.875rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  min-width: 120px;
  transition: all 0.3s;
}

.primary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.secondary-btn {
  padding: 0.875rem 2rem;
  background: white;
  color: #374151;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  min-width: 120px;
  transition: all 0.3s;
}

.dark-mode .secondary-btn {
  background: rgba(40, 40, 60, 0.6);
  border-color: rgba(80, 80, 100, 0.3);
  color: #f8fafc;
}

.secondary-btn:hover {
  background: #f3f4f6;
}

.dark-mode .secondary-btn:hover {
  background: rgba(50, 50, 70, 0.8);
}

.fade-enter-active, .fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

@media (max-width: 640px) {
  .payment-header {
    flex-wrap: wrap;
  }
  
  .amount-display {
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    margin-top: 0.5rem;
  }
  
  .progress-bar {
    padding: 0.75rem;
    overflow-x: auto;
  }
  
  .step-label {
    font-size: 0.625rem;
  }
  
  .progress-line {
    width: 20px;
  }
  
  .payment-content {
    padding: 1.5rem;
  }
  
  .credit-card {
    height: 160px;
    padding: 1rem;
  }
  
  .card-number {
    font-size: 1rem;
  }
  
  .form-row {
    flex-direction: column;
  }
}
</style>
