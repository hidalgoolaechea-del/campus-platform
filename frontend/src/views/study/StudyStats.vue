<template>
  <div class="study-stats-page">
    <div class="page-header">
      <h2>学习数据统计</h2>
      <p>分析学习习惯，提升学习效率</p>
    </div>
    
    <div class="stats-container">
      <div class="stats-overview">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ formatDuration(Math.floor((stats.todayDuration || 0) / 60)) }}</div>
            <div class="stat-label">今日学习时长</div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ formatDuration(Math.floor((stats.weekDuration || 0) / 60)) }}</div>
            <div class="stat-label">本周学习时长</div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ formatDuration(Math.floor((stats.monthDuration || 0) / 60)) }}</div>
            <div class="stat-label">本月学习时长</div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ formatDuration(Math.floor((stats.totalDuration || 0) / 60)) }}</div>
            <div class="stat-label">总学习时长</div>
          </div>
        </el-card>

      </div>
      
      <div class="stats-charts">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>学习时长趋势</span>
              <el-select v-model="timeRange" @change="fetchStats" size="small">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </template>
          <div class="chart-container">
            <canvas ref="trendChart"></canvas>
          </div>
        </el-card>
        
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>学习类型分布</span>
            </div>
          </template>
          <div class="chart-container">
            <canvas ref="typeChart"></canvas>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, onUnmounted } from 'vue'
import { getStudyStats, getStudyTypeStats } from '@/api'
import { ElMessage } from 'element-plus'
import { Chart, registerables } from 'chart.js'
Chart.register(...registerables)

const stats = ref({
  todayDuration: 0,
  weekDuration: 0,
  monthDuration: 0,
  totalDuration: 0,
  pomodoroDuration: 0,
  studyRoomDuration: 0
})

const timeRange = ref('7')
const trendChart = ref(null)
const typeChart = ref(null)
const trendChartInstance = ref(null)
const typeChartInstance = ref(null)

const formatDuration = (minutes) => {
  if (minutes < 60) {
    return `${minutes}分钟`
  } else {
    const hours = Math.floor(minutes / 60)
    const mins = minutes % 60
    return `${hours}小时${mins}分钟`
  }
}

const formatSecondsToReadable = (seconds) => {
  const safeSeconds = Math.max(Number(seconds || 0), 0)
  const totalMinutes = Math.floor(safeSeconds / 60)
  const hours = Math.floor(totalMinutes / 60)
  const minutes = totalMinutes % 60
  if (hours <= 0) return `${totalMinutes}分钟`
  if (minutes === 0) return `${hours}小时`
  return `${hours}小时${minutes}分钟`
}

const fetchStats = async () => {
  try {
    const [statsRes, typeRes] = await Promise.all([getStudyStats(), getStudyTypeStats()])
    if (statsRes.code === 200) {
      stats.value = statsRes.data || {}
      stats.value.typeStats = typeRes.code === 200 ? (typeRes.data || []) : []
      await nextTick()
      renderCharts()
    }
  } catch (error) {
    console.error('获取学习统计信息失败', error)
    ElMessage.error('获取学习统计信息失败')
  }
}

const renderCharts = async () => {
  // 渲染学习时长趋势图表
  if (trendChart.value) {
    if (trendChartInstance.value) {
      trendChartInstance.value.destroy()
    }
    
    const days = parseInt(timeRange.value)
    const dailyData = days === 7 ? stats.value.dailyData7 : days === 30 ? stats.value.dailyData30 : stats.value.dailyData90
    const labels = dailyData.map(item => {
      const date = new Date(item.date)
      return `${date.getMonth() + 1}/${date.getDate()}`
    })
    const rawSecondsData = dailyData.map(item => Number(item.duration || 0))
    const data = rawSecondsData.map(seconds => Math.round(seconds / 60))
    
    trendChartInstance.value = new Chart(trendChart.value, {
      type: 'line',
      data: {
        labels: labels,
        datasets: [{
          label: '学习时长（分钟）',
          data: data,
          borderColor: '#667eea',
          backgroundColor: 'rgba(102, 126, 234, 0.1)',
          tension: 0.4,
          fill: true
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
          y: {
            beginAtZero: true,
            min: 0,
            max: 300,
            title: {
              display: true,
              text: '分钟'
            },
            ticks: {
              stepSize: 30
            }
          }
        },
        interaction: {
          mode: 'index',
          intersect: false
        },
        plugins: {
          legend: {
            display: false
          },
          tooltip: {
            callbacks: {
              label: function(context) {
                const idx = context.dataIndex
                const seconds = rawSecondsData[idx] || 0
                return `学习时长：${formatSecondsToReadable(seconds)}`
              }
            }
          }
        }
      }
    })
  }
  
  // 渲染学习类型分布图表
  if (typeChart.value) {
    if (typeChartInstance.value) {
      typeChartInstance.value.destroy()
    }
    
    const rawTypeData = stats.value.typeStats || stats.value.typeDistribution || []
    const typeData = rawTypeData.filter(item => item && item.type && item.type !== 'null')
    const labels = typeData.map(item => item.type)
    const data = typeData.map(item => Math.floor((item.duration || 0) / 60))
    const total = data.reduce((sum, d) => sum + d, 0)
    
    typeChartInstance.value = new Chart(typeChart.value, {
      type: 'doughnut',
      data: {
        labels: labels,
        datasets: [{
          data: data,
          backgroundColor: [
            '#667eea',
            '#764ba2',
            '#f093fb',
            '#f5576c',
            '#4facfe'
          ],
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: 'bottom',
            labels: {
              generateLabels: function(chart) {
                const data = chart.data
                return data.labels.map((label, index) => {
                  const value = data.datasets[0].data[index]
                  const percentage = total === 0 ? '0%' : Math.round((value / total) * 100) + '%'
                  return {
                    text: label + ': ' + percentage,
                    fillStyle: data.datasets[0].backgroundColor[index],
                    index: index
                  }
                })
              }
            }
          },
          tooltip: {
            callbacks: {
              label: function(context) {
                const label = context.label || ''
                const value = context.raw
                const percentage = total === 0 ? '0%' : Math.round((value / total) * 100) + '%'
                return label + ': ' + value + '分钟 (' + percentage + ')'
              }
            }
          }
        }
      }
    })
  }
}



onMounted(() => {
  fetchStats()
  // 监听数据更新事件
  window.addEventListener('studyStatsUpdated', fetchStats)
})

onUnmounted(() => {
  // 移除事件监听
  window.removeEventListener('studyStatsUpdated', fetchStats)
})

watch(timeRange, () => {
  fetchStats()
})
</script>

<style lang="scss" scoped>
.study-stats-page {
  padding: 20px 0;
  
  .page-header {
    text-align: center;
    margin-bottom: 30px;
    
    h2 {
      font-size: 28px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      margin-bottom: 8px;
    }
    
    p {
      color: #999;
      font-size: 14px;
      margin-bottom: 15px;
    }
    
    .action-buttons {
      margin-top: 10px;
    }
  }
  
  .stats-container {
    max-width: 1000px;
    margin: 0 auto;
  }
  
  .stats-overview {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 30px;
    
    .stat-card {
      border-radius: 12px;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: #667eea;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }
    }
  }
  
  .stats-charts {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    
    @media (max-width: 768px) {
      grid-template-columns: 1fr;
    }
    
    .chart-card {
      border-radius: 12px;
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: 600;
      }
      
      .chart-container {
        height: 300px;
        position: relative;
      }
    }
  }
}
</style>