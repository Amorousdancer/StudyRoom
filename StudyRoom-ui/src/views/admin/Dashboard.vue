<template>
  <div class="admin-dashboard-page">
    <!-- 顶部欢迎区域 -->
    <div class="dashboard-header">
      <div class="welcome-section">
        <div class="welcome-badge">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
          </svg>
          <span>管理控制台</span>
        </div>
        <h1>欢迎回来，{{ adminStore.currentAdminUsername }}</h1>
        <p class="welcome-subtitle">实时监控自习室运营状态</p>
      </div>
      <div class="header-actions">
        <button @click="refreshAllData" :disabled="refreshing" class="action-btn secondary">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23,4 23,10 17,10"/>
            <path d="M20.49 15a9 9 0 11-2.12-9.36L23 10"/>
          </svg>
          <span>{{ refreshing ? '刷新中...' : '刷新数据' }}</span>
        </button>
        <button @click="showBroadcastDialog" class="action-btn primary">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9"/>
            <path d="M13.73 21a2 2 0 01-3.46 0"/>
          </svg>
          <span>发送通知</span>
        </button>
      </div>
    </div>

    <!-- 核心数据卡片 -->
    <div class="stats-grid">
      <div class="stat-card total-seats">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="7" height="7"/>
            <rect x="14" y="3" width="7" height="7"/>
            <rect x="14" y="14" width="7" height="7"/>
            <rect x="3" y="14" width="7" height="7"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.seatOverview?.totalSeats || 0 }}</div>
          <div class="stat-label">总座位数</div>
        </div>
        <div class="stat-trend neutral">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
        </div>
      </div>

      <div class="stat-card available-seats">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/>
            <polyline points="22,4 12,14.01 9,11.01"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.seatOverview?.availableSeats || 0 }}</div>
          <div class="stat-label">空闲座位</div>
        </div>
        <div class="stat-trend up">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/>
            <polyline points="17,6 23,6 23,12"/>
          </svg>
        </div>
      </div>

      <div class="stat-card occupied-seats">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
            <path d="M23 21v-2a4 4 0 00-3-3.87"/>
            <path d="M16 3.13a4 4 0 010 7.75"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.seatOverview?.occupiedSeats || 0 }}</div>
          <div class="stat-label">使用中</div>
        </div>
        <div class="stat-trend hot">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M8.5 14.5A2.5 2.5 0 0011 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 11-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 002.5 2.5z"/>
          </svg>
        </div>
      </div>

      <div class="stat-card online-users">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
            <circle cx="12" cy="7" r="4"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.onlineUsers?.totalOnlineUsers || 0 }}</div>
          <div class="stat-label">在线用户</div>
        </div>
        <div class="stat-trend up">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/>
            <polyline points="17,6 23,6 23,12"/>
          </svg>
        </div>
      </div>

      <div class="stat-card today-revenue">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="1" x2="12" y2="23"/>
            <path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">¥{{ dashboardData.todayRevenue?.totalRevenue?.toFixed(2) || '0.00' }}</div>
          <div class="stat-label">今日收入</div>
        </div>
        <div class="stat-trend up">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/>
            <polyline points="17,6 23,6 23,12"/>
          </svg>
        </div>
      </div>

      <div class="stat-card utilization-rate">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="20" x2="18" y2="10"/>
            <line x1="12" y1="20" x2="12" y2="4"/>
            <line x1="6" y1="20" x2="6" y2="14"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.seatOverview?.utilizationRate || 0 }}%</div>
          <div class="stat-label">座位利用率</div>
        </div>
        <div class="stat-trend" :class="getUtilizationTrend()">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/>
            <polyline points="17,6 23,6 23,12"/>
          </svg>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-grid">
      <!-- 左侧列 -->
      <div class="left-column">
        <!-- 收入统计 -->
        <div class="dashboard-card">
          <div class="card-header">
            <h3>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="1" x2="12" y2="23"/>
                <path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/>
              </svg>
              收入统计
            </h3>
            <div class="period-selector">
              <button 
                v-for="period in ['today', 'week', 'month']" 
                :key="period"
                :class="['period-btn', { active: revenuePeriod === period }]"
                @click="revenuePeriod = period; loadRevenueData()"
              >
                {{ period === 'today' ? '今日' : period === 'week' ? '本周' : '本月' }}
              </button>
            </div>
          </div>
          <div class="revenue-content">
            <div class="revenue-amount">
              <span class="currency">¥</span>
              <span class="amount">{{ revenueAmount }}</span>
            </div>
            <div class="revenue-period">{{ revenuePeriodText }}收入</div>
            <div class="revenue-comparison" v-if="revenueComparison">
              <span :class="['trend-badge', revenueComparison.trend]">
                <svg v-if="revenueComparison.trend === 'up'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23,6 13.5,15.5 8.5,10.5 1,18"/>
                </svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23,18 13.5,8.5 8.5,13.5 1,6"/>
                </svg>
                {{ revenueComparison.percent }}%
              </span>
              <span class="comparison-text">相比上期</span>
            </div>
          </div>
        </div>

        <!-- 座位使用情况 -->
        <div class="dashboard-card">
          <div class="card-header">
            <h3>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="7" height="7"/>
                <rect x="14" y="3" width="7" height="7"/>
                <rect x="14" y="14" width="7" height="7"/>
                <rect x="3" y="14" width="7" height="7"/>
              </svg>
              座位使用情况
            </h3>
            <button @click="refreshSeatStatus" class="card-action-btn">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23,4 23,10 17,10"/>
                <path d="M20.49 15a9 9 0 11-2.12-9.36L23 10"/>
              </svg>
            </button>
          </div>
          <div class="seat-status-content">
            <div class="seat-status-item">
              <div class="status-indicator available"></div>
              <div class="status-info">
                <span class="status-label">空闲座位</span>
                <span class="status-value">{{ dashboardData.seatOverview?.availableSeats || 0 }}</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill available" :style="{ width: getAvailablePercent() + '%' }"></div>
              </div>
              <span class="status-percent">{{ getAvailablePercent() }}%</span>
            </div>
            <div class="seat-status-item">
              <div class="status-indicator occupied"></div>
              <div class="status-info">
                <span class="status-label">使用中</span>
                <span class="status-value">{{ dashboardData.seatOverview?.occupiedSeats || 0 }}</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill occupied" :style="{ width: getOccupiedPercent() + '%' }"></div>
              </div>
              <span class="status-percent">{{ getOccupiedPercent() }}%</span>
            </div>
            <div class="seat-status-item">
              <div class="status-indicator reserved"></div>
              <div class="status-info">
                <span class="status-label">已预约</span>
                <span class="status-value">{{ dashboardData.seatOverview?.reservedSeats || 0 }}</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill reserved" :style="{ width: getReservedPercent() + '%' }"></div>
              </div>
              <span class="status-percent">{{ getReservedPercent() }}%</span>
            </div>
          </div>
        </div>

        <!-- 系统健康状态 -->
        <div class="dashboard-card">
          <div class="card-header">
            <h3>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
              </svg>
              系统状态
            </h3>
            <button @click="refreshSystemHealth" class="card-action-btn">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23,4 23,10 17,10"/>
                <path d="M20.49 15a9 9 0 11-2.12-9.36L23 10"/>
              </svg>
            </button>
          </div>
          <div class="system-health-content">
            <div class="health-item">
              <div class="health-icon" :class="dashboardData.systemHealth?.databaseConnected ? 'success' : 'error'">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <ellipse cx="12" cy="5" rx="9" ry="3"/>
                  <path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/>
                  <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/>
                </svg>
              </div>
              <div class="health-info">
                <span class="health-label">数据库连接</span>
                <span class="health-status" :class="dashboardData.systemHealth?.databaseConnected ? 'success' : 'error'">
                  {{ dashboardData.systemHealth?.databaseConnected ? '正常' : '异常' }}
                </span>
              </div>
            </div>
            <div class="health-item">
              <div class="health-icon" :class="getExpiredOrdersClass()">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12,6 12,12 16,14"/>
                </svg>
              </div>
              <div class="health-info">
                <span class="health-label">过期订单</span>
                <span class="health-status" :class="getExpiredOrdersClass()">
                  {{ dashboardData.systemHealth?.expiredOrdersCount || 0 }} 个
                </span>
              </div>
              <button v-if="dashboardData.systemHealth?.expiredOrdersCount > 0"
                      @click="handleExpiredOrders"
                      class="health-action-btn warning">
                处理
              </button>
            </div>
            <div class="health-item">
              <div class="health-icon info">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <line x1="12" y1="16" x2="12" y2="12"/>
                  <line x1="12" y1="8" x2="12.01" y2="8"/>
                </svg>
              </div>
              <div class="health-info">
                <span class="health-label">系统时间</span>
                <span class="health-status">{{ formatSystemTime(dashboardData.systemHealth?.systemTime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 -->
      <div class="right-column">
        <!-- 快捷操作 -->
        <div class="dashboard-card">
          <div class="card-header">
            <h3>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="13,2 3,14 12,14 11,22 21,10 12,10 13,2"/>
              </svg>
              快捷操作
            </h3>
          </div>
          <div class="quick-actions">
            <router-link to="/admin/seats" class="action-item">
              <div class="action-icon seats">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="3" width="7" height="7"/>
                  <rect x="14" y="3" width="7" height="7"/>
                  <rect x="14" y="14" width="7" height="7"/>
                  <rect x="3" y="14" width="7" height="7"/>
                </svg>
              </div>
              <div class="action-text">
                <div class="action-title">座位管理</div>
                <div class="action-desc">管理座位状态</div>
              </div>
            </router-link>
            <router-link to="/admin/users" class="action-item">
              <div class="action-icon users">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
                  <circle cx="9" cy="7" r="4"/>
                  <path d="M23 21v-2a4 4 0 00-3-3.87"/>
                  <path d="M16 3.13a4 4 0 010 7.75"/>
                </svg>
              </div>
              <div class="action-text">
                <div class="action-title">用户管理</div>
                <div class="action-desc">管理用户账户</div>
              </div>
            </router-link>
            <router-link to="/admin/orders" class="action-item">
              <div class="action-icon orders">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                  <polyline points="14,2 14,8 20,8"/>
                  <line x1="16" y1="13" x2="8" y2="13"/>
                  <line x1="16" y1="17" x2="8" y2="17"/>
                </svg>
              </div>
              <div class="action-text">
                <div class="action-title">订单管理</div>
                <div class="action-desc">查看处理订单</div>
              </div>
            </router-link>
            <router-link to="/admin/packages" class="action-item">
              <div class="action-icon packages">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/>
                  <polyline points="3.27,6.96 12,12.01 20.73,6.96"/>
                  <line x1="12" y1="22.08" x2="12" y2="12"/>
                </svg>
              </div>
              <div class="action-text">
                <div class="action-title">套餐管理</div>
                <div class="action-desc">管理套餐方案</div>
              </div>
            </router-link>
            <router-link to="/admin/monitoring" class="action-item">
              <div class="action-icon monitoring">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
                </svg>
              </div>
              <div class="action-text">
                <div class="action-title">实时监控</div>
                <div class="action-desc">查看实时数据</div>
              </div>
            </router-link>
            <router-link to="/admin/admins" class="action-item">
              <div class="action-icon admins">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="3"/>
                  <path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-2 2 2 2 0 01-2-2v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83 0 2 2 0 010-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 01-2-2 2 2 0 012-2h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 010-2.83 2 2 0 012.83 0l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 012-2 2 2 0 012 2v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 0 2 2 0 010 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 012 2 2 2 0 01-2 2h-.09a1.65 1.65 0 00-1.51 1z"/>
                </svg>
              </div>
              <div class="action-text">
                <div class="action-title">管理员管理</div>
                <div class="action-desc">管理管理员权限</div>
              </div>
            </router-link>
          </div>
        </div>

        <!-- 最近活动 -->
        <div class="dashboard-card">
          <div class="card-header">
            <h3>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12,6 12,12 16,14"/>
              </svg>
              最近活动
            </h3>
            <button @click="viewAllActivities" class="card-action-btn text">
              查看全部
            </button>
          </div>
          <div class="recent-activities">
            <div v-if="recentActivities.length === 0" class="no-data">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <line x1="12" y1="8" x2="12" y2="12"/>
                <line x1="12" y1="16" x2="12.01" y2="16"/>
              </svg>
              <span>暂无活动记录</span>
            </div>
            <div v-else class="activity-list">
              <div v-for="activity in recentActivities" :key="activity.id" class="activity-item">
                <div class="activity-icon" :class="activity.type">
                  <svg v-if="activity.type === 'order'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                    <polyline points="14,2 14,8 20,8"/>
                  </svg>
                  <svg v-else-if="activity.type === 'user'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                    <circle cx="12" cy="7" r="4"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="3"/>
                    <path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-2 2 2 2 0 01-2-2v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83 0 2 2 0 010-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 01-2-2 2 2 0 012-2h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 010-2.83 2 2 0 012.83 0l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 012-2 2 2 0 012 2v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 0 2 2 0 010 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 012 2 2 2 0 01-2 2h-.09a1.65 1.65 0 00-1.51 1z"/>
                  </svg>
                </div>
                <div class="activity-content">
                  <div class="activity-title">{{ activity.adminName }} · {{ activity.operation }}</div>
                  <div class="activity-desc">{{ activity.description }}</div>
                  <div class="activity-time">{{ formatTime(activity.time) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 系统提醒 -->
        <div class="dashboard-card alerts-card" v-if="systemAlerts.length > 0">
          <div class="card-header">
            <h3>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                <path d="M13.73 21a2 2 0 01-3.46 0"/>
              </svg>
              系统提醒
            </h3>
          </div>
          <div class="system-alerts">
            <div v-for="alert in systemAlerts" :key="alert.id" class="alert-item" :class="alert.type">
              <div class="alert-icon">
                <svg v-if="alert.type === 'warning'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
                  <line x1="12" y1="9" x2="12" y2="13"/>
                  <line x1="12" y1="17" x2="12.01" y2="17"/>
                </svg>
                <svg v-else-if="alert.type === 'error'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <line x1="15" y1="9" x2="9" y2="15"/>
                  <line x1="9" y1="9" x2="15" y2="15"/>
                </svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <line x1="12" y1="16" x2="12" y2="12"/>
                  <line x1="12" y1="8" x2="12.01" y2="8"/>
                </svg>
              </div>
              <div class="alert-content">
                <div class="alert-title">{{ alert.title }}</div>
                <div class="alert-message">{{ alert.message }}</div>
                <button v-if="alert.action" @click="alert.action.handler" class="alert-action-btn">
                  {{ alert.action.text }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 广播通知对话框 -->
    <el-dialog v-model="broadcastDialogVisible" title="发送广播通知" width="500px" class="broadcast-dialog">
      <el-form :model="broadcastForm" label-width="80px">
        <el-form-item label="通知标题">
          <el-input v-model="broadcastForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input v-model="broadcastForm.content" type="textarea" :rows="4" placeholder="请输入通知内容" />
        </el-form-item>
        <el-form-item label="接收对象">
          <el-select v-model="broadcastForm.targetType" style="width: 100%">
            <el-option label="所有用户" value="all" />
            <el-option label="在线用户" value="online" />
            <el-option label="指定用户" value="specific" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="broadcastDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="sendBroadcast" :loading="sending">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminStore } from '../../store/admin.js'
import { monitoringApi } from '../../api/monitoring.js'
import { notificationApi } from '../../api/notification.js'
import { ElMessage } from 'element-plus'

const router = useRouter()
const adminStore = useAdminStore()

const dashboardData = ref({
  seatOverview: null,
  onlineUsers: null,
  todayRevenue: null,
  weeklyRevenue: null,
  monthlyRevenue: null,
  systemHealth: null,
  recentActivities: []
})

const revenuePeriod = ref('today')
const revenueAmount = ref('0.00')
const refreshing = ref(false)
const broadcastDialogVisible = ref(false)
const sending = ref(false)

const broadcastForm = ref({
  title: '',
  content: '',
  targetType: 'all'
})

const recentActivities = ref([])

const systemAlerts = ref([])

const revenuePeriodText = computed(() => {
  const texts = {
    today: '今日',
    week: '本周',
    month: '本月'
  }
  return texts[revenuePeriod.value]
})

const revenueComparison = ref(null)

let refreshInterval = null

const getUtilizationTrend = () => {
  const rate = dashboardData.value.seatOverview?.utilizationRate || 0
  if (rate >= 80) return 'hot'
  if (rate >= 50) return 'up'
  return 'neutral'
}

const loadDashboardData = async () => {
  try {
    const response = await monitoringApi.getDashboard()
    if (response.success) {
      dashboardData.value = response.data
      // 使用真实操作日志数据
      if (response.data.recentActivities && response.data.recentActivities.length > 0) {
        recentActivities.value = response.data.recentActivities
      }
      updateSystemAlerts()
      updateRevenueAmount()
      updateRevenueComparison()
    }
  } catch (error) {
    console.error('Failed to load dashboard data:', error)
  }
}

const refreshAllData = async () => {
  refreshing.value = true
  await loadDashboardData()
  setTimeout(() => {
    refreshing.value = false
  }, 500)
}

const updateRevenueAmount = () => {
  if (revenuePeriod.value === 'today') {
    revenueAmount.value = dashboardData.value.todayRevenue?.totalRevenue?.toFixed(2) || '0.00'
  } else if (revenuePeriod.value === 'week') {
    revenueAmount.value = dashboardData.value.weeklyRevenue?.totalRevenue?.toFixed(2) || '0.00'
  } else if (revenuePeriod.value === 'month') {
    revenueAmount.value = dashboardData.value.monthlyRevenue?.totalRevenue?.toFixed(2) || '0.00'
  } else {
    revenueAmount.value = '0.00'
  }
}

const updateRevenueComparison = () => {
  const monthly = dashboardData.value.monthlyRevenue
  if (monthly && monthly.comparisonPercent !== undefined) {
    revenueComparison.value = {
      trend: monthly.comparisonTrend || 'neutral',
      percent: Math.abs(monthly.comparisonPercent).toFixed(1)
    }
  } else {
    revenueComparison.value = null
  }
}

const loadRevenueData = () => {
  updateRevenueAmount()
}

const updateSystemAlerts = () => {
  const alerts = []

  const expiredCount = dashboardData.value.systemHealth?.expiredOrdersCount || 0
  if (expiredCount > 0) {
    alerts.push({
      id: 'expired',
      type: 'warning',
      title: '过期订单待处理',
      message: `有 ${expiredCount} 个过期订单需要处理`,
      action: {
        text: '立即处理',
        handler: handleExpiredOrders
      }
    })
  }

  const utilizationRate = dashboardData.value.seatOverview?.utilizationRate || 0
  if (utilizationRate > 90) {
    alerts.push({
      id: 'high-utilization',
      type: 'info',
      title: '座位使用率高',
      message: `当前利用率为 ${utilizationRate}%，考虑增加座位`
    })
  }

  systemAlerts.value = alerts
}

const getExpiredOrdersClass = () => {
  const count = dashboardData.value.systemHealth?.expiredOrdersCount || 0
  if (count === 0) return 'success'
  if (count < 10) return 'warning'
  return 'error'
}

const handleExpiredOrders = () => {
  router.push('/admin/orders?filter=expired')
}

const formatSystemTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN')
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  if (isNaN(date.getTime())) return time
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)} 小时前`
  return date.toLocaleDateString('zh-CN')
}

const getAvailablePercent = () => {
  const total = dashboardData.value.seatOverview?.totalSeats || 1
  const available = dashboardData.value.seatOverview?.availableSeats || 0
  return Math.round((available / total) * 100)
}

const getOccupiedPercent = () => {
  const total = dashboardData.value.seatOverview?.totalSeats || 1
  const occupied = dashboardData.value.seatOverview?.occupiedSeats || 0
  return Math.round((occupied / total) * 100)
}

const getReservedPercent = () => {
  const total = dashboardData.value.seatOverview?.totalSeats || 1
  const reserved = dashboardData.value.seatOverview?.reservedSeats || 0
  return Math.round((reserved / total) * 100)
}

const refreshSeatStatus = () => {
  loadDashboardData()
}

const refreshSystemHealth = () => {
  loadDashboardData()
}

const viewAllActivities = () => {
  ElMessage.info('活动日志功能开发中')
}

const showBroadcastDialog = () => {
  broadcastDialogVisible.value = true
}

const sendBroadcast = async () => {
  if (!broadcastForm.value.title || !broadcastForm.value.content) {
    ElMessage.warning('请填写通知标题和内容')
    return
  }

  sending.value = true
  try {
    const data = {
      title: broadcastForm.value.title,
      content: broadcastForm.value.content
    }

    let response
    if (broadcastForm.value.targetType === 'all') {
      response = await notificationApi.broadcastToAllUsers(data)
    } else {
      // online or specific users - for now use broadcast to all
      response = await notificationApi.broadcastToAllUsers(data)
    }

    if (response.success) {
      ElMessage.success('广播通知发送成功')
      broadcastDialogVisible.value = false
      broadcastForm.value = { title: '', content: '', targetType: 'all' }
    } else {
      ElMessage.error(response.message || '发送失败')
    }
  } catch (error) {
    console.error('发送广播通知失败:', error)
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

onMounted(() => {
  loadDashboardData()
  refreshInterval = setInterval(loadDashboardData, 30000)
})

onUnmounted(() => {
  if (refreshInterval) clearInterval(refreshInterval)
})
</script>

<style scoped>
.admin-dashboard-page {
  padding: 0;
}

/* === 顶部欢迎区域 === */
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 28px 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: white;
  position: relative;
  overflow: hidden;
}

.dashboard-header::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

.welcome-section {
  position: relative;
  z-index: 1;
}

.welcome-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50px;
  font-size: 12px;
  margin-bottom: 16px;
}

.welcome-badge svg {
  width: 16px;
  height: 16px;
}

.welcome-section h1 {
  margin: 0 0 8px 0;
  font-size: 26px;
  font-weight: 700;
}

.welcome-subtitle {
  margin: 0;
  opacity: 0.9;
  font-size: 15px;
}

.header-actions {
  display: flex;
  gap: 12px;
  position: relative;
  z-index: 1;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
}

.action-btn svg {
  width: 18px;
  height: 18px;
}

.action-btn.secondary {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.action-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.action-btn.primary {
  background: white;
  color: #667eea;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.15);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.action-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none !important;
}

/* === 核心数据卡片 === */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--accent-color);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.stat-card.total-seats { --accent-color: linear-gradient(90deg, #667eea, #764ba2); }
.stat-card.available-seats { --accent-color: linear-gradient(90deg, #10b981, #34d399); }
.stat-card.occupied-seats { --accent-color: linear-gradient(90deg, #f472b6, #ec4899); }
.stat-card.online-users { --accent-color: linear-gradient(90deg, #3b82f6, #60a5fa); }
.stat-card.today-revenue { --accent-color: linear-gradient(90deg, #f59e0b, #fbbf24); }
.stat-card.utilization-rate { --accent-color: linear-gradient(90deg, #8b5cf6, #a78bfa); }

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  flex-shrink: 0;
}

.stat-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.stat-trend {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-trend svg {
  width: 18px;
  height: 18px;
}

.stat-trend.up {
  background: #d1fae5;
  color: #10b981;
}

.stat-trend.down {
  background: #fee2e2;
  color: #ef4444;
}

.stat-trend.neutral {
  background: #f3f4f6;
  color: #6b7280;
}

.stat-trend.hot {
  background: #fce7f3;
  color: #ec4899;
}

/* === 主要内容区域 === */
.main-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 24px;
}

.dashboard-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid #e5e7eb;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f3f4f6;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-header h3 svg {
  width: 20px;
  height: 20px;
  color: #667eea;
}

.card-action-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: white;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.card-action-btn svg {
  width: 18px;
  height: 18px;
}

.card-action-btn:hover {
  background: #667eea;
  border-color: #667eea;
  color: white;
}

.card-action-btn.text {
  width: auto;
  padding: 8px 12px;
  font-size: 13px;
  background: transparent;
  border: none;
  color: #667eea;
}

.card-action-btn.text:hover {
  background: #f3f4f6;
}

/* === 收入统计 === */
.period-selector {
  display: flex;
  gap: 4px;
  background: #f3f4f6;
  padding: 4px;
  border-radius: 10px;
}

.period-btn {
  padding: 6px 14px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: #6b7280;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.period-btn:hover {
  color: #1f2937;
}

.period-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.revenue-content {
  text-align: center;
  padding: 24px 0;
}

.revenue-amount {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
  margin-bottom: 8px;
}

.revenue-amount .currency {
  font-size: 24px;
  font-weight: 600;
  color: #10b981;
}

.revenue-amount .amount {
  font-size: 40px;
  font-weight: 700;
  color: #10b981;
}

.revenue-period {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 16px;
}

.revenue-comparison {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.trend-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 50px;
  font-size: 13px;
  font-weight: 600;
}

.trend-badge svg {
  width: 14px;
  height: 14px;
}

.trend-badge.up {
  background: #d1fae5;
  color: #10b981;
}

.trend-badge.down {
  background: #fee2e2;
  color: #ef4444;
}

.comparison-text {
  font-size: 13px;
  color: #6b7280;
}

/* === 座位状态 === */
.seat-status-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.seat-status-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
}

.status-indicator.available {
  background: #10b981;
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.5);
}

.status-indicator.occupied {
  background: #ec4899;
  box-shadow: 0 0 8px rgba(236, 72, 153, 0.5);
}

.status-indicator.reserved {
  background: #f59e0b;
  box-shadow: 0 0 8px rgba(245, 158, 11, 0.5);
}

.status-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 80px;
}

.status-label {
  font-size: 13px;
  color: #6b7280;
}

.status-value {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background: #f3f4f6;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.progress-fill.available {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.progress-fill.occupied {
  background: linear-gradient(90deg, #ec4899, #f472b6);
}

.progress-fill.reserved {
  background: linear-gradient(90deg, #f59e0b, #fbbf24);
}

.status-percent {
  font-size: 13px;
  font-weight: 600;
  color: #6b7280;
  min-width: 40px;
  text-align: right;
}

/* === 系统健康 === */
.system-health-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.health-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: #f9fafb;
  border-radius: 12px;
}

.health-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.health-icon svg {
  width: 20px;
  height: 20px;
}

.health-icon.success {
  background: #d1fae5;
  color: #10b981;
}

.health-icon.warning {
  background: #fef3c7;
  color: #f59e0b;
}

.health-icon.error {
  background: #fee2e2;
  color: #ef4444;
}

.health-icon.info {
  background: #e0e7ff;
  color: #667eea;
}

.health-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.health-label {
  font-size: 13px;
  color: #6b7280;
}

.health-status {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

.health-status.success { color: #10b981; }
.health-status.warning { color: #f59e0b; }
.health-status.error { color: #ef4444; }

.health-action-btn {
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
}

.health-action-btn.warning {
  background: #fef3c7;
  color: #f59e0b;
}

.health-action-btn.warning:hover {
  background: #fde68a;
}

/* === 快捷操作 === */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 12px;
  background: #f9fafb;
  border: 1px solid #f3f4f6;
  text-decoration: none;
  color: inherit;
  transition: all 0.3s ease;
}

.action-item:hover {
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  border-color: #667eea40;
  transform: translateY(-2px);
}

.action-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.action-icon svg {
  width: 22px;
  height: 22px;
}

.action-icon.seats {
  background: #e0e7ff;
  color: #667eea;
}

.action-icon.users {
  background: #dbeafe;
  color: #3b82f6;
}

.action-icon.orders {
  background: #fce7f3;
  color: #ec4899;
}

.action-icon.packages {
  background: #fef3c7;
  color: #f59e0b;
}

.action-icon.monitoring {
  background: #d1fae5;
  color: #10b981;
}

.action-icon.admins {
  background: #ede9fe;
  color: #8b5cf6;
}

.action-title {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
}

.action-desc {
  font-size: 12px;
  color: #6b7280;
  margin-top: 2px;
}

/* === 最近活动 === */
.recent-activities {
  max-height: 280px;
  overflow-y: auto;
}

.no-data {
  text-align: center;
  padding: 40px 20px;
  color: #9ca3af;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.no-data svg {
  width: 40px;
  height: 40px;
  opacity: 0.5;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.activity-item {
  display: flex;
  gap: 12px;
  padding: 14px;
  background: #f9fafb;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.activity-item:hover {
  background: #f3f4f6;
}

.activity-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.activity-icon svg {
  width: 18px;
  height: 18px;
}

.activity-icon.order {
  background: #fce7f3;
  color: #ec4899;
}

.activity-icon.user {
  background: #dbeafe;
  color: #3b82f6;
}

.activity-icon.system {
  background: #e0e7ff;
  color: #667eea;
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-weight: 500;
  color: #1f2937;
  font-size: 14px;
}

.activity-desc {
  font-size: 12px;
  color: #6b7280;
  margin-top: 2px;
}

.activity-time {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 4px;
}

/* === 系统提醒 === */
.alerts-card {
  background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
  border-color: #fde68a;
}

.system-alerts {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-item {
  display: flex;
  gap: 14px;
  padding: 16px;
  border-radius: 12px;
  background: white;
  border-left: 4px solid;
}

.alert-item.warning {
  border-left-color: #f59e0b;
}

.alert-item.error {
  border-left-color: #ef4444;
}

.alert-item.info {
  border-left-color: #667eea;
}

.alert-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: #f3f4f6;
}

.alert-icon svg {
  width: 20px;
  height: 20px;
}

.alert-item.warning .alert-icon { color: #f59e0b; }
.alert-item.error .alert-icon { color: #ef4444; }
.alert-item.info .alert-icon { color: #667eea; }

.alert-content {
  flex: 1;
}

.alert-title {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
  margin-bottom: 4px;
}

.alert-message {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 12px;
}

.alert-action-btn {
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  background: #f3f4f6;
  color: #1f2937;
}

.alert-action-btn:hover {
  background: #e5e7eb;
}

/* === 响应式设计 === */
@media (max-width: 1200px) {
  .main-grid {
    grid-template-columns: 1fr;
  }

  .right-column {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
  }

  .right-column .dashboard-card {
    margin-bottom: 0;
  }
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
    padding: 24px;
  }

  .header-actions {
    width: 100%;
  }

  .header-actions .action-btn {
    flex: 1;
    justify-content: center;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .stat-card {
    padding: 16px;
  }

  .stat-value {
    font-size: 22px;
  }

  .stat-icon {
    width: 44px;
    height: 44px;
  }

  .right-column {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: 1fr;
  }
}
</style>
