import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

// PC端 - 区域管理端路由
const adminRoutes = [
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '区域管理员登录', requiresAuth: false }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      {
        path: '',
        redirect: '/admin/residents'
      },
      {
        path: 'residents',
        name: 'AdminResidents',
        component: () => import('@/views/admin/Residents.vue'),
        meta: { title: '居民管理' }
      },
      {
        path: 'resident/:id',
        name: 'AdminResidentDetail',
        component: () => import('@/views/admin/ResidentDetail.vue'),
        meta: { title: '居民详情' }
      },
      {
        path: 'accounts',
        name: 'AdminAccounts',
        component: () => import('@/views/admin/Accounts.vue'),
        meta: { title: '区域账号管理' }
      },
      {
        path: 'communities',
        name: 'AdminCommunities',
        component: () => import('@/views/admin/Communities.vue'),
        meta: { title: '社区管理' }
      },
      {
        path: 'analytics',
        name: 'AdminAnalytics',
        component: () => import('@/views/admin/Analytics.vue'),
        meta: { title: '图表分析' }
      },
      {
        path: 'notifications',
        name: 'AdminNotifications',
        component: () => import('@/views/admin/Notifications.vue'),
        meta: { title: '消息通知' }
      }
    ]
  }
]

// PC端 - 社区医生端路由
const doctorRoutes = [
  {
    path: '/doctor/login',
    name: 'DoctorLogin',
    component: () => import('@/views/doctor/Login.vue'),
    meta: { title: '社区医生登录', requiresAuth: false }
  },
  {
    path: '/doctor',
    component: () => import('@/layouts/DoctorLayout.vue'),
    meta: { requiresAuth: true, role: 'doctor' },
    children: [
      {
        path: '',
        redirect: '/doctor/residents'
      },
      {
        path: 'residents',
        name: 'DoctorResidents',
        component: () => import('@/views/doctor/Residents.vue'),
        meta: { title: '居民管理' }
      },
      {
        path: 'resident/:id',
        name: 'DoctorResidentDetail',
        component: () => import('@/views/doctor/ResidentDetail.vue'),
        meta: { title: '居民详情' }
      },
      {
        path: 'analytics',
        name: 'DoctorAnalytics',
        component: () => import('@/views/doctor/Analytics.vue'),
        meta: { title: '图表分析' }
      },
      {
        path: 'notifications',
        name: 'DoctorNotifications',
        component: () => import('@/views/doctor/Notifications.vue'),
        meta: { title: '消息通知' }
      }
    ]
  }
]

// H5端 - 居民端路由
const h5Routes = [
  {
    path: '/h5/login',
    name: 'H5Login',
    component: () => import('@/views/h5/Login.vue'),
    meta: { title: '居民登录', requiresAuth: false }
  },
  {
    path: '/h5',
    component: () => import('@/layouts/H5Layout.vue'),
    meta: { requiresAuth: true, role: 'resident' },
    children: [
      {
        path: '',
        name: 'H5Home',
        component: () => import('@/views/h5/Home.vue'),
        meta: { title: '我的健康档案' }
      },
      {
        path: 'checkup',
        name: 'H5Checkup',
        component: () => import('@/views/h5/Checkup.vue'),
        meta: { title: '体检档案' }
      },
      {
        path: 'checkup/:id',
        name: 'H5CheckupDetail',
        component: () => import('@/views/h5/CheckupDetail.vue'),
        meta: { title: '体检详情' }
      },
      {
        path: 'followup',
        name: 'H5Followup',
        component: () => import('@/views/h5/Followup.vue'),
        meta: { title: '随访记录' }
      },
      {
        path: 'messages',
        name: 'H5Messages',
        component: () => import('@/views/h5/Messages.vue'),
        meta: { title: '消息中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/admin/login'
    },
    ...adminRoutes,
    ...doctorRoutes,
    ...h5Routes,
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/NotFound.vue')
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title 
    ? `${to.meta.title} - 社区健康档案系统` 
    : '社区居民健康档案管理系统'
  
  const authStore = useAuthStore()
  
  // 不需要认证的页面直接放行
  if (to.meta.requiresAuth === false) {
    next()
    return
  }
  
  // 需要认证但未登录
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    // 根据路径判断跳转到哪个登录页
    if (to.path.startsWith('/admin')) {
      next('/admin/login')
    } else if (to.path.startsWith('/doctor')) {
      next('/doctor/login')
    } else if (to.path.startsWith('/h5')) {
      next('/h5/login')
    } else {
      next('/admin/login')
    }
    return
  }
  
  next()
})

export default router
