<script setup>
/**
 * 404 页面
 */
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<template>
  <div class="min-h-screen flex flex-col items-center justify-center bg-muted/30">
    <div class="text-6xl mb-4">🔍</div>
    <h1 class="text-2xl font-semibold text-foreground mb-2">页面未找到</h1>
    <p class="text-muted-foreground mb-6">抱歉，您访问的页面不存在</p>
    <button @click="goHome" class="btn-primary">返回首页</button>
  </div>
</template>
