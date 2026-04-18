<template>
  <div class="profile-page" :class="{ 'dark-mode': isDark }">
    <!-- 导航栏 -->
    <UserNavbar />

    <!-- 主内容区 -->
    <main class="main-content">
      <div class="container">
        <!-- 用户头部信息 -->
        <div class="profile-header">
          <div class="avatar-section">
            <div class="avatar">
              {{ userInitial }}
            </div>
            <div class="avatar-badge">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"/>
                <path d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
              </svg>
            </div>
          </div>
          <div class="user-info">
            <h1 class="user-name">{{ userInfo.username }}</h1>
            <p class="user-email">{{ userInfo.email || '未设置邮箱' }}</p>
          </div>
          <div class="user-stats">
            
          </div>
        </div>

        <!-- 余额卡片 -->
        <div class="balance-card">
          <div class="balance-info">
            <div class="balance-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="1" y="4" width="22" height="16" rx="2" ry="2"/>
                <line x1="1" y1="10" x2="23" y2="10"/>
              </svg>
              <span>账户余额</span>
            </div>
            <div class="balance-amount">¥{{ userInfo.balance || '0.00' }}</div>
          </div>
          <button @click="showRechargeDialog = true" class="recharge-btn">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 5v14M5 12h14"/>
            </svg>
            <span>充值</span>
          </button>
        </div>

        <!-- 账户信息 -->
        <div class="info-section">
          <div class="section-header">
            <h2 class="section-title">账户信息</h2>
          </div>

          <div class="info-grid">
            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </div>
              <div class="info-content">
                <div class="info-label">用户名</div>
                <div class="info-value">{{ userInfo.username }}</div>
              </div>
            </div>

            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/>
                </svg>
              </div>
              <div class="info-content">
                <div class="info-label">邮箱</div>
                <div class="info-value">{{ userInfo.email || '未设置' }}</div>
              </div>
            </div>

            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z"/>
                </svg>
              </div>
              <div class="info-content">
                <div class="info-label">手机</div>
                <div class="info-value">{{ userInfo.phone || '未设置' }}</div>
              </div>
            </div>

            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                  <line x1="16" y1="2" x2="16" y2="6"/>
                  <line x1="8" y1="2" x2="8" y2="6"/>
                  <line x1="3" y1="10" x2="21" y2="10"/>
                </svg>
              </div>
              <div class="info-content">
                <div class="info-label">注册时间</div>
                <div class="info-value">{{ formatCreateDate(userInfo.createTime) }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="actions-section">
          <div class="section-header">
            <h2 class="section-title">快捷操作</h2>
          </div>

          <div class="actions-grid">
            <router-link to="/my-seat" class="action-card">
              <div class="action-icon action-icon-purple">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="3" width="18" height="18" rx="2"/>
                  <circle cx="8.5" cy="8.5" r="1.5"/>
                  <path d="M21 15l-5-5M5 10l5 5"/>
                </svg>
              </div>
              <div class="action-content">
                <h3 class="action-title">我的座位</h3>
                <p class="action-desc">查看当前预约</p>
              </div>
              <div class="action-arrow">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 18l6-6-6-6"/>
                </svg>
              </div>
            </router-link>

            <router-link to="/notifications" class="action-card">
              <div class="action-icon action-icon-orange">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"/>
                </svg>
              </div>
              <div class="action-content">
                <h3 class="action-title">消息通知</h3>
                <p class="action-desc">查看系统消息</p>
              </div>
              <div class="action-arrow">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 18l6-6-6-6"/>
                </svg>
              </div>
            </router-link>

            <button @click="showPasswordDialog = true" class="action-card">
              <div class="action-icon action-icon-blue">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0110 0v4"/>
                </svg>
              </div>
              <div class="action-content">
                <h3 class="action-title">修改密码</h3>
                <p class="action-desc">更新账户密码</p>
              </div>
              <div class="action-arrow">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 18l6-6-6-6"/>
                </svg>
              </div>
            </button>

            <router-link to="/seats" class="action-card">
              <div class="action-icon action-icon-green">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2L2 7l10 5 10-5-10 5z"/>
                  <path d="M2 17l10 5 10-5"/>
                  <path d="M2 12l10 5 10-5"/>
                </svg>
              </div>
              <div class="action-content">
                <h3 class="action-title">预约座位</h3>
                <p class="action-desc">快速预约新座位</p>
              </div>
              <div class="action-arrow">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 18l6-6-6-6"/>
                </svg>
              </div>
            </router-link>
          </div>
        </div>
      </div>
    </main>

    <!-- 充值对话框 -->
    <el-dialog v-model="showRechargeDialog" title="账户充值" width="90%" style="max-width: 420px;">
      <div class="dialog-content">
        <div class="amount-grid">
          <button
            v-for="amount in [50, 100, 200]"
            :key="amount"
            @click="rechargeAmount = amount"
            :class="['amount-btn', { active: rechargeAmount === amount }]"
          >
            <span class="amount-value">¥{{ amount }}</span>
          </button>
        </div>
        <div class="custom-amount">
          <label class="custom-label">自定义金额</label>
          <input
            v-model.number="rechargeAmount"
            type="number"
            class="custom-input"
            placeholder="请输入金额"
            min="1"
          />
        </div>
      </div>
      <template #footer>
        <button
          @click="handleRecharge"
          :disabled="!rechargeAmount || rechargeAmount <= 0"
          class="dialog-confirm-btn"
        >
          充值 ¥{{ rechargeAmount || 0 }}
        </button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="90%" style="max-width: 420px;">
      <div class="dialog-content">
        <div class="form-group">
          <label class="form-label">当前密码</label>
          <input
            v-model="passwordForm.oldPassword"
            type="password"
            class="form-input"
            placeholder="请输入当前密码"
          />
        </div>
        <div class="form-group">
          <label class="form-label">新密码</label>
          <input
            v-model="passwordForm.newPassword"
            type="password"
            class="form-input"
            placeholder="请输入新密码（至少8位,包含大小写字母以及特殊符号）"
          />
        </div>
        <div class="form-group">
          <label class="form-label">确认新密码</label>
          <input
            v-model="passwordForm.confirmPassword"
            type="password"
            class="form-input"
            placeholder="请再次输入新密码"
          />
        </div>
      </div>
      <template #footer>
        <button
          @click="handleChangePassword"
          :disabled="!passwordForm.oldPassword || !passwordForm.newPassword || passwordForm.newPassword !== passwordForm.confirmPassword"
          class="dialog-confirm-btn"
        >
          确认修改
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user.js'
import { userApi } from '../../api/user.js'
import { ElMessage } from 'element-plus'
import UserNavbar from '../../components/UserNavbar.vue'
import { useTheme } from '../../composables/useTheme.js'

const router = useRouter()
const userStore = useUserStore()
const { isDark } = useTheme()

const userInfo = ref({
  username: '',
  email: '',
  phone: '',
  balance: 0,
  createTime: ''
})

const stats = ref({
  totalReservations: 0,
  totalHours: 0,
  totalSpent: 0
})

const showRechargeDialog = ref(false)
const showPasswordDialog = ref(false)
const rechargeAmount = ref(100)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const userInitial = computed(() => {
  return userInfo.value.username?.charAt(0).toUpperCase() || 'U'
})

const formatCreateDate = (dateStr) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long' })
}

const loadUserInfo = async () => {
  if (!userStore.isLoggedIn || !userStore.currentUserId) {
    router.push('/login')
    return
  }

  try {
    console.log('=== 加载用户信息 ===')
    console.log('1. 用户ID:', userStore.currentUserId)

    const response = await userApi.getUserById(userStore.currentUserId)

    console.log('2. API响应:', response)

    if (response.success && response.data) {
      userInfo.value = {
        username: response.data.username || '',
        email: response.data.email || '',
        phone: response.data.phone || '',
        balance: response.data.balance || 0,
        createTime: response.data.createTime || ''
      }
      console.log('3. 用户信息已更新:', userInfo.value)
    } else {
      console.error('获取用户信息失败:', response.message)
      ElMessage.error(response.message || '获取用户信息失败')
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    console.error('错误详情:', error.response?.data)
    ElMessage.error('加载用户信息失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleRecharge = () => {
  if (!rechargeAmount.value || rechargeAmount.value <= 0) {
    ElMessage.warning('请输入有效金额')
    return
  }

  showRechargeDialog.value = false
  router.push({
    path: '/payment',
    query: { amount: rechargeAmount.value }
  })
}

const handleChangePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次密码输入不一致')
    return
  }

  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('密码至少需要6位字符')
    return
  }

  if (!passwordForm.oldPassword) {
    ElMessage.warning('请输入旧密码')
    return
  }

  try {
    console.log('=== 修改密码 ===')
    console.log('1. 用户ID:', userStore.currentUserId)
    console.log('2. currentUser:', userStore.currentUser)
    console.log('3. Token:', localStorage.getItem('user-token')?.substring(0, 30) + '...')

    const response = await userApi.changePassword(userStore.currentUserId, passwordForm.oldPassword, passwordForm.newPassword)

    console.log('3. API响应:', response)

    if (response.success) {
      ElMessage.success('密码修改成功！请重新登录')
      showPasswordDialog.value = false

      // 清空表单
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''

      // 可以选择自动退出登录
      // handleLogout()
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    console.error('错误响应:', error.response?.data)
    ElMessage.error('修改密码失败: ' + (error.response?.data?.message || error.message))
  }
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(() => {
  userStore.initUserState()
  loadUserInfo()
})
</script>

<style scoped>
/* === 基础布局 === */
.profile-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* === 主内容区 === */
.main-content {
  padding: 3rem 0;
}

.container {
  max-width: 1024px;
  margin: 0 auto;
  padding: 0 2rem;
}

/* === 用户头部信息 === */
.profile-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 2.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 2rem;
}

.avatar-section {
  position: relative;
}

.avatar {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  font-weight: 800;
  color: white;
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.avatar-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 32px;
  height: 32px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.avatar-badge svg {
  width: 16px;
  height: 16px;
  color: #10b981;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 2rem;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 0.5rem;
}

.user-email {
  color: #64748b;
  font-size: 1rem;
}

.user-stats {
  display: flex;
  gap: 2rem;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 800;
  color: #667eea;
  margin-bottom: 0.25rem;
}

.stat-label {
  font-size: 0.75rem;
  color: #94a3b8;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

/* === 余额卡片 === */
.balance-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 1.5rem 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.balance-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.balance-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  font-weight: 600;
  color: #64748b;
}

.balance-label svg {
  width: 20px;
  height: 20px;
  color: #667eea;
}

.balance-amount {
  font-size: 2rem;
  font-weight: 800;
  color: #10b981;
}

.recharge-btn {
  padding: 0.875rem 1.75rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: all 0.3s ease;
  box-shadow: 0 4px 14px rgba(102, 126, 234, 0.4);
}

.recharge-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.5);
}

.recharge-btn svg {
  width: 18px;
  height: 18px;
}

/* === 信息区块 === */
.info-section,
.actions-section {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.section-header {
  margin-bottom: 1.5rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1e293b;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1rem;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 12px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.info-card:hover {
  background: white;
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.info-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.info-content {
  flex: 1;
}

.info-label {
  font-size: 0.75rem;
  color: #94a3b8;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-bottom: 0.25rem;
}

.info-value {
  font-size: 1rem;
  font-weight: 600;
  color: #1e293b;
}

/* === 快捷操作 === */
.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1rem;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
  background: #f8fafc;
  border-radius: 16px;
  border: 2px solid transparent;
  cursor: pointer;
  text-decoration: none;
  transition: all 0.3s ease;
}

.action-card:hover {
  background: white;
  border-color: #667eea;
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.2);
}

.action-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.action-icon svg {
  width: 28px;
  height: 28px;
  color: white;
}

.action-icon-purple {
  background: linear-gradient(135deg, #a855f7 0%, #7c3aed 100%);
}

.action-icon-orange {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.action-icon-blue {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.action-icon-green {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.action-content {
  flex: 1;
}

.action-title {
  font-size: 1rem;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 0.25rem;
}

.action-desc {
  font-size: 0.875rem;
  color: #64748b;
}

.action-arrow {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  transition: all 0.3s ease;
}

.action-card:hover .action-arrow {
  color: #667eea;
  transform: translateX(4px);
}

.action-arrow svg {
  width: 20px;
  height: 20px;
}

/* === 对话框样式 === */
.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.amount-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.amount-btn {
  padding: 1.25rem;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.amount-btn:hover {
  border-color: #667eea;
  background: white;
}

.amount-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 14px rgba(102, 126, 234, 0.4);
}

.amount-value {
  font-size: 1.25rem;
  font-weight: 700;
}

.custom-amount {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.custom-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #64748b;
}

.custom-input {
  padding: 0.875rem 1rem;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.custom-input:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #64748b;
}

.form-input {
  padding: 0.875rem 1rem;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.dialog-confirm-btn {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.dialog-confirm-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 14px rgba(102, 126, 234, 0.4);
}

.dialog-confirm-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* === 响应式 === */
@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    text-align: center;
    padding: 2rem;
  }

  .user-stats {
    justify-content: center;
  }

  .balance-card {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .container {
    padding: 0 1rem;
  }

  .user-name {
    font-size: 1.5rem;
  }

  .balance-amount {
    font-size: 1.5rem;
  }

  .amount-grid {
    grid-template-columns: 1fr;
  }
}

/* === 暗色模式 === */
.profile-page.dark-mode {
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%);
}

.profile-page.dark-mode::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(circle at 20% 50%, rgba(102, 126, 234, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(168, 85, 247, 0.06) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.profile-page.dark-mode .main-content {
  position: relative;
  z-index: 1;
}

.profile-page.dark-mode .profile-header {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.profile-page.dark-mode .user-name {
  color: #f1f5f9;
}

.profile-page.dark-mode .user-email {
  color: rgba(255, 255, 255, 0.6);
}

.profile-page.dark-mode .avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.25);
}

.profile-page.dark-mode .avatar-badge {
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.profile-page.dark-mode .avatar-badge svg {
  color: #10b981;
}

.profile-page.dark-mode .balance-card {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.profile-page.dark-mode .balance-label {
  color: rgba(255, 255, 255, 0.7);
}

.profile-page.dark-mode .balance-label svg {
  color: #a78bfa;
}

.profile-page.dark-mode .balance-amount {
  color: #10b981;
}

.profile-page.dark-mode .recharge-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.25);
}

.profile-page.dark-mode .recharge-btn:hover {
  box-shadow: 0 6px 24px rgba(102, 126, 234, 0.35);
  transform: translateY(-2px);
}

.profile-page.dark-mode .info-section,
.profile-page.dark-mode .actions-section {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.profile-page.dark-mode .section-title {
  color: #f1f5f9;
}

.profile-page.dark-mode .info-card {
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.profile-page.dark-mode .info-card:hover {
  background: rgba(30, 41, 59, 0.6);
  border-color: rgba(102, 126, 234, 0.2);
}

.profile-page.dark-mode .info-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.profile-page.dark-mode .info-label {
  color: rgba(255, 255, 255, 0.6);
}

.profile-page.dark-mode .info-value {
  color: rgba(255, 255, 255, 0.9);
}

.profile-page.dark-mode .action-card {
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.profile-page.dark-mode .action-card:hover {
  background: rgba(30, 41, 59, 0.6);
  border-color: rgba(102, 126, 234, 0.2);
}

.profile-page.dark-mode .action-title {
  color: #f1f5f9;
}

.profile-page.dark-mode .action-desc {
  color: rgba(255, 255, 255, 0.6);
}

.profile-page.dark-mode .action-arrow {
  color: rgba(255, 255, 255, 0.4);
}

.profile-page.dark-mode .action-card:hover .action-arrow {
  color: #a78bfa;
}

.profile-page.dark-mode .amount-btn {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.profile-page.dark-mode .amount-btn:hover {
  background: rgba(30, 41, 59, 0.8);
  border-color: rgba(102, 126, 234, 0.25);
}

.profile-page.dark-mode .amount-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.25);
}

.profile-page.dark-mode .custom-label,
.profile-page.dark-mode .form-label {
  color: rgba(255, 255, 255, 0.8);
}

.profile-page.dark-mode .custom-input,
.profile-page.dark-mode .form-input {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.9);
}

.profile-page.dark-mode .custom-input:focus,
.profile-page.dark-mode .form-input:focus {
  background: rgba(30, 41, 59, 0.8);
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

.profile-page.dark-mode .dialog-confirm-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.25);
}

.profile-page.dark-mode .dialog-confirm-btn:hover:not(:disabled) {
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.35);
  transform: translateY(-2px);
}

/* Dialog 暗色模式 */
.profile-page.dark-mode :deep(.el-dialog) {
  background: rgba(30, 41, 59, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.profile-page.dark-mode :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.profile-page.dark-mode :deep(.el-dialog__title) {
  color: #f1f5f9;
}

.profile-page.dark-mode :deep(.el-dialog__body) {
  color: rgba(255, 255, 255, 0.85);
}

.profile-page.dark-mode :deep(.el-dialog__footer) {
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

/* 响应式暗色模式 */
@media (max-width: 768px) {
  .profile-page.dark-mode .profile-header {
    flex-direction: column;
    text-align: center;
  }

  .profile-page.dark-mode .user-stats {
    justify-content: center;
  }

  .profile-page.dark-mode .balance-card {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .profile-page.dark-mode .info-grid {
    grid-template-columns: 1fr;
  }

  .profile-page.dark-mode .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
