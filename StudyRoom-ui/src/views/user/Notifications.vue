<template>
  <div class="notifications-page" :class="{ 'dark-mode': isDark }">
    <!-- 导航栏 -->
    <UserNavbar />

    <!-- 主内容区 -->
    <main class="main-content">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <h1 class="page-title">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"/>
            </svg>
            消息通知
          </h1>
          <p class="page-subtitle">查看您的自习室活动动态</p>
          <button
            @click="markAllAsRead"
            :disabled="loading || unreadCount === 0"
            class="action-btn"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            全部标记为已读
          </button>
          <button
            @click="deleteAllNotifications"
            :disabled="loading || notifications.length === 0"
            class="action-btn action-btn-danger"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
            </svg>
            清空所有通知
          </button>
        </div>

        <!-- 统计卡片 -->
        <div class="stats-grid">
          <div class="stat-card glass-effect">
            <div class="stat-icon stat-icon-total">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"/>
              </svg>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ totalCount }}</div>
              <div class="stat-label">全部通知</div>
            </div>
          </div>

          <div class="stat-card glass-effect">
            <div class="stat-icon stat-icon-unread">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"/>
              </svg>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ unreadCount }}</div>
              <div class="stat-label">未读消息</div>
            </div>
          </div>

          <div class="stat-card glass-effect">
            <div class="stat-icon stat-icon-read">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
              </svg>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ readCount }}</div>
              <div class="stat-label">已读消息</div>
            </div>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <p class="loading-text">加载通知中...</p>
        </div>

        <!-- 空状态 -->
        <div v-else-if="notifications.length === 0" class="empty-state">
          <div class="empty-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"/>
            </svg>
          </div>
          <h3>暂无通知</h3>
          <p>您已阅读所有消息！</p>
          <router-link to="/seats">
            <button class="cta-btn gradient-bg-primary">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 6v6m0 0v6m0-6h6m-6 0H6"/>
              </svg>
              预约座位
            </button>
          </router-link>
        </div>

        <!-- 通知列表 -->
        <div v-else class="notifications-list">
          <div
            v-for="notification in notifications"
            :key="notification.id"
            :class="['notification-card', 'glass-effect', { 'unread': !notification.isRead }]"
          >
            <div class="notification-icon" :class="`notification-type-${notification.type}`" @click="markAsRead(notification)">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path :d="getNotificationIconPath(notification.type)"/>
              </svg>
            </div>

            <div class="notification-content" @click="markAsRead(notification)">
              <div class="notification-header">
                <h3 class="notification-title">{{ notification.title }}</h3>
                <div class="notification-meta">
                  <span class="notification-time">{{ formatTime(notification.createTime) }}</span>
                  <span v-if="!notification.isRead" class="unread-badge">未读</span>
                </div>
              </div>

              <p class="notification-text">{{ notification.content }}</p>

              <div class="notification-footer">
                <span class="notification-type-badge" :class="`type-${notification.type}`">
                  {{ getNotificationTypeText(notification.type) }}
                </span>
                <span class="notification-action">
                  {{ !notification.isRead ? '点击标记为已读' : '已读' }}
                </span>
              </div>
            </div>

            <button
              @click.stop="deleteNotification(notification)"
              class="delete-btn"
              title="删除通知"
            >
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
              </svg>
            </button>

            <div v-if="!notification.isRead" class="unread-indicator"></div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { notificationApi } from '../../api/notification.js'
import { useUserStore } from '../../store/user.js'
import { useTheme } from '../../composables/useTheme.js'
import UserNavbar from '../../components/UserNavbar.vue'

const userStore = useUserStore()
const { isDark } = useTheme()

const notifications = ref([])
const loading = ref(false)
const totalCount = ref(0)

const unreadCount = computed(() =>
  notifications.value.filter(n => !n.isRead).length
)

const readCount = computed(() =>
  notifications.value.filter(n => n.isRead).length
)

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return date.toLocaleDateString('zh-CN')
}

const getNotificationIconPath = (type) => {
  switch (type) {
    case 1: return 'M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z'
    case 2: return 'M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z'
    case 3: return 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z'
    case 6: return 'M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z'
    default: return 'M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9'
  }
}

const getNotificationTypeText = (type) => {
  switch (type) {
    case 1: return '过期提醒'
    case 2: return '过期通知'
    case 3: return '预约成功'
    case 4: return '使用开始'
    case 5: return '使用结束'
    case 6: return '余额不足'
    default: return '系统通知'
  }
}

const loadNotifications = async () => {
  if (!userStore.isLoggedIn || !userStore.currentUserId) {
    return
  }

  loading.value = true
  try {
    const response = await notificationApi.getUserNotifications(userStore.currentUserId)
    if (response.success) {
      notifications.value = response.data || []
      totalCount.value = response.total || notifications.value.length
    }
  } catch (error) {
    console.error('加载通知失败:', error)
    ElMessage.error('加载通知失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const markAsRead = async (notification) => {
  if (notification.isRead) return

  try {
    await notificationApi.markAsRead(notification.id, userStore.currentUserId)
    notification.isRead = true
  } catch (error) {
    console.error('标记已读失败:', error)
    notification.isRead = true
  }
}

const markAllAsRead = async () => {
  if (unreadCount.value === 0) {
    ElMessage.info('没有未读消息')
    return
  }

  try {
    await notificationApi.markAllAsRead(userStore.currentUserId)
    notifications.value.forEach(n => n.isRead = true)
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error('标记全部已读失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

const deleteNotification = async (notification) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条通知吗？',
      '删除通知',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await notificationApi.deleteNotification(notification.id, userStore.currentUserId)
    notifications.value = notifications.value.filter(n => n.id !== notification.id)
    ElMessage.success('通知已删除')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除通知失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

const deleteAllNotifications = async () => {
  if (notifications.value.length === 0) {
    ElMessage.info('没有通知可删除')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除所有 ${notifications.value.length} 条通知吗？此操作不可恢复。`,
      '清空所有通知',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 逐个删除所有通知
    const deletePromises = notifications.value.map(n =>
      notificationApi.deleteNotification(n.id, userStore.currentUserId)
    )

    await Promise.all(deletePromises)
    notifications.value = []
    ElMessage.success('已清空所有通知')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空通知失败:', error)
      ElMessage.error('操作失败，请稍后重试')
    }
  }
}

onMounted(() => {
  userStore.initUserState()
  loadNotifications()
})
</script>

<style scoped>
@import '../../styles/vibrant-gradient-system.css';

/* 背景动画 */
.notifications-page::before {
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
  0%, 100% { opacity: 0.85; }
  50% { opacity: 0.95; }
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

/* 页面标题 */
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
  color: #ffffff;
  margin-bottom: 0.5rem;
  text-shadow: 0 4px 8px rgba(0, 0, 0, 0.4);
}

.page-title svg {
  width: 3rem;
  height: 3rem;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
}

.page-subtitle {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 1.5rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 8px;
  color: #ffffff;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.action-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
}

.action-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.action-btn-danger {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15) 0%, rgba(220, 38, 38, 0.15) 100%);
  border: 1px solid rgba(239, 68, 68, 0.3);
  color: #fca5a5;
}

.action-btn-danger:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.25) 0%, rgba(220, 38, 38, 0.25) 100%);
  border-color: rgba(239, 68, 68, 0.4);
  box-shadow: 0 4px 16px rgba(239, 68, 68, 0.3);
}

.action-btn svg {
  width: 1rem;
  height: 1rem;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 1.5rem;
  border-radius: 16px;
  background: rgba(26, 32, 44, 0.85);
  backdrop-filter: blur(12px) saturate(180%);
  -webkit-backdrop-filter: blur(12px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
}

.stat-icon {
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 1.75rem;
  height: 1.75rem;
}

.stat-icon-total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-icon-unread {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-icon-read {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 2rem;
  font-weight: 700;
  color: #ffffff;
  line-height: 1;
  margin-bottom: 0.25rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.stat-label {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.85);
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
}

.loading-spinner {
  width: 3rem;
  height: 3rem;
  border: 3px solid rgba(255, 255, 255, 0.2);
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  box-shadow: 0 0 24px rgba(102, 126, 234, 0.5);
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 1rem;
  color: rgba(255, 255, 255, 0.9);
  font-size: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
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
  background: rgba(26, 32, 44, 0.6);
  backdrop-filter: blur(12px) saturate(180%);
  -webkit-backdrop-filter: blur(12px) saturate(180%);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.empty-icon svg {
  width: 3rem;
  height: 3rem;
}

.empty-state h3 {
  font-size: 2rem;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 1rem;
  text-shadow: 0 4px 8px rgba(0, 0, 0, 0.5);
}

.empty-state p {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 2rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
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
  text-decoration: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.cta-btn svg {
  width: 1.25rem;
  height: 1.25rem;
}

.cta-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.6);
}

/* 通知列表 */
.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.notification-card {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.5rem 3.5rem 1.5rem 1.5rem;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  border-left: 4px solid transparent;
  background: rgba(26, 32, 44, 0.85);
  backdrop-filter: blur(12px) saturate(180%);
  -webkit-backdrop-filter: blur(12px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.2);
}

.delete-btn {
  position: absolute;
  top: 1rem;
  right: 1rem;
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 8px;
  color: #fca5a5;
  cursor: pointer;
  transition: all 0.3s ease;
  opacity: 0;
  transform: scale(0.8);
}

.notification-card:hover .delete-btn {
  opacity: 1;
  transform: scale(1);
}

.delete-btn:hover {
  background: rgba(239, 68, 68, 0.2);
  border-color: rgba(239, 68, 68, 0.3);
  transform: scale(1.1);
}

.delete-btn svg {
  width: 1rem;
  height: 1rem;
}

.notification-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  background: rgba(26, 32, 44, 0.95);
}

.notification-card.unread {
  border-left-color: #f093fb;
  background: rgba(45, 55, 72, 0.9);
  box-shadow: 0 4px 24px rgba(240, 147, 251, 0.25);
}

.notification-icon {
  width: 3rem;
  height: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.1);
}

.notification-icon svg {
  width: 1.5rem;
  height: 1.5rem;
}

.notification-type-1 {
  background: rgba(251, 191, 36, 0.25);
  color: #fbbf24;
}

.notification-type-2 {
  background: rgba(239, 68, 68, 0.25);
  color: #ef4444;
}

.notification-type-3 {
  background: rgba(16, 185, 129, 0.25);
  color: #10b981;
}

.notification-type-4 {
  background: rgba(59, 130, 246, 0.25);
  color: #3b82f6;
}

.notification-type-5 {
  background: rgba(168, 85, 247, 0.25);
  color: #a855f7;
}

.notification-type-6 {
  background: rgba(249, 115, 22, 0.25);
  color: #f97316;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 0.5rem;
  gap: 1rem;
}

.notification-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
  line-height: 1.4;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.notification-meta {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-shrink: 0;
}

.notification-time {
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.7);
}

.unread-badge {
  padding: 0.25rem 0.5rem;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  font-size: 0.625rem;
  font-weight: 600;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(240, 147, 251, 0.4);
}

.notification-text {
  font-size: 0.9375rem;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;
  margin: 0 0 1rem 0;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.notification-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.notification-type-badge {
  padding: 0.375rem 0.75rem;
  border-radius: 6px;
  font-size: 0.75rem;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.type-1 {
  color: #fbbf24;
  border-color: rgba(251, 191, 36, 0.3);
}

.type-2 {
  color: #ef4444;
  border-color: rgba(239, 68, 68, 0.3);
}

.type-3 {
  color: #10b981;
  border-color: rgba(16, 185, 129, 0.3);
}

.type-4 {
  color: #3b82f6;
  border-color: rgba(59, 130, 246, 0.3);
}

.type-5 {
  color: #a855f7;
  border-color: rgba(168, 85, 247, 0.3);
}

.type-6 {
  color: #f97316;
  border-color: rgba(249, 115, 22, 0.3);
}

.notification-action {
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.7);
}

.unread-indicator {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  width: 0.5rem;
  height: 0.5rem;
  background: #f093fb;
  border-radius: 50%;
  box-shadow: 0 0 8px rgba(240, 147, 251, 0.8);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: translateY(-50%) scale(1);
    box-shadow: 0 0 8px rgba(240, 147, 251, 0.8);
  }
  50% {
    opacity: 0.7;
    transform: translateY(-50%) scale(1.3);
    box-shadow: 0 0 16px rgba(240, 147, 251, 1);
  }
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

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .notification-card {
    padding: 1rem 3rem 1rem 1rem;
  }

  .notification-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .nav-item span {
    display: none;
  }
}

/* === 暗色模式 === */
.notifications-page.dark-mode {
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%);
  min-height: 100vh;
}

.notifications-page.dark-mode::before {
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

.notifications-page.dark-mode .page-header {
  background: rgba(30, 41, 59, 0.6);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.notifications-page.dark-mode .page-title {
  color: #f1f5f9;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.notifications-page.dark-mode .page-subtitle {
  color: rgba(255, 255, 255, 0.7);
}

.notifications-page.dark-mode .action-btn {
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.25);
  color: #c7d2fe;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.notifications-page.dark-mode .action-btn:hover:not(:disabled) {
  background: rgba(102, 126, 234, 0.25);
  border-color: rgba(102, 126, 234, 0.35);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
  transform: translateY(-1px);
}

.notifications-page.dark-mode .action-btn:disabled {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.3);
  box-shadow: none;
}

.notifications-page.dark-mode .action-btn-danger {
  background: rgba(239, 68, 68, 0.15);
  border-color: rgba(239, 68, 68, 0.3);
  color: #fca5a5;
}

.notifications-page.dark-mode .action-btn-danger:hover:not(:disabled) {
  background: rgba(239, 68, 68, 0.25);
  border-color: rgba(239, 68, 68, 0.4);
}

.notifications-page.dark-mode .delete-btn {
  background: rgba(239, 68, 68, 0.15);
  border-color: rgba(239, 68, 68, 0.25);
  color: #fca5a5;
}

.notifications-page.dark-mode .delete-btn:hover {
  background: rgba(239, 68, 68, 0.25);
  border-color: rgba(239, 68, 68, 0.35);
}

.notifications-page.dark-mode .stat-card {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
  transition: all 0.3s ease;
}

.notifications-page.dark-mode .stat-card:hover {
  transform: translateY(-2px);
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.08) inset;
}

.notifications-page.dark-mode .stat-icon {
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.notifications-page.dark-mode .stat-value {
  color: #f1f5f9;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.notifications-page.dark-mode .stat-label {
  color: rgba(255, 255, 255, 0.65);
}

.notifications-page.dark-mode .notification-card {
  background: rgba(30, 41, 59, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
  transition: all 0.3s ease;
}

.notifications-page.dark-mode .notification-card:hover {
  background: rgba(30, 41, 59, 0.85);
  transform: translateY(-2px);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.08) inset;
}

.notifications-page.dark-mode .notification-card.unread {
  background: rgba(45, 55, 72, 0.8);
  border-left-color: #a855f7;
  box-shadow:
    0 4px 24px rgba(168, 85, 247, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
}

.notifications-page.dark-mode .notification-icon {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.notifications-page.dark-mode .notification-icon svg {
  color: white;
}

.notifications-page.dark-mode .notification-title {
  color: #f1f5f9;
}

.notifications-page.dark-mode .notification-text {
  color: rgba(255, 255, 255, 0.8);
}

.notifications-page.dark-mode .notification-time {
  color: rgba(255, 255, 255, 0.5);
}

.notifications-page.dark-mode .notification-type-badge {
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.25);
  color: #c7d2fe;
}

.notifications-page.dark-mode .notification-action {
  color: rgba(255, 255, 255, 0.5);
}

.notifications-page.dark-mode .loading-spinner {
  border-color: rgba(255, 255, 255, 0.15);
  border-top-color: #a855f7;
  box-shadow: 0 0 24px rgba(168, 85, 247, 0.4);
}

.notifications-page.dark-mode .loading-text {
  color: rgba(255, 255, 255, 0.7);
}

.notifications-page.dark-mode .empty-icon {
  background: rgba(30, 41, 59, 0.7);
  color: rgba(168, 85, 247, 0.4);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.notifications-page.dark-mode .empty-state h3 {
  color: #f1f5f9;
}

.notifications-page.dark-mode .empty-state p {
  color: rgba(255, 255, 255, 0.65);
}

.notifications-page.dark-mode .cta-btn {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3) 0%, rgba(168, 85, 247, 0.3) 100%);
  border: 1px solid rgba(102, 126, 234, 0.4);
  color: white;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
}

.notifications-page.dark-mode .cta-btn:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.4) 0%, rgba(168, 85, 247, 0.4) 100%);
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.6);
  transform: translateY(-2px);
}

.notifications-page.dark-mode .unread-badge {
  background: linear-gradient(135deg, #a855f7 0%, #f472b6 100%);
  box-shadow: 0 2px 8px rgba(168, 85, 247, 0.5);
}

.notifications-page.dark-mode .unread-indicator {
  background: #a855f7;
  box-shadow: 0 0 8px rgba(168, 85, 247, 0.8);
}

.notifications-page.dark-mode .navbar {
  background: rgba(15, 23, 42, 0.95);
  border-bottom-color: rgba(255, 255, 255, 0.08);
}

.notifications-page.dark-mode .logo-text {
  color: white;
}


</style>
