<template>
  <div class="my-seat-page" :class="{ 'dark-mode': isDark }">
    <!-- 导航栏 -->
    <UserNavbar />

    <!-- 主内容区 -->
    <main class="main-content">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <h1 class="page-title">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
            </svg>
            我的座位
          </h1>
          <p class="page-subtitle">查看和管理当前预约</p>
          <button @click="runSystemDiagnostic" class="diagnostic-btn">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
            </svg>
            系统诊断
          </button>
        </div>

        <!-- 有预约时的内容 -->
        <div v-if="currentReservation" class="reservation-content">
          <!-- 主卡片 -->
          <div class="main-card glass-effect">
            <div class="card-header">
              <div class="seat-info-large">
                <div class="seat-number-badge">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/>
                  </svg>
                  <span>座位 {{ currentReservation.seatNumber }}</span>
                </div>
                <div class="seat-area-badge">{{ currentReservation.area || '主区域' }}</div>
              </div>
              <div class="status-badge" :class="`status-${currentReservation.status}`">
                <svg v-if="currentReservation.status === 2" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M12 6v6l4 2"/>
                </svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/>
                </svg>
                {{ currentReservation.status === 2 ? '使用中' : '已预约' }}
              </div>
            </div>

            <div class="countdown-section" :class="`countdown-status-${currentReservation.status}`">
              <div class="countdown-label">
                {{ currentReservation.status === 1 ? '预约保留期' : '剩余使用时间' }}
              </div>
              <div class="countdown-value">{{ formatTime(remainingTime) }}</div>
              <div class="countdown-end">
                <template v-if="currentReservation.status === 1">
                  请在 {{ formatEndTime(currentReservation.reservationExpireTime) }} 前点击"开始使用"
                </template>
                <template v-else>
                  结束时间 {{ formatEndTime(currentReservation.endTime) }}
                </template>
              </div>
              <div v-if="currentReservation.status === 1" class="countdown-tip">
                ⚠️ 开始使用后才开始计算套餐时长
              </div>
            </div>

            <div class="info-grid">
              <div class="info-card">
                <div class="info-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                </div>
                <div class="info-content">
                  <div class="info-label">套餐类型</div>
                  <div class="info-value">{{ currentReservation.packageName || '标准套餐' }}</div>
                </div>
              </div>

              <div class="info-card">
                <div class="info-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M9 7h6m0 10v-3m-3 3h.01M9 17h.01M9 14h.01M12 14h.01M15 11h.01M12 11h.01M9 11h.01M7 21h10a2 2 0 002-2V5a2 2 0 00-2-2H7a2 2 0 00-2 2v14a2 2 0 002 2z"/>
                  </svg>
                </div>
                <div class="info-content">
                  <div class="info-label">预约编号</div>
                  <div class="info-value">#{{ currentReservation.id }}</div>
                </div>
              </div>

              <div class="info-card">
                <div class="info-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                </div>
                <div class="info-content">
                  <div class="info-label">开始时间</div>
                  <div class="info-value">{{ formatDateTime(currentReservation.startTime) }}</div>
                </div>
              </div>

              <div class="info-card">
                <div class="info-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                </div>
                <div class="info-content">
                  <div class="info-label">总金额</div>
                  <div class="info-value amount">¥{{ currentReservation.totalAmount || '0.00' }}</div>
                </div>
              </div>
            </div>

            <div class="action-buttons">
              <button
                v-if="currentReservation.status === 1"
                @click="startUsing"
                :disabled="loading"
                class="action-btn primary-btn"
              >
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14.752 11.168l-3.197-2.132A1 1 0 0010 9.87v4.263a1 1 0 001.555.832l3.197-2.132a1 1 0 000-1.664z"/>
                  <path d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                {{ loading ? '处理中...' : '开始使用' }}
              </button>

              <button
                v-if="currentReservation.status === 2"
                @click="endUsing"
                :disabled="loading"
                class="action-btn success-btn"
              >
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                {{ loading ? '处理中...' : '结束使用' }}
              </button>

              <button
                v-if="currentReservation.status === 1"
                @click="cancelReservation"
                :disabled="loading"
                class="action-btn danger-btn"
              >
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M6 18L18 6M6 6l12 12"/>
                </svg>
                取消预约
              </button>
            </div>
          </div>
        </div>

        <!-- 无预约时的空状态 -->
        <div v-else class="empty-state">
          <div class="empty-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/>
            </svg>
          </div>
          <h3>暂无预约</h3>
          <p>您当前没有座位预约，立即预约一个座位开始学习吧！</p>
          <router-link to="/seats">
            <button class="cta-btn gradient-bg-primary">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 6v6m0 0v6m0-6h6m-6 0H6"/>
              </svg>
              立即预约座位
            </button>
          </router-link>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user.js'
import { useTheme } from '../../composables/useTheme.js'
import { reservationApi } from '../../api/reservation.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { runDiagnostics } from '../../utils/diagnostic.js'
import UserNavbar from '../../components/UserNavbar.vue'

const router = useRouter()
const userStore = useUserStore()
const { isDark } = useTheme()

const loading = ref(false)
const currentReservation = ref(null)
const remainingTime = ref(0)
let timer = null

const formatTime = (seconds) => {
  if (!seconds || seconds <= 0) return '00:00:00'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatEndTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const now = new Date()
  const today = now.toDateString() === date.toDateString()

  if (today) {
    // 今天的时间只显示时分
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else {
    // 不是今天显示完整时间
    return date.toLocaleString('zh-CN', {
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  }
}

const hasExpired = ref(false)

const calculateRemainingTime = () => {
  if (!currentReservation.value) {
    console.warn('❌ 没有预约数据')
    remainingTime.value = 0
    return
  }

  console.log('=== 倒计时计算调试 ===')
  console.log('订单状态:', currentReservation.value.status, '(1=已预约, 2=使用中)')
  console.log('原始数据:', JSON.stringify({
    startTime: currentReservation.value.startTime,
    endTime: currentReservation.value.endTime,
    reservationExpireTime: currentReservation.value.reservationExpireTime,
    actualEndTime: currentReservation.value.actualEndTime
  }, null, 2))

  let targetTime = null
  let timeType = ''
  let expectedMinutes = 0

  if (currentReservation.value.status === 1) {
    targetTime = currentReservation.value.reservationExpireTime
    timeType = '预约过期时间'
    expectedMinutes = 15

    console.log('✅ 预约状态，应使用 reservationExpireTime')
    console.log('   reservationExpireTime =', targetTime)
    console.log('   预期: 15分钟倒计时')

    if (!targetTime) {
      console.warn('⚠️ 警告：reservationExpireTime 字段缺失，使用降级方案')

      if (currentReservation.value.createTime) {
        const createTime = new Date(currentReservation.value.createTime)
        targetTime = new Date(createTime.getTime() + 15 * 60 * 1000)
        console.warn('   使用 createTime 计算过期时间:', targetTime.toISOString())
      } else {
        console.error('❌ 错误：无法获取任何时间信息')
        remainingTime.value = 0
        return
      }
    }

    const createTime = currentReservation.value.createTime ?
                      new Date(currentReservation.value.createTime).getTime() :
                      Date.now()
    const expireTime = new Date(targetTime).getTime()
    const actualMinutes = Math.floor((expireTime - createTime) / 60000)

    console.log('   实际预约保留期:', actualMinutes, '分钟')
    if (Math.abs(actualMinutes - 15) > 2) {
      console.warn('⚠️  预约保留期不是15分钟！可能是:', actualMinutes, '分钟')
    }

  } else if (currentReservation.value.status === 2) {
    targetTime = currentReservation.value.endTime
    timeType = '套餐结束时间'
    console.log('✅ 使用状态，应使用 endTime')
    console.log('   endTime =', targetTime)

    if (!targetTime) {
      console.error('❌ 使用状态但没有 endTime！')
      ElMessage.error({
        message: '套餐时间信息缺失！',
        duration: 5000
      })
      remainingTime.value = 0
      return
    }

    if (currentReservation.value.startTime) {
      const start = new Date(currentReservation.value.startTime).getTime()
      const end = new Date(targetTime).getTime()
      expectedMinutes = Math.floor((end - start) / 60000)
      console.log('   套餐时长:', expectedMinutes, '分钟')
    }
  }

  if (!targetTime) {
    console.error('❌ 没有找到有效的截止时间')
    remainingTime.value = 0
    return
  }

  const endTime = new Date(targetTime).getTime()
  const now = Date.now()
  const diff = Math.floor((endTime - now) / 1000)

  console.log('⏱️  倒计时计算：')
  console.log('   当前时间:', new Date(now).toLocaleString('zh-CN'))
  console.log('   截止时间类型:', timeType)
  console.log('   截止时间:', new Date(endTime).toLocaleString('zh-CN'))
  console.log('   倒计时:', formatTime(diff), '(', diff, '秒)')
  console.log('====================')

  remainingTime.value = diff > 0 ? diff : 0

  if (currentReservation.value.status === 1 && diff <= 0 && !hasExpired.value) {
    console.warn('⚠️  预约已过期，正在自动取消...')
    hasExpired.value = true
    
    if (timer) {
      clearInterval(timer)
      timer = null
    }
    
    handleExpiredReservation()
  }
}

const handleExpiredReservation = async () => {
  if (!currentReservation.value || !currentReservation.value.seatId) {
    console.error('无法处理过期预约：缺少座位信息')
    currentReservation.value = null
    remainingTime.value = 0
    return
  }

  try {
    console.log('🔄 自动取消过期预约...')
    
    const response = await reservationApi.cancelReservation({
      userId: Number(userStore.currentUserId),
      seatId: Number(currentReservation.value.seatId)
    })

    if (response.success) {
      ElMessage.warning('预约已过期，已自动取消')
      currentReservation.value = null
      remainingTime.value = 0
      hasExpired.value = false
    } else {
      console.error('取消过期预约失败:', response.message)
      ElMessage.error('处理过期预约失败，请刷新页面')
      currentReservation.value = null
      remainingTime.value = 0
    }
  } catch (error) {
    console.error('取消过期预约异常:', error)
    currentReservation.value = null
    remainingTime.value = 0
    hasExpired.value = false
  }
}

const loadCurrentReservation = async () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }

  try {
    console.log('🔄 开始加载当前预约信息...')
    console.log('用户ID:', userStore.currentUserId)

    // 同时获取座位信息和订单信息
    const [seatResponse, orderResponse] = await Promise.all([
      reservationApi.getCurrentSeat(userStore.currentUserId),
      reservationApi.getCurrentOrder(userStore.currentUserId)
    ])

    console.log('📡 API响应:')
    console.log('   座位响应:', seatResponse)
    console.log('   订单响应:', orderResponse)

    // 合并座位和订单数据
    if (seatResponse.success && seatResponse.data) {
      const seat = seatResponse.data
      const order = orderResponse?.success ? orderResponse.data : null

      console.log('📊 原始订单数据:', order)

      currentReservation.value = {
        // 座位信息
        seatId: seat.id,
        seatNumber: seat.seatNumber || seat.seatName || '-',
        area: seat.area || '主区域',
        seatStatus: seat.status,

        // 订单信息（如果有的话）
        orderId: order?.id,
        orderNumber: order?.orderNumber,
        status: order?.status, // 订单状态：1=已预约，2=使用中
        startTime: order?.startTime,
        endTime: order?.endTime,
        reservationExpireTime: order?.reservationExpireTime, // 预约过期时间
        actualEndTime: order?.actualEndTime, // 实际开始时间（复用字段）
        createTime: order?.createTime, // 创建时间，用于计算

        // 套餐信息
        packageId: order?.packageId,
        packageName: order?.packageName || '标准套餐',
        totalAmount: order?.totalAmount || '0.00',

        // 兼容字段
        id: order?.id || seat.id
      }

      console.log('✅ 合并后的预约数据:', currentReservation.value)

      // 🔍 详细订单数据调试
      if (order) {
        console.log('=== 订单详细信息 ===')
        console.log('订单ID:', order.id)
        console.log('订单状态:', order.status, '(1=已预约, 2=使用中)')
        console.log('所有时间字段：')
        console.log('  - startTime:', order.startTime)
        console.log('  - endTime:', order.endTime)
        console.log('  - reservationExpireTime:', order.reservationExpireTime)
        console.log('  - actualEndTime:', order.actualEndTime)
        console.log('  - createTime:', order.createTime)
        console.log('套餐ID:', order.packageId)

        // 验证时间字段
        if (order.status === 1) {
          console.log('✅ 预约状态，应使用 reservationExpireTime 计算倒计时')
          if (!order.reservationExpireTime) {
            console.error('❌ 缺少 reservationExpireTime 字段！')
            console.error('   这可能是因为数据库表还没有添加此字段')
            console.error('   请运行: run_migration.bat')
          } else {
            const expireTime = new Date(order.reservationExpireTime).getTime()
            const createTime = order.createTime ? new Date(order.createTime).getTime() : Date.now()
            const minutes = Math.floor((expireTime - createTime) / 60000)
            console.log('   预约过期时间:', order.reservationExpireTime)
            console.log('   预约保留期时长:', minutes, '分钟 (预期: 15分钟)')
          }
        } else if (order.status === 2) {
          console.log('✅ 使用状态，应使用 endTime 计算倒计时')
          console.log('   套餐结束时间:', order.endTime)
          if (order.startTime && order.endTime) {
            const start = new Date(order.startTime).getTime()
            const end = new Date(order.endTime).getTime()
            const minutes = Math.floor((end - start) / 60000)
            console.log('   套餐时长:', minutes, '分钟')
          }
        }
        console.log('==================')

        calculateRemainingTime()
      } else {
        console.log('ℹ️  没有找到订单数据')
        remainingTime.value = 0
      }
    } else {
      console.log('ℹ️  没有找到座位数据')
      currentReservation.value = null
      remainingTime.value = 0
    }
  } catch (error) {
    console.error('❌ 加载当前预约失败:', error)
    console.error('错误详情:', error.response?.data)
    ElMessage.error('加载预约信息失败: ' + (error.response?.data?.message || error.message || '未知错误'))
    currentReservation.value = null
    remainingTime.value = 0
  }
}

const startUsing = async () => {
  if (!currentReservation.value) {
    ElMessage.warning('没有找到预约信息，请先预约座位')
    return
  }

  // 详细诊断信息
  console.log('=== 开始使用诊断 ===')
  console.log('1. 用户ID:', userStore.currentUserId, '类型:', typeof userStore.currentUserId)
  console.log('2. 预约完整数据:', JSON.stringify(currentReservation.value, null, 2))
  console.log('3. 座位ID:', currentReservation.value.seatId, '类型:', typeof currentReservation.value.seatId)
  console.log('4. 订单状态:', currentReservation.value.status, '预期: 1(已预约)')

  if (!currentReservation.value.seatId) {
    ElMessage.error('缺少座位ID信息，请重新预约')
    return
  }

  if (currentReservation.value.status !== 1) {
    ElMessage.error(`订单状态错误: 当前状态=${currentReservation.value.status}，只能对"已预约"状态的订单开始使用`)
    return
  }

  try {
    loading.value = true
    const requestData = {
      userId: Number(userStore.currentUserId),
      seatId: Number(currentReservation.value.seatId)
    }
    console.log('5. 发送请求数据:', requestData)

    const response = await reservationApi.startUsing(requestData)
    console.log('6. API响应:', response)

    if (response.success) {
      ElMessage.success('开始使用！')
      await loadCurrentReservation()
    } else {
      ElMessage.error(response.message || '开始使用失败')
    }
  } catch (error) {
    console.error('=== 开始使用失败 ===')
    console.error('错误对象:', error)
    console.error('错误响应:', error.response)
    console.error('错误消息:', error.response?.data?.message || error.message)

    const errorMsg = error.response?.data?.message || error.message || '开始使用失败，请稍后重试'

    // 提供更友好的错误提示
    if (errorMsg.includes('没有正在使用的订单') || errorMsg.includes('没有预约')) {
      ElMessage.error('您还没有预约座位，请先到"座位预约"页面预约')
    } else if (errorMsg.includes('订单状态异常')) {
      ElMessage.error('订单状态不正确，只能对"已预约"状态的订单开始使用')
    } else if (errorMsg.includes('座位不存在')) {
      ElMessage.error('座位不存在，请重新预约')
    } else {
      ElMessage.error('开始使用失败: ' + errorMsg)
    }
  } finally {
    loading.value = false
  }
}

const endUsing = async () => {
  if (!currentReservation.value) return

  try {
    await ElMessageBox.confirm('确定要结束使用吗？', '确认', {
      confirmButtonText: '结束使用',
      cancelButtonText: '取消',
      type: 'warning'
    })

    loading.value = true
    console.log('结束使用，数据:', {
      userId: userStore.currentUserId,
      seatId: currentReservation.value.seatId
    })

    const response = await reservationApi.endUsing({
      userId: userStore.currentUserId,
      seatId: currentReservation.value.seatId
    })

    console.log('结束使用响应:', response)

    if (response.success) {
      ElMessage.success('使用已结束！')
      currentReservation.value = null
      remainingTime.value = 0
    } else {
      ElMessage.error(response.message || '结束使用失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('结束使用失败:', error)
      const errorMsg = error.response?.data?.message || error.message || '结束使用失败，请稍后重试'
      ElMessage.error(errorMsg)
    }
  } finally {
    loading.value = false
  }
}

const cancelReservation = async () => {
  if (!currentReservation.value) {
    ElMessage.warning('没有找到预约信息')
    return
  }

  try {
    await ElMessageBox.confirm(
      '确定要取消预约吗？\n\n未开始使用将全额退款。',
      '确认取消',
      {
        confirmButtonText: '确定取消',
        cancelButtonText: '继续使用',
        type: 'warning',
        dangerouslyUseHTMLString: true
      }
    )

    // 检查 seatId
    if (!currentReservation.value.seatId) {
      ElMessage.error('缺少座位ID信息，无法取消预约')
      console.error('seatId 为空，完整数据:', currentReservation.value)
      return
    }

    loading.value = true
    console.log('=== 取消预约诊断 ===')
    console.log('1. 用户ID:', userStore.currentUserId)
    console.log('2. 座位ID:', currentReservation.value.seatId)
    console.log('3. 订单ID:', currentReservation.value.orderId)
    console.log('4. 订单状态:', currentReservation.value.status)

    const requestData = {
      userId: Number(userStore.currentUserId),
      seatId: Number(currentReservation.value.seatId)
    }

    console.log('5. 发送请求数据:', requestData)

    const response = await reservationApi.cancelReservation(requestData)

    console.log('6. API响应:', response)

    if (response.success) {
      ElMessage.success('预约已取消！')
      currentReservation.value = null
      remainingTime.value = 0
    } else {
      ElMessage.error(response.message || '取消预约失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('=== 取消预约失败 ===')
      console.error('错误对象:', error)
      console.error('错误响应:', error.response)
      console.error('当前预约数据:', currentReservation.value)

      const errorMsg = error.response?.data?.message || error.message || '取消预约失败，请稍后重试'
      ElMessage.error('取消预约失败: ' + errorMsg)
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCurrentReservation()
  timer = setInterval(() => {
    if (currentReservation.value) {
      calculateRemainingTime()
    }
  }, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})

// 系统诊断
const runSystemDiagnostic = async () => {
  ElMessage.info('正在运行系统诊断，请查看控制台...')
  try {
    const results = await runDiagnostics()

    if (results.errors.length > 0) {
      ElMessage.warning(`发现 ${results.errors.length} 个问题，请查看控制台详情`)
    } else if (results.hasOrder && results.orderStatus === 1) {
      ElMessage.success('系统状态正常，可以开始使用座位')
    } else if (results.hasOrder && results.orderStatus === 2) {
      ElMessage.info('座位已经在使用中')
    } else {
      ElMessage.warning('请先预约座位')
    }
  } catch (error) {
    console.error('诊断失败:', error)
    ElMessage.error('诊断失败: ' + error.message)
  }
}
</script>

<style scoped>
@import '../../styles/vibrant-gradient-system.css';

.my-seat-page {
  min-height: 100vh;
  position: relative;
}

/* 背景动画 */
.my-seat-page::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #a855f7 100%);
  pointer-events: none;
  z-index: 0;
}

@keyframes gradientShift {
  0%, 100% { opacity: 0.9; }
  50% { opacity: 1; }
}

/* 主内容区 */
.main-content {
  position: relative;
  z-index: 1;
  padding: 2rem 0;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 2rem;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  font-size: 2.5rem;
  font-weight: 700;
  color: white;
  margin-bottom: 0.5rem;
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
}

.page-title svg {
  width: 3rem;
  height: 3rem;
}

.page-subtitle {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.4);
}

.diagnostic-btn {
  margin-top: 1rem;
  padding: 0.5rem 1rem;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.875rem;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  transition: all 0.3s ease;
}

.diagnostic-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

.diagnostic-btn svg {
  width: 1rem;
  height: 1rem;
}

/* 主卡片 */
.main-card {
  border-radius: 24px;
  padding: 2.5rem;
  margin-bottom: 2rem;
  background: rgba(26, 32, 44, 0.85);
  backdrop-filter: blur(12px) saturate(180%);
  -webkit-backdrop-filter: blur(12px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.seat-info-large {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.seat-number-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  color: white;
  font-weight: 700;
  font-size: 1.25rem;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.4);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.seat-number-badge svg {
  width: 1.5rem;
  height: 1.5rem;
}

.seat-area-badge {
  padding: 0.5rem 1rem;
  background: rgba(30, 41, 59, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.95);
  font-size: 0.875rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
}

.status-badge svg {
  width: 1.25rem;
  height: 1.25rem;
}

.status-badge.status-2 {
  background: rgba(16, 185, 129, 0.25);
  color: #10b981;
  border: 1px solid rgba(16, 185, 129, 0.4);
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.2);
}

.status-badge.status-1 {
  background: rgba(251, 191, 36, 0.25);
  color: #fbbf24;
  border: 1px solid rgba(251, 191, 36, 0.4);
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
  box-shadow: 0 2px 8px rgba(251, 191, 36, 0.2);
}

/* 倒计时 */
.countdown-section {
  text-align: center;
  padding: 2rem;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  margin-bottom: 2rem;
}

.countdown-section.countdown-status-1 {
  background: rgba(251, 191, 36, 0.15);
  border: 2px solid rgba(251, 191, 36, 0.3);
}

.countdown-section.countdown-status-2 {
  background: rgba(16, 185, 129, 0.15);
  border: 2px solid rgba(16, 185, 129, 0.3);
}

.countdown-label {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 0.5rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.4);
}

.countdown-value {
  font-size: 3.5rem;
  font-weight: 700;
  color: white;
  margin-bottom: 0.5rem;
  font-family: 'Courier New', monospace;
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.6);
}

.countdown-end {
  font-size: 1rem;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.4);
}

.countdown-tip {
  margin-top: 1rem;
  padding: 0.75rem;
  background: rgba(251, 191, 36, 0.2);
  border-radius: 8px;
  font-size: 0.875rem;
  color: #fbbf24;
  font-weight: 600;
}

.countdown-end {
  font-size: 1rem;
  color: rgba(255, 255, 255, 0.8);
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem;
  background: rgba(30, 41, 59, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.info-card:hover {
  background: rgba(30, 41, 59, 0.8);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.3);
}

.info-icon {
  width: 2.5rem;
  height: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(102, 126, 234, 0.3);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 10px;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.info-icon svg {
  width: 1.25rem;
  height: 1.25rem;
}

.info-content {
  flex: 1;
}

.info-label {
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.75);
  margin-bottom: 0.25rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
}

.info-value {
  font-size: 1rem;
  font-weight: 600;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.info-value.amount {
  font-size: 1.25rem;
  color: #10b981;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.action-btn {
  flex: 1;
  min-width: 150px;
  padding: 1rem 1.5rem;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: all 0.3s ease;
  color: white;
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.action-btn svg {
  width: 1.25rem;
  height: 1.25rem;
}

.primary-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.primary-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.success-btn {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.success-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.4);
}

.danger-btn {
  background: rgba(239, 68, 68, 0.8);
}

.danger-btn:hover:not(:disabled) {
  background: rgba(239, 68, 68, 1);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.4);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 4rem 2rem;
}

.empty-icon {
  width: 6rem;
  height: 6rem;
  margin: 0 auto 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(30, 41, 59, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.empty-icon svg {
  width: 3rem;
  height: 3rem;
}

.empty-state h3 {
  font-size: 2rem;
  font-weight: 700;
  color: white;
  margin-bottom: 1rem;
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
}

.empty-state p {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 2rem;
  max-width: 400px;
  margin-left: auto;
  margin-right: auto;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.4);
}

.cta-btn {
  padding: 1rem 2rem;
  border: none;
  border-radius: 12px;
  font-size: 1.125rem;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  color: white;
  transition: all 0.3s ease;
  text-decoration: none;
}

.cta-btn svg {
  width: 1.25rem;
  height: 1.25rem;
}

.cta-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 响应式 */
@media (max-width: 768px) {
  .page-title {
    font-size: 1.75rem;
  }

  .page-title svg {
    width: 2rem;
    height: 2rem;
  }

  .countdown-value {
    font-size: 2.5rem;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }

  .nav-item span {
    display: none;
  }
}

/* === 暗色模式 === */
.my-seat-page.dark-mode {
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%);
  min-height: 100vh;
}

.my-seat-page.dark-mode::before {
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

.my-seat-page.dark-mode .page-title {
  color: #f1f5f9;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.my-seat-page.dark-mode .page-subtitle {
  color: rgba(255, 255, 255, 0.7);
}

.my-seat-page.dark-mode .page-header {
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.my-seat-page.dark-mode .diagnostic-btn {
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.25);
  color: #c7d2fe;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.my-seat-page.dark-mode .diagnostic-btn:hover {
  background: rgba(102, 126, 234, 0.25);
  border-color: rgba(102, 126, 234, 0.35);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
  transform: translateY(-1px);
}

.my-seat-page.dark-mode .main-card {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
}

.my-seat-page.dark-mode .seat-number-badge {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(168, 85, 247, 0.3) 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.my-seat-page.dark-mode .seat-area-badge {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.8);
}

.my-seat-page.dark-mode .countdown-section {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.06);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.05);
}

.my-seat-page.dark-mode .countdown-status-1 {
  background: rgba(251, 191, 36, 0.12);
  border: 1px solid rgba(251, 191, 36, 0.25);
  box-shadow: 0 0 24px rgba(251, 191, 36, 0.15);
}

.my-seat-page.dark-mode .countdown-status-2 {
  background: rgba(16, 185, 129, 0.12);
  border: 1px solid rgba(16, 185, 129, 0.25);
  box-shadow: 0 0 24px rgba(16, 185, 129, 0.15);
}

.my-seat-page.dark-mode .countdown-value {
  color: #f1f5f9;
  text-shadow: 0 0 20px rgba(102, 126, 234, 0.5);
}

.my-seat-page.dark-mode .countdown-label {
  color: rgba(255, 255, 255, 0.75);
}

.my-seat-page.dark-mode .countdown-end {
  color: rgba(255, 255, 255, 0.6);
}

.my-seat-page.dark-mode .countdown-tip {
  background: rgba(251, 191, 36, 0.15);
  border: 1px solid rgba(251, 191, 36, 0.25);
  color: #fcd34d;
}

.my-seat-page.dark-mode .info-card {
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.06);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.my-seat-page.dark-mode .info-card:hover {
  background: rgba(15, 23, 42, 0.7);
  border-color: rgba(102, 126, 234, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.3);
}

.my-seat-page.dark-mode .info-icon {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(168, 85, 247, 0.2) 100%);
  color: #c7d2fe;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.my-seat-page.dark-mode .info-content {
  border-color: rgba(255, 255, 255, 0.08);
}

.my-seat-page.dark-mode .info-label {
  color: rgba(255, 255, 255, 0.65);
}

.my-seat-page.dark-mode .info-value {
  color: #f1f5f9;
}

.my-seat-page.dark-mode .action-buttons {
  border-color: rgba(255, 255, 255, 0.08);
  background: rgba(15, 23, 42, 0.4);
}

.my-seat-page.dark-mode .action-btn {
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.25);
  color: #c7d2fe;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.my-seat-page.dark-mode .action-btn:hover {
  background: rgba(102, 126, 234, 0.25);
  border-color: rgba(102, 126, 234, 0.4);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
  transform: translateY(-2px);
}

.my-seat-page.dark-mode .action-btn.primary {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(168, 85, 247, 0.3) 100%);
  border-color: rgba(102, 126, 234, 0.4);
}

.my-seat-page.dark-mode .action-btn.primary:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.4) 0%, rgba(168, 85, 247, 0.4) 100%);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.my-seat-page.dark-mode .action-btn.danger {
  background: rgba(239, 68, 68, 0.15);
  border-color: rgba(239, 68, 68, 0.25);
  color: #fca5a5;
}

.my-seat-page.dark-mode .action-btn.danger:hover {
  background: rgba(239, 68, 68, 0.25);
  border-color: rgba(239, 68, 68, 0.4);
  box-shadow: 0 4px 16px rgba(239, 68, 68, 0.3);
}

.my-seat-page.dark-mode .no-reservation .empty-icon {
  background: rgba(30, 41, 59, 0.7);
  color: rgba(168, 85, 247, 0.4);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.my-seat-page.dark-mode .no-reservation h3 {
  color: #f1f5f9;
}

.my-seat-page.dark-mode .no-reservation p {
  color: rgba(255, 255, 255, 0.65);
}


</style>
