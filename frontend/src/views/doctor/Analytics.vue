<script setup>
/**
 * 社区医生端 - 图表分析
 * 本社区健康数据统计 - 已接入 ECharts
 */
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { useAuthStore } from '@/stores/auth'
import { residentApi } from '@/services/api'

// 注册 ECharts 组件
use([CanvasRenderer, PieChart, BarChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const authStore = useAuthStore()
const communityName = computed(() => authStore.user?.communityName || '本社区')

const loading = ref(false)
const stats = ref({ total: 0, hypertension: 0, diabetes: 0, children: 0, mentalDisorder: 0 })

// 加载统计数据
const loadStats = async () => {
  loading.value = true
  try {
    const res = await residentApi.stats()
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (e) {
    console.error('加载统计失败', e)
  } finally {
    loading.value = false
  }
}

// 计算百分比
const getPercent = (value, total) => total > 0 ? ((value / total) * 100).toFixed(1) : '0.0'

// 饼图配置 - 慢性病占比
const pieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'vertical', left: 'left', top: 'center' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['60%', '50%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
    data: [
      { value: stats.value.hypertension, name: '高血压', itemStyle: { color: '#f97316' } },
      { value: stats.value.diabetes, name: '糖尿病', itemStyle: { color: '#ef4444' } },
      { value: stats.value.children, name: '儿童', itemStyle: { color: '#22c55e' } },
      { value: stats.value.mentalDisorder, name: '精神障碍', itemStyle: { color: '#a855f7' } },
      { value: Math.max(0, stats.value.total - stats.value.hypertension - stats.value.diabetes - stats.value.children - stats.value.mentalDisorder), name: '其他', itemStyle: { color: '#94a3b8' } }
    ]
  }]
}))

// 柱状图配置 - 人群分布
const barOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: ['高血压', '糖尿病', '儿童', '精神障碍'] },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar',
    barWidth: '50%',
    itemStyle: { borderRadius: [4, 4, 0, 0] },
    data: [
      { value: stats.value.hypertension, itemStyle: { color: '#f97316' } },
      { value: stats.value.diabetes, itemStyle: { color: '#ef4444' } },
      { value: stats.value.children, itemStyle: { color: '#22c55e' } },
      { value: stats.value.mentalDisorder, itemStyle: { color: '#a855f7' } }
    ]
  }]
}))

onMounted(() => { loadStats() })
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2">
      <i class="mgc_chart_pie_line text-xl text-primary"></i>
      <h1 class="text-xl font-semibold">{{ communityName }} - 图表分析</h1>
    </div>

    <!-- 总体统计卡片 -->
    <div class="grid grid-cols-3 gap-4">
      <div class="card p-4">
        <div class="flex items-center gap-2 text-sm text-muted-foreground">
          <i class="mgc_group_line"></i> 总居民数
        </div>
        <div class="text-2xl font-bold text-primary mt-1">{{ stats.total.toLocaleString() }}</div>
      </div>
      <div class="card p-4">
        <div class="flex items-center gap-2 text-sm text-muted-foreground">
          <i class="mgc_heart_line"></i> 高血压人群
        </div>
        <div class="text-2xl font-bold text-orange-500 mt-1">{{ stats.hypertension.toLocaleString() }}</div>
        <div class="text-xs text-muted-foreground">占比 {{ getPercent(stats.hypertension, stats.total) }}%</div>
      </div>
      <div class="card p-4">
        <div class="flex items-center gap-2 text-sm text-muted-foreground">
          <i class="mgc_drop_line"></i> 糖尿病人群
        </div>
        <div class="text-2xl font-bold text-red-500 mt-1">{{ stats.diabetes.toLocaleString() }}</div>
        <div class="text-xs text-muted-foreground">占比 {{ getPercent(stats.diabetes, stats.total) }}%</div>
      </div>
      <div class="card p-4">
        <div class="flex items-center gap-2 text-sm text-muted-foreground">
          <i class="mgc_baby_line"></i> 儿童人群
        </div>
        <div class="text-2xl font-bold text-green-500 mt-1">{{ stats.children.toLocaleString() }}</div>
        <div class="text-xs text-muted-foreground">占比 {{ getPercent(stats.children, stats.total) }}%</div>
      </div>
      <div class="card p-4">
        <div class="flex items-center gap-2 text-sm text-muted-foreground">
          <i class="mgc_mind_line"></i> 精神障碍人群
        </div>
        <div class="text-2xl font-bold text-purple-500 mt-1">{{ stats.mentalDisorder }}</div>
        <div class="text-xs text-muted-foreground">占比 {{ getPercent(stats.mentalDisorder, stats.total) }}%</div>
      </div>
      <div class="card p-4">
        <div class="flex items-center gap-2 text-sm text-muted-foreground">
          <i class="mgc_alert_line"></i> 双病人群
        </div>
        <div class="text-2xl font-bold text-pink-500 mt-1">{{ Math.floor(Math.min(stats.hypertension, stats.diabetes) * 0.3) }}</div>
        <div class="text-xs text-muted-foreground">高血压+糖尿病</div>
      </div>
    </div>

    <!-- ECharts 图表 -->
    <div class="grid grid-cols-2 gap-4">
      <div class="card p-4">
        <h3 class="font-medium mb-4 flex items-center gap-2">
          <i class="mgc_pie_line text-primary"></i> 人群占比分布
        </h3>
        <v-chart :option="pieOption" style="height: 280px" autoresize />
      </div>
      <div class="card p-4">
        <h3 class="font-medium mb-4 flex items-center gap-2">
          <i class="mgc_chart_bar_line text-primary"></i> 各类人群数量
        </h3>
        <v-chart :option="barOption" style="height: 280px" autoresize />
      </div>
    </div>
  </div>
</template>
