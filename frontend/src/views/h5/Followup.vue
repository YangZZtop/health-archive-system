<script setup>
/**
 * H5 居民端 - 随访记录列表
 * 使用 MingCute 图标
 */
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { followupApi } from '@/services/api'

const authStore = useAuthStore()
const residentId = computed(() => authStore.user?.id)

const loading = ref(false)
const followupRecords = ref([])

const loadFollowups = async () => {
  if (!residentId.value) return
  loading.value = true
  try {
    const res = await followupApi.list(residentId.value)
    if (res.code === 200) followupRecords.value = res.data || []
  } catch (e) { console.error('加载随访记录失败', e) } finally { loading.value = false }
}

const getTypeColor = (type) => {
  if (type === 'hypertension') return 'bg-orange-500'
  if (type === 'diabetes') return 'bg-purple-500'
  if (type === 'mental_disorder') return 'bg-blue-500'
  return 'bg-gray-500'
}

const getTypeName = (type) => {
  const map = { hypertension: '高血压', diabetes: '糖尿病', mental_disorder: '精神障碍' }
  return map[type] || type
}

const getTypeIcon = (type) => {
  if (type === 'hypertension') return 'mgc_heart_line'
  if (type === 'diabetes') return 'mgc_drop_line'
  return 'mgc_mind_line'
}

const showDetail = ref(false)
const selectedRecord = ref(null)
const detailData = ref({})

const viewDetail = (record) => {
  selectedRecord.value = record
  // 解析详情数据
  if (record.data) {
    try { detailData.value = typeof record.data === 'string' ? JSON.parse(record.data) : record.data } catch { detailData.value = {} }
  } else { detailData.value = {} }
  showDetail.value = true
}

onMounted(loadFollowups)
</script>

<template>
  <div class="p-4 space-y-4">
    <div class="glass-card-deep p-4">
      <h2 class="text-lg font-semibold text-primary-color flex items-center gap-2">
        <i class="mgc_clipboard_line text-xl"></i> 我的随访记录
      </h2>
      <p class="text-sm text-secondary-color mt-1">共 {{ followupRecords.length }} 条随访记录</p>
    </div>

    <div v-if="loading" class="glass-card p-8 text-center text-muted-color">加载中...</div>

    <div v-else class="space-y-3">
      <div v-for="record in followupRecords" :key="record.id" 
        @click="viewDetail(record)"
        class="glass-card p-4 active:scale-[0.98] transition-transform cursor-pointer">
        <div class="flex items-start justify-between">
          <div class="flex items-center gap-3">
            <span :class="['w-12 h-12 rounded-xl flex items-center justify-center text-white', getTypeColor(record.type)]">
              <i :class="[getTypeIcon(record.type), 'text-xl']"></i>
            </span>
            <div>
              <div class="text-base font-medium text-primary-color">{{ getTypeName(record.type) }}随访</div>
              <div class="text-xs text-muted-color mt-0.5">{{ record.followupDate }} · {{ record.doctorName }}</div>
            </div>
          </div>
          <i class="mgc_right_line text-muted-color"></i>
        </div>
        <div class="mt-3 pt-3 border-t border-black/5">
          <div class="text-sm text-secondary-color">{{ record.summary || '随访记录' }}</div>
          <div v-if="record.nextFollowupDate" class="text-xs text-muted-color mt-2">下次随访：{{ record.nextFollowupDate }}</div>
        </div>
      </div>
    </div>

    <div v-if="!loading && !followupRecords.length" class="glass-card p-8 text-center">
      <i class="mgc_clipboard_line text-4xl text-muted-color mb-2"></i>
      <div class="text-secondary-color">暂无随访记录</div>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="fixed inset-0 bg-black/50 z-50 flex items-end" @click.self="showDetail = false">
      <div class="w-full bg-white rounded-t-2xl p-6 max-h-[80vh] overflow-auto safe-area-bottom">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-semibold flex items-center gap-2">
            <i :class="[getTypeIcon(selectedRecord?.type), 'text-primary']"></i>
            {{ getTypeName(selectedRecord?.type) }}随访详情
          </h3>
          <button @click="showDetail = false" class="w-8 h-8 rounded-full bg-gray-100 flex items-center justify-center">
            <i class="mgc_close_line"></i>
          </button>
        </div>
        <div class="space-y-3 text-sm">
          <div class="flex justify-between py-2 border-b"><span class="text-muted-color">随访日期</span><span>{{ selectedRecord?.followupDate }}</span></div>
          <div class="flex justify-between py-2 border-b"><span class="text-muted-color">随访医生</span><span>{{ selectedRecord?.doctorName }}</span></div>
          <div v-if="selectedRecord?.nextFollowupDate" class="flex justify-between py-2 border-b"><span class="text-muted-color">下次随访</span><span>{{ selectedRecord?.nextFollowupDate }}</span></div>
          <template v-for="(value, key) in detailData" :key="key">
            <div v-if="!['type', 'followupDate', 'doctorName', 'nextFollowupDate', 'doctorSignature'].includes(key)" class="flex justify-between py-2 border-b">
              <span class="text-muted-color">{{ key }}</span><span>{{ value || '-' }}</span>
            </div>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>
