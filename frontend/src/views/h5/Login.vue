<script setup>
/**
 * 居民端登录页
 * 毛玻璃风格 - 身份证号登录
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/services/api'

const router = useRouter()
const authStore = useAuthStore()

const idCard = ref('')
const loading = ref(false)
const error = ref('')

// 身份证号验证
const validateIdCard = (id) => {
  return /^\d{17}[\dXx]$/.test(id)
}

const handleLogin = async () => {
  if (!idCard.value) {
    error.value = '请输入身份证号'
    return
  }
  
  if (!validateIdCard(idCard.value)) {
    error.value = '请输入正确的身份证号'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const res = await authApi.residentLogin({ idCard: idCard.value })
    
    if (res.code === 200) {
      authStore.login(res.data.user, res.data.token, 'resident')
      router.push('/h5')
    } else {
      error.value = res.message || '登录失败'
    }
  } catch (e) {
    error.value = e.response?.data?.message || '登录失败，请确认身份证号已在系统中登记'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex flex-col bg-gradient-to-br from-blue-50 via-white to-blue-100">
    <!-- 顶部装饰 -->
    <div class="h-48 relative overflow-hidden">
      <div class="absolute inset-0 bg-gradient-to-br from-blue-400 to-blue-600"></div>
      <div class="absolute bottom-0 left-0 right-0 h-12 bg-gradient-to-t from-white/20 to-transparent"></div>
      <div class="relative z-10 flex flex-col items-center justify-center h-full text-white">
        <div class="text-5xl mb-2">🏥</div>
        <h1 class="text-xl font-semibold">社区健康档案</h1>
      </div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="flex-1 px-6 -mt-8">
      <div class="glass-card-deep p-6">
        <h2 class="text-lg font-semibold text-center text-primary-color mb-6">居民登录</h2>
        
        <form @submit.prevent="handleLogin" class="space-y-5">
          <div class="space-y-2">
            <label class="text-sm font-medium text-secondary-color">身份证号</label>
            <input 
              v-model="idCard"
              type="text" 
              class="input-glass" 
              placeholder="请输入您的身份证号"
              maxlength="18"
            />
          </div>
          
          <div v-if="error" class="text-sm text-red-500 text-center">{{ error }}</div>
          
          <button 
            type="submit" 
            class="btn-glass w-full"
            :disabled="loading"
          >
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>
        
        <p class="mt-6 text-center text-sm text-muted-color">
          请使用已在社区登记的身份证号登录
        </p>
      </div>
    </div>
    
    <!-- 底部链接 -->
    <div class="p-6 text-center text-sm text-muted-color">
      <router-link to="/admin/login" class="text-blue-500">管理员入口</router-link>
      <span class="mx-3">|</span>
      <router-link to="/doctor/login" class="text-blue-500">医生入口</router-link>
    </div>
  </div>
</template>
