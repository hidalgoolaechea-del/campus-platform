<template>
  <div class="activity-list-page">
    <div class="page-header">
      <div>
        <h2>校园活动</h2>
        <p>发现精彩校园活动，加入感兴趣的社团</p>
      </div>
      <div v-if="isLoggedIn">
        <el-button type="primary" @click="$router.push('/activities/create')">发起活动</el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-input v-model="keyword" placeholder="搜索活动..." class="search-input" clearable @clear="handleSearch" @keyup.enter="handleSearch">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <div class="filter-tabs">
        <el-radio-group v-model="typeFilter" @change="handleSearch">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="activity">活动</el-radio-button>
          <el-radio-button value="club">社团</el-radio-button>
        </el-radio-group>
      </div>
      <div class="filter-tabs">
        <el-radio-group v-model="categoryFilter" @change="handleSearch">
          <el-radio-button value="">全部分类</el-radio-button>
          <el-radio-button value="学术">学术</el-radio-button>
          <el-radio-button value="文体">文体</el-radio-button>
          <el-radio-button value="志愿">志愿</el-radio-button>
          <el-radio-button value="其他">其他</el-radio-button>
        </el-radio-group>
      </div>
      <div v-if="isLoggedIn" class="my-tabs">
        <el-radio-group v-model="myFilter" @change="handleMyChange">
          <el-radio-button value="">全部活动</el-radio-button>
          <el-radio-button value="my">我创建的</el-radio-button>
          <el-radio-button value="signed">我报名的</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div v-loading="loading" class="activity-grid">
      <div v-for="item in activities" :key="item.id" class="activity-card el-card card-glow" @click="goDetail(item.id)">
        <div class="card-cover" :style="coverStyle(item)">
          <span class="cover-type">{{ item.type === 'club' ? '社团' : '活动' }}</span>
          <span class="cover-status" :class="item.status">{{ statusLabel(item.status) }}</span>
        </div>
        <div class="card-body">
          <h3 class="card-title">{{ item.title }}</h3>
          <div class="card-tags">
            <el-tag size="small">{{ categoryLabel(item.category) }}</el-tag>
          </div>
          <div class="card-info">
            <div class="info-row"><el-icon><Location /></el-icon> {{ item.location || '待定' }}</div>
            <div class="info-row"><el-icon><Calendar /></el-icon> {{ formatRange(item.startTime, item.endTime) }}</div>
            <div class="info-row">
              <el-icon><User /></el-icon>
              {{ item.maxParticipants > 0 ? `${item.currentParticipants || 0}/${item.maxParticipants}` : `${item.currentParticipants || 0}人` }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && activities.length === 0" description="暂无活动" />

    <div v-if="hasMore" class="load-more">
      <el-button :loading="loadingMore" @click="loadMore">加载更多</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Location, Calendar, User } from '@element-plus/icons-vue'
import { getActivityList, getMyActivities, getSignedActivities } from '@/api'

const router = useRouter()
const token = localStorage.getItem('token')
const isLoggedIn = computed(() => !!token)

const loading = ref(false)
const loadingMore = ref(false)
const activities = ref([])
const keyword = ref('')
const typeFilter = ref('')
const categoryFilter = ref('')
const myFilter = ref('')
const page = ref(1)
const pageSize = 12
const total = ref(0)
const hasMore = ref(false)

const categoryMap = { '学术': '学术', '文体': '文体', '志愿': '志愿', 'other': '其他' }
const categoryLabel = (c) => categoryMap[c] || c || '其他'
const statusLabel = (s) => ({ 'upcoming': '即将开始', 'ongoing': '进行中', 'ended': '已结束' }[s] || s)

const coverColors = {
  '学术': 'linear-gradient(135deg, #4f7cff, #6f5bff)',
  '文体': 'linear-gradient(135deg, #d87586, #c3a77a)',
  '志愿': 'linear-gradient(135deg, #4f9f7f, #2f9bc3)',
  '其他': 'linear-gradient(135deg, #7488a2, #9b5cff)'
}

const coverStyle = (item) => {
  const bg = coverColors[item.category] || coverColors['其他']
  return item.coverImage ? { backgroundImage: `url(${item.coverImage})`, backgroundSize: 'cover', backgroundPosition: 'center' } : { background: bg }
}

const formatRange = (start, end) => {
  const fmt = (t) => {
    if (!t) return ''
    const d = new Date(t)
    return `${d.getMonth() + 1}/${d.getDate()} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  }
  return fmt(start) + ' - ' + fmt(end)
}

const fetchActivities = async (isMore = false) => {
  if (isMore) {
    loadingMore.value = true
  } else {
    loading.value = true
    page.value = 1
  }
  try {
    let res
    if (myFilter.value === 'my') {
      res = await getMyActivities()
    } else if (myFilter.value === 'signed') {
      res = await getSignedActivities()
    } else {
      res = await getActivityList({
        keyword: keyword.value,
        type: typeFilter.value,
        category: categoryFilter.value,
        page: page.value,
        pageSize
      })
    }

    if (res.code === 200) {
      if (myFilter.value) {
        activities.value = res.data || []
        hasMore.value = false
      } else {
        const list = res.data?.list || []
        if (isMore) {
          activities.value.push(...list)
        } else {
          activities.value = list
        }
        total.value = res.data?.total || 0
        hasMore.value = activities.value.length < total.value
      }
    }
  } catch (e) {
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleSearch = () => {
  myFilter.value = ''
  fetchActivities()
}

const handleMyChange = () => {
  fetchActivities()
}

const loadMore = () => {
  page.value++
  fetchActivities(true)
}

const goDetail = (id) => {
  router.push(`/activities/detail/${id}`)
}

onMounted(() => {
  fetchActivities()
})
</script>

<style lang="scss" scoped>
.activity-list-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h2 { margin: 0 0 4px 0; font-size: 22px; }
  p { margin: 0; color: var(--text-secondary); font-size: 14px; }
}

.filter-section {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;

  .search-input { width: 220px; }
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 18px;
}

.activity-card {
  cursor: pointer;
  padding: 0;
  overflow: hidden;
}

.card-cover {
  height: 140px;
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 12px;

  .cover-type {
    background: rgba(255, 255, 255, 0.9);
    color: var(--text-main);
    font-size: 12px;
    font-weight: 600;
    padding: 2px 10px;
    border-radius: 99px;
  }

  .cover-status {
    padding: 2px 10px;
    border-radius: 99px;
    font-size: 12px;
    font-weight: 600;
    color: #fff;

    &.upcoming { background: rgba(79, 124, 255, 0.85); }
    &.ongoing { background: rgba(79, 159, 127, 0.85); }
    &.ended { background: rgba(127, 140, 162, 0.85); }
  }
}

.card-body {
  padding: 14px 16px 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main);
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-tags {
  margin-bottom: 10px;
}

.card-info {
  font-size: 13px;
  color: var(--text-secondary);

  .info-row {
    display: flex;
    align-items: center;
    gap: 4px;
    margin-bottom: 4px;
  }
}

.load-more {
  text-align: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .activity-grid {
    grid-template-columns: 1fr;
  }
  .filter-section { flex-direction: column; align-items: stretch; }
  .filter-section .search-input { width: 100%; }
}
</style>
