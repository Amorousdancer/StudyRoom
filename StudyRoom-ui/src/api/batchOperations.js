import request from './request'

/**
 * 批量操作 API
 */
export const batchApi = {
  /**
   * 批量删除管理员
   * @param {Array<number>} ids - 管理员ID列表
   * @returns {Promise}
   */
  batchDeleteAdmins(ids) {
    return request({
      url: '/admin/batch/delete',
      method: 'DELETE',
      data: ids
    })
  },

  /**
   * 批量更新管理员状态
   * @param {Array<number>} ids - 管理员ID列表
   * @param {number} status - 状态值（0=禁用，1=启用）
   * @returns {Promise}
   */
  batchUpdateAdminStatus(ids, status) {
    return request({
      url: '/admin/batch/status',
      method: 'PUT',
      data: { ids, status }
    })
  },

  /**
   * 批量更新管理员角色
   * @param {Array<number>} ids - 管理员ID列表
   * @param {number} role - 角色值（1=普通管理员，2=超级管理员）
   * @returns {Promise}
   */
  batchUpdateAdminRole(ids, role) {
    return request({
      url: '/admin/batch/role',
      method: 'PUT',
      data: { ids, role }
    })
  }
}

export default batchApi
