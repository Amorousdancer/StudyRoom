/**
 * 快速诊断工具
 * 用于检查座位预约系统的问题
 */

import axios from 'axios'
import { API_BASE_URL } from '../api/config.js'

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 获取token - 优先使用user-token，fallback到admin-token
const getToken = () => {
  return localStorage.getItem('user-token') || localStorage.getItem('admin-token')
}

// 设置token
api.interceptors.request.use(config => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 运行完整诊断
 */
export async function runDiagnostics() {
  console.log('🔍 开始系统诊断...\n')

  const results = {
    apiConnection: false,
    userLogin: false,
    hasOrder: false,
    orderStatus: null,
    seatInfo: null,
    errors: []
  }

  // 1. 检查API连接
  console.log('1️⃣ 检查API连接...')
  try {
    const response = await api.get('/seats')
    console.log('✅ API连接正常')
    console.log('   座位数量:', response.data.data?.length || 0)
    results.apiConnection = true
  } catch (error) {
    console.error('❌ API连接失败:', error.message)
    results.errors.push('API连接失败: ' + error.message)
    return results
  }

  // 2. 检查用户登录状态
  console.log('\n2️⃣ 检查用户登录状态...')
  const token = getToken()
  if (!token) {
    console.error('❌ 用户未登录')
    results.errors.push('用户未登录，请先登录')
    return results
  }
  console.log('✅ 用户已登录')
  console.log('   Token:', token.substring(0, 20) + '...')
  results.userLogin = true

  // 3. 获取用户信息
  console.log('\n3️⃣ 获取用户信息...')
  try {
    let user = null
    
    // 优先从 Pinia 持久化存储读取
    const userStoreStr = localStorage.getItem('user-store')
    if (userStoreStr) {
      try {
        const userStore = JSON.parse(userStoreStr)
        user = userStore.currentUser
        console.log('✅ 从 user-store 读取用户信息')
      } catch (e) {
        console.warn('⚠️ 解析 user-store 失败')
      }
    }
    
    // 如果没有找到，尝试从旧的 user 键读取
    if (!user) {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        user = JSON.parse(userStr)
        console.log('✅ 从 user 读取用户信息')
      }
    }
    
    if (!user) {
      console.error('❌ 本地没有用户信息')
      console.warn('   可能原因：')
      console.warn('   1. 登录后用户信息未正确保存')
      console.warn('   2. 浏览器清除了缓存')
      console.warn('   建议：重新登录')
      results.errors.push('本地用户信息缺失，请重新登录')
      return results
    }
    
    console.log('✅ 用户信息:')
    console.log('   ID:', user.id)
    console.log('   用户名:', user.username)
    console.log('   余额:', user.balance)

    // 4. 检查当前订单
    console.log('\n4️⃣ 检查当前订单...')
    try {
      const orderResponse = await api.get(`/orders/user/${user.id}/current`)
      const order = orderResponse.data.data

      if (!order) {
        console.warn('⚠️  没有找到当前订单')
        console.warn('   您需要先预约座位才能开始使用')
        results.errors.push('没有预约订单，请先到"座位预约"页面预约')
        return results
      }

      console.log('✅ 找到订单:')
      console.log('   订单ID:', order.id)
      console.log('   订单号:', order.orderNumber)
      console.log('   座位ID:', order.seatId)
      console.log('   套餐ID:', order.packageId)
      console.log('   订单状态:', order.status, getStatusName(order.status))
      console.log('   总金额:', order.totalAmount)
      console.log('   开始时间:', order.startTime)
      console.log('   结束时间:', order.endTime)

      results.hasOrder = true
      results.orderStatus = order.status

      // 5. 检查座位信息
      console.log('\n5️⃣ 检查座位信息...')
      try {
        const seatResponse = await api.get(`/seats/${order.seatId}`)
        const seat = seatResponse.data.data
        console.log('✅ 座位信息:')
        console.log('   座位编号:', seat.seatNumber)
        console.log('   座位名称:', seat.seatName)
        console.log('   座位状态:', seat.status, getSeatStatusName(seat.status))
        console.log('   所属区域:', seat.area)

        results.seatInfo = seat

        // 6. 状态检查
        console.log('\n6️⃣ 状态检查:')
        if (order.status === 1) {
          console.log('✅ 订单状态正确（已预约），可以开始使用')
        } else if (order.status === 2) {
          console.log('⚠️  订单已经在使用中，无需再点击"开始使用"')
        } else {
          console.error('❌ 订单状态异常，无法开始使用')
          results.errors.push(`订单状态=${order.status}(${getStatusName(order.status)})，无法开始使用`)
        }

      } catch (error) {
        console.error('❌ 获取座位信息失败:', error.response?.data?.message || error.message)
        results.errors.push('获取座位信息失败')
      }

    } catch (error) {
      console.error('❌ 获取订单失败:', error.response?.data?.message || error.message)
      results.errors.push('获取订单失败: ' + (error.response?.data?.message || error.message))
    }

  } catch (error) {
    console.error('❌ 解析用户信息失败:', error)
    results.errors.push('用户信息格式错误')
  }

  console.log('\n' + '='.repeat(50))
  console.log('📊 诊断总结:')
  console.log('='.repeat(50))
  console.log('API连接:', results.apiConnection ? '✅' : '❌')
  console.log('用户登录:', results.userLogin ? '✅' : '❌')
  console.log('有预约订单:', results.hasOrder ? '✅' : '❌')
  if (results.orderStatus !== null) {
    console.log('订单状态:', results.orderStatus, `(${getStatusName(results.orderStatus)})`)
  }

  if (results.errors.length > 0) {
    console.log('\n⚠️  发现问题:')
    results.errors.forEach((err, i) => {
      console.log(`${i + 1}. ${err}`)
    })
  } else {
    console.log('\n✅ 系统状态正常，可以开始使用座位')
  }

  return results
}

function getStatusName(status) {
  const statusMap = {
    0: '待支付',
    1: '已支付/预约',
    2: '使用中',
    3: '已完成',
    4: '已取消',
    5: '已退款'
  }
  return statusMap[status] || '未知'
}

function getSeatStatusName(status) {
  const statusMap = {
    0: '空闲',
    1: '已预约',
    2: '使用中',
    3: '维护中'
  }
  return statusMap[status] || '未知'
}

/**
 * 在浏览器控制台快速诊断
 * 用法: 在控制台输入 diagnostic.run()
 */
export const diagnostic = {
  run: runDiagnostics,
  help: () => {
    console.log(`
🔧 座位预约系统诊断工具

使用方法:
  diagnostic.run()  - 运行完整诊断

诊断项目:
  1. API连接检查
  2. 用户登录状态
  3. 用户信息验证
  4. 当前订单检查
  5. 座位信息验证
  6. 状态一致性检查

示例:
  import { diagnostic } from './src/utils/diagnostic.js'
  diagnostic.run()
    `)
  }
}

export default diagnostic
