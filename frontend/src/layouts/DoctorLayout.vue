<script setup>
/**
 * 社区医生端布局组件
 * Shadcn 风格 - 与管理端类似，但菜单和权限不同
 */
import { ref, computed } from 'vue'
import { RouterView, RouterLink, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// 侧边栏菜单（医生端菜单较少）
const menuItems = [
  { path: '/doctor/residents', name: '居民管理', icon: 'mgc_group_line' },
  { path: '/doctor/analytics', name: '图表分析', icon: 'mgc_chart_pie_line' },
  { path: '/doctor/notifications', name: '消息通知', icon: 'mgc_notification_line' },
]

const isActive = (path) => route.path.startsWith(path)

// 用户信息
const userName = computed(() => authStore.user?.name || '医生')
const communityName = computed(() => authStore.user?.communityName || '西桃园社区')
const districts = computed(() => authStore.user?.districts || ['桃园小区', '阳光小区'])

// 登出
const handleLogout = () => {
  authStore.logout()
  router.push('/doctor/login')
}
</script>

<template>
  <div class="flex h-screen bg-background">
    <!-- 侧边栏 -->
    <aside class="w-[200px] border-r bg-card flex flex-col">
      <div class="h-14 flex items-center px-4 border-b">
        <i class="mgc_hospital_line text-xl text-primary mr-2"></i>
        <span class="text-lg font-semibold text-primary">健康档案系统</span>
      </div>
      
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
        <div class="text-sm text-muted-foreground">
          首页 / {{ route.meta.title }}
        </div>
        
        <!-- 右侧：社区信息 + 用户 -->
        <div class="flex items-center gap-4">
          <!-- 社区和小区信息 -->
          <div class="text-right">
            <div class="text-sm font-medium">{{ communityName }}</div>
            <div class="text-xs text-muted-foreground">
              {{ districts.join('、') }}
            </div>
          </div>
          <div class="w-px h-8 bg-border"></div>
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

      <main class="flex-1 overflow-auto p-6 bg-muted/30">
        <RouterView />
      </main>
    </div>
  </div>
</template>
