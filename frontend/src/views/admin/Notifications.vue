<script setup>
/**
 * 区域管理端 - 消息通知管理
 */
import { ref } from 'vue'

const notifications = ref([
  { id: 1, title: '年度体检通知', target: '全部居民', targetType: 'all', content: '2025年度体检已开始...', createTime: '2025-01-15', status: 'sent' },
  { id: 2, title: '高血压注意事项', target: '高血压人群', targetType: 'tag', content: '冬季血压容易波动...', createTime: '2025-01-10', status: 'sent' },
  { id: 3, title: '儿童疫苗接种', target: '儿童人群', targetType: 'tag', content: '流感疫苗接种通知...', createTime: '2025-01-05', status: 'draft' },
])

const showAddModal = ref(false)
const newNotification = ref({
  title: '', targetType: 'all', targetCommunity: '', targetTag: '', content: ''
})

const targetTypes = [
  { value: 'all', label: '全部居民' },
  { value: 'community', label: '指定社区' },
  { value: 'tag', label: '指定人群' },
]

const communities = ['西桃园社区', '阳光社区', '幸福社区']
const tags = ['高血压', '糖尿病', '儿童', '精神障碍']

const handleSend = () => {
  notifications.value.unshift({
    id: Date.now(),
    title: newNotification.value.title,
    target: newNotification.value.targetType === 'all' ? '全部居民' : 
            newNotification.value.targetType === 'community' ? newNotification.value.targetCommunity :
            newNotification.value.targetTag,
    targetType: newNotification.value.targetType,
    content: newNotification.value.content,
    createTime: new Date().toISOString().split('T')[0],
    status: 'sent'
  })
  showAddModal.value = false
  newNotification.value = { title: '', targetType: 'all', targetCommunity: '', targetTag: '', content: '' }
}
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-xl font-semibold flex items-center gap-2"><i class="mgc_notification_line text-primary"></i> 消息通知</h1>
      <button @click="showAddModal = true" class="btn-primary"><i class="mgc_add_line mr-1"></i> 发送通知</button>
    </div>

    <div class="card">
      <table class="table">
        <thead><tr><th>标题</th><th>发送对象</th><th>内容摘要</th><th>发送时间</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="n in notifications" :key="n.id">
            <td class="font-medium">{{ n.title }}</td>
            <td><span class="badge-primary">{{ n.target }}</span></td>
            <td class="text-muted-foreground max-w-xs truncate">{{ n.content }}</td>
            <td>{{ n.createTime }}</td>
            <td>
              <span :class="['badge', n.status === 'sent' ? 'badge-success' : 'badge-warning']">
                {{ n.status === 'sent' ? '已发送' : '草稿' }}
              </span>
            </td>
            <td><button class="btn-ghost btn-sm">查看</button></td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 发送通知弹窗 -->
    <div v-if="showAddModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[500px]">
        <div class="card-header"><h2 class="card-title">发送通知</h2></div>
        <div class="card-content space-y-4">
          <div class="space-y-2">
            <label class="text-sm font-medium">通知标题 *</label>
            <input v-model="newNotification.title" class="input" placeholder="请输入标题" />
          </div>
          <div class="space-y-2">
            <label class="text-sm font-medium">发送对象 *</label>
            <select v-model="newNotification.targetType" class="select">
              <option v-for="t in targetTypes" :key="t.value" :value="t.value">{{ t.label }}</option>
            </select>
          </div>
          <div v-if="newNotification.targetType === 'community'" class="space-y-2">
            <label class="text-sm font-medium">选择社区</label>
            <select v-model="newNotification.targetCommunity" class="select">
              <option value="">请选择</option>
              <option v-for="c in communities" :key="c" :value="c">{{ c }}</option>
            </select>
          </div>
          <div v-if="newNotification.targetType === 'tag'" class="space-y-2">
            <label class="text-sm font-medium">选择人群</label>
            <select v-model="newNotification.targetTag" class="select">
              <option value="">请选择</option>
              <option v-for="t in tags" :key="t" :value="t">{{ t }}</option>
            </select>
          </div>
          <div class="space-y-2">
            <label class="text-sm font-medium">通知内容 *</label>
            <textarea v-model="newNotification.content" class="input min-h-[100px]" placeholder="请输入通知内容"></textarea>
          </div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showAddModal = false" class="btn-secondary">取消</button>
            <button @click="handleSend" class="btn-primary">发送</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
