<template>
  <div class="min-h-screen register-page grid lg:grid-cols-2">
    <!-- Left Content Section with Animated Characters -->
    <div class="auth-visual-panel relative hidden lg:flex flex-col justify-between bg-gradient-to-br from-gray-400 via-gray-500 to-gray-600 dark:from-white/90 dark:via-white/80 dark:to-white/70 p-12 text-white dark:text-gray-900">
      <div class="relative z-20">
        <router-link
          to="/"
          class="flex items-center gap-2 text-lg font-semibold"
        >
          <img
            src="https://i.postimg.cc/nLrDYrHW/icon.png"
            alt="校园智友 logo"
            class="w-8 h-8 bg-white/10 backdrop-blur-sm p-1 rounded-lg"
          />
          <span>校园智友</span>
        </router-link>
      </div>

      <div class="relative z-20 flex items-end justify-center h-[500px]">
        <AnimatedCharacters
          :isTyping="isTyping"
          :showPassword="showPassword"
          :passwordLength="password.length"
        />
      </div>

      <div class="relative z-20 flex items-center gap-8 text-sm text-gray-600 dark:text-gray-700">
        <a
          href="#"
          class="hover:text-gray-900 dark:hover:text-black transition-colors"
        >
          隐私政策
        </a>
        <a
          href="#"
          class="hover:text-gray-900 dark:hover:text-black transition-colors"
        >
          服务条款
        </a>
      </div>

      <!-- Decorative elements -->
      <div class="absolute inset-0 bg-grid-white/[0.05] bg-[size:20px_20px]"></div>
      <div class="absolute top-1/4 right-1/4 size-64 bg-gray-400/20 dark:bg-gray-300/30 rounded-full blur-3xl"></div>
      <div class="absolute bottom-1/4 left-1/4 size-96 bg-gray-300/20 dark:bg-gray-200/20 rounded-full blur-3xl"></div>
    </div>

    <!-- Right Signup Section -->
    <div class="flex items-center justify-center p-8 bg-background register-form-panel">
      <div class="w-full max-w-[420px]">
        <!-- Mobile Logo -->
        <router-link to="/" class="lg:hidden flex items-center justify-center gap-2 text-lg font-semibold mb-12">
          <img
            src="https://i.postimg.cc/nLrDYrHW/icon.png"
            alt="校园智友 logo"
            class="w-8 h-8 dark:bg-white dark:p-1 dark:rounded-md"
          />
          <span>校园智友</span>
        </router-link>

        <!-- Header -->
        <div class="text-center mb-10">
          <h1 class="text-3xl font-bold tracking-tight mb-2">
            创建账号
          </h1>
          <p class="text-muted-foreground text-sm">
            仅需手机号和密码，其他信息自动生成
          </p>
        </div>

        <!-- Signup Form -->
        <form @submit.prevent="handleRegister" class="space-y-5">
          <div class="space-y-2">
            <label for="phone" class="text-sm font-medium">
              手机号
            </label>
            <el-input
              id="phone"
              v-model="form.phone"
              type="text"
              placeholder="请输入手机号"
              size="large"
              @focus="setIsTyping(true)"
              @blur="setIsTyping(false)"
              class="h-12 bg-background border-border/60 focus:border-primary"
            >
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
            <div v-if="formErrors.phone" class="text-sm text-destructive">
              {{ formErrors.phone }}
            </div>
          </div>

          <div class="space-y-2">
            <label for="password" class="text-sm font-medium">
              密码
            </label>
            <div class="relative">
              <el-input
                id="password"
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="请输入密码（至少6位）"
                size="large"
                class="h-12 pr-10 bg-background border-border/60 focus:border-primary"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
                <template #suffix>
                  <button
                    type="button"
                    @click="showPassword = !showPassword"
                    class="text-muted-foreground hover:text-foreground transition-colors"
                  >
                    <el-icon v-if="showPassword"><View /></el-icon>
                    <el-icon v-else><Hide /></el-icon>
                  </button>
                </template>
              </el-input>
            </div>
            <div v-if="formErrors.password" class="text-sm text-destructive">
              {{ formErrors.password }}
            </div>
          </div>

          <div class="register-agreement flex items-center space-x-2">
            <el-checkbox v-model="agreed">
              我同意
              <a href="#" class="text-primary underline mx-1">隐私政策</a>
              和
              <a href="#" class="text-primary underline mx-1">服务条款</a>
            </el-checkbox>
          </div>

          <div v-if="errorMsg" class="p-3 text-sm text-destructive bg-destructive/10 border border-destructive/30 rounded-lg">
            {{ errorMsg }}
          </div>

          <InteractiveHoverButton
            type="submit"
            :text="loading ? '注册中...' : '注 册'"
            class="w-full h-12 text-base font-medium"
            :disabled="loading"
          />
        </form>

        <!-- Sign In Link -->
        <div class="text-center text-sm text-muted-foreground mt-8">
          已有账号？
          <router-link
            to="/login"
            class="text-foreground font-medium hover:underline"
          >
            立即登录
          </router-link>
        </div>

      </div>
    </div>

    <!-- 注册成功弹窗 -->
    <el-dialog
      v-model="showSuccessDialog"
      title="注册成功"
      width="400px"
      :close-on-click-modal="false"
      class="success-dialog"
    >
      <div class="success-content">
        <div class="success-icon">🎉</div>
        <p>恭喜您注册成功！</p>
        <p class="success-tip">正在跳转到登录页面...</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Phone, View, Hide } from '@element-plus/icons-vue'
import AnimatedCharacters from '@/components/ui/AnimatedCharacters.vue'
import InteractiveHoverButton from '@/components/ui/InteractiveHoverButton.vue'
import { register } from '@/api/index.js'

const router = useRouter()
const loading = ref(false)
const showPassword = ref(false)
const showSuccessDialog = ref(false)
const agreed = ref(true)
const errorMsg = ref('')
const isTyping = ref(false)

const form = reactive({
  phone: '',
  password: ''
})

const formErrors = reactive({
  phone: '',
  password: ''
})

const password = computed(() => form.password)

const setIsTyping = (value) => {
  isTyping.value = value
}

const validateForm = () => {
  let isValid = true
  
  // 重置错误信息
  formErrors.phone = ''
  formErrors.password = ''
  
  // 验证手机号
  if (!form.phone) {
    formErrors.phone = '请输入手机号'
    isValid = false
  } else if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    formErrors.phone = '请输入正确的手机号'
    isValid = false
  }
  
  // 验证密码
  if (!form.password) {
    formErrors.password = '请输入密码'
    isValid = false
  } else if (form.password.length < 6) {
    formErrors.password = '密码长度至少6位'
    isValid = false
  }
  
  // 验证协议
  if (!agreed.value) {
    errorMsg.value = '请先同意隐私政策和服务条款'
    isValid = false
  }
  
  return isValid
}

const buildDefaultProfile = (phone) => {
  const phoneTail = phone.slice(-4)
  const randomTail = String(Date.now()).slice(-4)
  return {
    username: phone,
    nickname: `用户${phoneTail || randomTail}`
  }
}

const handleRegister = async () => {
  errorMsg.value = ''
  
  if (!validateForm()) {
    return
  }

  loading.value = true
  try {
    const defaults = buildDefaultProfile(form.phone)
    const response = await register({
      username: defaults.username,
      nickname: defaults.nickname,
      phone: form.phone,
      password: form.password
    })

    if (response.code === 200) {
      showSuccessDialog.value = true
      setTimeout(() => {
        showSuccessDialog.value = false
        router.push('/login')
      }, 1800)
      return
    }
    errorMsg.value = response.message || '注册失败'
  } catch (error) {
    errorMsg.value = '网络错误，请稍后重试'
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.min-h-screen {
  min-height: 100vh;
}

.register-page {
  overflow-y: auto;
}

.register-form-panel {
  width: 100%;
}

.auth-visual-panel {
  overflow: hidden;
}

.max-h-screen {
  max-height: 100vh;
}

.overflow-hidden {
  overflow: hidden;
}

.grid {
  display: grid;
}

.lg\:grid-cols-2 {
  grid-template-columns: minmax(0, 1fr);
}

.hidden {
  display: none;
}

.lg\:flex {
  display: none;
}

.flex-col {
  flex-direction: column;
}

.justify-between {
  justify-content: space-between;
}

.bg-gradient-to-br {
  background-image: linear-gradient(to bottom right, var(--tw-gradient-stops));
}

.from-gray-400 {
  --tw-gradient-from: #9ca3af;
  --tw-gradient-to: rgba(156, 163, 175, 0);
  --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to);
}

.via-gray-500 {
  --tw-gradient-stops: var(--tw-gradient-from), #6b7280, var(--tw-gradient-to);
}

.to-gray-600 {
  --tw-gradient-to: #4b5563;
}

.p-12 {
  padding: 3rem;
}

.text-white {
  color: #ffffff;
}

.relative {
  position: relative;
}

.z-20 {
  z-index: 20;
}

.flex {
  display: flex;
}

.items-center {
  align-items: center;
}

.gap-2 {
  gap: 0.5rem;
}

.text-lg {
  font-size: 1.125rem;
  line-height: 1.75rem;
}

.font-semibold {
  font-weight: 600;
}

.w-8 {
  width: 2rem;
}

.h-8 {
  height: 2rem;
}

.bg-white\/10 {
  background-color: rgba(255, 255, 255, 0.1);
}

.backdrop-blur-sm {
  backdrop-filter: blur(4px);
}

.p-1 {
  padding: 0.25rem;
}

.rounded-lg {
  border-radius: 0.5rem;
}

.items-end {
  align-items: flex-end;
}

.justify-center {
  justify-content: center;
}

.h-\[500px\] {
  height: 500px;
}

.gap-8 {
  gap: 2rem;
}

.text-sm {
  font-size: 0.875rem;
  line-height: 1.25rem;
}

.text-gray-600 {
  color: #4b5563;
}

.hover\:text-gray-900:hover {
  color: #111827;
}

.transition-colors {
  transition-property: color, background-color, border-color, text-decoration-color, fill, stroke;
  transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1);
  transition-duration: 150ms;
}

.absolute {
  position: absolute;
}

.inset-0 {
  inset: 0;
}

.bg-grid-white\/\[0\.05\] {
  background-color: rgba(255, 255, 255, 0.05);
}

.bg-\[size\:20px_20px\] {
  background-size: 20px 20px;
}

.top-1\/4 {
  top: 25%;
}

.right-1\/4 {
  right: 25%;
}

.size-64 {
  width: 16rem;
  height: 16rem;
}

.bg-gray-400\/20 {
  background-color: rgba(156, 163, 175, 0.2);
}

.rounded-full {
  border-radius: 9999px;
}

.blur-3xl {
  filter: blur(24px);
}

.bottom-1\/4 {
  bottom: 25%;
}

.left-1\/4 {
  left: 25%;
}

.size-96 {
  width: 24rem;
  height: 24rem;
}

.bg-gray-300\/20 {
  background-color: rgba(209, 213, 219, 0.2);
}

.p-8 {
  padding: 2rem;
}

.bg-background {
  background-color: var(--background);
}

.w-full {
  width: 100%;
}

.max-w-\[420px\] {
  max-width: 420px;
}

.lg\:hidden {
  display: flex;
}

.mb-12 {
  margin-bottom: 3rem;
}

.text-center {
  text-align: center;
}

.mb-10 {
  margin-bottom: 2.5rem;
}

.text-3xl {
  font-size: 1.875rem;
  line-height: 2.25rem;
}

.font-bold {
  font-weight: 700;
}

.tracking-tight {
  letter-spacing: -0.025em;
}

.mb-2 {
  margin-bottom: 0.5rem;
}

.text-muted-foreground {
  color: var(--muted-foreground);
}

.space-y-5 {
  --tw-space-y-reverse: 0;
  margin-top: calc(1.25rem * calc(1 - var(--tw-space-y-reverse)));
  margin-bottom: calc(1.25rem * var(--tw-space-y-reverse));
}

.space-y-2 > :not([hidden]) ~ :not([hidden]) {
  --tw-space-y-reverse: 0;
  margin-top: calc(0.5rem * calc(1 - var(--tw-space-y-reverse)));
  margin-bottom: calc(0.5rem * var(--tw-space-y-reverse));
}

.font-medium {
  font-weight: 500;
}

.h-12 {
  height: 3rem;
}

.border-border\/60 {
  border-color: rgba(229, 231, 235, 0.6);
}

.focus\:border-primary:focus {
  border-color: var(--primary);
}

.pr-10 {
  padding-right: 2.5rem;
}

.space-x-2 > :not([hidden]) ~ :not([hidden]) {
  --tw-space-x-reverse: 0;
  margin-right: calc(0.5rem * var(--tw-space-x-reverse));
  margin-left: calc(0.5rem * calc(1 - var(--tw-space-x-reverse)));
}

.text-primary {
  color: var(--primary);
}

.hover\:underline:hover {
  text-decoration-line: underline;
}

.p-3 {
  padding: 0.75rem;
}

.text-destructive {
  color: var(--destructive);
}

.bg-destructive\/10 {
  background-color: rgba(239, 68, 68, 0.1);
}

.border {
  border-width: 1px;
}

.border-destructive\/30 {
  border-color: rgba(239, 68, 68, 0.3);
}

.mt-8 {
  margin-top: 2rem;
}

.text-base {
  font-size: 1rem;
  line-height: 1.5rem;
}

.p-4 {
  padding: 1rem;
}

.bg-muted {
  background-color: var(--muted);
}

.success-content {
  text-align: center;
  padding: 20px 0;

  .success-icon {
    font-size: 64px;
    margin-bottom: 12px;
  }

  .success-tip {
    color: #909399;
    font-size: 14px;
    margin-top: 8px;
  }
}

.success-dialog {
  :deep(.el-dialog) {
    border-radius: 20px;
  }
}

@media (min-width: 1024px) {
  .register-page {
    max-height: 100vh;
    overflow: hidden;
  }

  .lg\:grid-cols-2 {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .lg\:flex {
    display: flex;
  }

  .lg\:hidden {
    display: none;
  }
}

@media (max-width: 768px) {
  .register-page {
    display: block;
    min-height: 100vh;
  }

  .auth-visual-panel {
    display: none !important;
    width: 0 !important;
    min-width: 0 !important;
    max-width: 0 !important;
    height: 0 !important;
    min-height: 0 !important;
    opacity: 0 !important;
    pointer-events: none !important;
    visibility: hidden !important;
  }

  .p-8 {
    padding: 1rem 1rem 1.25rem;
  }

  .register-form-panel {
    min-height: 100vh;
    align-items: flex-start;
    justify-content: center;
  }

  .max-w-\[420px\] {
    max-width: 100%;
  }

  .w-full.max-w-\[420px\] {
    padding-top: 0.5rem;
  }

  .mb-12 {
    margin-bottom: 1.2rem;
  }

  .mb-10 {
    margin-bottom: 1.25rem;
  }

  .text-3xl {
    font-size: 1.6rem;
    line-height: 2rem;
  }

  .space-y-5 {
    margin-top: 0.95rem;
  }

  .h-12 {
    height: 2.75rem;
  }

  .mt-8 {
    margin-top: 1.4rem;
  }
}

@media (max-width: 480px) {
  .p-8 {
    padding: max(0.75rem, env(safe-area-inset-top)) 0.75rem 1rem;
  }

  .w-full.max-w-\[420px\] {
    max-width: 100%;
    padding: 0 0.1rem;
  }

  .mb-12 {
    margin-bottom: 0.9rem;
  }

  .mb-10 {
    margin-bottom: 0.95rem;
  }

  .text-3xl {
    font-size: 1.35rem;
    line-height: 1.8rem;
  }

  .h-12 {
    height: 2.5rem;
  }

  .space-y-5 {
    margin-top: 0.7rem;
  }

  .register-agreement {
    align-items: flex-start;
  }

  .register-agreement :deep(.el-checkbox) {
    white-space: normal;
    line-height: 1.35;
  }

  .register-agreement :deep(.el-checkbox__label) {
    display: inline;
  }

  .success-dialog :deep(.el-dialog) {
    width: calc(100vw - 1.25rem) !important;
    margin-top: 12vh !important;
  }

  .mt-8 {
    margin-top: 1rem;
  }
}
</style>
