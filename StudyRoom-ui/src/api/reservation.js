import request from './request.js'
import { API_ENDPOINTS } from './config.js'

// 座位预约API
export const reservationApi = {
  // 预约座位
  reserveSeat(data) {
    console.log('预约座位 API 调用:', API_ENDPOINTS.RESERVATION.RESERVE, data)
    return request.post(API_ENDPOINTS.RESERVATION.RESERVE, data)
  },

  // 取消预约
  cancelReservation(data) {
    console.log('取消预约 API 调用:', API_ENDPOINTS.RESERVATION.CANCEL, data)
    return request.post(API_ENDPOINTS.RESERVATION.CANCEL, data)
  },

  // 开始使用座位
  startUsing(data) {
    console.log('开始使用 API 调用:', API_ENDPOINTS.RESERVATION.START_USING, data)
    return request.post(API_ENDPOINTS.RESERVATION.START_USING, data)
  },

  // 结束使用座位
  endUsing(data) {
    console.log('结束使用 API 调用:', API_ENDPOINTS.RESERVATION.END_USING, data)
    return request.post(API_ENDPOINTS.RESERVATION.END_USING, data)
  },

  // 获取可用座位
  getAvailableSeats() {
    console.log('获取可用座位 API 调用:', API_ENDPOINTS.RESERVATION.GET_AVAILABLE)
    return request.get(API_ENDPOINTS.RESERVATION.GET_AVAILABLE)
  },

  // 获取用户当前座位
  getCurrentSeat(userId) {
    const url = `${API_ENDPOINTS.RESERVATION.GET_CURRENT}/${userId}/current-seat`
    console.log('获取当前座位 API 调用:', url)
    return request.get(url)
  },

  // 获取用户当前订单
  getCurrentOrder(userId) {
    // 修复：使用正确的API路径
    const url = `${API_ENDPOINTS.ORDER.BASE}/user/${userId}/current`
    console.log('获取当前订单 API 调用:', url)
    return request.get(url)
  }
}
