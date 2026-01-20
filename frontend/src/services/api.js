import axios from 'axios'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 创建 axios 实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        // Token 过期，跳转登录
        const authStore = useAuthStore()
        authStore.logout()
        const currentPath = router.currentRoute.value.path
        if (currentPath.startsWith('/admin')) {
          router.push('/admin/login')
        } else if (currentPath.startsWith('/doctor')) {
          router.push('/doctor/login')
        } else {
          router.push('/h5/login')
        }
      }
    }
    return Promise.reject(error)
  }
)

// ========== 认证相关 API ==========
export const authApi = {
  // 区域管理员登录
  adminLogin: (data) => api.post('/auth/admin/login', data),
  // 区域管理员注册
  adminRegister: (data) => api.post('/auth/admin/register', data),
  // 社区医生登录
  doctorLogin: (data) => api.post('/auth/doctor/login', data),
  // 居民登录（身份证号）
  residentLogin: (data) => api.post('/auth/resident/login', data),
}

// ========== 居民相关 API ==========
export const residentApi = {
  // 获取居民列表（分页+筛选）
  list: (params) => api.get('/residents', { params }),
  // 获取统计数据
  stats: () => api.get('/residents/stats'),
  // 获取居民详情
  get: (id) => api.get(`/residents/${id}`),
  // 新增居民
  create: (data) => api.post('/residents', data),
  // 更新居民
  update: (id, data) => api.put(`/residents/${id}`, data),
  // 删除居民
  delete: (id) => api.delete(`/residents/${id}`),
}

// ========== 体检档案 API ==========
export const checkupApi = {
  // 获取居民体检档案列表
  list: (residentId) => api.get('/checkups', { params: { residentId } }),
  // 获取体检档案详情
  get: (id) => api.get(`/checkups/${id}`),
  // 新增体检档案（统一接口，type 由后端根据年龄判断）
  create: (data) => api.post('/checkups', data),
  // 更新体检档案
  update: (id, data) => api.put(`/checkups/${id}`, data),
  // 删除体检档案
  delete: (id) => api.delete(`/checkups/${id}`),
}

// ========== 随访记录 API ==========
export const followupApi = {
  // 获取居民随访记录列表
  list: (residentId, type) => api.get('/followups', { params: { residentId, type } }),
  // 获取随访记录详情
  get: (id) => api.get(`/followups/${id}`),
  // 新增随访记录（统一接口，通过 type 区分类型）
  create: (data) => api.post('/followups', data),
  // 更新随访记录
  update: (id, data) => api.put(`/followups/${id}`, data),
  // 删除随访记录
  delete: (id) => api.delete(`/followups/${id}`),
}

// ========== 社区管理 API ==========
export const communityApi = {
  // 获取社区列表（含小区和医生）
  list: () => api.get('/communities'),
  // 新增社区
  create: (data) => api.post('/communities', data),
  // 更新社区
  update: (id, data) => api.put(`/communities/${id}`, data),
  // 删除社区
  delete: (id) => api.delete(`/communities/${id}`),
  // 新增小区
  createDistrict: (communityId, data) => api.post(`/communities/${communityId}/districts`, data),
  // 更新小区
  updateDistrict: (id, data) => api.put(`/communities/districts/${id}`, data),
  // 删除小区
  deleteDistrict: (id) => api.delete(`/communities/districts/${id}`),
  // 新增医生
  createDoctor: (communityId, data) => api.post(`/communities/${communityId}/doctors`, data),
  // 更新医生
  updateDoctor: (id, data) => api.put(`/communities/doctors/${id}`, data),
  // 删除医生
  deleteDoctor: (id) => api.delete(`/communities/doctors/${id}`),
}

// ========== 统计分析 API ==========
// 统计数据通过 residentApi.stats() 获取
export const analyticsApi = {
  // 获取统计概览（复用居民统计）
  getOverview: () => api.get('/residents/stats'),
}

// ========== 消息通知 API ==========
export const notificationApi = {
  // 获取通知列表
  list: (params) => api.get('/notifications', { params }),
  // 发送通知
  send: (data) => api.post('/notifications', data),
  // 标记已读
  markRead: (id) => api.put(`/notifications/${id}/read`),
  // 获取未读数量
  getUnreadCount: () => api.get('/notifications/unread-count'),
}

// ========== 账号管理 API ==========
export const accountApi = {
  // 获取管理员账号列表
  list: (params) => api.get('/admins', { params }),
  // 新增管理员账号
  create: (data) => api.post('/admins', data),
  // 更新管理员账号
  update: (id, data) => api.put(`/admins/${id}`, data),
  // 删除管理员账号
  delete: (id) => api.delete(`/admins/${id}`),
  // 切换账号状态
  toggleStatus: (id) => api.put(`/admins/${id}/toggle-status`),
}

export default api
