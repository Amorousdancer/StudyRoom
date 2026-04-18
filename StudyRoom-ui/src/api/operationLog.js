import request from './request.js'

/**
 * 操作日志相关API
 */
export const operationLogApi = {
  /**
   * 获取所有操作日志
   * @param {number} page 页码
   * @param {number} size 每页大小
   * @returns {Promise} 操作日志列表
   */
  getAll(page = 1, size = 20) {
    return request.get('/operation-logs', {
      params: { page, size }
    })
  },

  /**
   * 获取管理员的操作日志
   * @param {number} adminId 管理员ID
   * @param {number} limit 限制数量
   * @returns {Promise} 操作日志列表
   */
  getAdminLogs(adminId, limit = 50) {
    return request.get(`/operation-logs/admin/${adminId}`, {
      params: { limit }
    })
  },

  /**
   * 根据时间范围获取操作日志
   * @param {string} startTime 开始时间
   * @param {string} endTime 结束时间
   * @returns {Promise} 操作日志列表
   */
  getByTimeRange(startTime, endTime) {
    return request.get('/operation-logs/time-range', {
      params: { startTime, endTime }
    })
  },

  /**
   * 根据操作类型获取日志
   * @param {string} operation 操作类型
   * @returns {Promise} 操作日志列表
   */
  getByOperation(operation) {
    return request.get(`/operation-logs/operation/${operation}`)
  },

  /**
   * 获取操作日志统计信息
   * @returns {Promise} 统计信息
   */
  getStatistics() {
    return request.get('/operation-logs/statistics')
  }
}

export default operationLogApi