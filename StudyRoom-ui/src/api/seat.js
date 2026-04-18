import request from './request.js'
import { API_ENDPOINTS } from './config.js'

// 座位管理API
export const seatApi = {
  // 获取所有座位
  getSeats() {
    console.log('获取所有座位 API 调用:', API_ENDPOINTS.SEAT.LIST)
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
  createSeat(data) {
    return request.post(API_ENDPOINTS.SEAT.LIST, data)
  },

  // 更新座位
  updateSeat(id, data) {
    return request.put(`${API_ENDPOINTS.SEAT.LIST}/${id}`, data)
  },

  // 删除座位
  deleteSeat(id) {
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
}

// 导出为默认对象
export default seatApi