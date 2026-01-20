<script setup>
/**
 * H5 居民端 - 首页
 * 毛玻璃风格 - 显示个人健康概览 - 已接入真实API
 */
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { checkupApi, followupApi, notificationApi } from '@/services/api'

const router = useRouter()
const authStore = useAuthStore()

const userName = computed(() => authStore.user?.name || '居民')
const residentId = computed(() => authStore.user?.id)

const healthSummary = ref({ lastCheckup: '-', checkupCount: 0, followupCount: 0, unreadMessages: 0 })

const quickActions = [
  { name: '体检档案', icon: 'mgc_file_check_line', path: '/h5/checkup', desc: '查看体检报告' },
  { name: '随访记录', icon: 'mgc_clipboard_line', path: '/h5/followup', desc: '查看随访建议' },
  { name: '消息中心', icon: 'mgc_notification_line', path: '/h5/messages', desc: '健康提醒通知' },
]

const recentRecords = ref([])

const loadData = async () => {
  if (!residentId.value) return
  try {
    const checkupRes = await checkupApi.list(residentId.value)
    if (checkupRes.code === 200) {
      const checkups = checkupRes.data || []
      healthSummary.value.checkupCount = checkups.length
      if (checkups.length > 0) {
        healthSummary.value.lastCheckup = checkups[0].checkupDate
        recentRecords.value.push({ id: checkups[0].id, type: '体检', date: checkups[0].checkupDate, summary: checkups[0].type === 'adult' ? '成人体检' : '儿童体检' })
      }
    }
    const followupRes = await followupApi.list(residentId.value)
    if (followupRes.code === 200) {
      const followups = followupRes.data || []
      healthSummary.value.followupCount = followups.length
      if (followups.length > 0) {
        const typeMap = { hypertension: '高血压', diabetes: '糖尿病', mental_disorder: '精神障碍' }
        recentRecords.value.push({ id: followups[0].id, type: '随访', date: followups[0].followupDate, summary: `${typeMap[followups[0].type] || ''}随访` })
      }
    }
    const notifyRes = await notificationApi.list({ page: 1, pageSize: 1 })
    if (notifyRes.code === 200) healthSummary.value.unreadMessages = notifyRes.data.total || 0
  } catch (e) { console.error('加载数据失败', e) }
}

onMounted(loadData)
</script>

<template>
  <div class="p-4 space-y-4">
    <!-- 欢迎卡片 -->
    <div class="glass-card-deep p-5">
      <div class="flex items-center gap-4">
        <div class="w-14 h-14 rounded-full bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center text-white text-2xl">
          {{ userName.charAt(0) }}
        </div>
        <div>
          <h2 class="text-lg font-semibold text-primary-color">{{ userName }}，您好！</h2>
          <p class="text-sm text-secondary-color">上次体检：{{ healthSummary.lastCheckup }}</p>
        </div>
      </div>
    </div>

    <!-- 健康数据概览 -->
    <div class="grid grid-cols-3 gap-3">
      <div class="glass-card p-4 text-center">
        <div class="text-2xl font-bold text-blue-500">{{ healthSummary.checkupCount }}</div>
        <div class="text-xs text-muted-color mt-1">体检次数</div>
      </div>
      <div class="glass-card p-4 text-center">
        <div class="text-2xl font-bold text-green-500">{{ healthSummary.followupCount }}</div>
        <div class="text-xs text-muted-color mt-1">随访记录</div>
      </div>
      <div class="glass-card p-4 text-center">
        <div class="text-2xl font-bold text-orange-500">{{ healthSummary.unreadMessages }}</div>
        <div class="text-xs text-muted-color mt-1">未读消息</div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="glass-card p-4">
      <h3 class="text-base font-medium text-primary-color mb-3">快捷入口</h3>
      <div class="grid grid-cols-3 gap-4">
        <router-link v-for="action in quickActions" :key="action.name" :to="action.path" 
          class="flex flex-col items-center p-3 rounded-xl bg-white/50 hover:bg-white/80 transition-colors">
          <i :class="[action.icon, 'text-2xl text-primary mb-1']"></i>
          <span class="text-sm font-medium text-primary-color">{{ action.name }}</span>
          <span class="text-xs text-muted-color">{{ action.desc }}</span>
        </router-link>
      </div>
    </div>

    <!-- 最近记录 -->
    <div class="glass-card p-4">
      <h3 class="text-base font-medium text-primary-color mb-3">最近记录</h3>
      <div class="space-y-3">
        <div v-for="record in recentRecords" :key="record.id" class="flex items-center gap-3 p-3 rounded-xl bg-white/50">
          <span :class="['w-10 h-10 rounded-full flex items-center justify-center text-white text-sm', record.type === '体检' ? 'bg-blue-500' : 'bg-green-500']">
            <i :class="record.type === '体检' ? 'mgc_file_check_line' : 'mgc_clipboard_line'"></i>
          </span>
          <div class="flex-1 min-w-0">
            <div class="text-sm font-medium text-primary-color">{{ record.type }}记录</div>
            <div class="text-xs text-muted-color truncate">{{ record.summary }}</div>
          </div>
          <div class="text-xs text-muted-color">{{ record.date }}</div>
        </div>
        <div v-if="!recentRecords.length" class="text-center text-muted-color py-4">暂无记录</div>
      </div>
    </div>
  </div>
</template>
