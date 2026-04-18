import request from './request.js'
import { API_ENDPOINTS } from './config.js'

/**
 * 订单相关API
 */
export const orderApi = {
  /**
   * 获取用户的所有订单
   * @param {number} userId - 用户ID
   * @returns {Promise} 订单列表
   */
  getUserOrders(userId) {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}/user/${userId}`)
  },

  /**
   * 获取用户当前正在使用的订单
   * @param {number} userId - 用户ID
   * @returns {Promise} 当前订单
   */
  getCurrentOrder(userId) {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}/user/${userId}/current`)
  },

  /**
   * 根据订单号查询订单
   * @param {string} orderNumber - 订单号
   * @returns {Promise} 订单信息
   */
  getOrderByNumber(orderNumber) {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}/number/${orderNumber}`)
  },

  /**
   * 分页查询订单
   * @param {Object} params - 查询参数
   * @param {number} params.page - 页码
   * @param {number} params.size - 每页大小
   * @returns {Promise} 订单列表
   */
  getOrdersByPage(params) {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}/page`, { params })
  },

  /**
   * 根据状态查询订单
   * @param {number} status - 订单状态
   * @returns {Promise} 订单列表
   */
  getOrdersByStatus(status) {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}/status/${status}`)
  },

  /**
   * 获取所有订单
   * @returns {Promise} 订单列表
   */
  getAllOrders() {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}`)
  },

  /**
   * 取消订单（通过预约服务取消，需要 userId 和 seatId）
   * @param {Object} order - 订单对象（需包含 userId 和 seatId）
   * @returns {Promise} 取消结果
   */
  cancelOrder(order) {
    return request.post(API_ENDPOINTS.RESERVATION.CANCEL, {
      userId: order.userId,
      seatId: order.seatId
    })
  },

  /**
   * 处理过期订单（通过自动释放服务）
   * @returns {Promise} 处理结果
   */
  processExpiredOrders() {
    return request.post(API_ENDPOINTS.AUTO_RELEASE.PROCESS_EXPIRED)
  },

  /**
   * 获取过期订单
   * @returns {Promise} 过期订单列表
   */
  getExpiredOrders() {
    return request.get(`${API_ENDPOINTS.ORDER.BASE}/expired`)
  }
}
