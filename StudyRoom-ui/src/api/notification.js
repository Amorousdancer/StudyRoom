import request from './request.js'
import { API_ENDPOINTS } from './config.js'

// 消息通知API
export const notificationApi = {
  // 获取用户通知列表
  getUserNotifications(userId) {
    return request.get(`${API_ENDPOINTS.NOTIFICATION.GET_USER_NOTIFICATIONS}/${userId}`)
  },
  
  // 获取未读通知数量
  getUnreadCount(userId) {
    return request.get(`${API_ENDPOINTS.NOTIFICATION.GET_UNREAD_COUNT}/${userId}/unread-count`)
  },
  
  // 标记通知为已读
  markAsRead(notificationId, userId) {
    return request.post(`${API_ENDPOINTS.NOTIFICATION.MARK_READ}/${notificationId}/mark-read`, null, {
      params: { userId }
    })
  },
  
  // 标记所有通知为已读
  markAllAsRead(userId) {
    return request.post(`${API_ENDPOINTS.NOTIFICATION.MARK_ALL_READ}/${userId}/mark-all-read`)
  },

  // 删除单个通知
  deleteNotification(notificationId, userId) {
    return request.delete(`${API_ENDPOINTS.NOTIFICATION.MARK_READ}/${notificationId}`, {
      params: { userId }
    })
  },

  // 管理员广播通知给所有用户
  broadcastToAllUsers(data) {
    return request.post(`${API_ENDPOINTS.NOTIFICATION.BASE}/admin/broadcast-all`, data)
  },

  // 管理员广播通知给指定用户列表
  broadcastToUsers(data) {
    return request.post(`${API_ENDPOINTS.NOTIFICATION.BASE}/admin/broadcast-users`, data)
  }
}
