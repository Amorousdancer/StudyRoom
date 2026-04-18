import { ref, computed, onMounted, onUnmounted } from 'vue'
import { notificationApi } from '../api/notification.js'
import { useUserStore } from '../store/user.js'

// 全局共享的未读数量状态
const unreadCount = ref(0)
let refreshInterval = null

export function useNotifications() {
  const userStore = useUserStore()

  // 加载未读消息数量
  const loadUnreadCount = async () => {
    if (!userStore.isLoggedIn || !userStore.currentUserId) {
      unreadCount.value = 0
      return
    }

    try {
      const response = await notificationApi.getUnreadCount(userStore.currentUserId)
      if (response.success) {
        unreadCount.value = response.data || 0
      }
    } catch (error) {
      console.error('加载未读消息数量失败:', error)
      unreadCount.value = 0
    }
  }

  // 开始自动刷新未读数量
  const startAutoRefresh = () => {
    // 防止重复创建定时器
    if (refreshInterval) {
      return
    }
    // 立即加载一次
    loadUnreadCount()

    // 每30秒刷新一次
    refreshInterval = setInterval(() => {
      loadUnreadCount()
    }, 30000)
  }

  // 停止自动刷新
  const stopAutoRefresh = () => {
    if (refreshInterval) {
      clearInterval(refreshInterval)
      refreshInterval = null
    }
  }

  // 格式化显示数量
  const displayCount = computed(() => {
    if (unreadCount.value === 0) return ''
    if (unreadCount.value > 99) return '99+'
    return unreadCount.value.toString()
  })

  // 是否显示红点
  const showBadge = computed(() => unreadCount.value > 0)

  return {
    unreadCount,
    displayCount,
    showBadge,
    loadUnreadCount,
    startAutoRefresh,
    stopAutoRefresh
  }
}
