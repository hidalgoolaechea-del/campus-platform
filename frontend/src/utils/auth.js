import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const checkAuth = (showMessage = true) => {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) {
    if (showMessage) {
      ElMessage.warning('请先登录后再进行此操作')
    }
    return false
  }
  return true
}

export const requireAuth = (callback) => {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再进行此操作')
    const currentPath = router.currentRoute.value.fullPath
    router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
    return false
  }
  if (callback) {
    callback()
  }
  return true
}

export const goToLogin = (message = '请先登录后再进行此操作') => {
  ElMessage.warning(message)
  const currentPath = router.currentRoute.value.fullPath
  router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
}

export const getReturnUrl = () => {
  const route = router.currentRoute.value
  const query = route.query
  return query.redirect || '/'
}

export const formatAuthTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
