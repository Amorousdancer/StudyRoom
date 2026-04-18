<template>
  <div class="home-page" :class="{ 'dark-mode': isDark }">
    <!-- 动态背景 -->
    <div class="animated-bg">
      <div class="bg-gradient bg-gradient-1"></div>
      <div class="bg-gradient bg-gradient-2"></div>
      <div class="bg-gradient bg-gradient-3"></div>
    </div>

    <!-- 导航栏 -->
    <UserNavbar />

    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-container">
        <div class="hero-content">
          <div class="hero-left">
            <div class="hero-badges">
              <span class="badge badge-purple">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
                </svg>
                智能预约
              </span>
              <span class="badge badge-green">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                实时监控
              </span>
            </div>

            <h1 class="hero-title">
              打造你的
              <span class="gradient-text">专属学习空间</span>
            </h1>

            <p class="hero-description">
              体验现代化智能学习环境。实时座位管理、灵活预约系统、
              数据分析报告，让每一次学习都高效专注。
            </p>

            <div class="hero-actions">
              <router-link to="/seats" v-if="userStore.isLoggedIn" class="btn btn-large btn-primary">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="3" width="18" height="18" rx="2"/>
                  <circle cx="8.5" cy="8.5" r="1.5"/>
                  <path d="M21 15l-5-5M5 10l5 5"/>
                </svg>
                立即预约座位
              </router-link>

              <router-link to="/login" v-else class="btn btn-large btn-primary">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
                </svg>
                立即开始
              </router-link>

              <router-link to="/my-seat" v-if="userStore.isLoggedIn" class="btn btn-large btn-secondary">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12,6 12,12 16,14"/>
                </svg>
                查看我的座位
              </router-link>
            </div>
          </div>

          <div class="hero-right">
            <div class="stats-card">
              <div class="stats-header">
                <div class="stats-title">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="3" width="18" height="18" rx="2"/>
                    <circle cx="8.5" cy="8.5" r="1.5"/>
                    <path d="M21 15l-5-5M5 10l5 5"/>
                  </svg>
                  实时数据
                </div>
                <div class="stats-status">
                  <span class="status-dot"></span>
                  <span>在线</span>
                </div>
              </div>

              <div class="stats-date">{{ currentDate }}</div>

              <div class="stats-grid">
                <div class="stat-card stat-card-success">
                  <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/>
                      <polyline points="22,4 12,14.01 9,11.01"/>
                    </svg>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ availableSeats }}</div>
                    <div class="stat-label">可用座位</div>
                  </div>
                </div>

                <div class="stat-card stat-card-warning">
                  <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <circle cx="12" cy="12" r="10"/>
                      <polyline points="12,6 12,12 16,14"/>
                    </svg>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ inUseSeats }}</div>
                    <div class="stat-label">使用中</div>
                  </div>
                </div>

                <div class="stat-card stat-card-info">
                  <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                    </svg>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ reservedSeats }}</div>
                    <div class="stat-label">预约人数</div>
                  </div>
                </div>
              </div>

              <div class="utilization-card">
                <div class="utilization-bar">
                  <div class="utilization-fill" :style="{ width: utilizationRate + '%' }"></div>
                </div>
                <div class="utilization-text">
                  <span>座位利用率</span>
                  <span class="utilization-value">{{ utilizationRate }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 特性展示 -->
    <section class="features-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">为什么选择 StudyRoom</h2>
          <p class="section-subtitle">专业的学习空间管理解决方案</p>
        </div>

        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon feature-icon-blue">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2"/>
                <circle cx="8.5" cy="8.5" r="1.5"/>
                <path d="M21 15l-5-5M5 10l5 5"/>
              </svg>
            </div>
            <h3 class="feature-title">智能预约</h3>
            <p class="feature-desc">实时座位状态查看，一键快速预约，告别排队等待</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon feature-icon-purple">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 2L2 7l10 5 10-5-10 5z"/>
                <path d="M2 17l10 5 10-5"/>
                <path d="M2 12l10 5 10-5"/>
              </svg>
            </div>
            <h3 class="feature-title">灵活管理</h3>
            <p class="feature-desc">支持延长、缩短使用时间，满足不同学习需求</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon feature-icon-orange">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
              </svg>
            </div>
            <h3 class="feature-title">高效便捷</h3>
            <p class="feature-desc">简洁直观的界面设计，流畅的操作体验</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon feature-icon-green">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              </svg>
            </div>
            <h3 class="feature-title">安全可靠</h3>
            <p class="feature-desc">数据加密传输，全方位保护用户隐私安全</p>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA 区域 -->
    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <h2 class="cta-title">准备好开始高效学习了吗？</h2>
          <p class="cta-description">立即加入我们，体验智能化的学习空间管理服务</p>
          <router-link to="/login" v-if="!userStore.isLoggedIn">
            <button class="btn btn-large btn-primary">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
              </svg>
              立即开始
            </button>
          </router-link>
          <router-link to="/seats" v-else>
            <button class="btn btn-large btn-primary">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2"/>
                <circle cx="8.5" cy="8.5" r="1.5"/>
                <path d="M21 15l-5-5M5 10l5 5"/>
              </svg>
              预约座位
            </button>
          </router-link>
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-brand">
            <div class="footer-logo">
              <div class="footer-logo-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2L2 7l10 5 10-5-10 5z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
              </div>
              <span class="footer-logo-text">StudyRoom</span>
            </div>
            <p class="footer-desc">现代化的智能学习空间管理系统</p>
          </div>

          <div class="footer-links">
            <router-link to="/seats">座位预约</router-link>
            <router-link to="/my-seat">我的座位</router-link>
            <router-link to="/profile">个人中心</router-link>
            <span class="footer-divider">|</span>
            <router-link to="/help">帮助中心</router-link>
            <router-link to="/contact">联系我们</router-link>
            <router-link to="/feedback">反馈建议</router-link>
            <span class="footer-divider">|</span>
            <router-link to="/about">关于我们</router-link>
            <router-link to="/terms">使用条款</router-link>
            <router-link to="/privacy">隐私政策</router-link>
            <span class="footer-divider" v-if="!userStore.isLoggedIn">|</span>
            <router-link v-if="!userStore.isLoggedIn" to="/admin-login" class="admin-entry-link">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
                <path d="M12 15a3 3 0 100-6 3 3 0 000 6z"/>
                <path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-2 2 2 2 0 01-2-2v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83 0 2 2 0 010-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 01-2-2 2 2 0 012-2h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 010-2.83 2 2 0 012.83 0l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 012-2 2 2 0 012 2v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 0 2 2 0 010 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 012 2 2 2 0 01-2 2h-.09a1.65 1.65 0 00-1.51 1z"/>
              </svg>
              管理入口
            </router-link>
          </div>
        </div>

        <div class="footer-bottom">
          <p>&copy; 2026 StudyRoom. All rights reserved.</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../store/user.js'
import { useTheme } from '../../composables/useTheme.js'
import { seatApi } from '../../api/seat.js'
import UserNavbar from '../../components/UserNavbar.vue'

const userStore = useUserStore()
const { isDark } = useTheme()

// 统计数据
const availableSeats = ref(0)
const inUseSeats = ref(0)
const reservedSeats = ref(0)
const utilizationRate = ref(0)

// 当前日期
const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })
})

onMounted(async () => {
  // 加载实际座位数据
  try {
    const response = await seatApi.getSeats()
    if (response.success) {
      const seats = response.data || []
      // 正确统计座位状态
      // 0=空闲(可用)，1=已预约，2=使用中
      availableSeats.value = seats.filter(s => s.status === 0).length
      inUseSeats.value = seats.filter(s => s.status === 2).length
      reservedSeats.value = seats.filter(s => s.status === 1).length

      // 利用率 = (使用中 + 已预约) / 总座位数
      const occupiedSeats = inUseSeats.value + reservedSeats.value
      utilizationRate.value = seats.length > 0 ? Math.round((occupiedSeats / seats.length) * 100) : 0

      console.log('座位统计:', {
        总座位数: seats.length,
        可用座位: availableSeats.value,
        使用中: inUseSeats.value,
        已预约: reservedSeats.value,
        占用座位: occupiedSeats,
        利用率: utilizationRate.value + '%'
      })
    }
  } catch (error) {
    console.error('加载座位数据失败:', error)
    // 设置默认值避免显示错误
    availableSeats.value = 0
    inUseSeats.value = 0
    reservedSeats.value = 0
    utilizationRate.value = 0
  }
})
</script>

<style scoped>
@import '../../styles/vibrant-gradient-system.css';

/* === 基础布局 === */
.home-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow-x: hidden;
}

/* === 动画背景 === */
.animated-bg {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
  overflow: hidden;
}

.bg-gradient {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: float 20s infinite ease-in-out;
}

.bg-gradient-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  top: -200px;
  right: -200px;
  animation-delay: 0s;
}

.bg-gradient-2 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  bottom: -150px;
  left: -150px;
  animation-delay: -7s;
}

.bg-gradient-3 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -14s;
}

/* === Hero 区域 === */
.hero-section {
  position: relative;
  z-index: 1;
  padding-top: 120px;
  padding-bottom: 80px;
  min-height: 100vh;
  display: flex;
  align-items: center;
}

.hero-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 2rem;
}

.hero-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4rem;
  align-items: center;
}

.hero-left {
  animation: slideUp 0.8s ease-out;
}

.hero-badges {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 2rem;
}

.badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  font-size: 0.875rem;
  font-weight: 600;
  border-radius: 50px;
  backdrop-filter: blur(10px);
  animation: fadeIn 0.6s ease-out;
}

.badge svg {
  width: 16px;
  height: 16px;
}

.badge-purple {
  background: rgba(139, 92, 246, 0.2);
  color: white;
  border: 1px solid rgba(139, 92, 246, 0.3);
}

.badge-green {
  background: rgba(16, 185, 129, 0.2);
  color: white;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.hero-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 800;
  line-height: 1.1;
  color: white;
  margin-bottom: 1.5rem;
  letter-spacing: -0.03em;
}

.gradient-text {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-description {
  font-size: 1.125rem;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 2rem;
  max-width: 500px;
}

.hero-actions {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 0.625rem;
  padding: 0.875rem 1.75rem;
  font-size: 1rem;
  font-weight: 600;
  border-radius: 12px;
  border: none;
  cursor: pointer;
  text-decoration: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.1);
}

.btn svg {
  width: 20px;
  height: 20px;
}

.btn-large {
  padding: 1rem 2rem;
  font-size: 1.125rem;
}

.btn-primary {
  background: white;
  color: #667eea;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 255, 255, 0.3);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

/* === Hero 右侧统计卡片 === */
.hero-right {
  animation: scaleIn 0.8s ease-out;
}

.stats-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px) saturate(180%);
  border-radius: 24px;
  padding: 2rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.stats-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1rem;
}

.stats-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.25rem;
  font-weight: 700;
  color: #1e293b;
}

.stats-title svg {
  width: 24px;
  height: 24px;
  color: #667eea;
}

.stats-status {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: #64748b;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #10b981;
  border-radius: 50%;
  animation: pulse 2s ease-in-out infinite;
}

.stats-date {
  font-size: 0.875rem;
  color: #64748b;
  margin-bottom: 1.5rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 2rem;
}

.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 1.25rem;
  border-radius: 16px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 0.75rem;
  color: white;
}

.stat-icon svg {
  width: 24px;
  height: 24px;
}

.stat-card-success .stat-icon {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.stat-card-warning .stat-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-card-info .stat-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.stat-info {
  text-align: center;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 0.25rem;
}

.stat-label {
  font-size: 0.75rem;
  color: #64748b;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.utilization-card {
  padding: 1.5rem;
  background: #f8fafc;
  border-radius: 16px;
}

.utilization-bar {
  height: 8px;
  background: #e2e8f0;
  border-radius: 50px;
  overflow: hidden;
  margin-bottom: 0.75rem;
}

.utilization-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 50px;
  transition: width 0.5s ease;
  position: relative;
}

.utilization-fill::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  animation: shimmer 2s infinite;
}

.utilization-text {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.875rem;
}

.utilization-text span:first-child {
  color: #64748b;
}

.utilization-value {
  font-weight: 700;
  color: #667eea;
}

/* === 特性展示 === */
.features-section {
  position: relative;
  z-index: 1;
  padding: 6rem 0;
  background: rgba(255, 255, 255, 0.98);
}

.section-header {
  text-align: center;
  margin-bottom: 4rem;
}

.section-title {
  font-size: clamp(2rem, 5vw, 3rem);
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 1rem;
  letter-spacing: -0.02em;
}

.section-subtitle {
  font-size: 1.125rem;
  color: #64748b;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
}

.feature-card {
  padding: 2rem;
  background: white;
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
  animation: fadeInUp 0.6s ease-out backwards;
}

.feature-card:nth-child(1) { animation-delay: 0.1s; }
.feature-card:nth-child(2) { animation-delay: 0.2s; }
.feature-card:nth-child(3) { animation-delay: 0.3s; }
.feature-card:nth-child(4) { animation-delay: 0.4s; }

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border-color: #667eea;
}

.feature-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1.5rem;
}

.feature-icon svg {
  width: 28px;
  height: 28px;
  color: white;
}

.feature-icon-blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.feature-icon-purple {
  background: linear-gradient(135deg, #a855f7 0%, #7c3aed 100%);
}

.feature-icon-orange {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.feature-icon-green {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.feature-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 0.75rem;
}

.feature-desc {
  font-size: 1rem;
  line-height: 1.6;
  color: #64748b;
}

/* === CTA 区域 === */
.cta-section {
  position: relative;
  z-index: 1;
  padding: 6rem 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  text-align: center;
}

.cta-content {
  max-width: 600px;
  margin: 0 auto;
}

.cta-title {
  font-size: clamp(2rem, 5vw, 3rem);
  font-weight: 800;
  color: white;
  margin-bottom: 1rem;
}

.cta-description {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 2rem;
  line-height: 1.6;
}

/* === 页脚 === */
.footer {
  position: relative;
  z-index: 1;
  background: #0f172a;
  color: rgba(255, 255, 255, 0.8);
  padding: 4rem 0 2rem;
}

.footer-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2rem;
  margin-bottom: 2rem;
}

.footer-brand {
  max-width: 300px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.footer-logo-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-logo-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.footer-logo-text {
  font-size: 1.25rem;
  font-weight: 700;
  color: white;
}

.footer-desc {
  font-size: 0.875rem;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.6);
}

.footer-links {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 0.75rem 1rem;
}

.footer-links > * {
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  font-size: 0.875rem;
  transition: color 0.3s ease;
  white-space: nowrap;
}

.footer-links > *:hover {
  color: white;
}

.footer-divider {
  color: rgba(255, 255, 255, 0.3);
  font-size: 0.75rem;
}

.admin-entry-link {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: rgba(255, 255, 255, 0.4);
  font-size: 0.8125rem;
  opacity: 0.7;
  transition: all 0.3s ease;
}

.admin-entry-link svg {
  width: 14px;
  height: 14px;
}

.admin-entry-link:hover {
  color: rgba(255, 255, 255, 0.7);
  opacity: 1;
}

.home-page.dark-mode .admin-entry-link {
  color: rgba(255, 255, 255, 0.3);
}

.home-page.dark-mode .admin-entry-link:hover {
  color: rgba(255, 255, 255, 0.6);
}

.footer-bottom {
  padding-top: 2rem;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  text-align: center;
}

.footer-bottom p {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

/* === 动画 === */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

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

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

@keyframes shimmer {
  to {
    transform: translateX(100%);
  }
}

/* === 响应式 === */
@media (max-width: 1024px) {
  .hero-content {
    grid-template-columns: 1fr;
    gap: 3rem;
  }

  .hero-right {
    order: -1;
  }
}

@media (max-width: 768px) {
  .nav-item span {
    display: none;
  }

  .hero-actions {
    flex-direction: column;
  }

  .btn {
    width: 100%;
    justify-content: center;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .hero-badges {
    flex-direction: column;
  }

  .badge {
    width: 100%;
  }
}

/* === 暗色模式 === */
.home-page.dark-mode {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #1a1a2e 100%);
  position: relative;
}

.home-page.dark-mode::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(ellipse at 30% 20%, rgba(102, 126, 234, 0.08) 0%, transparent 50%),
    radial-gradient(ellipse at 70% 80%, rgba(118, 75, 162, 0.06) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.home-page.dark-mode .animated-bg .bg-gradient {
  opacity: 0.1;
}

.home-page.dark-mode .stats-card {
  background: rgba(30, 41, 59, 0.85);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.home-page.dark-mode .stats-header {
  border-color: rgba(255, 255, 255, 0.1);
}

.home-page.dark-mode .stats-title {
  color: #cbd5e1;
}

.home-page.dark-mode .stat-number,
.home-page.dark-mode .stat-value {
  color: #f8fafc;
}

.home-page.dark-mode .stat-label {
  color: #94a3b8;
}

.home-page.dark-mode .utilization-card {
  background: rgba(15, 23, 42, 0.5);
}

.home-page.dark-mode .utilization-bar {
  background: rgba(255, 255, 255, 0.1);
}

.home-page.dark-mode .utilization-text span:first-child {
  color: #94a3b8;
}

.home-page.dark-mode .features-section {
  background: rgba(30, 41, 59, 0.4);
}

.home-page.dark-mode .section-title {
  color: #f8fafc;
}

.home-page.dark-mode .section-subtitle {
  color: #94a3b8;
}

.home-page.dark-mode .feature-card {
  background: rgba(30, 41, 59, 0.85);
  border-color: rgba(255, 255, 255, 0.1);
}

.home-page.dark-mode .feature-card:hover {
  background: rgba(30, 41, 59, 0.95);
  border-color: rgba(102, 126, 234, 0.3);
}

.home-page.dark-mode .feature-title {
  color: #f8fafc;
}

.home-page.dark-mode .feature-desc {
  color: #94a3b8;
}

.home-page.dark-mode .cta-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.home-page.dark-mode .cta-title {
  color: white;
}

.home-page.dark-mode .cta-description {
  color: rgba(255, 255, 255, 0.9);
}

.home-page.dark-mode .footer {
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%);
}

.home-page.dark-mode .footer-desc {
  color: #94a3b8;
}

.home-page.dark-mode .footer-links > * {
  color: #94a3b8;
}

.home-page.dark-mode .footer-links > *:hover {
  color: #f8fafc;
}

.home-page.dark-mode .footer-bottom {
  border-color: rgba(255, 255, 255, 0.08);
}

</style>
