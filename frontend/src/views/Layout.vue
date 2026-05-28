<template>
  <div class="layout">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <div class="brand" @click="$router.push('/')">
            <span class="brand-name">校园智友</span>
          </div>

          <el-button class="mobile-menu-btn" circle @click="mobileNavVisible = true">
            <el-icon><Menu /></el-icon>
          </el-button>

          <nav class="nav">
            <router-link to="/" class="nav-item" exact-active-class="active">帖子</router-link>
            <router-link to="/goods" class="nav-item" exact-active-class="active">二手市场</router-link>
            <router-link to="/material" class="nav-item" exact-active-class="active">学习资料</router-link>
            <router-link to="/study" class="nav-item" exact-active-class="active">学习中心</router-link>
            <router-link to="/schedule" class="nav-item" exact-active-class="active">课表管理</router-link>
            <router-link to="/activities" class="nav-item" exact-active-class="active">校园活动</router-link>
            <router-link to="/ai/career-evaluate" class="nav-item" exact-active-class="active">生涯规划</router-link>
          </nav>

          <div class="user-actions">
            <el-tooltip content="切换深浅色" placement="bottom">
              <el-button class="theme-toggle-btn" circle @click="toggleTheme">
                <el-icon><component :is="isDark ? Sunny : Moon" /></el-icon>
              </el-button>
            </el-tooltip>
            <template v-if="isLoggedIn">
              <router-link to="/publish">
                <el-button type="primary" size="small">发布</el-button>
              </router-link>
              <router-link to="/message" class="message-entry-link">
                <el-badge :value="unreadCount" :hidden="unreadCount <= 0" :max="99" class="message-badge">
                  <el-button size="small">消息</el-button>
                </el-badge>
              </router-link>
              <el-dropdown @command="handleCommand">
                <div class="user-dropdown">
                  <el-avatar :size="32" :src="normalizeAvatar(userInfo?.avatar)" />
                  <span>{{ userInfo?.nickname || userInfo?.username }}</span>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item v-if="isAdmin" command="admin" divided>管理后台</el-dropdown-item>
                    <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <router-link to="/login">
                <el-button size="small">登录</el-button>
              </router-link>
              <router-link to="/register">
                <el-button type="primary" size="small">注册</el-button>
              </router-link>
            </template>
          </div>
        </div>
      </el-header>

      <el-main class="main">
        <PageNavigator />
        <router-view />
      </el-main>

      <el-footer class="footer">
        <div class="footer-content">
          <p>© 2026 校园智友 - 智慧校园综合服务平台</p>
        </div>
      </el-footer>
    </el-container>

    <el-drawer v-model="mobileNavVisible" direction="ltr" size="78%" class="mobile-nav-drawer" :with-header="false">
      <div class="mobile-nav">
        <el-button class="mobile-theme-btn" @click="toggleTheme">
          <el-icon><component :is="isDark ? Sunny : Moon" /></el-icon>
          {{ isDark ? '浅色模式' : '深色模式' }}
        </el-button>
        <router-link to="/" class="mobile-nav-item" exact-active-class="router-link-active" @click="mobileNavVisible = false">帖子</router-link>
        <router-link to="/goods" class="mobile-nav-item" @click="mobileNavVisible = false">二手市场</router-link>
        <router-link to="/material" class="mobile-nav-item" @click="mobileNavVisible = false">学习资料</router-link>
        <router-link to="/study" class="mobile-nav-item" @click="mobileNavVisible = false">学习中心</router-link>
        <router-link to="/schedule" class="mobile-nav-item" @click="mobileNavVisible = false">课表管理</router-link>
        <router-link to="/activities" class="mobile-nav-item" @click="mobileNavVisible = false">校园活动</router-link>
        <router-link to="/ai/career-evaluate" class="mobile-nav-item" @click="mobileNavVisible = false">生涯规划</router-link>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUnreadCount } from '@/api'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Menu, Moon, Sunny } from '@element-plus/icons-vue'
import PageNavigator from '@/components/common/PageNavigator.vue'
import { normalizeAvatar } from '@/utils/avatar'

const router = useRouter()
const userStore = useUserStore()

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const isAdmin = computed(() => userInfo.value?.role === 'admin')
const mobileNavVisible = ref(false)
const isDark = ref(false)
const unreadCount = ref(0)
let unreadTimer = null
const unreadSyncEvent = 'message-unread-sync'

const applyTheme = (darkMode) => {
  document.documentElement.setAttribute('data-theme', darkMode ? 'dark' : 'light')
  localStorage.setItem('themeMode', darkMode ? 'dark' : 'light')
  isDark.value = darkMode
}

const toggleTheme = () => {
  applyTheme(!isDark.value)
}

const refreshUnreadCount = async () => {
  if (!isLoggedIn.value) {
    unreadCount.value = 0
    return
  }
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = Number(res.data || 0)
    }
  } catch (e) {
    // keep previous count
  }
}

const handleUnreadSync = () => {
  refreshUnreadCount()
}

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      userStore.logout()
      ElMessage.success('退出登录成功')
      router.push('/')
    } catch {
    }
  }
}

onMounted(() => {
  const cachedTheme = localStorage.getItem('themeMode')
  applyTheme(cachedTheme === 'dark')
  if (isLoggedIn.value) {
    userStore.fetchUserInfo()
    refreshUnreadCount()
    unreadTimer = setInterval(refreshUnreadCount, 5000)
  }
  window.addEventListener(unreadSyncEvent, handleUnreadSync)
})

onUnmounted(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
    unreadTimer = null
  }
  window.removeEventListener(unreadSyncEvent, handleUnreadSync)
})
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 2;
  isolation: isolate;
}

.header {
  background: var(--bg-elevated);
  backdrop-filter: blur(16px) saturate(130%);
  -webkit-backdrop-filter: blur(16px) saturate(130%);
  padding: 0;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
  -webkit-font-smoothing: antialiased;

  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, var(--border-soft), transparent);
  }

  .header-content {
    max-width: 1200px;
    width: min(100%, 1200px);
    margin: 0 auto;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
  }
}

.mobile-menu-btn {
  display: none;
  width: 44px;
  height: 44px;
}

.brand {
  display: flex;
  align-items: center;
  min-width: fit-content;
  margin-left: -6px;
  cursor: pointer;
  padding: 4px 6px;
  border-radius: 8px;
  transition: background-color 0.25s ease, transform 0.25s ease;

  &:hover {
    background: rgba(64, 158, 255, 0.1);
    transform: translateY(-1px);
  }

  .brand-name {
    font-size: 24px;
    font-weight: 800;
    background: linear-gradient(135deg, #4f7cff, #6f5bff, #9b5cff, #6f5bff, #4f7cff);
    background-size: 300% 300%;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    color: transparent;
    line-height: 1;
    letter-spacing: 1px;
    white-space: nowrap;
    text-shadow: 0 6px 26px rgba(111, 91, 255, 0.28);
    animation: brandShimmer 4s ease-in-out infinite;
    transition: text-shadow var(--transition-base);
  }

  &:hover .brand-name {
    text-shadow: 0 6px 40px rgba(111, 91, 255, 0.45), 0 0 70px rgba(111, 91, 255, 0.16);
    animation-duration: 2s;
  }

  @keyframes brandShimmer {
    0%, 100% { background-position: 0% 50%; }
    50% { background-position: 100% 50%; }
  }
}

.nav {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 32px;

  .nav-item {
    position: relative;
    color: var(--text-secondary);
    text-decoration: none;
    font-size: 15px;
    transition: color 0.3s;

    &:hover {
      color: var(--primary-color);
    }

    &.active {
      color: var(--primary-color);
      font-weight: 600;

      &::after {
        content: '';
        position: absolute;
        bottom: -6px;
        left: 50%;
        transform: translateX(-50%);
        width: 20px;
        height: 3px;
        border-radius: 2px;
        background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
      }
    }
  }
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;

  .theme-toggle-btn {
    width: 44px;
    height: 44px;
    border: 1px solid var(--border-soft);
    background: var(--bg-elevated);
  }

  .user-dropdown {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
  }

  .message-entry-link {
    text-decoration: none;
  }

  :deep(.message-badge .el-badge__content) {
    border: none;
    background: #ff3b30;
    box-shadow: 0 0 0 2px var(--bg-elevated), 0 3px 10px rgba(255, 59, 48, 0.35);
    animation: unreadPulse 1.8s ease-in-out infinite;
  }
}

.main {
  flex: 1;
  background: transparent;
  padding: 20px;
  position: relative;
  z-index: 1;
}

.footer {
  position: relative;
  background: var(--bg-elevated);
  color: var(--text-muted);
  padding: 24px 0;
  text-align: center;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent 0%, var(--primary-color) 20%, var(--secondary-color) 50%, rgba(195, 167, 122, 0.5) 80%, transparent 100%);
    opacity: 0.5;
  }

  .footer-content {
    max-width: 1200px;
    margin: 0 auto;

    p {
      margin: 0;
      font-size: 14px;
    }
  }
}

:deep(.mobile-nav-drawer) {
  .el-drawer__body {
    padding: 20px 0;
  }
}

.mobile-nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0 14px;

  .mobile-nav-item {
    min-height: 44px;
    display: flex;
    align-items: center;
    border-radius: 12px;
    text-decoration: none;
    color: var(--text-secondary);
    padding: 0 12px;
    transition: all var(--transition-base);

    &:hover {
      color: var(--primary-color);
      background: rgba(108, 130, 216, 0.06);
    }

    &.router-link-active {
      color: var(--primary-color);
      background: linear-gradient(135deg, rgba(108, 130, 216, 0.14), rgba(105, 165, 167, 0.08));
      font-weight: 600;
    }
  }

  .mobile-theme-btn {
    width: 100%;
    margin-bottom: 6px;
    justify-content: flex-start;
  }
}

@keyframes unreadPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.95;
  }
  50% {
    transform: scale(1.08);
    opacity: 1;
  }
}

@media (max-width: 768px) {
  .header {
    height: auto;
    min-height: 56px;

    .header-content {
      padding: 0 12px;
      gap: 8px;
      min-height: 56px;
    }
  }

  .brand .brand-name {
    font-size: 20px;
  }

  .mobile-menu-btn {
    display: inline-flex;
  }

  .nav {
    display: none;
  }

  .user-actions {
    gap: 8px;

    :deep(.el-button) {
      min-height: 36px;
      padding: 0 10px;
    }
  }

  .main {
    padding: 12px;
  }
}
</style>
