import request from './request.js'
import { API_ENDPOINTS } from './config.js'

// 实时监控API
export const monitoringApi = {
  // 获取实时座位概览
  getSeatOverview() {
    return request.get(API_ENDPOINTS.MONITORING.SEAT_OVERVIEW)
  },
  
  // 获取在线用户统计
  getOnlineUsers() {
    return request.get(API_ENDPOINTS.MONITORING.ONLINE_USERS)
  },
  
  // 获取今日收入统计
  getTodayRevenue() {
    return request.get(API_ENDPOINTS.MONITORING.TODAY_REVENUE)
  },
  
  // 获取本周收入统计
  getWeeklyRevenue() {
    return request.get(API_ENDPOINTS.MONITORING.WEEKLY_REVENUE)
  },
  
  // 获取客流统计
  getCustomerFlow(days = 7) {
    return request.get(API_ENDPOINTS.MONITORING.CUSTOMER_FLOW, {
      params: { days }
    })
  },
  
  // 获取热门座位统计
  getPopularSeats(days = 7) {
    return request.get(API_ENDPOINTS.MONITORING.POPULAR_SEATS, {
      params: { days }
    })
  },
  
  // 获取系统健康状态
  getSystemHealth() {
    return request.get(API_ENDPOINTS.MONITORING.SYSTEM_HEALTH)
  },
  
  // 获取综合仪表板数据
  getDashboard() {
    return request.get(API_ENDPOINTS.MONITORING.DASHBOARD)
  }
}
