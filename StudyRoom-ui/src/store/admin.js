import { defineStore } from 'pinia'
import { adminApi } from '../api/admin.js'

export const useAdminStore = defineStore('admin', {
  state: () => ({
    // 当前管理员信息
    currentAdmin: null,
    // 登录状态
    isLoggedIn: false,
    // 管理员列表
    adminList: [],
    // 分页信息
    pagination: {
      page: 1,
      size: 10,
      total: 0
    }
  }),

  // 配置状态持久化
  persist: {
    key: 'admin-store',
    storage: localStorage,
    paths: ['currentAdmin', 'isLoggedIn'] // 只持久化这些字段
  },

  getters: {
    // 获取当前管理员ID
    currentAdminId: (state) => state.currentAdmin?.id,
    
    // 获取当前管理员用户名
    currentAdminUsername: (state) => state.currentAdmin?.username,
    
    // 是否为超级管理员
    isSuperAdmin: (state) => {
      const role = state.currentAdmin?.role
      return role === 2 || role === '2'
    },

    // 是否为管理员（包括普通管理员和超级管理员）
    isAdmin: (state) => {
      const role = state.currentAdmin?.role
      return role === 1 || role === 2 || role === '1' || role === '2'
    }
  },

  actions: {
    // 管理员登录
    async login(loginData) {
      try {
        console.log('=== Admin Store 登录开始 ===')
        console.log('登录数据:', { username: loginData.username, password: '***' })
        const response = await adminApi.admins.login(loginData)
        console.log('登录响应:', response)

        if (response && response.success) {
          console.log('✅ 登录成功')

          // 保存管理员数据到 store（会被 Pinia persist 自动持久化）
          this.currentAdmin = response.data
          this.isLoggedIn = true

          // Token 已经在响应拦截器中保存了，这里只做验证
          const token = localStorage.getItem('admin-token')
          console.log('Token 验证:', token ? '✅ 已保存' : '❌ 未保存')

          console.log('=== Admin Store 登录完成 ===')
          return response
        } else {
          console.error('❌ 登录失败:', response)
          return response
        }
      } catch (error) {
        console.error('❌ Admin Store: 管理员登录异常', error)
        throw error
      }
    },

    // 获取管理员信息
    async getAdminInfo(adminId) {
      try {
        const response = await adminApi.admins.getById(adminId)
        if (response.success) {
          this.currentAdmin = response.data
          return response
        }
      } catch (error) {
        console.error('获取管理员信息失败:', error)
        throw error
      }
    },

    // 更新管理员信息
    async updateAdmin(adminId, adminData) {
      try {
        const response = await adminApi.admins.update(adminId, adminData)
        if (response.success) {
          // 更新当前管理员信息
          if (this.currentAdmin && this.currentAdmin.id === adminId) {
            this.currentAdmin = { ...this.currentAdmin, ...adminData }
            localStorage.setItem('admin', JSON.stringify(this.currentAdmin))
          }
          return response
        }
      } catch (error) {
        console.error('更新管理员信息失败:', error)
        throw error
      }
    },

    // 获取管理员列表
    async getAdminList(params = {}) {
      try {
        const response = await adminApi.admins.getPage(
          this.pagination.page,
          this.pagination.size
        )
        if (response.success) {
          this.adminList = response.data || []
          this.pagination.total = response.total || 0
          return response
        }
      } catch (error) {
        console.error('获取管理员列表失败:', error)
        throw error
      }
    },

    // 管理员登出
    logout() {
      this.currentAdmin = null
      this.isLoggedIn = false
      localStorage.removeItem('admin-token')
      localStorage.removeItem('admin')
      localStorage.removeItem('admin-store') // 清理 Pinia 持久化数据
    },

    // 初始化管理员状态（从localStorage恢复）
    initAdminState() {
      console.log('=== Admin Store initAdminState ===')
      const token = localStorage.getItem('admin-token')
      const admin = localStorage.getItem('admin')

      console.log('当前状态:', {
        isLoggedIn: this.isLoggedIn,
        hasCurrentAdmin: !!this.currentAdmin,
        hasToken: !!token,
        hasAdmin: !!admin
      })

      // 如果状态已经存在（由持久化插件恢复），直接返回
      if (this.isLoggedIn && this.currentAdmin) {
        console.log('✅ 状态已由持久化插件恢复，保持登录状态')
        return
      }

      // 如果 token 和 admin 都存在，恢复状态
      if (token && admin) {
        try {
          const adminData = JSON.parse(admin)
          this.currentAdmin = adminData
          this.isLoggedIn = true
          console.log('✅ 管理员状态已从 localStorage 恢复')
        } catch (error) {
          console.error('❌ 恢复管理员状态失败:', error)
          this.logout()
        }
      } else {
        console.log('⚠️ 未找到管理员登录信息，保持未登录状态')
      }

      console.log('=== Admin Store initAdminState 完成 ===')
    },

    // 设置分页
    setPagination(page, size) {
      this.pagination.page = page
      this.pagination.size = size
    }
  }
})
