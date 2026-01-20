<script setup>
/**
 * H5 居民端 - 体检详情页
 * 使用 MingCute 图标
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { checkupApi } from '@/services/api'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const record = ref(null)
const detailData = ref({})

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await checkupApi.get(route.params.id)
    if (res.code === 200) {
      record.value = res.data
      // 解析详情数据
      if (res.data.data) {
        try { detailData.value = typeof res.data.data === 'string' ? JSON.parse(res.data.data) : res.data.data } catch { detailData.value = {} }
      }
    }
  } catch (e) { console.error('加载体检详情失败', e) } finally { loading.value = false }
}

const getStatusClass = (status) => {
  if (status === 'high') return 'text-red-500'
  if (status === 'low') return 'text-yellow-500'
  return 'text-green-500'
}

const getStatusText = (status) => {
  if (status === 'high') return '偏高'
  if (status === 'low') return '偏低'
  return '正常'
}

const printReport = () => { window.print() }

onMounted(loadDetail)
</script>

<template>
  <div class="p-4 space-y-4">
    <!-- 返回 -->
    <button @click="router.back()" class="text-blue-500 text-sm flex items-center gap-1">
      <i class="mgc_arrow_left_line"></i> 返回列表
    </button>

    <div v-if="loading" class="glass-card p-8 text-center text-muted-color">加载中...</div>

    <template v-else-if="record">
      <!-- 基本信息 -->
      <div class="glass-card-deep p-4">
        <div class="flex items-center gap-3 mb-3">
          <span class="w-12 h-12 rounded-xl bg-blue-500 flex items-center justify-center text-white">
            <i class="mgc_file_check_line text-xl"></i>
          </span>
          <div>
            <h2 class="text-lg font-semibold text-primary-color">{{ record.type === 'adult' ? '成人体检' : '儿童体检' }}</h2>
            <p class="text-sm text-muted-color">{{ record.checkupDate }}</p>
          </div>
        </div>
        <div class="text-sm text-secondary-color">
          <p>登记医生：{{ record.doctorName || '-' }}</p>
        </div>
      </div>

      <!-- 检查结果 -->
      <div class="glass-card p-4">
        <h3 class="text-base font-medium text-primary-color mb-3 flex items-center gap-2">
          <i class="mgc_list_check_line"></i> 检查结果
        </h3>
        <div class="space-y-3">
          <template v-for="(value, key) in detailData" :key="key">
            <div v-if="!['type', 'checkupDate', 'doctorName'].includes(key)" class="flex items-center justify-between py-2 border-b border-black/5 last:border-0">
              <span class="text-sm text-secondary-color">{{ key }}</span>
              <span class="text-base font-medium text-primary-color">{{ value || '-' }}</span>
            </div>
          </template>
          <div v-if="Object.keys(detailData).length === 0" class="text-center text-muted-color py-4">暂无详细数据</div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <button @click="printReport" class="btn-glass w-full flex items-center justify-center gap-2">
        <i class="mgc_print_line"></i> 打印体检报告
      </button>
    </template>

    <div v-else class="glass-card p-8 text-center">
      <i class="mgc_warning_line text-4xl text-muted-color mb-2"></i>
      <div class="text-secondary-color">未找到体检记录</div>
    </div>
  </div>
</template>
