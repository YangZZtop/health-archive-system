<script setup>
/**
 * H5 居民端布局组件
 * 毛玻璃风格 - 顶部导航 + 底部 TabBar
 */
import { computed } from 'vue'
import { RouterView, RouterLink, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// 底部导航
const tabItems = [
  { path: '/h5', name: '首页', icon: 'mgc_home_4_line' },
  { path: '/h5/checkup', name: '体检', icon: 'mgc_clipboard_line' },
  { path: '/h5/followup', name: '随访', icon: 'mgc_edit_line' },
  { path: '/h5/messages', name: '消息', icon: 'mgc_notification_line' },
]

const isActive = (path) => {
  if (path === '/h5') return route.path === '/h5'
  return route.path.startsWith(path)
}

const userName = computed(() => authStore.user?.name || '居民')

const handleLogout = () => {
  authStore.logout()
  router.push('/h5/login')
}
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 via-white to-blue-50">
    <!-- 顶部导航 -->
    <header class="glass-navbar fixed top-0 left-0 right-0 z-50 safe-area-top">
      <div class="h-12 flex items-center justify-between px-4">
        <span class="text-base font-semibold text-primary-color">{{ route.meta.title }}</span>
        <div class="flex items-center gap-2">
          <span class="text-sm text-secondary-color">{{ userName }}</span>
          <button @click="handleLogout" class="text-xs text-muted-color">退出</button>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="pt-12 pb-16 min-h-screen">
      <RouterView />
    </main>

    <!-- 底部 TabBar -->
    <nav class="glass-navbar fixed bottom-0 left-0 right-0 z-50 safe-area-bottom">
      <div class="flex items-center justify-around h-14">
        <RouterLink
          v-for="item in tabItems"
          :key="item.path"
          :to="item.path"
          :class="[
            'flex flex-col items-center justify-center flex-1 py-1 transition-colors',
            isActive(item.path) ? 'text-blue-500' : 'text-gray-400'
          ]"
        >
          <i :class="[item.icon, 'text-xl']"></i>
          <span class="text-xs mt-0.5">{{ item.name }}</span>
        </RouterLink>
      </div>
    </nav>
  </div>
</template>
