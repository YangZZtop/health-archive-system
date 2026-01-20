import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '') // admin | doctor | resident

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'admin')
  const isDoctor = computed(() => role.value === 'doctor')
  const isResident = computed(() => role.value === 'resident')

  // 登录
  function login(userData, userToken, userRole) {
    user.value = userData
    token.value = userToken
    role.value = userRole
    localStorage.setItem('token', userToken)
    localStorage.setItem('role', userRole)
    localStorage.setItem('user', JSON.stringify(userData))
  }

  // 登出
  function logout() {
    user.value = null
    token.value = ''
    role.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('user')
  }

  // 初始化（从 localStorage 恢复）
  function init() {
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      try {
        user.value = JSON.parse(savedUser)
      } catch (e) {
        console.error('Failed to parse user data')
      }
    }
  }

  // 初始化
  init()

  return {
    user,
    token,
    role,
    isLoggedIn,
    isAdmin,
    isDoctor,
    isResident,
    login,
    logout
  }
})
