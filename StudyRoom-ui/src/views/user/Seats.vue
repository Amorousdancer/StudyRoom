<template>
  <div class="seats-page" :class="{ 'dark-mode': isDark, 'has-confirm-bar': selectedSeat }">
    <!-- 导航栏 -->
    <UserNavbar />

    <!-- 主内容区 -->
    <main class="main-content">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <h1 class="page-title">选择座位</h1>
          <p class="page-subtitle">选择一个舒适的学习座位开始你的学习之旅</p>
        </div>

        <!-- 区域筛选 -->
        <div class="area-filter">
          <div class="filter-label">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 4a1 1 0 011-1h16a1 1 0 011 1v2.586a1 1 0 01-.293.707l-6.414 6.414a1 1 0 00-.293.707V17l-4 4v-6.586a1 1 0 00-.293-.707L3.293 7.293A1 1 0 013 6.586V4z"/>
            </svg>
            <span>筛选区域</span>
          </div>
          <div class="area-buttons">
            <button
              @click="selectedArea = ''"
              :class="['area-btn', { active: !selectedArea }]"
            >
              全部区域
            </button>
            <button
              v-for="area in areas"
              :key="area"
              @click="selectedArea = area"
              :class="['area-btn', { active: selectedArea === area }]"
            >
              {{ area }}
            </button>
          </div>
        </div>

        <!-- 座位状态图例 -->
        <div class="seat-legend">
          <div class="legend-item">
            <span class="legend-dot legend-dot-available"></span>
            <span class="legend-text">空闲 ({{ availableCount }})</span>
          </div>
          <div class="legend-item">
            <span class="legend-dot legend-dot-reserved"></span>
            <span class="legend-text">已预约 ({{ reservedCount }})</span>
          </div>
          <div class="legend-item">
            <span class="legend-dot legend-dot-occupied"></span>
            <span class="legend-text">使用中 ({{ occupiedCount }})</span>
          </div>
        </div>

        <!-- 座位网格 -->
        <div class="seats-grid">
          <div
            v-for="seat in filteredSeats"
            :key="seat.id"
            @click="handleSeatClick(seat)"
            :class="[
              'seat-card',
              `seat-status-${seat.status}`,
              { selected: selectedSeat?.id === seat.id }
            ]"
          >
            <div class="seat-number">{{ seat.seatNumber }}</div>
            <div class="seat-info">
              <div class="seat-area">{{ seat.area || '主区域' }}</div>
              <div class="seat-status-text">
                <span v-if="seat.status === 0">空闲</span>
                <span v-else-if="seat.status === 1">已预约</span>
                <span v-else>使用中</span>
              </div>
            </div>
            <div v-if="seat.status === 0 && selectedSeat?.id === seat.id" class="seat-check">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 6L9 17l-5-5"/>
              </svg>
            </div>
            <div v-if="seat.status !== 0" class="seat-lock">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
            </div>
          </div>
        </div>

        <!-- 预约确认卡片 -->
        <div v-if="selectedSeat" class="confirm-bar">
          <div class="confirm-bar-inner">
            <div class="confirm-bar-left">
              <div class="confirm-bar-seat">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><path d="M21 15l-5-5M5 10l5 5"/></svg>
                <span>座位 {{ selectedSeat.seatNumber }}</span>
              </div>
              <div class="confirm-bar-packages">
                <div
                  v-for="pkg in packages"
                  :key="pkg.id"
                  @click="selectedPackage = pkg"
                  :class="['package-pill', { selected: selectedPackage?.id === pkg.id, insufficient: userStore.isLoggedIn && Number(userBalance) < Number(pkg.price) }]"
                >
                  <span class="package-pill-name">{{ pkg.name }}</span>
                  <span class="package-pill-price">¥{{ pkg.price }}</span>
                  <span class="package-pill-unit">({{ (Number(pkg.price) / Number(pkg.durationMinutes) * 60).toFixed(1) }}元/时)</span>
                  <span v-if="pkg.id === recommendedPackageId && selectedPackage?.id !== pkg.id" class="package-pill-badge">推荐</span>
                  <span v-if="selectedPackage?.id === pkg.id" class="package-pill-check">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 6L9 17l-5-5"/></svg>
                  </span>
                </div>
              </div>
            </div>
            <div class="confirm-bar-right">
              <div v-if="userStore.isLoggedIn" :class="['balance-info', { 'balance-low': Number(userBalance) < (selectedPackage ? Number(selectedPackage.price) : 0) }]">
                <span class="balance-label">余额</span>
                <span class="balance-value">¥{{ Number(userBalance).toFixed(2) }}</span>
              </div>
              <button
                @click="confirmReservation"
                :disabled="!selectedPackage || loading || (userStore.isLoggedIn && !isBalanceEnough)"
                class="confirm-btn"
              >
                <span v-if="loading" class="loading-spinner"></span>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M5 13l4 4L19 7"/>
                </svg>
                <span v-if="!userStore.isLoggedIn">登录后预约</span>
                <span v-else-if="selectedPackage && !isBalanceEnough">余额不足</span>
                <span v-else>{{ loading ? '处理中...' : '确认预约 ¥' + (selectedPackage ? selectedPackage.price : '') }}</span>
              </button>
              <button class="confirm-bar-close" @click="selectedSeat = null; selectedPackage = null">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
              </button>
            </div>
          </div>
        </div>

        <!-- 未选择状态 -->
        <div v-if="!selectedSeat" class="empty-state">
          <div class="empty-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <path d="M21 15l-5-5M5 10l5 5"/>
            </svg>
          </div>
          <h3>选择一个座位</h3>
          <p>点击上方空闲座位卡片进行选择</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user.js'
import { useTheme } from '../../composables/useTheme.js'
import { seatApi } from '../../api/seat.js'
import { reservationApi } from '../../api/reservation.js'
import { orderApi } from '../../api/order.js'
import { packageApi } from '../../api/package.js'
import { ElMessage } from 'element-plus'
import UserNavbar from '../../components/UserNavbar.vue'

const router = useRouter()
const userStore = useUserStore()
const { isDark } = useTheme()

const loading = ref(false)
const seats = ref([])
const packages = ref([])
const selectedSeat = ref(null)
const selectedPackage = ref(null)
const selectedArea = ref('')

// 用户余额
const userBalance = computed(() => userStore.currentUser?.balance ?? 0)
const isBalanceEnough = computed(() => {
  if (!selectedPackage.value) return true
  return Number(userBalance.value) >= Number(selectedPackage.value.price)
})

// 套餐性价比 — 每分钟单价最低的标记为推荐
const recommendedPackageId = computed(() => {
  if (packages.value.length === 0) return null
  let best = packages.value[0]
  for (const pkg of packages.value) {
    if (Number(pkg.price) / Number(pkg.durationMinutes) < Number(best.price) / Number(best.durationMinutes)) {
      best = pkg
    }
  }
  return best.id
})

const areas = computed(() => {
  const uniqueAreas = [...new Set(seats.value.map(s => s.area).filter(Boolean))]
  return uniqueAreas
})

const filteredSeats = computed(() => {
  const list = selectedArea.value
    ? seats.value.filter(s => s.area === selectedArea.value)
    : seats.value
  // 过滤掉禁用座位
  return list.filter(s => s.isEnabled !== 0 && s.isEnabled !== false)
})

const availableCount = computed(() => seats.value.filter(s => s.status === 0).length)
const reservedCount = computed(() => seats.value.filter(s => s.status === 1).length)
const occupiedCount = computed(() => seats.value.filter(s => s.status === 2).length)

const loadSeats = async () => {
  try {
    const response = await seatApi.getSeats()
    if (response.success) {
      seats.value = response.data || []
    } else {
      console.error('加载座位失败:', response.message)
    }
  } catch (error) {
    console.error('加载座位失败:', error)
    ElMessage.error('加载座位数据失败，请检查网络连接')
  }
}

const loadPackages = async () => {
  try {
    // 从后端API获取真实的套餐数据
    const response = await packageApi.getEnabledPackages()
    if (response.success && response.data) {
      packages.value = response.data.map(pkg => ({
        id: pkg.id,
        name: pkg.name,
        durationMinutes: pkg.durationMinutes,
        price: pkg.price
      }))
      console.log('✅ 加载套餐成功:', packages.value)
    } else {
      throw new Error('获取套餐失败')
    }
  } catch (error) {
    console.error('❌ 加载套餐失败:', error)
    ElMessage.error('加载套餐信息失败，请刷新页面重试')
    // 降级方案：使用基础套餐数据
    packages.value = [
      { id: 1, name: '1小时套餐', durationMinutes: 60, price: 10 },
      { id: 2, name: '2小时套餐', durationMinutes: 120, price: 18 },
      { id: 3, name: '3小时套餐', durationMinutes: 180, price: 25 },
      { id: 4, name: '半天套餐', durationMinutes: 240, price: 30 }
    ]
  }
}

const handleSeatClick = (seat) => {
  if (seat.status === 0) {
    selectedSeat.value = seat
    selectedPackage.value = null
  } else {
    ElMessage.warning('该座位不可用')
  }
}

const confirmReservation = async () => {
  if (!selectedSeat.value || !selectedPackage.value) {
    ElMessage.warning('请选择座位和套餐')
    return
  }

  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    loading.value = true
    console.log('=== 预约座位诊断 ===')
    console.log('1. 用户ID:', userStore.currentUserId)
    console.log('2. 座位ID:', selectedSeat.value.id)
    console.log('3. 套餐ID:', selectedPackage.value.id)

    const requestData = {
      userId: Number(userStore.currentUserId),
      seatId: Number(selectedSeat.value.id),
      packageId: Number(selectedPackage.value.id)
      // 不传 reservationTime，让后端使用当前时间
    }

    console.log('4. 发送请求数据:', requestData)

    const response = await reservationApi.reserveSeat(requestData)

    console.log('5. API响应:', response)

    if (response.success) {
      ElMessage.success('预约成功！')
      router.push('/my-seat')
    } else {
      ElMessage.error(response.message || '预约失败')
    }
  } catch (error) {
    console.error('=== 预约失败 ===')
    console.error('错误对象:', error)
    console.error('错误响应:', error.response)

    const errorMsg = error.response?.data?.message || error.message || '预约失败，请稍后重试'

    // 提供更友好的错误提示
    if (errorMsg.includes('座位已被预约') || errorMsg.includes('座位使用中')) {
      ElMessage.error('该座位已被占用，请选择其他座位')
    } else if (errorMsg.includes('用户已有正在使用的订单')) {
      ElMessage.error('您已有正在使用的订单，请先结束当前订单')
    } else if (errorMsg.includes('余额不足')) {
      ElMessage.error('余额不足，请先充值')
    } else if (errorMsg.includes('用户不存在')) {
      ElMessage.error('用户信息异常，请重新登录')
      router.push('/login')
    } else {
      ElMessage.error('预约失败: ' + errorMsg)
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadSeats()
  loadPackages()
})
</script>

<style scoped>
/* === 基础布局 === */
.seats-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* === 主内容区 === */
.main-content {
  padding: 3rem 0;
  min-height: calc(100vh - 73px);
}

.container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 2rem;
}

/* === 页面标题 === */
.page-header {
  text-align: center;
  margin-bottom: 3rem;
  color: white;
}

.page-title {
  font-size: clamp(2rem, 5vw, 3rem);
  font-weight: 800;
  margin-bottom: 1rem;
}

.page-subtitle {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.9);
}

/* === 区域筛选 === */
.area-filter {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.filter-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  font-weight: 600;
  color: #1e293b;
}

.filter-label svg {
  width: 20px;
  height: 20px;
  color: #667eea;
}

.area-buttons {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.area-btn {
  padding: 0.75rem 1.5rem;
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
}

.area-btn:hover {
  border-color: #667eea;
  color: #667eea;
  transform: translateY(-2px);
}

.area-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 14px rgba(102, 126, 234, 0.4);
}

/* === 座位状态图例 === */
.seat-legend {
  display: flex;
  gap: 2rem;
  justify-content: center;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: white;
  font-size: 0.875rem;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot-available {
  background: #10b981;
  box-shadow: 0 0 10px rgba(16, 185, 129, 0.5);
}

.legend-dot-reserved {
  background: #f59e0b;
  box-shadow: 0 0 10px rgba(245, 158, 11, 0.5);
}

.legend-dot-occupied {
  background: #ef4444;
  box-shadow: 0 0 10px rgba(239, 68, 68, 0.5);
}

/* === 座位网格 === */
.seats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
  margin-bottom: 3rem;
}

.seat-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  border: 3px solid transparent;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.1);
}

.seat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.seat-status-0 {
  border-color: #10b981;
}

.seat-status-1 {
  border-color: #f59e0b;
  opacity: 0.7;
}

.seat-status-2 {
  border-color: #ef4444;
  opacity: 0.7;
}

.seat-card.selected {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  transform: scale(1.02);
  box-shadow: 0 12px 28px rgba(102, 126, 234, 0.4);
}

.seat-number {
  font-size: 2rem;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 0.5rem;
}

.seat-card.selected .seat-number {
  color: white;
}

.seat-info {
  margin-bottom: 1rem;
}

.seat-area {
  font-size: 0.875rem;
  font-weight: 600;
  color: #667eea;
  margin-bottom: 0.25rem;
}

.seat-card.selected .seat-area {
  color: rgba(255, 255, 255, 0.9);
}

.seat-status-text {
  font-size: 0.75rem;
  color: #64748b;
  font-weight: 500;
}

.seat-card.selected .seat-status-text {
  color: rgba(255, 255, 255, 0.8);
}

.seat-check {
  position: absolute;
  top: 1rem;
  right: 1rem;
  width: 24px;
  height: 24px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.seat-check svg {
  width: 16px;
  height: 16px;
}

.seat-lock {
  position: absolute;
  top: 1rem;
  right: 1rem;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

.seat-lock svg {
  width: 18px;
  height: 18px;
}

/* === 底部悬浮确认栏 === */
.confirm-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-top: 1px solid #e2e8f0;
  box-shadow: 0 -8px 30px rgba(0, 0, 0, 0.12);
  animation: slideUpBar 0.3s ease-out;
}

.confirm-bar-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 1rem 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1.5rem;
}

.confirm-bar-left {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  flex: 1;
  min-width: 0;
}

.confirm-bar-seat {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 700;
  color: #1e293b;
  white-space: nowrap;
}

.confirm-bar-seat svg {
  width: 22px;
  height: 22px;
  color: #667eea;
}

.confirm-bar-packages {
  display: flex;
  gap: 0.5rem;
  overflow-x: auto;
  flex: 1;
  padding: 4px 0;
}

.package-pill {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  padding: 0.5rem 1rem;
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  position: relative;
  flex-shrink: 0;
}

.package-pill:hover {
  border-color: #667eea;
  background: #f8f9ff;
}

.package-pill.selected {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 14px rgba(102, 126, 234, 0.3);
}

.package-pill.insufficient {
  opacity: 0.5;
}

.package-pill.insufficient:hover {
  border-color: #fca5a5;
  background: #fef2f2;
}

.package-pill-name {
  font-weight: 600;
  font-size: 0.875rem;
}

.package-pill-price {
  font-weight: 800;
  font-size: 0.875rem;
}

.package-pill-unit {
  font-size: 0.7rem;
  opacity: 0.7;
}

.package-pill-badge {
  font-size: 0.65rem;
  font-weight: 700;
  background: #f59e0b;
  color: white;
  padding: 1px 6px;
  border-radius: 6px;
  line-height: 1.4;
}

.package-pill-check {
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.package-pill-check svg {
  width: 14px;
  height: 14px;
  color: white;
}

.confirm-bar-right {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-shrink: 0;
}

.balance-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.balance-label {
  font-size: 0.7rem;
  color: #94a3b8;
  font-weight: 500;
}

.balance-value {
  font-size: 1.125rem;
  font-weight: 800;
  color: #1e293b;
}

.balance-info.balance-low .balance-value {
  color: #ef4444;
}

.confirm-btn {
  padding: 0.875rem 2rem;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: all 0.3s ease;
  box-shadow: 0 4px 14px rgba(16, 185, 129, 0.4);
  white-space: nowrap;
}

.confirm-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.5);
}

.confirm-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.confirm-btn svg {
  width: 20px;
  height: 20px;
}

.confirm-bar-close {
  width: 36px;
  height: 36px;
  border: none;
  background: #f1f5f9;
  border-radius: 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #64748b;
  transition: all 0.2s ease;
}

.confirm-bar-close:hover {
  background: #e2e8f0;
  color: #1e293b;
}

.confirm-bar-close svg {
  width: 18px;
  height: 18px;
}

/* 给页面底部留出空间 */
.seats-page.has-confirm-bar {
  padding-bottom: 100px;
}

@keyframes slideUpBar {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.loading-spinner {
  width: 24px;
  height: 24px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* === 空状态 === */
.empty-state {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 4rem 2rem;
  text-align: center;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 1.5rem;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-icon svg {
  width: 40px;
  height: 40px;
  color: #667eea;
}

.empty-state h3 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 0.5rem;
}

.empty-state p {
  color: #64748b;
  font-size: 1rem;
}

/* === 动画 === */
@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* === 响应式 === */
@media (max-width: 768px) {
  .main-content {
    padding: 2rem 0;
  }

  .container {
    padding: 0 1rem;
  }

  .area-buttons {
    flex-direction: column;
  }

  .area-btn {
    width: 100%;
  }

  .seat-legend {
    flex-direction: column;
    gap: 0.75rem;
  }

  .seats-grid {
    grid-template-columns: 1fr;
  }

  .confirm-bar-inner {
    flex-direction: column;
    padding: 0.75rem 1rem;
    gap: 0.75rem;
  }

  .confirm-bar-left {
    flex-direction: column;
    gap: 0.75rem;
    width: 100%;
  }

  .confirm-bar-packages {
    width: 100%;
    overflow-x: auto;
  }

  .confirm-bar-right {
    width: 100%;
    justify-content: space-between;
  }

  .confirm-btn {
    flex: 1;
  }
}

/* === 暗色模式 === */
.seats-page.dark-mode {
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%);
  min-height: 100vh;
}

.seats-page.dark-mode::before {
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

.seats-page.dark-mode .page-header {
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.seats-page.dark-mode .page-title {
  color: #f1f5f9;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.seats-page.dark-mode .page-subtitle {
  color: rgba(255, 255, 255, 0.7);
}

.seats-page.dark-mode .area-filter {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 10px 30px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
}

.seats-page.dark-mode .filter-label {
  color: rgba(255, 255, 255, 0.85);
}

.seats-page.dark-mode .filter-label svg {
  color: #c7d2fe;
}

.seats-page.dark-mode .area-btn {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.seats-page.dark-mode .area-btn:hover {
  background: rgba(15, 23, 42, 0.8);
  border-color: rgba(102, 126, 234, 0.3);
}

.seats-page.dark-mode .area-btn.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(168, 85, 247, 0.3) 100%);
  border-color: rgba(102, 126, 234, 0.4);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.seats-page.dark-mode .seat-legend {
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.seats-page.dark-mode .seat-legend-item {
  color: rgba(255, 255, 255, 0.85);
}

.seats-page.dark-mode .seat-card {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
  transition: all 0.3s ease;
}

.seats-page.dark-mode .seat-card:hover {
  background: rgba(30, 41, 59, 0.85);
  transform: translateY(-4px);
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.08) inset;
}

.seats-page.dark-mode .seat-card.selected {
  border-color: rgba(102, 126, 234, 0.4);
  box-shadow:
    0 0 0 3px rgba(102, 126, 234, 0.2),
    0 8px 24px rgba(102, 126, 234, 0.3);
}

.seats-page.dark-mode .seat-number {
  color: #f1f5f9;
}

.seats-page.dark-mode .seat-area {
  color: rgba(255, 255, 255, 0.65);
}

.seats-page.dark-mode .seat-status-text {
  color: rgba(255, 255, 255, 0.75);
}

.seats-page.dark-mode .confirm-bar {
  background: rgba(15, 23, 42, 0.95);
  backdrop-filter: blur(20px);
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 -8px 30px rgba(0, 0, 0, 0.4);
}

.seats-page.dark-mode .confirm-bar-seat {
  color: #f1f5f9;
}

.seats-page.dark-mode .confirm-bar-seat svg {
  color: #c7d2fe;
}

.seats-page.dark-mode .package-pill {
  background: rgba(15, 23, 42, 0.6);
  border-color: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.85);
}

.seats-page.dark-mode .package-pill:hover {
  background: rgba(15, 23, 42, 0.8);
  border-color: rgba(102, 126, 234, 0.3);
}

.seats-page.dark-mode .package-pill.selected {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(168, 85, 247, 0.3) 100%);
  border-color: rgba(102, 126, 234, 0.4);
  color: white;
}

.seats-page.dark-mode .balance-label {
  color: rgba(255, 255, 255, 0.5);
}

.seats-page.dark-mode .balance-value {
  color: #f1f5f9;
}

.seats-page.dark-mode .balance-info.balance-low .balance-value {
  color: #fca5a5;
}

.seats-page.dark-mode .confirm-btn {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(168, 85, 247, 0.3) 100%);
  border: 1px solid rgba(102, 126, 234, 0.3);
  color: #c7d2fe;
}

.seats-page.dark-mode .confirm-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.4) 0%, rgba(168, 85, 247, 0.4) 100%);
  border-color: rgba(102, 126, 234, 0.5);
  transform: translateY(-2px);
}

.seats-page.dark-mode .confirm-btn:disabled {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.3);
  box-shadow: none;
}

.seats-page.dark-mode .confirm-bar-close {
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.6);
}

.seats-page.dark-mode .confirm-bar-close:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #f1f5f9;
}

</style>
