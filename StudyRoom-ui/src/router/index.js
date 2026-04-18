import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user.js'
import { useAdminStore } from '../store/admin.js'

// 用户端路由
const UserRoutes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/user/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/user/Login.vue'),
    meta: { title: '登录', hideForAuth: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/user/Register.vue'),
    meta: { title: '注册', hideForAuth: true }
  },
  {
    path: '/seats',
    name: 'Seats',
    component: () => import('../views/user/Seats.vue'),
    meta: { title: '座位选择', requiresAuth: true }
  },
  {
    path: '/my-seat',
    name: 'MySeat',
    component: () => import('../views/user/MySeat.vue'),
    meta: { title: '我的座位', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/user/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/payment',
    name: 'Payment',
    component: () => import('../views/user/Payment.vue'),
    meta: { title: '支付页面', requiresAuth: true }
  },
  {
    path: '/alipay-payment',
    name: 'AlipayPayment',
    component: () => import('../views/user/AlipayPayment.vue'),
    meta: { title: '支付宝支付', requiresAuth: true }
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('../views/user/Notifications.vue'),
    meta: { title: '消息通知', requiresAuth: true }
  },
  {
    path: '/help',
    name: 'HelpCenter',
    component: () => import('../views/user/HelpCenter.vue'),
    meta: { title: '帮助中心' }
  },
  {
    path: '/contact',
    name: 'Contact',
    component: () => import('../views/user/Contact.vue'),
    meta: { title: '联系我们' }
  },
  {
    path: '/feedback',
    name: 'Feedback',
    component: () => import('../views/user/Feedback.vue'),
    meta: { title: '反馈建议' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('../views/user/About.vue'),
    meta: { title: '关于我们' }
  },
  {
    path: '/terms',
    name: 'Terms',
    component: () => import('../views/user/Terms.vue'),
    meta: { title: '使用条款' }
  },
  {
    path: '/privacy',
    name: 'Privacy',
    component: () => import('../views/user/Privacy.vue'),
    meta: { title: '隐私政策' }
  }
]

// 管理端路由
const AdminRoutes = [
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/Layout.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '仪表板' }
      },
      {
        path: 'seats',
        name: 'AdminSeats',
        component: () => import('../views/admin/Seats.vue'),
        meta: { title: '座位管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('../views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'packages',
        name: 'AdminPackages',
        component: () => import('../views/admin/Packages.vue'),
        meta: { title: '套餐管理' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('../views/admin/Orders.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'monitoring',
        name: 'AdminMonitoring',
        component: () => import('../views/admin/Monitoring.vue'),
        meta: { title: '实时监控' }
      },
      {
        path: 'reports',
        name: 'AdminReports',
        component: () => import('../views/admin/Reports.vue'),
        meta: { title: '统计报表' }
      },
      {
        path: 'admins',
        name: 'AdminAdmins',
        component: () => import('../views/admin/Admins.vue'),
        meta: { title: '管理员管理' }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('../views/admin/AdminProfile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'operation-logs',
        name: 'AdminOperationLogs',
        component: () => import('../views/admin/OperationLogs.vue'),
        meta: { title: '操作日志' }
      },
      {
        path: 'broadcast',
        name: 'AdminBroadcast',
        component: () => import('../views/admin/BroadcastNotification.vue'),
        meta: { title: '广播通知' }
      }
    ]
  }
]

// 合并所有路由
const routes = [
  ...UserRoutes,
  ...AdminRoutes,
  {
    path: '/admin-login',
    name: 'AdminLogin',
    component: () => import('../views/AdminLogin.vue'),
    meta: { title: '管理员登录', hideForAuth: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const adminStore = useAdminStore()

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 自习室管理系统` : '自习室管理系统'

  // 初始化状态（状态持久化插件会自动恢复，这里只需要同步检查）
  userStore.initUserState()
  adminStore.initAdminState()

  // 检查路由是否需要管理员权限（包括父路由的 meta）
  const requiresAdmin = to.meta.requiresAdmin || to.matched.some(record => record.meta.requiresAdmin)
  const requiresAuth = to.meta.requiresAuth || to.matched.some(record => record.meta.requiresAuth)

  console.log('=== 路由守卫调试 ===')
  console.log('目标路由:', to.path)
  console.log('需要认证:', requiresAuth)
  console.log('需要管理员:', requiresAdmin)
  console.log('用户登录状态:', userStore.isLoggedIn)
  console.log('管理员登录状态:', adminStore.isLoggedIn)
  console.log('==================')

  // 检查是否需要管理员权限
  if (requiresAdmin) {
    console.log('需要管理员权限，检查权限...')
    if (!adminStore.isLoggedIn) {
      console.log('管理员未登录，重定向到登录页')
      next('/admin-login')
      return
    }
    if (!adminStore.isAdmin) {
      console.log('不是管理员，重定向到登录页')
      next('/admin-login')
      return
    }
    console.log('管理员权限验证通过')
  }

  // 检查是否需要登录（用户端和管理端分开处理）
  if (requiresAuth) {
    // 管理后台路由
    if (to.path.startsWith('/admin')) {
      if (!adminStore.isLoggedIn) {
        console.log('管理后台需要登录，重定向到管理员登录页')
        next('/admin-login')
        return
      }
    } else {
      // 用户端路由
      if (!userStore.isLoggedIn) {
        console.log('用户端需要登录，重定向到用户登录页')
        next('/login')
        return
      }
    }
  }

  // 已登录用户访问登录/注册页面时重定向（用户端和管理端分开处理）
  if (to.meta.hideForAuth) {
    if (to.path === '/admin-login') {
      // 管理员登录页 - 只检查管理员登录状态
      if (adminStore.isLoggedIn) {
        next('/admin')
        return
      }
    } else {
      // 用户登录/注册页 - 只检查用户登录状态
      if (userStore.isLoggedIn) {
        next('/')
        return
      }
    }
  }

  console.log('路由守卫通过，继续导航')
  next()
})

export default router
