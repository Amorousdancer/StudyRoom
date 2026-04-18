// API配置文件 - 自动环境切换
const isDev = import.meta.env.DEV

// 开发环境: 使用完整URL指向本地后端
// 生产环境: 使用相对路径，配合nginx反向代理
export const API_BASE_URL = isDev ? 'http://localhost:8081/api' : '/api'

// API接口路径
export const API_ENDPOINTS = {
  // 用户管理
  USER: {
    REGISTER: '/users/register',
    LOGIN: '/users/login',
    LIST: '/users',
    GET_USER: '/users',
    UPDATE_USER: '/users',
    GET_USERS: '/users/page'
  },
  
  // 座位管理
  SEAT: {
    LIST: '/seats',
    GET_SEATS: '/seats',
    GET_SEAT: '/seats',
    CREATE_SEAT: '/seats',
    UPDATE_SEAT: '/seats',
    DELETE_SEAT: '/seats',
    UPDATE_STATUS: '/seats'
  },
  
  // 套餐管理
  PACKAGE: {
    LIST: '/packages',
    GET_PACKAGES: '/packages',
    ENABLED: '/packages/enabled',
    GET_ENABLED_PACKAGES: '/packages/enabled',
    CREATE_PACKAGE: '/packages',
    UPDATE_PACKAGE: '/packages',
    DELETE_PACKAGE: '/packages',
    UPDATE_STATUS: '/packages'
  },
  
  // 订单管理
  ORDER: {
    BASE: '/orders',
    LIST: '/orders',
    CREATE_ORDER: '/orders',
    GET_ORDER: '/orders',
    GET_USER_ORDERS: '/orders/user',
    GET_EXPIRED_ORDERS: '/orders/expired',
    UPDATE_STATUS: '/orders'
  },
  
  // 座位预约
  RESERVATION: {
    RESERVE: '/seat-reservation/reserve',
    CANCEL: '/seat-reservation/cancel',
    START_USING: '/seat-reservation/start-using',
    END_USING: '/seat-reservation/end-using',
    GET_AVAILABLE: '/seat-reservation/seats/available',
    GET_CURRENT: '/seat-reservation/user'
  },
  
  // 消息通知
  NOTIFICATION: {
    BASE: '/notifications',
    GET_USER_NOTIFICATIONS: '/notifications/user',
    GET_UNREAD_COUNT: '/notifications/user',
    MARK_READ: '/notifications',
    MARK_ALL_READ: '/notifications/user'
  },
  
  // 自动释放
  AUTO_RELEASE: {
    PROCESS_EXPIRED: '/auto-release/process-expired',
    GET_EXPIRED_ORDERS: '/auto-release/expired-orders',
    GET_STATISTICS: '/auto-release/statistics'
  },
  
  // 实时监控
  MONITORING: {
    SEAT_OVERVIEW: '/monitoring/seats/overview',
    ONLINE_USERS: '/monitoring/users/online',
    TODAY_REVENUE: '/monitoring/revenue/today',
    WEEKLY_REVENUE: '/monitoring/revenue/weekly',
    CUSTOMER_FLOW: '/monitoring/customer-flow',
    POPULAR_SEATS: '/monitoring/seats/popular',
    SYSTEM_HEALTH: '/monitoring/system/health',
    DASHBOARD: '/monitoring/dashboard'
  },
  
  // 统计报表
  REPORT: {
    REVENUE: '/reports/revenue',
    CUSTOMER_FLOW: '/reports/customer-flow',
    SEAT_UTILIZATION: '/reports/seat-utilization',
    USER_ACTIVITY: '/reports/user-activity'
  }
}

// 响应状态码
export const RESPONSE_STATUS = {
  SUCCESS: 200,
  CREATED: 201,
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  INTERNAL_SERVER_ERROR: 500
}

// 座位状态
export const SEAT_STATUS = {
  AVAILABLE: 0,    // 空闲
  RESERVED: 1,     // 已预约
  OCCUPIED: 2      // 使用中
}

// 订单状态
export const ORDER_STATUS = {
  PAID: 1,         // 已支付（预约状态）
  USING: 2,        // 使用中
  COMPLETED: 3,    // 已完成
  CANCELLED: 4     // 已取消
}

// 通知类型
export const NOTIFICATION_TYPE = {
  REMINDER: 1,           // 提醒类型（座位即将过期）
  EXPIRED: 2,            // 过期通知（座位已过期）
  RESERVED: 3,           // 预约成功通知
  USAGE_STARTED: 4,      // 使用开始通知
  USAGE_ENDED: 5,        // 使用结束通知
  INSUFFICIENT_BALANCE: 6 // 余额不足提醒
}
