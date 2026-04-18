<template>
  <div class="monitoring-admin">
    <!-- Real-time Overview -->
    <div class="section-card lab-page-load">
      <div class="section-header">
        <div class="header-icon">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </div>
        <h3 class="section-title">实时数据概览</h3>
      </div>
      <div class="overview-grid">
        <div class="overview-card">
          <div class="card-icon total">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-number">{{ seatOverview?.totalSeats || 0 }}</div>
            <div class="card-label">总座位数</div>
          </div>
        </div>

        <div class="overview-card">
          <div class="card-icon available">
            <el-icon><Check /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-number">{{ seatOverview?.availableSeats || 0 }}</div>
            <div class="card-label">可用座位</div>
          </div>
        </div>

        <div class="overview-card">
          <div class="card-icon occupied">
            <el-icon><User /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-number">{{ seatOverview?.occupiedSeats || 0 }}</div>
            <div class="card-label">使用中</div>
          </div>
        </div>

        <div class="overview-card">
          <div class="card-icon reserved">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-number">{{ seatOverview?.reservedSeats || 0 }}</div>
            <div class="card-label">已预约</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Seat Status Distribution -->
    <div class="section-card lab-page-load">
      <div class="section-header">
        <div class="header-icon">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </div>
        <h3 class="section-title">座位状态分布</h3>
      </div>
      <div class="status-chart">
        <div class="status-item">
          <div class="status-color available"></div>
          <span>可用 ({{ seatOverview?.availableSeats || 0 }})</span>
        </div>
        <div class="status-item">
          <div class="status-color reserved"></div>
          <span>已预约 ({{ seatOverview?.reservedSeats || 0 }})</span>
        </div>
        <div class="status-item">
          <div class="status-color occupied"></div>
          <span>使用中 ({{ seatOverview?.occupiedSeats || 0 }})</span>
        </div>
        <div class="status-item">
          <div class="status-color disabled"></div>
          <span>禁用 ({{ seatOverview?.disabledSeats || 0 }})</span>
        </div>
      </div>
    </div>

    <!-- Online Users -->
    <div class="section-card lab-page-load">
      <div class="section-header">
        <div class="header-icon">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </div>
        <h3 class="section-title">在线用户统计</h3>
      </div>
      <div class="users-grid">
        <div class="user-stat">
          <div class="stat-number">{{ onlineUsers?.totalOnlineUsers || 0 }}</div>
          <div class="stat-label">总在线用户</div>
        </div>
        <div class="user-stat">
          <div class="stat-number">{{ onlineUsers?.activeUsers || 0 }}</div>
          <div class="stat-label">活跃用户</div>
        </div>
        <div class="user-stat">
          <div class="stat-number">{{ onlineUsers?.newUsersToday || 0 }}</div>
          <div class="stat-label">今日新用户</div>
        </div>
      </div>
    </div>

    <!-- Revenue Statistics -->
    <div class="section-card lab-page-load">
      <div class="section-header">
        <div class="header-icon">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </div>
        <h3 class="section-title">收入统计</h3>
      </div>
      <div class="revenue-grid">
        <div class="revenue-card">
          <div class="revenue-title">今日收入</div>
          <div class="revenue-amount">¥{{ todayRevenue?.totalRevenue || 0 }}</div>
          <div class="revenue-orders">{{ todayRevenue?.totalOrders || 0 }} 笔订单</div>
        </div>

        <div class="revenue-card">
          <div class="revenue-title">本周收入</div>
          <div class="revenue-amount">¥{{ weeklyRevenue?.totalRevenue || 0 }}</div>
          <div class="revenue-orders">{{ weeklyRevenue?.totalOrders || 0 }} 笔订单</div>
        </div>
      </div>
    </div>

    <!-- System Status -->
    <div class="section-card lab-page-load">
      <div class="section-header">
        <div class="header-icon">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </div>
        <h3 class="section-title">系统状态</h3>
      </div>
      <div class="status-grid">
        <div class="status-item">
          <span class="status-label">数据库连接：</span>
          <el-tag :type="systemHealth?.databaseConnected ? 'success' : 'danger'">
            {{ systemHealth?.databaseConnected ? '正常' : '异常' }}
          </el-tag>
        </div>

        <div class="status-item">
          <span class="status-label">过期订单：</span>
          <el-tag :type="systemHealth?.expiredOrdersCount > 0 ? 'warning' : 'success'">
            {{ systemHealth?.expiredOrdersCount || 0 }} 个
          </el-tag>
        </div>

        <div class="status-item">
          <span class="status-label">系统时间：</span>
          <span class="status-value">{{ systemHealth?.systemTime || '-' }}</span>
        </div>

        <div class="status-item">
          <span class="status-label">最后更新：</span>
          <span class="status-value">{{ lastUpdateTime }}</span>
        </div>
      </div>
    </div>

    <!-- Action Buttons -->
    <div class="actions-section lab-page-load">
      <el-button type="primary" @click="refreshData" class="action-button">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
      <el-button type="warning" @click="processExpiredOrders" class="action-button">
        <el-icon><Clock /></el-icon>
        处理过期订单
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { adminApi } from '../../api/admin.js'
import { orderApi } from '../../api/order.js'
import { ElMessage } from 'element-plus'

// 响应式数据
const seatOverview = ref(null)
const onlineUsers = ref(null)
const todayRevenue = ref(null)
const weeklyRevenue = ref(null)
const systemHealth = ref(null)
const lastUpdateTime = ref('')
let refreshTimer = null

// 方法
const loadMonitoringData = async () => {
  try {
    // 并行加载所有监控数据
    const [seatResponse, onlineResponse, todayResponse, weeklyResponse, healthResponse] = await Promise.all([
      adminApi.monitoring.getSeatOverview(),
      adminApi.monitoring.getOnlineUsers(),
      adminApi.monitoring.getTodayRevenue(),
      adminApi.monitoring.getWeeklyRevenue(),
      adminApi.monitoring.getSystemHealth()
    ])

    if (seatResponse.success) {
      seatOverview.value = seatResponse.data
    }
    
    if (onlineResponse.success) {
      onlineUsers.value = onlineResponse.data
    }
    
    if (todayResponse.success) {
      todayRevenue.value = todayResponse.data
    }
    
    if (weeklyResponse.success) {
      weeklyRevenue.value = weeklyResponse.data
    }
    
    if (healthResponse.success) {
      systemHealth.value = healthResponse.data
    }
    
    lastUpdateTime.value = new Date().toLocaleString()
  } catch (error) {
    console.error('获取监控数据失败:', error)
    ElMessage.error('获取监控数据失败')
  }
}

const refreshData = () => {
  loadMonitoringData()
  ElMessage.success('数据已刷新')
}

const processExpiredOrders = async () => {
  try {
    const response = await orderApi.processExpiredOrders()
    if (response.success) {
      ElMessage.success(`处理完成，成功 ${response.processedCount || 0} 个`)
      loadMonitoringData()
    } else {
      ElMessage.error(response.message || '处理失败')
    }
  } catch (error) {
    console.error('处理过期订单失败:', error)
    ElMessage.error('处理过期订单失败')
  }
}

// 生命周期
onMounted(() => {
  loadMonitoringData()
  
  // 每30秒自动刷新数据
  refreshTimer = setInterval(() => {
    loadMonitoringData()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
@import '../../styles/frontend-design-system.css';

/* 图标修复 */
:deep(.el-icon) {
  width: 1em;
  height: 1em;
}
:deep(.el-icon svg) {
  width: 1em !important;
  height: 1em !important;
}

.monitoring-admin {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.section-card {
  background: white;
  border: 3px solid var(--lab-deep-blue);
  padding: 2rem;
  position: relative;
  transition: all 0.3s var(--lab-transition-smooth);
}

.section-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: repeating-linear-gradient(
    45deg,
    var(--lab-deep-blue),
    var(--lab-accent-yellow) 10px,
    var(--lab-deep-blue) 20px
  );
}

.section-card:hover {
  transform: translateY(-2px);
  box-shadow: 4px 8px 0 rgba(10, 22, 40, 0.1);
}

.section-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 2rem;
}

.header-icon {
  width: 2.5rem;
  height: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--lab-deep-blue);
  clip-path: polygon(6px 0, 100% 0, 100% calc(100% - 6px), calc(100% - 6px) 100%, 0 100%, 0 6px);
  flex-shrink: 0;
}

.header-icon svg {
  color: var(--lab-accent-yellow);
}

.section-title {
  margin: 0;
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--lab-deep-blue);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.overview-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
  border: 2px solid var(--lab-warm-gray);
  transition: all 0.3s var(--lab-transition-smooth);
}

.overview-card:hover {
  border-color: var(--lab-deep-blue);
  transform: translateX(4px);
}

.card-icon {
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: white;
  clip-path: polygon(6px 0, 100% 0, 100% calc(100% - 6px), calc(100% - 6px) 100%, 0 100%, 0 6px);
  flex-shrink: 0;
}

.card-icon.total {
  background: var(--lab-bright-blue);
}

.card-icon.available {
  background: #10b981;
}

.card-icon.occupied {
  background: #ef4444;
}

.card-icon.reserved {
  background: var(--lab-accent-orange);
}

.card-content {
  flex: 1;
}

.card-number {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
  color: var(--lab-deep-blue);
  line-height: 1;
  margin-bottom: 0.25rem;
}

.card-label {
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--lab-warm-gray);
}

.status-chart {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.status-color {
  width: 1rem;
  height: 1rem;
  clip-path: polygon(2px 0, 100% 0, 100% calc(100% - 2px), calc(100% - 2px) 100%, 0 100%, 0 2px);
}

.status-color.available {
  background: #10b981;
}

.status-color.reserved {
  background: var(--lab-accent-orange);
}

.status-color.occupied {
  background: #ef4444;
}

.status-color.disabled {
  background: var(--lab-warm-gray);
}

.users-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1.5rem;
}

.user-stat {
  text-align: center;
  padding: 2rem 1.5rem;
  border: 2px solid var(--lab-warm-gray);
  transition: all 0.3s var(--lab-transition-smooth);
}

.user-stat:hover {
  border-color: var(--lab-deep-blue);
  transform: scale(1.05);
}

.stat-number {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
  color: var(--lab-bright-blue);
  line-height: 1;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--lab-warm-gray);
}

.revenue-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.revenue-card {
  text-align: center;
  padding: 2rem;
  border: 2px solid var(--lab-warm-gray);
  background: var(--lab-clean-white);
  transition: all 0.3s var(--lab-transition-smooth);
}

.revenue-card:hover {
  border-color: var(--lab-deep-blue);
  transform: translateY(-2px);
  box-shadow: 2px 4px 0 rgba(10, 22, 40, 0.1);
}

.revenue-title {
  font-size: 0.875rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--lab-warm-gray);
  margin-bottom: 1rem;
}

.revenue-amount {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
  color: #10b981;
  line-height: 1;
  margin-bottom: 0.5rem;
}

.revenue-orders {
  font-size: 0.75rem;
  color: var(--lab-warm-gray);
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  border: 2px solid var(--lab-warm-gray);
  transition: all 0.3s var(--lab-transition-smooth);
}

.status-item:hover {
  border-color: var(--lab-deep-blue);
  background: var(--lab-clean-white);
}

.status-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--lab-deep-blue);
}

.status-value {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--lab-deep-blue);
}

.actions-section {
  display: flex;
  gap: 1rem;
  justify-content: center;
  padding: 2rem;
  border: 3px solid var(--lab-deep-blue);
  background: white;
}

.action-button {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding: 0.75rem 1.5rem;
}

.action-button .el-icon {
  color: inherit;
}

.card-icon .el-icon {
  color: inherit;
}

/* Pulse animation for live data */
@keyframes livePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.overview-card,
.user-stat,
.revenue-card {
  animation: livePulse 3s ease-in-out infinite;
}

.overview-card:nth-child(2),
.user-stat:nth-child(2),
.revenue-card:nth-child(2) {
  animation-delay: 0.5s;
}

.overview-card:nth-child(3),
.user-stat:nth-child(3) {
  animation-delay: 1s;
}

.overview-card:nth-child(4) {
  animation-delay: 1.5s;
}

/* Responsive */
@media (max-width: 768px) {
  .overview-grid,
  .users-grid,
  .revenue-grid,
  .status-grid {
    grid-template-columns: 1fr;
  }

  .section-card {
    padding: 1.5rem;
  }
}
</style>
