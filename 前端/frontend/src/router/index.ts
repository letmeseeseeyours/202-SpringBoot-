import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/components/Layout/AppLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/seat/SeatList.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('@/views/reservation/MyReservation.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/MessageList.vue'),
        meta: { title: '消息中心' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/auth/Profile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'violations',
        name: 'MyViolations',
        component: () => import('@/views/user/MyViolation.vue'),
        meta: { title: '我的违规' }
      },
      {
        path: 'reviews',
        name: 'MyReviews',
        component: () => import('@/views/user/MyReview.vue'),
        meta: { title: '我的评价' }
      },
      {
        path: 'feedback',
        name: 'MyFeedback',
        component: () => import('@/views/user/MyFeedback.vue'),
        meta: { title: '我的反馈' }
      },
      {
        path: 'checkin',
        name: 'Checkin',
        component: () => import('@/views/reservation/Checkin.vue'),
        meta: { title: '签到' }
      },
      {
        path: 'admin',
        redirect: '/admin/seats',
        meta: { requiresAdmin: true }
      },
      {
        path: 'admin/seats',
        name: 'AdminSeats',
        component: () => import('@/views/admin/SeatManagement.vue'),
        meta: { title: '座位管理', requiresAdmin: true }
      },
      {
        path: 'admin/reservations',
        name: 'AdminReservations',
        component: () => import('@/views/admin/ReservationManagement.vue'),
        meta: { title: '预约管理', requiresAdmin: true }
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理', requiresAdmin: true }
      },
      {
        path: 'admin/password-reset-requests',
        name: 'AdminPasswordResetRequests',
        component: () => import('@/views/admin/PasswordResetRequests.vue'),
        meta: { title: '重置密码申请', requiresAdmin: true }
      },
      {
        path: 'admin/statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue'),
        meta: { title: '数据统计', requiresAdmin: true }
      },
      {
        path: 'admin/violations',
        name: 'AdminViolations',
        component: () => import('@/views/admin/ViolationManagement.vue'),
        meta: { title: '违规管理', requiresAdmin: true }
      },
      {
        path: 'admin/reviews',
        name: 'AdminReviews',
        component: () => import('@/views/admin/ReviewManagement.vue'),
        meta: { title: '座位评价管理', requiresAdmin: true }
      },
      {
        path: 'admin/operation-logs',
        name: 'AdminOperationLogs',
        component: () => import('@/views/admin/OperationLog.vue'),
        meta: { title: '操作日志', requiresAdmin: true }
      },
      {
        path: 'admin/config',
        name: 'AdminConfig',
        component: () => import('@/views/admin/ConfigManagement.vue'),
        meta: { title: '配置管理', requiresAdmin: true }
      },
      {
        path: 'admin/study-rooms',
        name: 'AdminStudyRooms',
        component: () => import('@/views/admin/StudyRoomManagement.vue'),
        meta: { title: '自习室位置', requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 检查是否需要登录（包括父路由的 meta）
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin)
  
  console.log('路由守卫:', {
    to: to.path,
    requiresAuth,
    requiresAdmin,
    isLogin: userStore.isLogin,
    token: localStorage.getItem('token') ? '存在' : '不存在'
  })
  
  // 需要登录的路由
  if (requiresAuth && !userStore.isLogin) {
    // 检查 localStorage 中是否有 token（防止状态不同步）
    const token = localStorage.getItem('token')
    if (!token) {
      console.log('需要登录但无 token，跳转到登录页')
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    } else {
      // 如果有 token 但 store 中没有，尝试恢复状态
      console.log('发现 token，尝试恢复用户状态')
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try {
          userStore.setUserInfoValue(JSON.parse(userInfo))
          userStore.setTokenValue(token)
          console.log('用户状态已恢复')
        } catch (e) {
          console.error('恢复用户状态失败:', e)
        }
      }
    }
  }
  
  // 需要管理员权限的路由
  if (requiresAdmin) {
    if (!userStore.isLogin) {
      // 检查 localStorage
      const token = localStorage.getItem('token')
      if (!token) {
        next({ path: '/login' })
        return
      }
    }
    if (!userStore.isAdmin) {
      next({ path: '/home' })
      return
    }
  }
  
  // 已登录用户访问登录页，重定向到首页
  if (to.path === '/login') {
    const token = localStorage.getItem('token')
    if (token || userStore.isLogin) {
      next({ path: '/home' })
      return
    }
  }
  
  next()
})

export default router
