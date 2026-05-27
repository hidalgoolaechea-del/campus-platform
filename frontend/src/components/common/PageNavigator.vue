<template>
  <div v-if="showNavigator" class="page-nav">
    <PageBack v-if="showBack" />
    <PageBreadcrumb />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import PageBack from './PageBack.vue'
import PageBreadcrumb from './PageBreadcrumb.vue'

const route = useRoute()

const showNavigator = computed(() => route.meta?.showNavigator !== false && route.name !== 'Home')
const showBack = computed(() => route.meta?.showBack !== false && route.name !== 'Home')
</script>

<style scoped lang="scss">
.page-nav {
  max-width: 1200px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 4px;
}
</style>
