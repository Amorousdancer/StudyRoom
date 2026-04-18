import request from './request.js'
import { API_ENDPOINTS } from './config.js'

/**
 * 套餐管理API
 */
export const packageApi = {
  /**
   * 获取所有套餐
   * @returns {Promise} 套餐列表
   */
  getPackages() {
    return request.get(API_ENDPOINTS.PACKAGE.LIST)
  },

  /**
   * 获取启用的套餐
   * @returns {Promise} 套餐列表
   */
  getEnabledPackages() {
    return request.get(API_ENDPOINTS.PACKAGE.GET_ENABLED_PACKAGES)
  },

  /**
   * 根据ID获取套餐
   * @param {number} id - 套餐ID
   * @returns {Promise} 套餐信息
   */
  getById(id) {
    return request.get(`${API_ENDPOINTS.PACKAGE.LIST}/${id}`)
  },

  /**
   * 创建套餐
   * @param {Object} data - 套餐数据
   * @returns {Promise} 创建结果
   */
  createPackage(data) {
    return request.post(API_ENDPOINTS.PACKAGE.CREATE_PACKAGE, data)
  },

  /**
   * 更新套餐
   * @param {number} id - 套餐ID
   * @param {Object} data - 套餐数据
   * @returns {Promise} 更新结果
   */
  updatePackage(id, data) {
    return request.put(`${API_ENDPOINTS.PACKAGE.LIST}/${id}`, data)
  },

  /**
   * 删除套餐
   * @param {number} id - 套餐ID
   * @returns {Promise} 删除结果
   */
  deletePackage(id) {
    return request.delete(`${API_ENDPOINTS.PACKAGE.LIST}/${id}`)
  },

  /**
   * 更新套餐状态
   * @param {number} id - 套餐ID
   * @param {boolean} enabled - 是否启用
   * @returns {Promise} 更新结果
   */
  updateStatus(id, enabled) {
    return request.put(`${API_ENDPOINTS.PACKAGE.LIST}/${id}/status`, null, {
      params: { enabled }
    })
  }
}

export default packageApi
