<script setup>
/**
 * 社区医生端 - 消息通知
 * 接收管理员通知 + 向本社区居民发送通知
 */
import { ref } from 'vue'

// 接收的通知
const receivedNotifications = ref([
  { id: 1, title: '年度体检安排', from: '区域管理中心', content: '请组织本社区居民于本月完成体检...', time: '2025-01-15', read: true },
  { id: 2, title: '高血压随访要求', from: '区域管理中心', content: '请加强高血压人群随访...', time: '2025-01-10', read: false },
])

// 发送的通知
const sentNotifications = ref([
  { id: 1, title: '体检时间通知', target: '全部居民', content: '本周六上午9点开始体检...', time: '2025-01-16', status: 'sent' },
])

const activeTab = ref('received')
const showSendModal = ref(false)
const newNotification = ref({ title: '', targetType: 'all', targetTag: '', content: '' })

const tags = ['高血压', '糖尿病', '儿童']

const handleSend = () => {
  sentNotifications.value.unshift({
    id: Date.now(),
    title: newNotification.value.title,
    target: newNotification.value.targetType === 'all' ? '全部居民' : newNotification.value.targetTag,
    content: newNotification.value.content,
    time: new Date().toISOString().split('T')[0],
    status: 'sent'
  })
  showSendModal.value = false
  newNotification.value = { title: '', targetType: 'all', targetTag: '', content: '' }
}
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-xl font-semibold flex items-center gap-2"><i class="mgc_notification_line text-primary"></i> 消息通知</h1>
      <button @click="showSendModal = true" class="btn-primary"><i class="mgc_add_line mr-1"></i> 发送通知</button>
    </div>

    <!-- Tab 切换 -->
    <div class="border-b">
      <div class="flex gap-6">
        <button @click="activeTab = 'received'" :class="['pb-3 text-sm font-medium border-b-2 transition-colors', activeTab === 'received' ? 'border-primary text-primary' : 'border-transparent text-muted-foreground']">
          接收的通知 <span class="badge-primary ml-1">{{ receivedNotifications.filter(n => !n.read).length }}</span>
        </button>
        <button @click="activeTab = 'sent'" :class="['pb-3 text-sm font-medium border-b-2 transition-colors', activeTab === 'sent' ? 'border-primary text-primary' : 'border-transparent text-muted-foreground']">
          已发送
        </button>
      </div>
    </div>

    <!-- 接收的通知 -->
    <div v-if="activeTab === 'received'" class="space-y-3">
      <div v-for="n in receivedNotifications" :key="n.id" :class="['card p-4', !n.read ? 'border-l-4 border-primary' : '']">
        <div class="flex items-start justify-between">
          <div>
            <div class="font-medium flex items-center gap-2">{{ n.title }} <span v-if="!n.read" class="w-2 h-2 rounded-full bg-red-500"></span></div>
            <div class="text-sm text-muted-foreground mt-1">来自：{{ n.from }}</div>
          </div>
          <span class="text-xs text-muted-foreground">{{ n.time }}</span>
        </div>
        <p class="text-sm text-muted-foreground mt-2">{{ n.content }}</p>
      </div>
    </div>

    <!-- 已发送 -->
    <div v-if="activeTab === 'sent'" class="card">
      <table class="table">
        <thead><tr><th>标题</th><th>发送对象</th><th>发送时间</th><th>状态</th></tr></thead>
        <tbody>
          <tr v-for="n in sentNotifications" :key="n.id">
            <td class="font-medium">{{ n.title }}</td>
            <td><span class="badge-primary">{{ n.target }}</span></td>
            <td>{{ n.time }}</td>
            <td><span class="badge-success">已发送</span></td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 发送弹窗 -->
    <div v-if="showSendModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[500px]">
        <div class="card-header"><h2 class="card-title">发送通知</h2></div>
        <div class="card-content space-y-4">
          <div class="space-y-2"><label class="text-sm font-medium">标题 *</label><input v-model="newNotification.title" class="input" /></div>
          <div class="space-y-2">
            <label class="text-sm font-medium">发送对象</label>
            <select v-model="newNotification.targetType" class="select">
              <option value="all">全部居民</option>
              <option value="tag">指定人群</option>
            </select>
          </div>
          <div v-if="newNotification.targetType === 'tag'" class="space-y-2">
            <label class="text-sm font-medium">选择人群</label>
            <select v-model="newNotification.targetTag" class="select">
              <option value="">请选择</option>
              <option v-for="t in tags" :key="t" :value="t">{{ t }}</option>
            </select>
          </div>
          <div class="space-y-2"><label class="text-sm font-medium">内容 *</label><textarea v-model="newNotification.content" class="input min-h-[100px]"></textarea></div>
          <div class="flex justify-end gap-2 pt-4"><button @click="showSendModal = false" class="btn-secondary">取消</button><button @click="handleSend" class="btn-primary">发送</button></div>
        </div>
      </div>
    </div>
  </div>
</template>
