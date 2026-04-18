import { defineStore } from 'pinia'
import { userApi } from '../api/user.js'

export const useUserStore = defineStore('user', {
  state: () => ({
    // 当前用户信息
    currentUser: null,
    // 登录状态
    isLoggedIn: false,
    // 用户列表（管理员用）
    userList: [],
    // 分页信息
    pagination: {
      page: 1,
      size: 10,
      total: 0
    }
  }),

  // 配置状态持久化
  persist: {
    key: 'user-store',
    storage: localStorage,
    paths: ['currentUser', 'isLoggedIn'] // 只持久化这些字段
  },

  getters: {
    // 获取当前用户ID
    currentUserId: (state) => state.currentUser?.id,
    
    // 获取当前用户名
    currentUsername: (state) => state.currentUser?.username,
    
    // 是否为管理员
    isAdmin: (state) => state.currentUser?.role === 'admin'
  },

  actions: {
    // 用户登录
    async login(loginData) {
      try {
        console.log('=== 用户登录开始 ===')

        const response = await userApi.login(loginData)

        console.log('API 完整响应:', response)
        console.log('响应字段:', Object.keys(response))

        if (response && response.success) {
          console.log('✅ 登录成功')

          // 保存用户数据到 store（会被 Pinia persist 自动持久化）
          this.currentUser = response.data
          this.isLoggedIn = true

          // Token 已经在响应拦截器中保存了，这里只做验证
          const token = localStorage.getItem('user-token')
          console.log('Token 验证:', token ? '✅ 已保存' : '❌ 未保存')

          console.log('=== 用户登录完成 ===')
          return response
        } else {
          console.error('❌ 登录失败')
          return response
        }
      } catch (error) {
        console.error('❌ 登录异常:', error)
        throw error
      }
    },

    // 用户注册
    async register(registerData) {
      try {
        const response = await userApi.register(registerData)
        return response
      } catch (error) {
        console.error('注册失败:', error)
        throw error
      }
    },

    // 获取用户信息
    async getUserInfo(userId) {
      try {
        const response = await userApi.getUser(userId)
        if (response.success) {
          this.currentUser = response.data
          return response
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        throw error
      }
    },

    // 更新用户信息
    async updateUser(userId, userData) {
      try {
        const response = await userApi.updateUser(userId, userData)
        if (response.success) {
          // 更新当前用户信息
          if (this.currentUser && this.currentUser.id === userId) {
            this.currentUser = { ...this.currentUser, ...userData }
            localStorage.setItem('user', JSON.stringify(this.currentUser))
          }
          return response
        }
      } catch (error) {
        console.error('更新用户信息失败:', error)
        throw error
      }
    },

    // 获取用户列表（管理员用）
    async getUserList(params = {}) {
      try {
        const response = await userApi.getUsers({
          page: this.pagination.page,
          size: this.pagination.size,
          ...params
        })
        if (response.success) {
          this.userList = response.data || []
          this.pagination.total = response.total || 0
          return response
        }
      } catch (error) {
        console.error('获取用户列表失败:', error)
        throw error
      }
    },

    // 用户登出
    logout() {
      console.log('=== 用户登出 ===')
      this.currentUser = null
      this.isLoggedIn = false
      localStorage.removeItem('user-token')
      localStorage.removeItem('user')
      localStorage.removeItem('user-store') // 清理 Pinia 持久化数据
      console.log('LocalStorage 已清理')
      console.log('=== 登出完成 ===')
    },

    // 初始化用户状态（从localStorage恢复）
    initUserState() {
      console.log('=== User Store initUserState ===')
      const token = localStorage.getItem('user-token')
      const user = localStorage.getItem('user')

      console.log('当前状态:', {
        isLoggedIn: this.isLoggedIn,
        hasCurrentUser: !!this.currentUser,
        hasToken: !!token,
        hasUser: !!user
      })

      // 如果状态已经存在（由持久化插件恢复），直接返回
      // 不要再次检查 token，因为可能会在登录过程中被调用
      if (this.isLoggedIn && this.currentUser) {
        console.log('✅ 状态已由持久化插件恢复，保持登录状态')
        return
      }

      // 如果 token 和 user 都存在，恢复状态
      if (token && user) {
        try {
          const userData = JSON.parse(user)
          this.currentUser = userData
          this.isLoggedIn = true
          console.log('✅ 用户状态已从 localStorage 恢复')
        } catch (error) {
          console.error('❌ 恢复用户状态失败:', error)
          this.logout()
        }
      } else {
        console.log('⚠️ 未找到登录信息，保持未登录状态')
      }

      console.log('=== User Store initUserState 完成 ===')
    },

    // 设置分页
    setPagination(page, size) {
      this.pagination.page = page
      this.pagination.size = size
    }
  }
})
