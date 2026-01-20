<script setup>
/**
 * 区域管理端布局组件
 * Shadcn 风格 - 侧边栏 + 顶部导航 + 主内容区
 */
import { ref, computed } from 'vue'
import { RouterView, RouterLink, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// 侧边栏菜单
const menuItems = [
  { path: '/admin/residents', name: '居民管理', icon: 'mgc_group_line' },
  { path: '/admin/analytics', name: '图表分析', icon: 'mgc_chart_pie_line' },
  { path: '/admin/notifications', name: '消息通知', icon: 'mgc_notification_line' },
  { path: '/admin/accounts', name: '区域账号管理', icon: 'mgc_user_setting_line' },
  { path: '/admin/communities', name: '社区管理', icon: 'mgc_building_1_line' },
]

// 当前激活菜单
const isActive = (path) => route.path.startsWith(path)

// 用户信息
const userName = computed(() => authStore.user?.name || '管理员')
const regionName = computed(() => authStore.user?.regionName || '西桃园街道管理中心')

// 登出
const handleLogout = () => {
  authStore.logout()
  router.push('/admin/login')
}
</script>

<template>
  <div class="flex h-screen bg-background">
    <!-- 侧边栏 -->
    <aside class="w-[200px] border-r bg-card flex flex-col">
      <!-- Logo -->
      <div class="h-14 flex items-center px-4 border-b">
        <i class="mgc_hospital_line text-xl text-primary mr-2"></i>
        <span class="text-lg font-semibold text-primary">健康档案系统</span>
      </div>
      
      <!-- 导航菜单 -->
      <nav class="flex-1 p-3 space-y-1">
        <RouterLink
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          :class="[
            'flex items-center gap-3 px-3 py-2.5 rounded-md text-sm font-medium transition-colors',
            isActive(item.path)
              ? 'bg-primary text-primary-foreground'
              : 'text-muted-foreground hover:bg-secondary hover:text-foreground'
          ]"
        >
          <i :class="[item.icon, 'text-lg']"></i>
          {{ item.name }}
        </RouterLink>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <div class="flex-1 flex flex-col overflow-hidden">
      <!-- 顶部导航 -->
      <header class="h-14 border-b bg-card flex items-center justify-between px-6">
        <!-- 左侧：面包屑 -->
        <div class="text-sm text-muted-foreground">
          首页 / {{ route.meta.title }}
        </div>
        
        <!-- 右侧：用户信息 -->
        <div class="flex items-center gap-4">
          <span class="text-sm text-muted-foreground">{{ regionName }}</span>
          <div class="flex items-center gap-2">
            <span class="w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary text-sm">
              {{ userName.charAt(0) }}
            </span>
            <span class="text-sm font-medium">{{ userName }}</span>
          </div>
          <button 
            @click="handleLogout"
            class="btn-ghost btn-sm text-muted-foreground hover:text-foreground"
          >
            退出
          </button>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="flex-1 overflow-auto p-6 bg-muted/30">
        <RouterView />
      </main>
    </div>
  </div>
</template>
