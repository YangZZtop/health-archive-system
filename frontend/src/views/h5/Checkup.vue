<script setup>
/**
 * H5 居民端 - 体检档案列表
 * 毛玻璃风格 - 使用 MingCute 图标
 */
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { checkupApi } from '@/services/api'

const router = useRouter()
const authStore = useAuthStore()
const residentId = computed(() => authStore.user?.id)

const loading = ref(false)
const checkupRecords = ref([])

const loadCheckups = async () => {
  if (!residentId.value) return
  loading.value = true
  try {
    const res = await checkupApi.list(residentId.value)
    if (res.code === 200) checkupRecords.value = res.data || []
  } catch (e) { console.error('加载体检记录失败', e) } finally { loading.value = false }
}

const viewDetail = (id) => { router.push(`/h5/checkup/${id}`) }

onMounted(loadCheckups)
</script>

<template>
  <div class="p-4 space-y-4">
    <!-- 标题 -->
    <div class="glass-card-deep p-4">
      <h2 class="text-lg font-semibold text-primary-color flex items-center gap-2">
        <i class="mgc_file_check_line text-xl"></i> 我的体检档案
      </h2>
      <p class="text-sm text-secondary-color mt-1">共 {{ checkupRecords.length }} 份体检报告</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="glass-card p-8 text-center text-muted-color">加载中...</div>

    <!-- 体检记录列表 -->
    <div v-else class="space-y-3">
      <div v-for="record in checkupRecords" :key="record.id" 
        @click="viewDetail(record.id)"
        class="glass-card p-4 active:scale-[0.98] transition-transform cursor-pointer">
        <div class="flex items-start justify-between">
          <div class="flex items-center gap-3">
            <span class="w-12 h-12 rounded-xl bg-blue-500 flex items-center justify-center text-white">
              <i class="mgc_file_check_line text-xl"></i>
            </span>
            <div>
              <div class="text-base font-medium text-primary-color">
                {{ record.type === 'adult' ? '成人体检' : '儿童体检' }}
              </div>
              <div class="text-xs text-muted-color mt-0.5">{{ record.checkupDate }}</div>
            </div>
          </div>
          <i class="mgc_right_line text-muted-color"></i>
        </div>
        <div class="mt-3 pt-3 border-t border-black/5">
          <div class="text-sm text-secondary-color">{{ record.summary || '体检报告' }}</div>
          <div class="text-xs text-muted-color mt-2">
            登记医生：{{ record.doctorName || '-' }}
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="!loading && !checkupRecords.length" class="glass-card p-8 text-center">
      <i class="mgc_file_check_line text-4xl text-muted-color mb-2"></i>
      <div class="text-secondary-color">暂无体检记录</div>
    </div>
  </div>
</template>
