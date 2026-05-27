<template>
  <div class="study-rank">
    <el-card shadow="hover">
      <div class="rank-header">
        <h3>学习排行榜</h3>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="周榜" name="week" />
        <el-tab-pane label="月榜" name="month" />
        <el-tab-pane label="总榜" name="total" />
      </el-tabs>

      <div class="rank-list" v-loading="loading">
        <div v-if="rankList.length === 0" class="empty-rank">
          <el-empty description="暂无数据，快来成为第一个学习达人吧！" />
        </div>

        <div 
          v-for="(item, index) in rankList" 
          :key="item.userId" 
          class="rank-item"
          :class="{ 'top-three': index < 3, 'my-rank': item.userId === currentUserId }"
        >
          <div class="rank-left">
            <div class="rank-number" :class="getRankClass(index)">
              <span v-if="index < 3" class="crown">{{ getCrown(index) }}</span>
              <span v-else>{{ index + 1 }}</span>
            </div>
            <el-avatar :size="40" :src="resolveRankAvatar(item.userAvatar)" />
            <div class="rank-user">
              <span class="user-name">{{ item.nickname || item.username }}</span>
              <span class="user-label" v-if="item.userId === currentUserId">我</span>
            </div>
          </div>
          <div class="rank-right">
            <div class="rank-duration">{{ formatDuration(getDuration(item)) }}</div>
            <div class="rank-label">{{ activeTab === 'week' ? '本周学习' : activeTab === 'month' ? '本月学习' : '累计学习' }}</div>
          </div>
        </div>
      </div>

      <div class="my-rank-card" v-if="myRank">
        <div class="my-rank-header">我的当前排名</div>
        <div class="my-rank-content">
          <div class="my-rank-info">
            <span class="my-rank-number">第{{ getMyRankNumber() }}名</span>
            <span class="my-rank-duration">{{ formatDuration(getMyDuration()) }}</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getWeekRank, getMonthRank, getTotalRank } from '@/api'
import { normalizeAvatar } from '@/utils/avatar'

const activeTab = ref('week')
const loading = ref(false)
const rankList = ref([])
const myRank = ref(null)
const getCurrentUserId = () => {
  try {
    const userInfo = localStorage.getItem('userInfo')
    if (userInfo) {
      return JSON.parse(userInfo).id
    }
  } catch (e) {
    console.error('获取用户信息失败:', e)
  }
  return 1
}
const currentUserId = ref(getCurrentUserId())
const defaultAvatar = '/images/avatar-placeholder.svg'
const resolveRankAvatar = (avatar) => normalizeAvatar(avatar || defaultAvatar)

let refreshTimer = null

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

const getCrown = (index) => {
  if (index === 0) return '🥇'
  if (index === 1) return '🥈'
  if (index === 2) return '🥉'
  return ''
}

const formatDuration = (seconds) => {
  if (!seconds) return '0分钟'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分钟`
}

const getDuration = (item) => {
  return item.duration || item.totalDuration || 0
}

const getMyRankNumber = () => {
  if (!myRank.value) return '-'
  const index = rankList.value.findIndex(item => item.userId === currentUserId.value)
  return index >= 0 ? index + 1 : '-'
}

const getMyDuration = () => {
  if (!myRank.value) return 0
  return getDuration(myRank.value)
}

const fetchRank = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'week') {
      res = await getWeekRank()
    } else if (activeTab.value === 'month') {
      res = await getMonthRank()
    } else {
      res = await getTotalRank()
    }
    
    if (res.code === 200) {
      rankList.value = res.data || []
      myRank.value = rankList.value.find(item => item.userId === currentUserId.value)
    }
  } catch (e) {
    console.error('获取排行榜失败', e)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  fetchRank()
}

const handleRefresh = () => {
  fetchRank()
}

onMounted(() => {
  fetchRank()
  window.addEventListener('studyStatsUpdated', fetchRank)
  refreshTimer = setInterval(() => {
    fetchRank()
  }, 30000)
})

onUnmounted(() => {
  window.removeEventListener('studyStatsUpdated', fetchRank)
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style lang="scss" scoped>
.study-rank {
  .rank-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      font-size: 20px;
      color: #333;
      margin: 0;
    }
  }
  
  .rank-list {
    margin-top: 20px;
    
    .empty-rank {
      padding: 40px 0;
    }
    
    .rank-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px;
      margin-bottom: 12px;
      border-radius: 12px;
      background: #f8f9fa;
      transition: all 0.3s ease;
      
      &:hover {
        background: #f0f0f0;
        transform: translateX(4px);
      }
      
      &.top-three {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        
        .rank-duration {
          color: white;
        }
        
        .rank-label {
          color: rgba(255, 255, 255, 0.8);
        }
      }
      
      &.my-rank {
        border: 2px solid #667eea;
        background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
      }
      
      .rank-left {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .rank-number {
          width: 32px;
          height: 32px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-weight: bold;
          font-size: 16px;
          
          &.gold {
            color: #ffd700;
          }
          
          &.silver {
            color: #c0c0c0;
          }
          
          &.bronze {
            color: #cd7f32;
          }
          
          .crown {
            font-size: 24px;
          }
        }
        
        .rank-user {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .user-name {
            font-weight: 600;
            font-size: 15px;
          }
          
          .user-label {
            padding: 2px 8px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border-radius: 10px;
            font-size: 12px;
          }
        }
      }
      
      .rank-right {
        text-align: right;
        
        .rank-duration {
          font-size: 18px;
          font-weight: bold;
          color: #667eea;
        }
        
        .rank-label {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  .my-rank-card {
    margin-top: 24px;
    padding: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    color: white;
    
    .my-rank-header {
      font-size: 14px;
      opacity: 0.9;
      margin-bottom: 12px;
    }
    
    .my-rank-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .my-rank-info {
        display: flex;
        flex-direction: column;
        
        .my-rank-number {
          font-size: 28px;
          font-weight: bold;
        }
        
        .my-rank-duration {
          font-size: 14px;
          opacity: 0.9;
        }
      }
    }
  }
}
</style>
