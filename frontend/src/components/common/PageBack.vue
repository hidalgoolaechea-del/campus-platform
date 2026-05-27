<template>
  <el-button class="page-back-btn" circle @click="goBack">
    <el-icon><ArrowLeft /></el-icon>
  </el-button>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
    return
  }
  router.push('/')
}
</script>

<style scoped lang="scss">
.page-back-btn {
  width: 36px;
  height: 36px;
  border: 1px solid var(--border-soft);
  background: var(--bg-elevated);
}
</style>
