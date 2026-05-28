<template>
  <div class="schedule-page">
    <div class="page-header">
      <div>
        <h2>我的课表</h2>
        <p>管理你的每周课程安排</p>
      </div>
      <div class="header-actions">
        <div class="week-nav">
          <el-select v-model="currentWeek" class="week-select" @change="fetchCourses">
            <el-option v-for="w in 20" :key="w" :label="`第${w}周`" :value="w" />
          </el-select>
          <el-tag size="small" :type="currentWeek % 2 === 1 ? '' : 'warning'" class="week-tag">
            {{ currentWeek % 2 === 1 ? '单周' : '双周' }}
          </el-tag>
        </div>
        <el-button @click="openOcrDialog">
          <el-icon><Camera /></el-icon> 图片导入
        </el-button>
        <el-button type="primary" @click="openAddDialog">添加课程</el-button>
      </div>
    </div>

    <div class="schedule-grid" v-loading="loading">
      <div class="grid-header">
        <div class="time-label">时间</div>
        <div v-for="(day, i) in days" :key="i" class="day-header">
          <span>{{ day }}</span>
        </div>
      </div>
      <div class="grid-body" :style="{ minHeight: gridBodyHeight + 'px' }">
        <div class="time-column">
          <div
            v-for="period in schedulePeriods"
            :key="period.period"
            class="time-slot"
            :style="{ height: getPeriodRowHeight(period) + 'px' }"
          >
            <span class="period-label">{{ period.label }}</span>
            <span class="period-time">{{ period.startTime }}</span>
          </div>
        </div>
        <div v-for="(day, di) in days" :key="di" class="day-column">
          <div
            v-for="period in schedulePeriods"
            :key="period.period"
            class="cell"
            :style="{ height: getPeriodRowHeight(period) + 'px' }"
          ></div>
          <div
            v-for="course in getDayCourses(di + 1)"
            :key="course.id"
            class="course-card"
            :style="courseStyle(course)"
            @click="openEditDialog(course)"
          >
            <div class="course-name">{{ course.courseName }}</div>
            <div class="course-info" v-if="course.teacher">{{ course.teacher }}</div>
            <div class="course-info" v-if="course.classroom">{{ course.classroom }}</div>
            <div class="course-time">{{ course.startTime }}-{{ course.endTime }}</div>
            <div class="course-week-pattern" v-if="course.weekPattern && course.weekPattern !== 'all'">
              {{ course.weekPattern === 'odd' ? '单周' : '双周' }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && courses.length === 0" description="暂无课程，点击上方按钮添加" />

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑课程' : '添加课程'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="如：高等数学" />
        </el-form-item>
        <el-form-item label="教师">
          <el-input v-model="form.teacher" placeholder="如：王教授" />
        </el-form-item>
        <el-form-item label="教室">
          <el-input v-model="form.classroom" placeholder="如：教学楼A301" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="星期" prop="dayOfWeek">
              <el-select v-model="form.dayOfWeek">
                <el-option v-for="(d, i) in days" :key="i" :label="d" :value="i + 1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="开始" prop="startTime">
              <el-input v-model="form.startTime" placeholder="08:20" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="结束" prop="endTime">
              <el-input v-model="form.endTime" placeholder="09:05" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="节次">
          <el-select v-model="form.startPeriod" placeholder="选择节次自动填充时间" clearable @change="syncPeriodTime">
            <el-option
              v-for="period in schedulePeriods"
              :key="period.period"
              :label="`${period.label} (${period.startTime}-${period.endTime})`"
              :value="period.period"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="开始周">
              <el-input-number v-model="form.startWeek" :min="1" :max="20" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束周">
              <el-input-number v-model="form.endWeek" :min="1" :max="20" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="周型">
              <el-select v-model="form.weekPattern">
                <el-option label="每周" value="all" />
                <el-option label="单周" value="odd" />
                <el-option label="双周" value="even" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="颜色">
          <div class="color-picker">
            <span
              v-for="c in presetColors"
              :key="c"
              class="color-dot"
              :class="{ active: form.color === c }"
              :style="{ background: c }"
              @click="form.color = c"
            ></span>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remarks" type="textarea" :rows="2" placeholder="可选备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button v-if="isEdit" type="danger" @click="handleDelete">删除</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- OCR Import Dialog -->
    <el-dialog v-model="ocrVisible" title="图片导入课表" width="500px" destroy-on-close>
      <div class="ocr-upload-area" v-if="!ocrResult">
        <el-upload
          class="ocr-upload"
          drag
          :auto-upload="false"
          :show-file-list="false"
          :on-change="handleOcrFile"
          accept="image/*"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="ocr-upload-text">
            <p>点击或拖拽上传课表截图</p>
            <span>支持 JPG/PNG 格式的课表图片</span>
          </div>
        </el-upload>
        <div v-if="ocrLoading" class="ocr-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>AI正在识别课表，大约需要 15-40 秒，请耐心等待...</span>
        </div>
      </div>
      <div v-else class="ocr-result">
        <h4>识别结果（共 {{ ocrCourses.length }} 门课程）</h4>
        <div class="ocr-course-list">
          <div v-for="(c, i) in ocrCourses" :key="i" class="ocr-course-item">
            <div class="ocr-course-header">
              <span class="ocr-course-name">{{ c.courseName || '未命名' }}</span>
              <el-tag size="small">{{ days[c.dayOfWeek - 1] || '未知' }}</el-tag>
              <el-tag v-if="c.weekPattern && c.weekPattern !== 'all'" size="small" type="warning">
                {{ c.weekPattern === 'odd' ? '单周' : '双周' }}
              </el-tag>
            </div>
            <div class="ocr-course-info">
              {{ c.startTime }}-{{ c.endTime }}
              <span v-if="c.classroom"> | {{ c.classroom }}</span>
              <span v-if="c.teacher"> | {{ c.teacher }}</span>
            </div>
          </div>
        </div>
        <div class="ocr-actions">
          <el-button @click="ocrResult = null; ocrFile = null">重新上传</el-button>
          <el-button type="primary" @click="batchImportCourses">一键导入全部</el-button>
        </div>
      </div>
      <template #footer v-if="!ocrResult">
        <el-button @click="ocrVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Camera, UploadFilled, Loading } from '@element-plus/icons-vue'
import {
  getScheduleCourses,
  createScheduleCourse,
  updateScheduleCourse,
  deleteScheduleCourse,
  ocrSchedule
} from '@/api'

import {
  SCHEDULE_PERIODS,
  GRID_START_TIME,
  GRID_END_TIME,
  timeToMinutes,
  normalizeScheduleCourse
} from '@/utils/schedulePeriods'

const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const schedulePeriods = SCHEDULE_PERIODS
const PERIOD_HEIGHT_SCALE = 1.5
const MIN_COURSE_CARD_HEIGHT = 62

const getPeriodDuration = (period) => timeToMinutes(period.endTime) - timeToMinutes(period.startTime)
const getPeriodRowHeight = (period) => Math.max(Math.round(getPeriodDuration(period) * PERIOD_HEIGHT_SCALE), 42)
const gridBodyHeight = schedulePeriods.reduce((sum, period) => sum + getPeriodRowHeight(period), 0)
const presetColors = ['#4f7cff', '#6f5bff', '#2f9bc3', '#c3a77a', '#4f9f7f', '#d87586', '#7488a2', '#9b5cff']

const loading = ref(false)
const courses = ref([])
const currentWeek = ref(1)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// OCR
const ocrVisible = ref(false)
const ocrLoading = ref(false)
const ocrResult = ref(null)
const ocrFile = ref(null)
const ocrCourses = ref([])

const defaultForm = () => ({
  id: null,
  courseName: '',
  teacher: '',
  classroom: '',
  dayOfWeek: 1,
  startTime: '08:20',
  endTime: '09:05',
  startPeriod: 1,
  startWeek: 1,
  endWeek: 16,
  weekPattern: 'all',
  color: '#4f7cff',
  remarks: ''
})

const syncPeriodTime = () => {
  const period = schedulePeriods.find((item) => item.period === form.value.startPeriod)
  if (!period) return
  form.value.startTime = period.startTime
  form.value.endTime = period.endTime
}

const form = ref(defaultForm())

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  dayOfWeek: [{ required: true, message: '请选择星期', trigger: 'change' }],
  startTime: [{ required: true, message: '请输入开始时间', trigger: 'blur' }],
  endTime: [{ required: true, message: '请输入结束时间', trigger: 'blur' }]
}

const courseStyle = (course) => {
  const startMin = timeToMinutes(course.startTime)
  const endMin = timeToMinutes(course.endTime)
  const gridStart = timeToMinutes(GRID_START_TIME)
  const gridEnd = timeToMinutes(GRID_END_TIME)
  const totalMin = gridEnd - gridStart
  const clampedStart = Math.max(startMin, gridStart)
  const clampedEnd = Math.min(Math.max(endMin, clampedStart + 5), gridEnd)
  const topPx = Math.max(0, ((clampedStart - gridStart) / totalMin) * gridBodyHeight)
  const durationPx = ((clampedEnd - clampedStart) / totalMin) * gridBodyHeight
  const heightPx = Math.max(durationPx, MIN_COURSE_CARD_HEIGHT)
  return {
    top: `${topPx}px`,
    height: `${heightPx}px`,
    background: course.color || '#4f7cff'
  }
}

const getDayCourses = (dayOfWeek) => {
  return courses.value.filter((c) => c.dayOfWeek === dayOfWeek)
}

const fetchCourses = async () => {
  loading.value = true
  try {
    const res = await getScheduleCourses(currentWeek.value)
    if (res.code === 200) {
      courses.value = res.data || []
    }
  } catch (e) {
    ElMessage.error('加载课表失败')
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  isEdit.value = false
  form.value = defaultForm()
  dialogVisible.value = true
}

const openEditDialog = (course) => {
  isEdit.value = true
  form.value = {
    ...course,
    weekPattern: course.weekPattern || 'all'
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (isEdit.value) {
      const res = await updateScheduleCourse(form.value.id, form.value)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        fetchCourses()
      } else {
        ElMessage.error(res.message)
      }
    } else {
      const res = await createScheduleCourse(form.value)
      if (res.code === 200) {
        ElMessage.success('添加成功')
        dialogVisible.value = false
        fetchCourses()
      } else {
        ElMessage.error(res.message)
      }
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这门课程吗？', '提示', { type: 'warning' })
    const res = await deleteScheduleCourse(form.value.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      dialogVisible.value = false
      fetchCourses()
    } else {
      ElMessage.error(res.message)
    }
  } catch {}
}

// OCR logic
const openOcrDialog = () => {
  ocrResult.value = null
  ocrFile.value = null
  ocrCourses.value = []
  ocrLoading.value = false
  ocrVisible.value = true
}

const parseOcrResponse = (raw) => {
  if (!raw) return []
  try {
    let jsonStr = raw.replace(/```json\s*/gi, '').replace(/```\s*/g, '').trim()
    const jsonMatch = jsonStr.match(/\{[\s\S]*\}/)
    if (jsonMatch) {
      jsonStr = jsonMatch[0]
    }
    const parsed = JSON.parse(jsonStr)
    if (parsed.courses && Array.isArray(parsed.courses)) {
      return parsed.courses.map((course) => ({
        ...normalizeScheduleCourse(course),
        color: course.color || presetColors[Math.floor(Math.random() * presetColors.length)]
      }))
    }
  } catch (e) {
    console.error('OCR parse error:', e)
  }
  return []
}

const compressScheduleImage = (file, maxWidth = 1200, quality = 0.75) => {
  return new Promise((resolve, reject) => {
    if (!file?.type?.startsWith('image/')) {
      resolve(file)
      return
    }
    const img = new Image()
    const url = URL.createObjectURL(file)
    img.onload = () => {
      let { width, height } = img
      if (width > maxWidth) {
        height = Math.round(height * maxWidth / width)
        width = maxWidth
      }
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      canvas.getContext('2d').drawImage(img, 0, 0, width, height)
      canvas.toBlob((blob) => {
        URL.revokeObjectURL(url)
        if (!blob) {
          resolve(file)
          return
        }
        resolve(new File([blob], file.name.replace(/\.\w+$/, '.jpg'), { type: 'image/jpeg' }))
      }, 'image/jpeg', quality)
    }
    img.onerror = () => {
      URL.revokeObjectURL(url)
      reject(new Error('图片读取失败'))
    }
    img.src = url
  })
}

const handleOcrFile = async (uploadFile) => {
  ocrLoading.value = true
  try {
    const compressedFile = await compressScheduleImage(uploadFile.raw)
    const res = await ocrSchedule(compressedFile)
    if (res.code === 200) {
      // Prefer backend-parsed courses, fall back to parsing raw text
      let courses = []
      if (res.data.courses && Array.isArray(res.data.courses)) {
        courses = normalizeOcrCourses(res.data.courses)
      } else if (res.data.raw) {
        courses = parseOcrResponse(res.data.raw)
      }

      if (courses.length > 0) {
        ocrCourses.value = courses
        ocrResult.value = res.data.raw || ''
        ElMessage.success(`识别到 ${courses.length} 门课程`)
      } else {
        ElMessage.warning('未能解析出课程信息，请确认课表图片清晰且包含完整的课程数据')
      }
    } else {
      ElMessage.error(res.message || '识别失败，请确认已配置豆包AI API Key')
    }
  } catch (e) {
    const msg = e?.response?.data?.message || e?.message
    if (e?.code === 'ECONNABORTED') {
      ElMessage.error('识别超时，请尝试上传更小的课表截图后重试')
    } else {
      ElMessage.error(msg || '图片识别失败，请检查网络连接或联系管理员')
    }
  } finally {
    ocrLoading.value = false
  }
}

const normalizeOcrCourses = (list) => {
  return list.map((course) => ({
    ...normalizeScheduleCourse(course),
    color: course.color || presetColors[Math.floor(Math.random() * presetColors.length)]
  }))
}

const batchImportCourses = async () => {
  let success = 0
  let fail = 0
  for (const c of ocrCourses.value) {
    try {
      const res = await createScheduleCourse(c)
      if (res.code === 200) {
        success++
      } else {
        fail++
      }
    } catch {
      fail++
    }
  }
  ElMessage.success(`导入完成：成功 ${success} 门${fail > 0 ? `，失败 ${fail} 门` : ''}`)
  ocrVisible.value = false
  fetchCourses()
}

onMounted(() => {
  fetchCourses()
})
</script>

<style lang="scss" scoped>
.schedule-page {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 0;
}

.page-header {
  position: relative;
  z-index: 2;
  flex-shrink: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h2 {
    margin: 0 0 4px 0;
    font-size: 22px;
  }

  p {
    margin: 0;
    color: var(--text-secondary);
    font-size: 14px;
  }

  .header-actions {
    display: flex;
    gap: 12px;
    align-items: center;
  }

  .week-nav {
    display: flex;
    align-items: center;
    gap: 8px;

    .week-select { width: 110px; }
  }
}

.schedule-grid {
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-soft);
  box-shadow: var(--shadow-glass);
  overflow: auto;
  max-height: calc(100vh - 220px);
}

.grid-header {
  display: flex;
  border-bottom: 1px solid var(--border-soft);
  background: rgba(108, 130, 216, 0.04);
  position: sticky;
  top: 0;
  z-index: 5;

  .time-label {
    width: 70px;
    padding: 10px 8px;
    text-align: center;
    font-size: 13px;
    color: var(--text-muted);
    font-weight: 600;
    flex-shrink: 0;
  }

  .day-header {
    flex: 1;
    padding: 10px 4px;
    text-align: center;
    font-size: 14px;
    font-weight: 700;
    color: var(--text-main);
    border-left: 1px solid var(--border-soft);
  }
}

.grid-body {
  display: flex;
  position: relative;
}

.time-column {
  width: 70px;
  flex-shrink: 0;
  background: var(--bg-elevated);

  .time-slot {
    padding: 4px 6px;
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    justify-content: flex-start;
    border-top: 1px solid rgba(127, 140, 162, 0.1);
    font-size: 10px;
    color: var(--text-muted);
    box-sizing: border-box;

    .period-label {
      font-weight: 600;
      color: var(--text-secondary);
      line-height: 1.2;
    }

    .period-time {
      line-height: 1.2;
    }
  }
}

.day-column {
  flex: 1;
  position: relative;
  border-left: 1px solid var(--border-soft);
  min-width: 0;

  .cell {
    border-top: 1px solid rgba(127, 140, 162, 0.06);
    box-sizing: border-box;
  }
}

.course-card {
  position: absolute;
  left: 2px;
  right: 2px;
  border-radius: 6px;
  padding: 5px 7px;
  cursor: pointer;
  overflow: hidden;
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
  color: #fff;
  z-index: 2;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;

  &:hover {
    box-shadow: 0 4px 14px rgba(0, 0, 0, 0.25);
    z-index: 4;
  }

  .course-name {
    font-size: 12px;
    font-weight: 700;
    line-height: 1.25;
    margin-bottom: 1px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .course-info {
    font-size: 10px;
    opacity: 0.9;
    line-height: 1.3;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .course-time {
    font-size: 9px;
    opacity: 0.75;
    margin-top: 1px;
  }

  .course-week-pattern {
    position: absolute;
    top: 4px;
    right: 4px;
    font-size: 9px;
    background: rgba(255,255,255,0.3);
    border-radius: 3px;
    padding: 0 4px;
    line-height: 16px;
  }
}

.color-picker {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;

  .color-dot {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    cursor: pointer;
    border: 3px solid transparent;
    transition: transform var(--transition-fast), border-color var(--transition-fast);

    &:hover {
      transform: scale(1.15);
    }

    &.active {
      border-color: var(--text-main);
      transform: scale(1.1);
    }
  }
}

// OCR
.ocr-upload-area {
  text-align: center;
}

.ocr-upload {
  width: 100%;

  .ocr-upload-text {
    p { margin: 12px 0 4px; font-size: 16px; color: var(--text-main); }
    span { font-size: 13px; color: var(--text-muted); }
  }
}

.ocr-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 20px;
  color: var(--primary-color);
  font-size: 14px;
}

.ocr-result {
  h4 {
    margin: 0 0 16px 0;
    font-size: 16px;
    color: var(--text-main);
  }
}

.ocr-course-list {
  max-height: 360px;
  overflow-y: auto;
}

.ocr-course-item {
  padding: 12px;
  border-radius: 8px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-soft);
  margin-bottom: 8px;

  .ocr-course-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 4px;
  }

  .ocr-course-name {
    font-weight: 700;
    font-size: 15px;
    color: var(--text-main);
  }

  .ocr-course-info {
    font-size: 13px;
    color: var(--text-secondary);
  }
}

.ocr-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .schedule-grid {
    max-height: calc(100vh - 180px);
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;

    .header-actions {
      width: 100%;
      flex-wrap: wrap;
    }
  }

  .grid-header .time-label {
    width: 50px;
    font-size: 11px;
  }

  .time-column {
    width: 50px;
  }

  .course-card {
    padding: 3px 4px;
    border-radius: 4px;

    .course-name { font-size: 10px; }
    .course-info { font-size: 9px; }
    .course-time { font-size: 8px; }
    .course-week-pattern { font-size: 7px; top: 2px; right: 2px; }
  }
}
</style>
