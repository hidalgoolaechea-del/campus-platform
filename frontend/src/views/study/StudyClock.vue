<template>
  <div class="study-clock">
    <el-card shadow="hover">
      <div class="clock-header">
        <h3>学习打卡</h3>
      </div>

      <div class="clock-info">
        <div class="info-item">
          <div class="info-label">连续打卡天数</div>
          <div class="info-value">{{ continuousDays }} <span class="unit">天</span></div>
        </div>
      </div>

      <div class="clock-action">
        <el-button 
          type="primary" 
          size="large" 
          :disabled="isClocked" 
          @click="handleClockIn"
          :loading="clocking"
        >
          {{ isClocked ? '今日已打卡' : '立即打卡' }}
        </el-button>
      </div>

      <div class="clock-calendar">
        <div class="calendar-header">
          <el-button text @click="changeMonth(-1)">上一月</el-button>
          <span>{{ currentMonth }}</span>
          <el-button text @click="changeMonth(1)">下一月</el-button>
        </div>
        <div class="calendar-grid">
          <div class="calendar-day" v-for="day in calendarDays" :key="day.date" :class="{ 'clocked': day.clocked, 'today': day.isToday }">
            <span>{{ day.day }}</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { clockIn, getClockInfo } from '@/api'

const isClocked = ref(false)
const continuousDays = ref(0)
const todayDuration = ref(0)
const clockHistory = ref([])
const clocking = ref(false)
const currentDate = ref(new Date())

const currentMonth = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth() + 1
  return `${year}年${month}月`
})

const calendarDays = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const days = []
  
  for (let i = 0; i < firstDay.getDay(); i++) {
    days.push({ day: '', date: '', clocked: false, isToday: false })
  }
  
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  for (let i = 1; i <= lastDay.getDate(); i++) {
    const date = new Date(year, month, i)
    date.setHours(0, 0, 0, 0)
    const clocked = clockHistory.value.some(clock => {
      const clockDate = new Date(clock.clockDate)
      clockDate.setHours(0, 0, 0, 0)
      return clockDate.getTime() === date.getTime()
    })
    days.push({
      day: i,
      date: date.toISOString(),
      clocked,
      isToday: date.getTime() === today.getTime()
    })
  }
  
  return days
})

const changeMonth = (offset) => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  currentDate.value = new Date(year, month + offset, 1)
}

const fetchClockInfo = async () => {
  try {
    const res = await getClockInfo()
    if (res.code === 200) {
      isClocked.value = res.data.isClocked
      continuousDays.value = res.data.continuousDays || 0
      todayDuration.value = res.data.todayDuration || 0
      clockHistory.value = res.data.clockHistory || []
    }
  } catch (e) {
    console.error('获取打卡信息失败', e)
  }
}

const handleClockIn = async () => {
  clocking.value = true
  try {
    const res = await clockIn()
    if (res.code === 200) {
      if (res.data?.alreadyClocked) {
        ElMessage.warning('今天已经打卡过了')
        isClocked.value = true
        await fetchClockInfo()
        return
      }
      ElMessage.success('打卡成功！')
      isClocked.value = true
      continuousDays.value = res.data.continuousDays || continuousDays.value + 1
      todayDuration.value = res.data.totalDuration || todayDuration.value
      await fetchClockInfo()
      window.dispatchEvent(new CustomEvent('studyStatsUpdated'))
    } else if (res.code === 400) {
      ElMessage.warning(res.message || '今天已经打卡')
      isClocked.value = true
    }
  } catch (e) {
    console.error('打卡失败', e)
    ElMessage.error('打卡失败，请重试')
  } finally {
    clocking.value = false
  }
}

onMounted(() => {
  fetchClockInfo()
})
</script>

<style lang="scss" scoped>
.study-clock {
  .clock-header {
    margin-bottom: 24px;
    
    h3 {
      font-size: 20px;
      color: #333;
      margin: 0;
    }
  }
  
  .clock-info {
    display: flex;
    justify-content: center;
    margin-bottom: 30px;
    
    .info-item {
      text-align: center;
      
      .info-label {
        font-size: 14px;
        color: #999;
        margin-bottom: 8px;
      }
      
      .info-value {
        font-size: 28px;
        font-weight: bold;
        color: #667eea;
        
        .unit {
          font-size: 14px;
          font-weight: normal;
        }
      }
    }
  }
  
  .clock-action {
    display: flex;
    justify-content: center;
    margin-bottom: 30px;
    
    .el-button {
      width: 200px;
      height: 50px;
      font-size: 18px;
    }
  }
  
  .clock-calendar {
    margin-bottom: 30px;
    
    .calendar-header {
      display: flex;
      justify-content: center;
      align-items: center;
      gap: 12px;
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 16px;
      color: #333;
    }
    
    .calendar-grid {
      display: grid;
      grid-template-columns: repeat(7, 1fr);
      gap: 8px;
      
      .calendar-day {
        aspect-ratio: 1;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 50%;
        font-size: 14px;
        color: #666;
        background: #f5f7fa;
        
        &.clocked {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
        }
        
        &.today {
          border: 2px solid #667eea;
        }
      }
    }
  }
  
}
</style>
