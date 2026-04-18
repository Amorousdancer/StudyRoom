import request from './request.js'
import { API_ENDPOINTS } from './config.js'

// 管理后台API
export const adminApi = {
  // 座位管理
  seats: {
    // 获取所有座位
    getAll() {
      return request.get(API_ENDPOINTS.SEAT.LIST)
    },
    
    // 分页获取座位
    getPage(page = 1, size = 10) {
      return request.get(`${API_ENDPOINTS.SEAT.LIST}/page`, {
        params: { page, size }
      })
    },
    
    // 根据ID获取座位
    getById(id) {
      return request.get(`${API_ENDPOINTS.SEAT.LIST}/${id}`)
    },
    
    // 添加座位
    create(data) {
      return request.post(API_ENDPOINTS.SEAT.LIST, data)
    },
    
    // 更新座位
    update(id, data) {
      return request.put(`${API_ENDPOINTS.SEAT.LIST}/${id}`, data)
    },
    
    // 删除座位
    delete(id) {
      return request.delete(`${API_ENDPOINTS.SEAT.LIST}/${id}`)
    },
    
    // 更新座位状态
    updateStatus(id, status) {
      return request.put(`${API_ENDPOINTS.SEAT.LIST}/${id}/status`, null, {
        params: { status }
      })
    },
    
    // 根据状态获取座位
    getByStatus(status) {
      return request.get(`${API_ENDPOINTS.SEAT.LIST}/status/${status}`)
    },
    
    // 根据区域获取座位
    getByArea(area) {
      return request.get(`${API_ENDPOINTS.SEAT.LIST}/area/${area}`)
    }
  },

  // 套餐管理
  packages: {
    // 获取所有套餐
    getAll() {
      return request.get(API_ENDPOINTS.PACKAGE.LIST)
    },
    
    // 获取启用的套餐
    getEnabled() {
      return request.get(API_ENDPOINTS.PACKAGE.ENABLED)
    },
    
    // 根据ID获取套餐
    getById(id) {
      return request.get(`${API_ENDPOINTS.PACKAGE.LIST}/${id}`)
    },
    
    // 添加套餐
    create(data) {
      return request.post(API_ENDPOINTS.PACKAGE.LIST, data)
    },
    
    // 更新套餐
    update(id, data) {
      return request.put(`${API_ENDPOINTS.PACKAGE.LIST}/${id}`, data)
    },
    
    // 删除套餐
    delete(id) {
      return request.delete(`${API_ENDPOINTS.PACKAGE.LIST}/${id}`)
    },
    
    // 更新套餐状态
    updateStatus(id, isEnabled) {
      return request.put(`${API_ENDPOINTS.PACKAGE.LIST}/${id}/status`, null, {
        params: { isEnabled }
      })
    }
  },

  // 用户管理
  users: {
    // 分页获取用户
    getPage(page = 1, size = 10) {
      return request.get(`${API_ENDPOINTS.USER.LIST}/page`, {
        params: { page, size }
      })
    },
    
    // 根据ID获取用户
    getById(id) {
      return request.get(`${API_ENDPOINTS.USER.LIST}/${id}`)
    },
    
    // 更新用户信息
    update(id, data) {
      return request.put(`${API_ENDPOINTS.USER.LIST}/${id}`, data)
    },
    
    // 更新用户状态
    updateStatus(id, status) {
      return request.put(`${API_ENDPOINTS.USER.LIST}/${id}/status`, null, {
        params: { status }
      })
    },
    
    // 获取用户订单
    getOrders(userId) {
      return request.get(`${API_ENDPOINTS.ORDER.LIST}/user/${userId}`)
    }
  },

  // 订单管理
  orders: {
    // 分页获取订单
    getPage(page = 1, size = 10) {
      return request.get(`${API_ENDPOINTS.ORDER.LIST}/page`, {
        params: { page, size }
      })
    },
    
    // 根据ID获取订单
    getById(id) {
      return request.get(`${API_ENDPOINTS.ORDER.LIST}/${id}`)
    },
    
    // 获取过期订单
    getExpired() {
      return request.get(`${API_ENDPOINTS.ORDER.LIST}/expired`)
    },
    
    // 更新订单状态
    updateStatus(id, status) {
      return request.put(`${API_ENDPOINTS.ORDER.LIST}/${id}/status`, null, {
        params: { status }
      })
    },
    
    // 获取用户订单
    getByUser(userId) {
      return request.get(`${API_ENDPOINTS.ORDER.LIST}/user/${userId}`)
    }
  },

  // 实时监控
  monitoring: {
    // 获取座位概览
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
  },

  // 统计报表
  reports: {
    // 获取收入报表
    getRevenueReport(startDate, endDate) {
      return request.get(API_ENDPOINTS.REPORT.REVENUE, {
        params: { startDate, endDate }
      })
    },
    
    // 获取客流报表
    getCustomerFlowReport(startDate, endDate) {
      return request.get(API_ENDPOINTS.REPORT.CUSTOMER_FLOW, {
        params: { startDate, endDate }
      })
    },
    
    // 获取座位利用率报表
    getSeatUtilizationReport(startDate, endDate) {
      return request.get(API_ENDPOINTS.REPORT.SEAT_UTILIZATION, {
        params: { startDate, endDate }
      })
    },
    
    // 获取用户活跃度报表
    getUserActivityReport(startDate, endDate) {
      return request.get(API_ENDPOINTS.REPORT.USER_ACTIVITY, {
        params: { startDate, endDate }
      })
    }
  },

  // 管理员管理
  admins: {
    // 管理员登录
    login(data) {
      return request.post('/admin/login', data)
    },

    // 管理员注册
    register(data) {
      return request.post('/admin/register', data)
    },

    // 获取所有管理员
    getAll() {
      return request.get('/admin')
    },

    // 分页获取管理员
    getPage(page = 1, size = 10) {
      return request.get('/admin/page', {
        params: { page, size }
      })
    },

    // 根据ID获取管理员
    getById(id) {
      return request.get(`/admin/${id}`)
    },

    // 添加管理员
    create(data) {
      return request.post('/admin/register', data)
    },

    // 更新管理员
    update(id, data) {
      return request.put(`/admin/${id}`, data)
    },

        // 删除管理员（JWT自动携带认证信息）
        delete(id) {
          return request.delete(`/admin/${id}`)
        },

    // 更新管理员状态
    updateStatus(id, status) {
      return request.put(`/admin/${id}/status`, null, {
        params: { status }
      })
    },

    // 更新管理员密码
    updatePassword(id, oldPassword, newPassword) {
      return request.put(`/admin/${id}/password`, {
        oldPassword,
        newPassword
      })
    },

    // 获取管理员统计信息
    getStatistics() {
      return request.get('/admin/statistics')
    },

    // 重置管理员密码
    resetPassword(id, newPassword) {
      return request.post(`/admin/${id}/reset-password`, {
        newPassword
      })
    }
  }
}

// 导出为默认对象
export default adminApi
