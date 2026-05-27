<template>
  <div class="material-list-page">
    <div class="page-header">
      <h2>学习资料共享</h2>
      <p>分享和获取校园学习资料</p>
    </div>
    
    <div class="filter-section">
      <div class="search-filter">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索资料..."
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      
      <div class="file-type-filter">
        <el-select v-model="fileType" placeholder="文件类型" @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="PDF" value="pdf" />
          <el-option label="Word" value="docx" />
          <el-option label="PowerPoint" value="pptx" />
        </el-select>
      </div>
    </div>
    
    <div class="material-list" v-loading="loading">
      <AppEmpty v-if="!loading && materials.length === 0" description="暂无资料" />
      
      <div class="material-grid">
        <el-card 
          v-for="item in materials" 
          :key="item.id"
          class="material-card"
          shadow="hover"
          @click="goToDetail(item.id)"
        >
          <div class="material-cover">
            <el-image
              v-if="normalizeImageUrl(item.coverImage)"
              :src="normalizeImageUrl(item.coverImage)"
              fit="cover"
              class="cover-image"
            />
            <div v-else class="cover-preview" :style="getCoverStyle(item)">
              <div class="cover-content">
                <p class="cover-title" :style="{ fontSize: `${getCoverFontSize(item)}px` }">{{ getMaterialName(item) }}</p>
                <div class="cover-bottom" :class="`cover-bottom--${getBottomTheme(item)}`">
                  <p class="cover-subtitle">{{ getCoverSubtitle(item) }}</p>
                </div>
              </div>
            </div>
            <span class="cover-type">{{ item.fileType ? item.fileType.toUpperCase() : 'FILE' }}</span>
          </div>
          
          <div class="material-content">
            <h3 class="material-title">{{ item.title }}</h3>
            
            <p class="material-desc text-ellipsis-2">{{ item.description }}</p>
            
            <div class="material-meta">
              <span class="file-info">{{ item.fileType ? item.fileType.toUpperCase() : 'Unknown' }} · {{ formatFileSize(item.fileSize || 0) }}</span>
            </div>
            
            <div class="material-footer">
              <div class="material-author" @click.stop="goToUserProfile(item.userId)">
                <el-avatar :size="24" :src="normalizeAvatar(item.userAvatar)" />
                <span class="username-link">{{ item.nickname || item.username || '未知用户' }}</span>
              </div>
              
              <div class="material-stats">
                <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
                <span><el-icon><Download /></el-icon> {{ item.downloadCount }}</span>
                <span><el-icon><Star /></el-icon> {{ item.likeCount }}</span>
                <span @click.stop="downloadMaterial(item.id, item.filename)" style="cursor: pointer; color: #667eea;">
                  <el-icon><Download /></el-icon> 下载
                </span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <div class="load-more" v-if="hasMore && !loading">
      <el-button @click="loadMore" :loading="loadingMore">
        加载更多
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMaterialList } from '@/api'
import { Search, View, Download, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppEmpty from '@/components/common/AppEmpty.vue'
import { normalizeAvatar } from '@/utils/avatar'
import { BACKEND_BASE_URL, BACKEND_HOST_PREFIX } from '@/config/backend'

const router = useRouter()

const loading = ref(false)
const loadingMore = ref(false)
const materials = ref([])
const searchKeyword = ref('')
const fileType = ref('')
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const hasMore = ref(true)

const fetchMaterials = async (isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
    page.value = 1
  }
  
  try {
    const res = await getMaterialList({
      keyword: searchKeyword.value,
      fileType: fileType.value,
      page: page.value,
      pageSize: pageSize.value
    })
    
    if (res.code === 200) {
      if (isLoadMore) {
        materials.value = [...materials.value, ...res.data.list]
      } else {
        materials.value = res.data.list
      }
      total.value = res.data.total
      hasMore.value = materials.value.length < total.value
    }
  } catch (e) {
    console.error('获取资料失败', e)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleSearch = () => {
  fetchMaterials()
}

const loadMore = () => {
  page.value++
  fetchMaterials(true)
}

const formatFileSize = (size) => {
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB'
  }
}

const getMaterialName = (item) => {
  const rawName = String(item?.filename || item?.title || '学习资料').trim()
  return rawName.replace(/\.[^/.]+$/, '').trim() || '学习资料'
}

const getTitleWeight = (text) => {
  return Array.from(text).reduce((acc, char) => {
    return acc + (/[\u4e00-\u9fa5]/.test(char) ? 2 : 1)
  }, 0)
}

const normalizeImageUrl = (url) => {
  if (!url || typeof url !== 'string') return ''
  return url.trim()
    .replace('http://localhost:', BACKEND_HOST_PREFIX)
    .replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)
}

const getCoverFontSize = (item) => {
  const titleWeight = getTitleWeight(getMaterialName(item))
  if (titleWeight <= 8) return 46
  if (titleWeight <= 14) return 40
  if (titleWeight <= 20) return 34
  if (titleWeight <= 28) return 29
  return 25
}

const getCoverSubtitle = (item) => {
  const size = formatFileSize(item?.fileSize || 0)
  return `${item?.fileType ? item.fileType.toUpperCase() : 'FILE'} · ${size}`
}

const getCoverStyle = (item) => {
  const type = String(item?.fileType || '').toLowerCase()
  const themeMap = {
    pdf: 'linear-gradient(145deg, #dbeafe 0%, #bfdbfe 100%)',
    doc: 'linear-gradient(145deg, #cffafe 0%, #a5f3fc 100%)',
    docx: 'linear-gradient(145deg, #cffafe 0%, #a5f3fc 100%)',
    ppt: 'linear-gradient(145deg, #ffedd5 0%, #fed7aa 100%)',
    pptx: 'linear-gradient(145deg, #ffedd5 0%, #fed7aa 100%)',
    xls: 'linear-gradient(145deg, #dcfce7 0%, #bbf7d0 100%)',
    xlsx: 'linear-gradient(145deg, #dcfce7 0%, #bbf7d0 100%)',
    txt: 'linear-gradient(145deg, #e2e8f0 0%, #cbd5e1 100%)'
  }
  return {
    background: themeMap[type] || 'linear-gradient(145deg, #e2e8f0 0%, #cbd5e1 100%)'
  }
}

const getBottomTheme = (item) => {
  const themes = ['blue', 'dark-red', 'warm-orange']
  const source = String(item?.id || getMaterialName(item))
  const hash = Array.from(source).reduce((acc, char) => acc + char.charCodeAt(0), 0)
  return themes[hash % themes.length]
}

const goToDetail = (id) => {
  if (!id) return
  router.push(`/material/detail/${id}`)
}

const goToUserProfile = (userId) => {
  if (!userId) return
  router.push(`/user/${userId}`)
}

const downloadMaterial = async (id, filename) => {
  try {
    const downloadUrl = `${BACKEND_BASE_URL}/api/material/download-file/${id}`
    
    const response = await fetch(downloadUrl, {
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('token')
      }
    })
    
    if (!response.ok) {
      throw new Error('下载失败')
    }
    
    const blob = await response.blob()
    const contentDisposition = response.headers.get('content-disposition') || ''
    const filenameMatch = contentDisposition.match(/filename\*=UTF-8''([^;]+)|filename="?([^"]+)"?/)
    const decodedFilename = filenameMatch
      ? decodeURIComponent(filenameMatch[1] || filenameMatch[2] || '')
      : ''
    const downloadFilename = decodedFilename || filename || 'download'
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = downloadFilename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    console.error('下载失败', e)
    ElMessage.error('下载失败')
  }
}

onMounted(() => {
  fetchMaterials()
})
</script>

<style lang="scss" scoped>
.material-list-page {
  padding: 20px 0;
}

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
  }
}

.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
  
  .search-input {
    width: 400px;
  }
  
  .file-type-filter {
    width: 200px;
  }
}

.material-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.material-card {
  cursor: pointer;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
  }
  
  :deep(.el-card__body) {
    padding: 20px;
  }
}

.material-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 14px;
  background: rgba(148, 163, 184, 0.12);

  .cover-preview {
    position: relative;
    width: 100%;
    height: 100%;
    color: #0f172a;
    border-radius: 12px;
    overflow: hidden;
    border: 1px solid rgba(148, 163, 184, 0.2);

    .cover-bg {
      position: absolute;
      inset: 0;
      width: 100%;
      height: 100%;
      opacity: 0.35;
    }

    .cover-content {
      position: relative;
      z-index: 1;
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      padding: 16px;
    }

    .cover-title {
      margin: 0;
      line-height: 1.2;
      font-weight: 700;
      letter-spacing: 0.2px;
      color: #0f172a;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .cover-bottom {
      margin: 0 -16px -16px;
      padding: 10px 16px;
      position: relative;
      z-index: 3;
      min-height: 44px;

      &.cover-bottom--blue {
        background: #2563eb;
      }

      &.cover-bottom--dark-red {
        background: #7f1d1d;
      }

      &.cover-bottom--warm-orange {
        background: #ea580c;
      }
    }

    .cover-subtitle {
      margin: 0;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.95);
      letter-spacing: 0.2px;
    }
  }

  .cover-type {
    position: absolute;
    right: 10px;
    top: 10px;
    padding: 4px 10px;
    border-radius: 999px;
    font-size: 11px;
    color: #fff;
    background: rgba(15, 23, 42, 0.48);
    backdrop-filter: blur(2px);
  }
}

.material-content {
  
  .material-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 8px;
    line-height: 1.4;
    
    &:hover {
      color: #667eea;
    }
  }
  
  .material-desc {
    font-size: 14px;
    color: #999;
    line-height: 1.6;
    margin-bottom: 12px;
  }
  
  .material-meta {
    margin-bottom: 12px;
    
    .file-info {
      font-size: 12px;
      color: #667eea;
      background: rgba(102, 126, 234, 0.1);
      padding: 4px 12px;
      border-radius: 12px;
    }
  }
  
  .material-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 12px;
    border-top: 1px solid #f0f0f0;
    
    .material-author {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 13px;
      color: #666;
      cursor: pointer;
      
      .username-link {
        &:hover {
          color: #667eea;
          text-decoration: underline;
        }
      }
    }
    
    .material-stats {
      display: flex;
      gap: 12px;
      font-size: 12px;
      color: #999;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

.load-more {
  text-align: center;
  padding: 30px 0;
}

.text-ellipsis-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>