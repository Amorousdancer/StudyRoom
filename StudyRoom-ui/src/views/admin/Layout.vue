<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <div class="logo-section">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              <path d="M9 12l2 2 4-4"/>
            </svg>
          </div>
          <div class="logo-text">
            <h2>管理控制台</h2>
            <span>StudyRoom Admin</span>
          </div>
        </div>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/admin" class="nav-item" exact>
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="7" height="7"/>
              <rect x="14" y="3" width="7" height="7"/>
              <rect x="14" y="14" width="7" height="7"/>
              <rect x="3" y="14" width="7" height="7"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">仪表板</span>
            <span class="nav-desc">数据概览</span>
          </div>
        </router-link>

        <router-link to="/admin/seats" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <rect x="7" y="7" width="4" height="4" rx="1"/>
              <rect x="13" y="7" width="4" height="4" rx="1"/>
              <rect x="7" y="13" width="4" height="4" rx="1"/>
              <rect x="13" y="13" width="4" height="4" rx="1"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">座位管理</span>
            <span class="nav-desc">座位配置</span>
          </div>
        </router-link>

        <router-link to="/admin/users" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 00-3-3.87"/>
              <path d="M16 3.13a4 4 0 010 7.75"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">用户管理</span>
            <span class="nav-desc">用户数据</span>
          </div>
        </router-link>

        <router-link to="/admin/packages" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/>
              <polyline points="3.27,6.96 12,12.01 20.73,6.96"/>
              <line x1="12" y1="22.08" x2="12" y2="12"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">套餐管理</span>
            <span class="nav-desc">套餐方案</span>
          </div>
        </router-link>

        <router-link to="/admin/orders" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
              <polyline points="14,2 14,8 20,8"/>
              <line x1="16" y1="13" x2="8" y2="13"/>
              <line x1="16" y1="17" x2="8" y2="17"/>
              <polyline points="10,9 9,9 8,9"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">订单管理</span>
            <span class="nav-desc">订单处理</span>
          </div>
        </router-link>

        <router-link to="/admin/monitoring" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">实时监控</span>
            <span class="nav-desc">系统监控</span>
          </div>
        </router-link>

        <router-link to="/admin/reports" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="20" x2="18" y2="10"/>
              <line x1="12" y1="20" x2="12" y2="4"/>
              <line x1="6" y1="20" x2="6" y2="14"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">统计报表</span>
            <span class="nav-desc">数据分析</span>
          </div>
        </router-link>

        <router-link to="/admin/admins" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              <path d="M9 12l2 2 4-4"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">管理员</span>
            <span class="nav-desc">权限管理</span>
          </div>
        </router-link>

        <router-link to="/admin/operation-logs" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12,6 12,12 16,14"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">操作日志</span>
            <span class="nav-desc">系统记录</span>
          </div>
        </router-link>

        <router-link to="/admin/broadcast" class="nav-item">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 01-3.46 0"/>
            </svg>
          </div>
          <div class="nav-text">
            <span class="nav-title">广播通知</span>
            <span class="nav-desc">消息推送</span>
          </div>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="admin-info" @click="router.push('/admin/profile')">
          <div class="admin-avatar">{{ adminInitial }}</div>
          <div class="admin-details">
            <div class="admin-name">{{ adminStore.currentAdminUsername }}</div>
            <div class="admin-role">{{ adminRoleText }}</div>
          </div>
        </div>
        <div class="footer-actions">
          <button @click="router.push('/admin/profile')" class="footer-action-btn profile-btn" title="个人中心">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span>个人中心</span>
          </button>
          <button @click="handleLogout" class="footer-action-btn logout-btn" title="退出登录">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4"/>
              <polyline points="16,17 21,12 16,7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
            <span>退出</span>
          </button>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部栏 -->
      <header class="topbar">
        <div class="topbar-left">
          <h1 class="page-title">{{ currentPageTitle }}</h1>
          <p v-if="currentPageSubtitle" class="page-subtitle">{{ currentPageSubtitle }}</p>
        </div>

        <div class="topbar-right">
          <div class="quick-actions">
            <button @click="refreshCurrentPage" class="action-btn" title="刷新">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23,4 23,10 17,10"/>
                <path d="M20.49 15a9 9 0 11-2.12-9.36L23 10"/>
              </svg>
            </button>
            <button @click="showNotifications" class="action-btn" title="通知">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                <path d="M13.73 21a2 2 0 01-3.46 0"/>
              </svg>
              <span v-if="notificationCount > 0" class="notification-badge">{{ notificationCount }}</span>
            </button>
            <button @click="showSettings" class="action-btn" title="设置">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="3"/>
                <path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-2 2 2 2 0 01-2-2v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83 0 2 2 0 010-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 01-2-2 2 2 0 012-2h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 010-2.83 2 2 0 012.83 0l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 012-2 2 2 0 012 2v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 0 2 2 0 010 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 012 2 2 2 0 01-2 2h-.09a1.65 1.65 0 00-1.51 1z"/>
              </svg>
            </button>
          </div>

          <div class="current-time">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12,6 12,12 16,14"/>
            </svg>
            <span>{{ currentTime }}</span>
          </div>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAdminStore } from '../../store/admin.js'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const adminStore = useAdminStore()

const currentTime = ref('')
const notificationCount = ref(0)

const adminInitial = computed(() => {
  const username = adminStore.currentAdminUsername || 'A'
  return username.charAt(0).toUpperCase()
})

const adminRoleText = computed(() => {
  const role = adminStore.currentAdmin?.role
  return role === 2 ? '超级管理员' : role === 1 ? '普通管理员' : '管理员'
})

const currentPageTitle = computed(() => {
  const titleMap = {
    '/admin': '仪表板',
    '/admin/seats': '座位管理',
    '/admin/users': '用户管理',
    '/admin/packages': '套餐管理',
    '/admin/orders': '订单管理',
    '/admin/monitoring': '实时监控',
    '/admin/reports': '统计报表',
    '/admin/admins': '管理员管理',
    '/admin/profile': '个人中心',
    '/admin/operation-logs': '操作日志',
    '/admin/broadcast': '广播通知'
  }
  return titleMap[route.path] || '管理后台'
})

const currentPageSubtitle = computed(() => {
  const subtitleMap = {
    '/admin': '实时监控自习室运营状态',
    '/admin/seats': '管理所有座位和状态',
    '/admin/users': '管理用户账户和余额',
    '/admin/packages': '管理时长套餐方案',
    '/admin/orders': '查看和处理订单',
    '/admin/monitoring': '实时监控系统状态',
    '/admin/reports': '查看数据分析报表',
    '/admin/admins': '管理管理员权限',
    '/admin/profile': '查看和编辑管理员个人信息',
    '/admin/operation-logs': '查看系统操作记录',
    '/admin/broadcast': '发送通知给用户'
  }
  return subtitleMap[route.path] || ''
})

const updateCurrentTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

const refreshCurrentPage = () => {
  router.go(0)
}

const showNotifications = () => {
  ElMessage.info('通知功能开发中')
}

const showSettings = () => {
  ElMessage.info('设置功能开发中')
}

const handleLogout = () => {
  adminStore.logout()
  ElMessage.success('已退出登录')
  router.push('/admin-login')
}

let timeInterval = null

onMounted(() => {
  updateCurrentTime()
  timeInterval = setInterval(updateCurrentTime, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

/* === 侧边栏 === */
.admin-sidebar {
  width: 280px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  flex-direction: column;
  position: fixed;
  height: 100vh;
  overflow-y: auto;
  z-index: 1000;
  box-shadow: 4px 0 20px rgba(102, 126, 234, 0.3);
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 14px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.logo-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.logo-text h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: white;
}

.logo-text span {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.7);
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* === 导航 === */
.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  border-radius: 12px;
  transition: all 0.3s ease;
  position: relative;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.15);
  color: white;
  transform: translateX(4px);
}

.nav-item.router-link-active {
  background: rgba(255, 255, 255, 0.25);
  color: white;
  font-weight: 500;
}

.nav-item.router-link-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: white;
  border-radius: 0 4px 4px 0;
}

.nav-icon {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-icon svg {
  width: 18px;
  height: 18px;
  color: white;
}

.nav-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-title {
  font-size: 14px;
  font-weight: 500;
}

.nav-desc {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.6);
}

/* === 侧边栏底部 === */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.15);
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
  cursor: pointer;
  margin-bottom: 12px;
  background: rgba(255, 255, 255, 0.1);
}

.admin-info:hover {
  background: rgba(255, 255, 255, 0.2);
}

.admin-avatar {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.25);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 16px;
  flex-shrink: 0;
}

.admin-details {
  flex: 1;
}

.admin-name {
  font-size: 14px;
  font-weight: 600;
  color: white;
}

.admin-role {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 2px;
}

.footer-actions {
  display: flex;
  gap: 8px;
}

.footer-action-btn {
  flex: 1;
  padding: 10px 12px;
  border-radius: 10px;
  color: white;
  font-size: 12px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
  border: none;
  background: transparent;
}

.footer-action-btn svg {
  width: 18px;
  height: 18px;
}

.footer-action-btn.profile-btn {
  background: rgba(255, 255, 255, 0.15);
}

.footer-action-btn.profile-btn:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.footer-action-btn.logout-btn {
  background: rgba(255, 255, 255, 0.1);
}

.footer-action-btn.logout-btn:hover {
  background: rgba(239, 68, 68, 0.5);
  transform: translateY(-2px);
}

/* === 主内容区 === */
.main-content {
  flex: 1;
  margin-left: 280px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

/* === 顶部栏 === */
.topbar {
  background: white;
  padding: 20px 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.topbar-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
}

.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.quick-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  background: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  position: relative;
  color: #6b7280;
}

.action-btn svg {
  width: 20px;
  height: 20px;
}

.action-btn:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.notification-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: #ef4444;
  color: white;
  font-size: 10px;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.current-time {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
  padding: 10px 16px;
  background: #f3f4f6;
  border-radius: 10px;
}

.current-time svg {
  width: 18px;
  height: 18px;
  color: #667eea;
}

/* === 内容区域 === */
.content {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
}

/* === 页面过渡动画 === */
.page-enter-active,
.page-leave-active {
  transition: all 0.3s ease;
}

.page-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* === 响应式设计 === */
@media (max-width: 1200px) {
  .admin-sidebar {
    width: 240px;
  }

  .main-content {
    margin-left: 240px;
  }

  .nav-desc {
    display: none;
  }
}

@media (max-width: 1024px) {
  .admin-sidebar {
    width: 80px;
  }

  .main-content {
    margin-left: 80px;
  }

  .logo-text,
  .nav-text,
  .admin-details,
  .footer-action-btn span {
    display: none;
  }

  .sidebar-header {
    padding: 16px;
  }

  .logo-icon {
    width: 40px;
    height: 40px;
  }

  .nav-item {
    justify-content: center;
    padding: 14px;
  }

  .nav-icon {
    width: 40px;
    height: 40px;
  }

  .admin-info {
    justify-content: center;
    padding: 8px;
  }

  .admin-avatar {
    width: 40px;
    height: 40px;
  }

  .footer-actions {
    flex-direction: column;
  }

  .footer-action-btn {
    padding: 12px;
  }
}

@media (max-width: 768px) {
  .admin-sidebar {
    transform: translateX(-100%);
    transition: transform 0.3s ease;
    width: 280px;
  }

  .admin-sidebar.mobile-open {
    transform: translateX(0);
  }

  .main-content {
    margin-left: 0;
  }

  .topbar {
    padding: 16px;
    flex-wrap: wrap;
    gap: 12px;
  }

  .page-title {
    font-size: 20px;
  }

  .current-time {
    display: none;
  }

  .content {
    padding: 16px;
  }

  .logo-text,
  .nav-text,
  .admin-details,
  .footer-action-btn span {
    display: block;
  }

  .nav-item {
    justify-content: flex-start;
    padding: 14px 16px;
  }
}

/* === 滚动条样式 === */
.admin-sidebar::-webkit-scrollbar {
  width: 6px;
}

.admin-sidebar::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
}

.admin-sidebar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.admin-sidebar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}
</style>
