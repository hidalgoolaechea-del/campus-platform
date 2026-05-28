<template>
  <div class="activity-detail-page" v-loading="loading">
    <div class="page-header">
      <el-button text @click="$router.push('/activities')"><el-icon><ArrowLeft /></el-icon> 返回列表</el-button>
    </div>

    <template v-if="activity">
      <div class="detail-main">
        <div class="cover-section" :style="coverStyle">
          <div class="cover-overlay">
            <span class="cover-badge" :class="activity.status">{{ statusLabel(activity.status) }}</span>
          </div>
        </div>

        <div class="content-section">
          <div class="title-row">
            <h2>{{ activity.title }}</h2>
            <div class="title-tags">
              <el-tag size="small">{{ activity.type === 'club' ? '社团' : '活动' }}</el-tag>
              <el-tag size="small" type="warning">{{ categoryLabel(activity.category) }}</el-tag>
            </div>
          </div>

          <div class="info-grid">
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <div>
                <div class="info-label">活动时间</div>
                <div class="info-value">{{ formatTime(activity.startTime) }} - {{ formatTime(activity.endTime) }}</div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <div>
                <div class="info-label">活动地点</div>
                <div class="info-value">{{ activity.location || '待定' }}</div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><Clock /></el-icon>
              <div>
                <div class="info-label">报名截止</div>
                <div class="info-value">{{ activity.signupDeadline ? formatTime(activity.signupDeadline) : '不限' }}</div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><User /></el-icon>
              <div>
                <div class="info-label">报名人数</div>
                <div class="info-value">
                  {{ activity.currentParticipants || 0 }} 人
                  <span v-if="activity.maxParticipants > 0"> / {{ activity.maxParticipants }} 人</span>
                  <span v-else>（不限）</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activity.contact" class="info-item contact-item">
            <el-icon><Phone /></el-icon>
            <div>
              <div class="info-label">联系方式</div>
              <div class="info-value">{{ activity.contact }}</div>
            </div>
          </div>

          <div class="action-bar">
            <template v-if="activity.status === 'upcoming' || activity.status === 'ongoing'">
              <el-button v-if="isLoggedIn && !isSignedUp" type="primary" size="large" @click="openSignupDialog" :disabled="isFull">
                {{ isFull ? '名额已满' : '立即报名' }}
              </el-button>
              <el-button v-if="isSignedUp" type="warning" size="large" @click="handleCancel">取消报名</el-button>
            </template>
            <el-tag v-if="activity.status === 'ended'" size="large" type="info">活动已结束</el-tag>
            <template v-if="isOwner">
              <el-button @click="$router.push(`/activities/create?id=${activity.id}`)">编辑</el-button>
              <el-button type="danger" @click="handleDelete">删除</el-button>
            </template>
          </div>

          <div v-if="!isLoggedIn && activity.status === 'upcoming'" class="login-hint el-card">
            <p>请先登录后再报名参加活动</p>
            <el-button type="primary" @click="$router.push(`/login?redirect=/activities/detail/${activity.id}`)">去登录</el-button>
          </div>

          <div class="desc-card el-card" v-if="activity.description">
            <h3>活动详情</h3>
            <p>{{ activity.description }}</p>
          </div>
        </div>
      </div>

      <div class="detail-sidebar">
        <div class="organizer-card el-card">
          <h4>组织者</h4>
          <div class="organizer-info" @click="$router.push(`/user/${activity.userId}`)">
            <el-avatar :size="44" :src="activity.userAvatar" />
            <div>
              <div class="org-name">{{ activity.nickname || activity.username }}</div>
              <div class="org-time">发布于 {{ formatDate(activity.createTime) }}</div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <el-dialog v-model="signupDialogVisible" title="填写报名信息" width="480px" :close-on-click-modal="false">
      <el-form ref="signupFormRef" :model="signupForm" :rules="signupRules" label-width="70px">
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="signupForm.realName" placeholder="请输入真实姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="signupForm.className" placeholder="如：计算机2201班" maxlength="30" />
        </el-form-item>
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="signupForm.studentId" placeholder="请输入学号" maxlength="20" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signupDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="signupSubmitting" @click="handleSignup">确认报名</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Calendar, Location, Clock, User, Phone } from '@element-plus/icons-vue'
import { getActivityDetail, signupActivity, cancelActivitySignup, deleteActivity } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const token = localStorage.getItem('token')
const isLoggedIn = computed(() => !!token)

const loading = ref(false)
const activity = ref(null)
const isSignedUp = ref(false)
const signupDialogVisible = ref(false)
const signupSubmitting = ref(false)
const signupFormRef = ref(null)
const signupForm = reactive({
  realName: '',
  className: '',
  studentId: ''
})
const signupRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级', trigger: 'blur' }],
  studentId: [{ required: true, message: '请输入学号', trigger: 'blur' }]
}

const isOwner = computed(() => {
  if (!userStore.userInfo || !activity.value) return false
  return userStore.userInfo.id === activity.value.userId
})

const isFull = computed(() => {
  if (!activity.value) return false
  return activity.value.maxParticipants > 0 && activity.value.currentParticipants >= activity.value.maxParticipants
})

const coverColors = {
  '学术': 'linear-gradient(135deg, #4f7cff, #6f5bff)',
  '文体': 'linear-gradient(135deg, #d87586, #c3a77a)',
  '志愿': 'linear-gradient(135deg, #4f9f7f, #2f9bc3)',
  '其他': 'linear-gradient(135deg, #7488a2, #9b5cff)'
}

const coverStyle = computed(() => {
  const bg = coverColors[activity.value?.category] || coverColors['其他']
  return activity.value?.coverImage
    ? { backgroundImage: `url(${activity.value.coverImage})`, backgroundSize: 'cover', backgroundPosition: 'center' }
    : { background: bg }
})

const categoryLabel = (c) => ({ '学术': '学术', '文体': '文体', '志愿': '志愿', 'other': '其他' }[c] || c || '其他')
const statusLabel = (s) => ({ 'upcoming': '即将开始', 'ongoing': '进行中', 'ended': '已结束' }[s] || s)

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getFullYear()}/${d.getMonth() + 1}/${d.getDate()} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const formatDate = (t) => {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN')
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getActivityDetail(route.params.id)
    if (res.code === 200) {
      activity.value = res.data.activity
      isSignedUp.value = res.data.isSignedUp || false
    }
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const openSignupDialog = () => {
  signupForm.realName = ''
  signupForm.className = ''
  signupForm.studentId = ''
  signupDialogVisible.value = true
}

const handleSignup = async () => {
  const valid = await signupFormRef.value?.validate().catch(() => false)
  if (!valid) return

  signupSubmitting.value = true
  try {
    const res = await signupActivity(route.params.id, {
      realName: signupForm.realName.trim(),
      className: signupForm.className.trim(),
      studentId: signupForm.studentId.trim()
    })
    if (res.code === 200) {
      ElMessage.success('报名成功')
      signupDialogVisible.value = false
      await fetchDetail()
    } else {
      ElMessage.error(res.message || '报名失败')
    }
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || e?.message || '报名失败')
  } finally {
    signupSubmitting.value = false
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确认取消报名？', '提示', { type: 'warning' })
    const res = await cancelActivitySignup(route.params.id)
    if (res.code === 200) {
      ElMessage.success('已取消报名')
      await fetchDetail()
    } else {
      ElMessage.error(res.message)
    }
  } catch {}
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确认删除此活动？此操作不可恢复。', '警告', { type: 'warning', confirmButtonText: '删除' })
    const res = await deleteActivity(route.params.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      router.push('/activities')
    } else {
      ElMessage.error(res.message)
    }
  } catch {}
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.activity-detail-page {
  max-width: 960px;
  margin: 0 auto;
}

.page-header { margin-bottom: 16px; }

.cover-section {
  height: 240px;
  border-radius: var(--radius-lg);
  position: relative;
  overflow: hidden;
  margin-bottom: 20px;

  .cover-overlay {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: flex-end;
    justify-content: flex-end;
    padding: 16px;
    background: linear-gradient(to top, rgba(0,0,0,0.3), transparent);

    .cover-badge {
      padding: 4px 16px;
      border-radius: 99px;
      font-size: 14px;
      font-weight: 700;
      color: #fff;
      &.upcoming { background: rgba(79, 124, 255, 0.9); }
      &.ongoing { background: rgba(79, 159, 127, 0.9); }
      &.ended { background: rgba(127, 140, 162, 0.85); }
    }
  }
}

.title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 20px;

  h2 { margin: 0; font-size: 24px; color: var(--text-main); }
  .title-tags { display: flex; gap: 4px; flex-shrink: 0; }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 14px;
  border-radius: var(--radius-sm);
  background: var(--bg-elevated);
  border: 1px solid var(--border-soft);
  font-size: 13px;

  .info-label { color: var(--text-muted); margin-bottom: 2px; }
  .info-value { color: var(--text-main); font-weight: 500; }
}

.contact-item {
  margin-bottom: 16px;
}

.action-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 20px;
}

.login-hint {
  padding: 16px;
  text-align: center;
  margin-bottom: 20px;
  p { margin: 0 0 10px 0; color: var(--text-secondary); }
}

.desc-card {
  padding: 20px;
  h3 { margin: 0 0 12px 0; font-size: 16px; color: var(--text-main); }
  p { margin: 0; white-space: pre-wrap; color: var(--text-secondary); line-height: 1.7; }
}

.detail-sidebar {
  .organizer-card {
    padding: 16px;
    margin-top: 20px;
    h4 { margin: 0 0 12px 0; color: var(--text-secondary); font-size: 14px; }
  }
  .organizer-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    .org-name { font-weight: 600; color: var(--text-main); }
    .org-time { font-size: 12px; color: var(--text-muted); margin-top: 2px; }
  }
}

@media (max-width: 768px) {
  .cover-section { height: 160px; }
  .info-grid { grid-template-columns: 1fr; }
  .title-row { flex-direction: column; }
}
</style>
