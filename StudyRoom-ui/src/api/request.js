import axios from 'axios'
import { API_BASE_URL } from './config.js'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 根据当前路由和请求路径决定使用哪个 token
function getTokenForRequest(requestUrl) {
  const adminToken = localStorage.getItem('admin-token')
  const userToken = localStorage.getItem('user-token')
  const isAdminPage = window.location.pathname.startsWith('/admin')

  // admin 页面始终使用 admin-token
  if (isAdminPage) {
    return adminToken || userToken
  }

  // 用户页面：如果是 admin 专属接口（充值/扣费/重置密码），尝试 admin-token
  if (requestUrl && (requestUrl.includes('/recharge') || requestUrl.includes('/deduct') || requestUrl.includes('/reset-password'))) {
    return adminToken || userToken
  }

  return userToken
}

request.interceptors.request.use(
  config => {
    const token = getTokenForRequest(config.url)
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const { data } = response

    console.log('=== 响应拦截器 ===')
    console.log('请求URL:', response.config.url)
    console.log('响应状态:', response.status)
    console.log('响应数据:', data)

    // 检查业务逻辑是否成功
    if (data.success === false) {
      // 业务逻辑失败，显示错误消息
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message || '请求失败'))
    }

    // 业务逻辑成功
    // 保存 token（如果存在）- 根据请求URL区分用户端和管理端
    if (data && data.token) {
      const url = response.config.url || ''
      const isUserLogin = url.includes('/users/login') || url.includes('/users/register')
      const isAdminLogin = url.includes('/admin/login')
      const tokenKey = isAdminLogin ? 'admin-token' : 'user-token'

      console.log('✅ 检测到token，保存到localStorage:', tokenKey)
      localStorage.setItem(tokenKey, data.token)
      console.log('Token已保存:', data.token.substring(0, 20) + '...')
    }

    console.log('==================')

    return data
  },
  error => {
    console.error('响应错误:', error)

    // 输出详细的错误信息用于调试
    if (error.response) {
      console.error('错误状态码:', error.response.status)
      console.error('错误响应数据:', error.response.data)
      console.error('错误请求配置:', error.config)
      console.error('请求数据:', error.config.data)
    }

    let message = '网络错误'
    if (error.response) {
      const { status, data } = error.response
      switch (status) {
        case 400:
          message = data?.message || data?.error || '请求参数错误'
          console.error('400错误详情:', data)
          break
        case 401:
          message = '未授权，请重新登录'
          // 根据当前路由清理对应的认证数据
          const isAdminRoute = window.location.pathname.startsWith('/admin')

          if (isAdminRoute) {
            // 当前在管理后台，清理admin数据
            localStorage.removeItem('admin-token')
            localStorage.removeItem('admin')
            localStorage.removeItem('admin-store')
          } else {
            // 当前在用户端，清理user数据
            localStorage.removeItem('user-token')
            localStorage.removeItem('user')
            localStorage.removeItem('user-store')
          }

          // 不使用 window.location.href 强制跳转，让路由守卫处理
          // 这样可以避免页面重新加载导致状态丢失
          break
        case 403:
          message = '拒绝访问，权限不足'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = data?.message || '服务器内部错误'
          console.error('500错误详情:', data)
          break
        default:
          message = data?.message || data?.error || `请求失败 (${status})`
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时'
    }

    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request

export const clearAuth = () => {
  localStorage.removeItem('user-token')
  localStorage.removeItem('user')
  localStorage.removeItem('user-store')
  localStorage.removeItem('admin-token')
  localStorage.removeItem('admin')
  localStorage.removeItem('admin-store')
}

export const isAuthenticated = () => {
  return !!localStorage.getItem('user-token') || !!localStorage.getItem('admin-token')
}

export const getAuthHeader = () => {
  const token = getTokenForRequest()
  if (token) {
    return `Bearer ${token}`
  }
  return null
}
