import request from './request.js'
import { API_ENDPOINTS } from './config.js'

// 用户管理API
export const userApi = {
  // 用户注册
  register(data) {
    console.log('用户注册 API 调用:', API_ENDPOINTS.USER.REGISTER, data)
    return request.post(API_ENDPOINTS.USER.REGISTER, data)
  },

  // 用户登录
  login(data) {
    console.log('用户登录 API 调用:', API_ENDPOINTS.USER.LOGIN, data)
    return request.post(API_ENDPOINTS.USER.LOGIN, data)
  },

  // 获取用户信息
  getUser(id) {
    console.log('获取用户信息 API 调用:', `${API_ENDPOINTS.USER.GET_USER}/${id}`)
    return request.get(`${API_ENDPOINTS.USER.GET_USER}/${id}`)
  },

  // 别名：getUserById
  getUserById(id) {
    console.log('getUserById API 调用:', `${API_ENDPOINTS.USER.GET_USER}/${id}`)
    return request.get(`${API_ENDPOINTS.USER.GET_USER}/${id}`)
  },

  // 更新用户信息
  updateUser(id, data) {
    console.log('更新用户信息 API 调用:', `${API_ENDPOINTS.USER.UPDATE_USER}/${id}`, data)
    return request.put(`${API_ENDPOINTS.USER.UPDATE_USER}/${id}`, data)
  },

  // 分页查询用户
  getUsers(params) {
    return request.get(API_ENDPOINTS.USER.GET_USERS, { params })
  },

  // 获取所有用户
  getAllUsers() {
    return request.get(API_ENDPOINTS.USER.LIST)
  },

  // 用户自助充值（用户端，给自己充值）
  selfRecharge(amount) {
    return request.post('/users/me/recharge', { amount })
  },

  // 充值余额（管理员功能）
  rechargeBalance(userId, amount) {
    return request.post(`${API_ENDPOINTS.USER.LIST}/${userId}/recharge`, { amount })
  },

  // 扣除余额（管理员功能）
  deductBalance(userId, amount) {
    return request.post(`${API_ENDPOINTS.USER.LIST}/${userId}/deduct`, { amount })
  },

  // 修改密码
  changePassword(userId, oldPassword, newPassword) {
    return request.post(`${API_ENDPOINTS.USER.LIST}/${userId}/change-password`, {
      oldPassword,
      newPassword
    })
  },

  // 重置用户密码（管理员功能，无需旧密码）
  resetPassword(userId, newPassword) {
    return request.post(`${API_ENDPOINTS.USER.LIST}/${userId}/reset-password`, {
      newPassword
    })
  },

  // 更新用户状态
  updateStatus(userId, status) {
    return request.put(`${API_ENDPOINTS.USER.LIST}/${userId}/status`, null, {
      params: { status }
    })
  },

  // 删除用户
  deleteUser(userId) {
    return request.delete(`${API_ENDPOINTS.USER.LIST}/${userId}`)
  }
}
