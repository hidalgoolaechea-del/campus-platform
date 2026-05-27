<template>
  <el-breadcrumb separator="/">
    <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
    <el-breadcrumb-item v-if="moduleName && moduleName !== pageTitle" :to="modulePath">
      {{ moduleName }}
    </el-breadcrumb-item>
    <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const moduleName = computed(() => route.meta?.module || '')
const modulePath = computed(() => route.meta?.modulePath || '/')

const pageTitle = computed(() => {
  if (route.name === 'CareerEvaluate') {
    return route.query.tab === 'campus' ? '校园成长计划' : '职业生涯规划'
  }
  return route.meta?.title || '页面'
})
</script>
