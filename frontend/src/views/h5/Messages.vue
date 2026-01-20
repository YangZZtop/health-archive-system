<script setup>
/**
 * H5 居民端 - 消息中心
 * 使用 MingCute 图标
 */
import { ref, computed } from 'vue'

const messages = ref([
  { id: 1, type: 'checkup', title: '体检提醒', content: '您的年度体检时间已到，请于本月内前往社区卫生服务中心进行体检。', time: '2025-01-18', read: false },
  { id: 2, type: 'health', title: '高血压注意事项', content: '冬季血压容易波动，请注意保暖，按时服药，定期监测血压。', time: '2025-01-15', read: false },
  { id: 3, type: 'vaccine', title: '疫苗接种通知', content: '流感疫苗接种已开始，建议老年人和慢性病患者尽早接种。', time: '2025-01-10', read: true },
  { id: 4, type: 'activity', title: '健康讲座通知', content: '本周六上午9点，社区将举办糖尿病防治知识讲座，欢迎参加。', time: '2025-01-05', read: true },
])

const getTypeIcon = (type) => {
  const icons = { checkup: 'mgc_file_check_line', health: 'mgc_capsule_line', vaccine: 'mgc_syringe_line', activity: 'mgc_announcement_line' }
  return icons[type] || 'mgc_notification_line'
}

const getTypeColor = (type) => {
  const colors = { checkup: 'bg-blue-500', health: 'bg-orange-500', vaccine: 'bg-green-500', activity: 'bg-purple-500' }
  return colors[type] || 'bg-gray-500'
}

const showDetail = ref(false)
const selectedMessage = ref(null)

const viewMessage = (msg) => {
  msg.read = true
  selectedMessage.value = msg
  showDetail.value = true
}

const unreadCount = computed(() => messages.value.filter(m => !m.read).length)
</script>

<template>
  <div class="p-4 space-y-4">
    <div class="glass-card-deep p-4">
      <h2 class="text-lg font-semibold text-primary-color flex items-center gap-2">
        <i class="mgc_notification_line text-xl"></i> 消息中心
      </h2>
      <p class="text-sm text-secondary-color mt-1">{{ unreadCount }} 条未读消息</p>
    </div>

    <div class="space-y-3">
      <div v-for="msg in messages" :key="msg.id" 
        @click="viewMessage(msg)"
        :class="['glass-card p-4 active:scale-[0.98] transition-transform cursor-pointer', !msg.read ? 'border-l-4 border-blue-500' : '']">
        <div class="flex items-start gap-3">
          <span :class="['w-10 h-10 rounded-xl flex items-center justify-center text-white', getTypeColor(msg.type)]">
            <i :class="[getTypeIcon(msg.type), 'text-lg']"></i>
          </span>
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2">
              <span class="text-base font-medium text-primary-color">{{ msg.title }}</span>
              <span v-if="!msg.read" class="w-2 h-2 rounded-full bg-red-500"></span>
            </div>
            <p class="text-sm text-secondary-color mt-1 line-clamp-2">{{ msg.content }}</p>
            <div class="text-xs text-muted-color mt-2">{{ msg.time }}</div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!messages.length" class="glass-card p-8 text-center">
      <i class="mgc_notification_line text-4xl text-muted-color mb-2"></i>
      <div class="text-secondary-color">暂无消息</div>
    </div>

    <!-- 消息详情弹窗 -->
    <div v-if="showDetail" class="fixed inset-0 bg-black/50 z-50 flex items-end" @click.self="showDetail = false">
      <div class="w-full bg-white rounded-t-2xl p-6 max-h-[80vh] overflow-auto safe-area-bottom">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-semibold">{{ selectedMessage?.title }}</h3>
          <button @click="showDetail = false" class="w-8 h-8 rounded-full bg-gray-100 flex items-center justify-center">
            <i class="mgc_close_line"></i>
          </button>
        </div>
        <div class="text-xs text-muted-color mb-4">{{ selectedMessage?.time }}</div>
        <div class="text-sm text-secondary-color leading-relaxed">{{ selectedMessage?.content }}</div>
      </div>
    </div>
  </div>
</template>
