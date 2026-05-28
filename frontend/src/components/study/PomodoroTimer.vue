<template>
  <div class="pomodoro-container">
    <div class="pomodoro-layout">
      <!-- 任务列表 -->
      <section class="pomodoro-panel task-panel">
        <el-card shadow="hover" class="task-list-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">学习任务</span>
              <el-button type="primary" size="small" class="add-task-btn" @click="showAddTask = true">
                <el-icon><Plus /></el-icon>
                <span>添加任务</span>
              </el-button>
            </div>
          </template>

          <div class="task-list" v-if="tasks.length > 0">
            <div
              v-for="task in tasks"
              :key="task.id"
              class="task-card"
              :class="{ 'active': selectedTask?.id === task.id, 'completed': task.completed }"
              @click="selectTask(task)"
            >
              <div class="task-info">
                <el-checkbox
                  :model-value="task.completed"
                  @change="toggleTaskComplete(task)"
                  @click.stop
                />
                <span class="task-name">{{ task.name }}</span>
              </div>
              <div class="task-meta">
                <span class="task-duration">{{ task.plannedDuration }}分钟</span>
                <el-tag size="small" :type="getTypeColor(task.type)">{{ task.type }}</el-tag>
              </div>
              <div class="task-actions" @click.stop>
                <el-button type="danger" size="small" text @click="deleteTask(task.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <el-empty v-else description="暂无任务，点击上方添加" />
        </el-card>
      </section>

      <!-- 番茄钟 -->
      <section class="pomodoro-panel timer-panel">
        <el-card shadow="hover" class="timer-card">
          <div class="timer-header">
            <h3>番茄钟</h3>
            <div class="current-task" v-if="selectedTask">
              <el-icon><Timer /></el-icon>
              <span class="current-task-text">当前任务：{{ selectedTask.name }}</span>
            </div>
            <div class="current-task" v-else>
              <span class="no-task">请先选择或创建一个任务</span>
            </div>
          </div>

          <div class="timer-display">
            <div class="time-circle" :class="{ 'running': isRunning }">
              <span class="time-text">{{ formattedTime }}</span>
              <span class="time-label">{{ isRunning ? (timerMode === 'countdown' ? '专注中' : '计时中') : '准备开始' }}</span>
            </div>
          </div>



          <div class="timer-controls">
            <el-button
              type="primary"
              size="large"
              @click="handleStart"
              :disabled="!selectedTask || (isRunning && !isPaused)"
            >
              {{ isPaused ? '继续' : '开始' }}
            </el-button>
            <el-button
              size="large"
              @click="handlePause"
              :disabled="!isRunning || isPaused"
            >
              暂停
            </el-button>
            <el-button
              size="large"
              @click="handleEnd"
              :disabled="!isRunning && !isPaused"
            >
              结束
            </el-button>
          </div>

          <div class="timer-tip" v-if="timerMode === 'countdown' && !isRunning">
            <el-icon><InfoFilled /></el-icon>
            <span>倒计时结束后会自动进入休息时间</span>
          </div>
        </el-card>
      </section>
    </div>

    <!-- 添加任务对话框 -->
    <el-dialog
      v-model="showAddTask"
      title="添加学习任务"
      width="500px"
      class="pomodoro-dialog"
    >
      <el-form :model="newTask" label-width="80px">
        <el-form-item label="任务名称">
          <el-input v-model="newTask.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="newTask.type" placeholder="请选择任务类型">
            <el-option label="编程学习" value="编程学习" />
            <el-option label="阅读复习" value="阅读复习" />
            <el-option label="做题练习" value="做题练习" />
            <el-option label="论文写作" value="论文写作" />
            <el-option label="其他学习" value="其他学习" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="newTask.type === '其他学习'" label="自定义类型">
          <el-input v-model="newTask.customType" placeholder="请输入自定义学习类型" />
        </el-form-item>
        <el-form-item label="计划时长">
          <el-select v-model="newTask.plannedDuration" placeholder="请选择计划时长">
            <el-option :value="25" label="25分钟" />
            <el-option :value="30" label="30分钟" />
            <el-option :value="45" label="45分钟" />
            <el-option :value="60" label="60分钟" />
            <el-option :value="90" label="90分钟" />
            <el-option :value="120" label="120分钟" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddTask = false">取消</el-button>
        <el-button type="primary" @click="addTask">确定</el-button>
      </template>
    </el-dialog>

    <!-- 完成对话框 -->
    <el-dialog
      v-model="showResult"
      title="任务完成"
      width="400px"
      class="pomodoro-dialog"
      :close-on-click-modal="false"
    >
      <div class="result-content">
        <div class="result-icon">🎉</div>
        <div class="result-message">{{ resultMessage }}</div>
        <div class="result-task" v-if="selectedTask">
          完成任务：{{ selectedTask.name }}
        </div>
        <div class="result-time">
          本次专注时长：{{ formatDuration(currentDuration) }}
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="completeAndClose">完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled, Plus, Delete, Timer } from '@element-plus/icons-vue'
import { startPomodoro, endPomodoro, getStudyTasks, createStudyTask, updateStudyTaskStatus, deleteStudyTask } from '@/api'
import { useUserStore } from '@/store/user'

const timerMode = ref('countdown')
const isRunning = ref(false)
const isPaused = ref(false)
const showResult = ref(false)
const showAddTask = ref(false)



const currentTime = ref(0)
const currentDuration = ref(0)
const recordId = ref(null)
const timer = ref(null)
const pausedTime = ref(0)
const hasSavedCurrentSession = ref(false)

const resultMessage = ref('')
const selectedTask = ref(null)

const tasks = ref([])
const newTask = ref({
  name: '',
  type: '编程学习',
  plannedDuration: 25,
  customType: ''
})

const userStore = useUserStore()

const motivationalMessages = [
  '太棒了！你完成了一次专注学习！',
  '继续保持，你正在变得越来越优秀！',
  '专注的力量让你更接近目标！',
  '每一次专注都是成长的积累！',
  '学习是一场马拉松，你正在路上！',
  '今天的努力，明天的收获！',
  '专注让你超越昨天的自己！',
  '坚持就是胜利，你做到了！'
]

const formattedTime = computed(() => {
  const minutes = Math.floor(currentTime.value / 60)
  const seconds = currentTime.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

const formatDuration = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分钟${secs}秒`
}

const getTypeColor = (type) => {
  const colorMap = {
    '编程学习': 'primary',
    '阅读复习': 'success',
    '做题练习': 'warning',
    '论文写作': 'info',
    '其他学习': ''
  }
  return colorMap[type] || ''
}

const selectTask = (task) => {
  if (task.completed) return
  selectedTask.value = task
}

const fetchTasks = async () => {
  try {
    const res = await getStudyTasks()
    if (res.code === 200) {
      tasks.value = (res.data || []).map(task => ({
        ...task,
        completed: Boolean(task.completed)
      }))
    }
  } catch (e) {
    console.error('加载任务失败', e)
  }
}

const addTask = async () => {
  if (!newTask.value.name.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  const normalizedType = newTask.value.type === '其他学习'
    ? String(newTask.value.customType || '').trim()
    : String(newTask.value.type || '').trim()
  if (!normalizedType) {
    ElMessage.warning('请输入任务类型')
    return
  }

  const payload = {
    name: newTask.value.name.trim(),
    type: normalizedType,
    plannedDuration: newTask.value.plannedDuration
  }
  try {
    const res = await createStudyTask(payload)
    if (res.code !== 200) {
      ElMessage.error(res.message || '任务添加失败')
      return
    }
    const task = {
      ...res.data,
      completed: Boolean(res.data?.completed)
    }
    tasks.value.unshift(task)
  } catch (e) {
    console.error('任务添加失败', e)
    ElMessage.error('任务添加失败')
    return
  }

  newTask.value = {
    name: '',
    type: '编程学习',
    plannedDuration: 25,
    customType: ''
  }
  showAddTask.value = false

  ElMessage.success('任务添加成功')
}

const deleteTask = async (id) => {
  try {
    const res = await deleteStudyTask(id)
    if (res.code !== 200) {
      ElMessage.error(res.message || '删除失败')
      return
    }
  } catch (e) {
    console.error('删除任务失败', e)
    ElMessage.error('删除失败')
    return
  }
  const index = tasks.value.findIndex(t => t.id === id)
  if (index !== -1) {
    tasks.value.splice(index, 1)
    if (selectedTask.value?.id === id) {
      selectedTask.value = null
    }
    ElMessage.success('任务已删除')
  }
}

const toggleTaskComplete = async (task) => {
  const prev = Boolean(task.completed)
  const next = !prev
  task.completed = next
  if (next && selectedTask.value?.id === task.id) {
    selectedTask.value = null
    handleReset()
  }
  try {
    const res = await updateStudyTaskStatus(task.id, {
      completed: next ? 1 : 0,
      completedDuration: task.completedDuration || 0
    })
    if (res.code !== 200) {
      task.completed = prev
      ElMessage.error(res.message || '状态更新失败')
    }
  } catch (e) {
    task.completed = prev
    console.error('状态更新失败', e)
    ElMessage.error('状态更新失败')
  }
}

const handleStart = async () => {
  if (!selectedTask.value) {
    ElMessage.warning('请先选择一个任务')
    return
  }

  if (timerMode.value === 'countdown') {
    if (!isPaused.value) {
      currentTime.value = selectedTask.value.plannedDuration * 60
      currentDuration.value = 0
      hasSavedCurrentSession.value = false
      try {
        const res = await startPomodoro(selectedTask.value.type)
        if (res.code === 200) {
          recordId.value = res.data.recordId
        }
      } catch (e) {
        console.error('开始番茄钟失败', e)
        ElMessage.error('开始番茄钟失败')
      }
    }
    startCountdown()
  } else {
    if (!isPaused.value) {
      currentTime.value = 0
      currentDuration.value = 0
      hasSavedCurrentSession.value = false
      try {
        const res = await startPomodoro(selectedTask.value.type)
        if (res.code === 200) {
          recordId.value = res.data.recordId
        }
      } catch (e) {
        console.error('开始番茄钟失败', e)
        ElMessage.error('开始番茄钟失败')
      }
    }
    startStopwatch()
  }
  isRunning.value = true
  isPaused.value = false
}

const startCountdown = async () => {
  timer.value = setInterval(async () => {
    if (currentTime.value > 0) {
      currentTime.value--
      currentDuration.value++
    } else {
      clearInterval(timer.value)
      resultMessage.value = motivationalMessages[Math.floor(Math.random() * motivationalMessages.length)]
      currentDuration.value = selectedTask.value.plannedDuration * 60

      if (selectedTask.value) {
        selectedTask.value.completedDuration += currentDuration.value
      }

      await persistPomodoroIfNeeded()

      showResult.value = true
    }
  }, 1000)
}

const startStopwatch = () => {
  timer.value = setInterval(() => {
    currentTime.value++
    currentDuration.value++
  }, 1000)
}

const handlePause = () => {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
    pausedTime.value = currentTime.value
    isPaused.value = true
    isRunning.value = false
  }
}

const handleEnd = async () => {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }

  if (selectedTask.value) {
    selectedTask.value.completedDuration += currentDuration.value
  }

  isRunning.value = false
  isPaused.value = false
  resultMessage.value = motivationalMessages[Math.floor(Math.random() * motivationalMessages.length)]
  await persistPomodoroIfNeeded()
  showResult.value = true
}

const handleReset = () => {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }

  isRunning.value = false
  isPaused.value = false
  currentTime.value = 0
  currentDuration.value = 0
  pausedTime.value = 0
  recordId.value = null
  hasSavedCurrentSession.value = false
}

const persistPomodoroIfNeeded = async () => {
  if (hasSavedCurrentSession.value || !recordId.value || !selectedTask.value) return
  if (currentDuration.value < 60) return
  try {
    const res = await endPomodoro(recordId.value, currentDuration.value, selectedTask.value.type)
    if (res.code === 200) {
      hasSavedCurrentSession.value = true
      window.dispatchEvent(new CustomEvent('studyStatsUpdated'))
    }
  } catch (e) {
    console.error('保存失败', e)
    ElMessage.error('保存失败')
  }
}



const completeAndClose = async () => {
  showResult.value = false

  await persistPomodoroIfNeeded()

  if (selectedTask.value) {
    selectedTask.value.completed = true
    try {
      await updateStudyTaskStatus(selectedTask.value.id, {
        completed: 1,
        completedDuration: selectedTask.value.completedDuration || 0
      })
    } catch (e) {
      console.error('更新任务完成状态失败', e)
    }
    ElMessage.success('任务已完成')
    selectedTask.value = null
  }

  handleReset()
}

onMounted(() => {
  fetchTasks()
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style lang="scss" scoped>
.pomodoro-container {
  padding: 0;
}

.pomodoro-layout {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) minmax(0, 1.65fr);
  gap: 20px;
  align-items: start;
}

.pomodoro-panel {
  min-width: 0;
}

.task-list-card,
.timer-card {
  height: 100%;
}

.task-list-card {
  :deep(.el-card__header) {
    padding: 14px 16px;
  }

  :deep(.el-card__body) {
    padding: 12px 16px 16px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  }

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-main, #333);
    white-space: nowrap;
  }

  .add-task-btn {
    flex-shrink: 0;

    span {
      margin-left: 4px;
    }
  }
}

.task-list {
  max-height: 420px;
  overflow-y: auto;
  padding-right: 2px;
}

.task-card {
  padding: 12px;
  margin-bottom: 10px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;

  &:hover {
    border-color: var(--primary-color);
    background: #f6f8ff;
  }

  &.active {
    border-color: #667eea;
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  }

  &.completed {
    opacity: 0.6;
    background: #f5f7fa;

    .task-name {
      text-decoration: line-through;
    }
  }
}

.task-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;

  .task-name {
    font-size: 15px;
    font-weight: 500;
    color: #333;
  }
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-left: 34px;

  .task-duration {
    font-size: 13px;
    color: #999;
  }
}

.task-actions {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
}

.timer-card {
  :deep(.el-card__body) {
    padding: 20px 20px 24px;
  }

  .timer-header {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    align-items: flex-start;
    gap: 10px 16px;
    margin-bottom: 24px;

    h3 {
      font-size: 20px;
      color: var(--text-main, #333);
      margin: 0;
      flex: 0 0 auto;
    }

    .current-task {
      display: flex;
      align-items: flex-start;
      gap: 6px;
      color: #667eea;
      font-size: 14px;
      flex: 1 1 200px;
      min-width: 0;
      justify-content: flex-end;
      text-align: right;

      .current-task-text {
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        line-height: 1.4;
      }

      .no-task {
        color: #999;
        white-space: nowrap;
      }
    }
  }

  .timer-display {
    display: flex;
    justify-content: center;
    margin-bottom: 24px;

    .time-circle {
      width: min(220px, 72vw);
      height: min(220px, 72vw);
      max-width: 220px;
      max-height: 220px;
      border-radius: 50%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
      transition: all 0.3s ease;

      &.running {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }

      &.resting {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }

      .time-text {
        font-size: clamp(36px, 10vw, 48px);
        font-weight: bold;
        color: white;
        font-family: 'Roboto Mono', monospace;
        line-height: 1;
      }

      .time-label {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.9);
        margin-top: 8px;
      }
    }
  }

  .timer-settings {
    display: flex;
    justify-content: center;
    gap: 30px;
    margin-bottom: 30px;

    .setting-item {
      display: flex;
      align-items: center;
      gap: 10px;

      label {
        font-size: 14px;
        color: #666;
      }
    }
  }

  .timer-controls {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 10px;
    margin-bottom: 16px;
    max-width: 360px;
    margin-left: auto;
    margin-right: auto;

    .el-button {
      width: 100%;
      margin: 0;
      padding-left: 8px;
      padding-right: 8px;
    }
  }

  .timer-tip {
    display: flex;
    align-items: flex-start;
    justify-content: center;
    gap: 6px;
    color: #999;
    font-size: 12px;
    line-height: 1.5;
    text-align: center;
    padding: 0 8px;

    .el-icon {
      color: #667eea;
      flex-shrink: 0;
      margin-top: 2px;
    }
  }
}

@media (max-width: 768px) {
  .pomodoro-layout {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .timer-panel {
    order: 1;
  }

  .task-panel {
    order: 2;
  }

  .task-list {
    max-height: 280px;
  }

  .task-card {
    padding: 10px 36px 10px 10px;
  }

  .task-meta {
    padding-left: 30px;
    flex-wrap: wrap;
  }

  .timer-card {
    :deep(.el-card__body) {
      padding: 16px 14px 18px;
    }

    .timer-header {
      flex-direction: column;
      align-items: stretch;
      margin-bottom: 18px;

      h3 {
        font-size: 18px;
      }

      .current-task {
        justify-content: flex-start;
        text-align: left;
        font-size: 13px;
      }
    }

    .timer-display {
      margin-bottom: 18px;

      .time-circle {
        width: min(200px, 78vw);
        height: min(200px, 78vw);
      }
    }

    .timer-controls {
      max-width: none;
      gap: 8px;

      .el-button {
        height: 40px;
        font-size: 14px;
      }
    }
  }

  .task-list-card {
    .card-header {
      flex-direction: row;
      align-items: center;
    }

    .add-task-btn {
      margin-left: auto;
    }
  }
}

@media (max-width: 380px) {
  .timer-card .timer-controls {
    grid-template-columns: 1fr;
  }
}

.result-content {
  text-align: center;
  padding: 20px 0;

  .result-icon {
    font-size: 64px;
    margin-bottom: 20px;
  }

  .result-message {
    font-size: 18px;
    color: #333;
    margin-bottom: 16px;
    line-height: 1.6;
  }

  .result-task {
    font-size: 14px;
    color: #667eea;
    margin-bottom: 8px;
  }

  .result-time {
    font-size: 16px;
    color: #667eea;
    font-weight: 600;
  }
}

:deep(.pomodoro-dialog) {
  @media (max-width: 768px) {
    width: min(92vw, 500px) !important;
    margin-top: 8vh !important;
  }
}
</style>