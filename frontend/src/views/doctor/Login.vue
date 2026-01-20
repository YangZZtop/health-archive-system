<script setup>
/**
 * 社区医生登录页
 * Shadcn 风格
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/services/api'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  phone: '',
  password: ''
})
const loading = ref(false)
const error = ref('')

const handleLogin = async () => {
  if (!form.value.phone || !form.value.password) {
    error.value = '请输入手机号和密码'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const res = await authApi.doctorLogin({
      phone: form.value.phone,
      password: form.value.password
    })
    
    if (res.code === 200) {
      authStore.login(res.data.user, res.data.token, 'doctor')
      router.push('/doctor/residents')
    } else {
      error.value = res.message || '登录失败'
    }
  } catch (e) {
    error.value = e.response?.data?.message || '登录失败，请检查手机号和密码'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-muted/30">
    <div class="card w-[400px]">
      <div class="card-header text-center">
        <div class="text-4xl mb-2">👨‍⚕️</div>
        <h1 class="card-title text-xl">社区健康档案管理系统</h1>
        <p class="text-sm text-muted-foreground">社区医生登录</p>
      </div>
      
      <div class="card-content">
        <form @submit.prevent="handleLogin" class="space-y-4">
          <div class="space-y-2">
            <label class="text-sm font-medium">手机号</label>
            <input 
              v-model="form.phone"
              type="text" 
              class="input" 
              placeholder="请输入管理员分配的手机号"
            />
          </div>
          
          <div class="space-y-2">
            <label class="text-sm font-medium">密码</label>
            <input 
              v-model="form.password"
              type="password" 
              class="input" 
              placeholder="请输入密码"
            />
          </div>
          
          <div v-if="error" class="text-sm text-destructive">{{ error }}</div>
          
          <button 
            type="submit" 
            class="btn-primary w-full"
            :disabled="loading"
          >
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>
        
        <div class="mt-4 text-center text-sm text-muted-foreground">
          <router-link to="/admin/login" class="hover:text-primary">管理员登录</router-link>
          <span class="mx-2">|</span>
          <router-link to="/h5/login" class="hover:text-primary">居民登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>
