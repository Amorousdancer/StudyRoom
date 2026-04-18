<template>
  <nav class="navbar">
    <div class="nav-container">
      <router-link to="/" class="nav-logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2L2 7l10 5 10-5-10 5z"/>
            <circle cx="12" cy="12" r="3"/>
          </svg>
        </div>
        <span class="logo-text">StudyRoom</span>
      </router-link>

      <div class="nav-menu">
        <router-link to="/seats" class="nav-item" v-if="userStore.isLoggedIn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="18" height="18" rx="2"/>
            <circle cx="8.5" cy="8.5" r="1.5"/>
            <circle cx="15.5" cy="8.5" r="1.5"/>
            <circle cx="8.5" cy="15.5" r="1.5"/>
          </svg>
          <span>座位预约</span>
        </router-link>

        <router-link to="/my-seat" class="nav-item" v-if="userStore.isLoggedIn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 21l-7-5-7 5V5a2 2 0 012-2h10a2 2 0 012 2z"/>
          </svg>
          <span>我的座位</span>
        </router-link>

        <router-link to="/notifications" class="nav-item nav-item-notification" v-if="userStore.isLoggedIn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"/>
          </svg>
          <span>消息通知</span>
          <span v-if="showBadge" class="notification-badge">{{ displayCount }}</span>
        </router-link>

        <!-- 用户菜单 -->
        <div class="user-menu" v-if="userStore.isLoggedIn">
          <button @click="showUserMenu = !showUserMenu" class="user-menu-button">
            <div class="user-avatar">
              {{ userInitial }}
            </div>
            <span class="user-name">{{ userStore.currentUsername }}</span>
            <svg class="dropdown-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M6 9l6 6 6-6"/>
            </svg>
          </button>

          <!-- 下拉菜单 -->
          <div v-if="showUserMenu" class="user-dropdown">
            <div class="dropdown-header">
              <div class="dropdown-avatar">{{ userInitial }}</div>
              <div class="dropdown-info">
                <div class="dropdown-username">{{ userStore.currentUsername }}</div>
                <div class="dropdown-email">{{ userEmail }}</div>
              </div>
            </div>
            <div class="dropdown-divider"></div>
            <router-link to="/profile" class="dropdown-item" @click="showUserMenu = false">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
              <span>个人中心</span>
            </router-link>            <button @click="handleSwitchAccount" class="dropdown-item dropdown-item-logout">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4"/>
                <polyline points="16 17 21 12 16 7"/>
                <line x1="21" y1="12" x2="9" y2="12"/>
              </svg>
              <span>切换账号</span>
            </button>
          </div>
        </div>

        <!-- 主题切换按钮 -->
        <button @click="toggleTheme" class="theme-toggle-btn" v-if="userStore.isLoggedIn" title="切换主题">
          <svg v-if="!isDark" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="5"></circle>
            <line x1="12" y1="1" x2="12" y2="3"></line>
            <line x1="12" y1="21" x2="12" y2="23"></line>
            <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line>
            <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line>
            <line x1="1" y1="12" x2="3" y2="12"></line>
            <line x1="21" y1="12" x2="23" y2="12"></line>
            <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line>
            <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line>
          </svg>
          <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 12.79A9 9 0 1111.21 3 7 7 0 0021 12.79z"></path>
          </svg>
        </button>

        <template v-if="!userStore.isLoggedIn">
          <router-link to="/login" class="nav-item">登录</router-link>
          <router-link to="/register">
            <button class="btn btn-primary">开始使用</button>
          </router-link>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user.js'
import { useNotifications } from '../composables/useNotifications.js'
import { useTheme } from '../composables/useTheme.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const { displayCount, showBadge, startAutoRefresh, stopAutoRefresh } = useNotifications()
const { toggleTheme, isDark } = useTheme()

const showUserMenu = ref(false)

// 用户头像首字母
const userInitial = computed(() => {
  return userStore.currentUsername?.charAt(0).toUpperCase() || 'U'
})

// 用户邮箱
const userEmail = computed(() => {
  return userStore.currentUser?.email || '未设置邮箱'
})

// 切换账号
const handleSwitchAccount = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出当前账号吗？',
      '切换账号',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 执行退出登录，同时清除可能存在的管理员状态
    userStore.logout()
    const { useAdminStore } = await import('../store/admin.js')
    const adminStore = useAdminStore()
    adminStore.logout()

    showUserMenu.value = false
    ElMessage.success('已退出登录')

    // 跳转到登录页面
    router.push('/login')
  } catch (error) {
    // 用户取消操作
  }
}

// 点击其他地方关闭菜单
const handleClickOutside = (event) => {
  const userMenu = document.querySelector('.user-menu')
  if (userMenu && !userMenu.contains(event.target)) {
    showUserMenu.value = false
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    startAutoRefresh()
  }
  // 添加全局点击事件监听
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  stopAutoRefresh()
  // 移除全局点击事件监听
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
/* 导航栏 */
.navbar {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.navbar:hover {
  background: rgba(255, 255, 255, 0.15);
}

.nav-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 1rem 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.nav-logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  text-decoration: none;
  transition: transform 0.3s ease;
}

.nav-logo:hover {
  transform: scale(1.05);
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.logo-icon svg {
  width: 24px;
  height: 24px;
}

.logo-text {
  font-size: 1.5rem;
  font-weight: 700;
  color: white;
  letter-spacing: -0.02em;
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.625rem 1rem;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 0.875rem;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s ease;
  background: none;
  border: none;
  cursor: pointer;
  position: relative;
}

.nav-item svg {
  width: 18px;
  height: 18px;
}

.nav-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
  transform: translateY(-1px);
}

.nav-item.router-link-active {
  color: white;
  background: rgba(255, 255, 255, 0.15);
  font-weight: 600;
}

/* 通知红点样式 */
.nav-item-notification {
  position: relative;
}

.notification-badge {
  position: absolute;
  top: 0.25rem;
  right: 0.25rem;
  min-width: 1.25rem;
  height: 1.25rem;
  padding: 0 0.375rem;
  background: linear-gradient(135deg, #f5576c 0%, #f093fb 100%);
  color: white;
  font-size: 0.625rem;
  font-weight: 700;
  border-radius: 0.625rem;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(245, 87, 108, 0.4);
  animation: badgePulse 2s ease-in-out infinite;
}

@keyframes badgePulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 2px 8px rgba(245, 87, 108, 0.4);
  }
  50% {
    transform: scale(1.1);
    box-shadow: 0 4px 12px rgba(245, 87, 108, 0.6);
  }
}

/* 用户菜单 */
.user-menu {
  position: relative;
}

.user-menu-button {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-menu-button:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-1px);
}

.user-avatar {
  width: 2rem;
  height: 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  font-weight: 700;
  color: white;
}

.user-name {
  font-size: 0.875rem;
  font-weight: 600;
  color: white;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  width: 1rem;
  height: 1rem;
  color: white;
  transition: transform 0.3s ease;
}

.user-menu-button:hover .dropdown-icon {
  transform: rotate(180deg);
}

/* 用户下拉菜单 */
.user-dropdown {
  position: absolute;
  top: calc(100% + 0.5rem);
  right: 0;
  min-width: 280px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  animation: dropdownSlideIn 0.3s ease;
  z-index: 1001;
}

@keyframes dropdownSlideIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dropdown-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.dropdown-avatar {
  width: 3rem;
  height: 3rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
  font-weight: 800;
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.dropdown-info {
  flex: 1;
  overflow: hidden;
}

.dropdown-username {
  font-size: 1rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 0.25rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-email {
  font-size: 0.875rem;
  color: #64748b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-divider {
  height: 1px;
  background: rgba(0, 0, 0, 0.05);
  margin: 0;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  width: 100%;
  padding: 0.875rem 1.25rem;
  background: none;
  border: none;
  text-align: left;
  text-decoration: none;
  font-size: 0.875rem;
  font-weight: 500;
  color: #475569;
  cursor: pointer;
  transition: all 0.2s ease;
}

.dropdown-item:hover {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.dropdown-item svg {
  width: 1.25rem;
  height: 1.25rem;
  flex-shrink: 0;
}

.dropdown-item-logout {
  color: #ef4444;
}

.dropdown-item-logout:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

/* 管理后台菜单项样式 */
.dropdown-item-admin {
  color: #64748b;
  font-size: 0.8125rem;
  padding: 0.75rem 1.25rem;
  opacity: 0.8;
}

.dropdown-item-admin svg {
  width: 1rem;
  height: 1rem;
}

.dropdown-item-admin:hover {
  background: rgba(100, 116, 139, 0.1);
  color: #475569;
  opacity: 1;
}

/* 主题切换按钮 */
.theme-toggle-btn {
  width: 2.5rem;
  height: 2.5rem;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  margin-left: 0.5rem;
  padding: 0;
}

.theme-toggle-btn:hover {
  transform: scale(1.1);
  background: rgba(255, 255, 255, 0.25);
}

.theme-toggle-btn svg {
  width: 1.25rem;
  height: 1.25rem;
  stroke: currentColor;
  stroke-width: 2;
  stroke-linecap: round;
  stroke-linejoin: round;
  fill: none;
  display: block;
}

/* 确保SVG图标在暗色模式下也可见 */
.navbar.dark-mode .theme-toggle-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.navbar.dark-mode .theme-toggle-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 暗色模式样式 */
.navbar :deep(.dark-mode) {
  background: rgba(15, 23, 42, 0.95);
  border-bottom-color: rgba(255, 255, 255, 0.1);
}

.navbar.dark-mode {
  background: rgba(15, 23, 42, 0.95);
  border-bottom-color: rgba(255, 255, 255, 0.1);
}

.navbar.dark-mode:hover {
  background: rgba(15, 23, 42, 1);
}

.navbar.dark-mode .logo-text {
  color: white;
}

.navbar.dark-mode .nav-item {
  color: rgba(255, 255, 255, 0.85);
}

.navbar.dark-mode .nav-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.navbar.dark-mode .nav-item.router-link-active {
  color: white;
  background: rgba(255, 255, 255, 0.15);
}

/* 用户菜单暗色模式 */
.navbar.dark-mode .user-menu-button {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.navbar.dark-mode .user-menu-button:hover {
  background: rgba(255, 255, 255, 0.2);
}

.navbar.dark-mode .user-dropdown {
  background: rgba(30, 41, 59, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.4);
}

.navbar.dark-mode .dropdown-header {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.navbar.dark-mode .dropdown-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.navbar.dark-mode .dropdown-username {
  color: #f1f5f9;
}

.navbar.dark-mode .dropdown-email {
  color: rgba(255, 255, 255, 0.6);
}

.navbar.dark-mode .dropdown-divider {
  background: rgba(255, 255, 255, 0.05);
}

.navbar.dark-mode .dropdown-item {
  color: rgba(255, 255, 255, 0.8);
}

.navbar.dark-mode .dropdown-item:hover {
  background: rgba(102, 126, 234, 0.2);
  color: #a78bfa;
}

.navbar.dark-mode .dropdown-item-logout {
  color: #f87171;
}

.navbar.dark-mode .dropdown-item-logout:hover {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

/* 管理后台菜单项暗色模式 */
.navbar.dark-mode .dropdown-item-admin {
  color: rgba(255, 255, 255, 0.5);
}

.navbar.dark-mode .dropdown-item-admin:hover {
  background: rgba(100, 116, 139, 0.15);
  color: rgba(255, 255, 255, 0.7);
}

/* 按钮样式 */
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

.btn-primary {
  background: white;
  color: #667eea;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 255, 255, 0.3);
}

/* 响应式 */
@media (max-width: 768px) {
  .nav-menu {
    gap: 0.25rem;
  }

  .nav-item span {
    display: none;
  }

  .nav-item {
    padding: 0.625rem;
  }

  .user-name {
    display: none;
  }

  .user-dropdown {
    min-width: 260px;
    right: -1rem;
  }

  .navbar.dark-mode .user-dropdown {
    right: -1rem;
  }
}
</style>
