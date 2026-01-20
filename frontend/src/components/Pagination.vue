<script setup>
/**
 * 分页组件
 */
import { computed, defineProps, defineEmits } from 'vue'

const props = defineProps({
  total: { type: Number, required: true },
  pageSize: { type: Number, default: 10 },
  currentPage: { type: Number, default: 1 }
})

const emit = defineEmits(['update:currentPage', 'update:pageSize'])

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

const pages = computed(() => {
  const arr = []
  const start = Math.max(1, props.currentPage - 2)
  const end = Math.min(totalPages.value, props.currentPage + 2)
  for (let i = start; i <= end; i++) arr.push(i)
  return arr
})

const goTo = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    emit('update:currentPage', page)
  }
}

const changeSize = (e) => {
  emit('update:pageSize', Number(e.target.value))
  emit('update:currentPage', 1)
}
</script>

<template>
  <div class="flex items-center justify-between py-4 text-sm">
    <div class="text-muted-foreground">
      共 {{ total }} 条记录
    </div>
    <div class="flex items-center gap-2">
      <select :value="pageSize" @change="changeSize" class="select w-24 h-8 text-xs">
        <option :value="10">10条/页</option>
        <option :value="20">20条/页</option>
        <option :value="50">50条/页</option>
      </select>
      <button @click="goTo(currentPage - 1)" :disabled="currentPage <= 1" class="btn-ghost btn-sm px-2" :class="{ 'opacity-50': currentPage <= 1 }">‹</button>
      <button v-for="p in pages" :key="p" @click="goTo(p)" :class="['btn-sm px-3', p === currentPage ? 'btn-primary' : 'btn-ghost']">{{ p }}</button>
      <button @click="goTo(currentPage + 1)" :disabled="currentPage >= totalPages" class="btn-ghost btn-sm px-2" :class="{ 'opacity-50': currentPage >= totalPages }">›</button>
    </div>
  </div>
</template>
