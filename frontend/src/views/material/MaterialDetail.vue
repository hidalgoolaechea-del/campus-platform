<template>
  <div class="material-detail-page">
    <el-card class="material-card" v-loading="loading">
      <div class="material-header">
        <h1 class="material-title">{{ material.title }}</h1>
        <div class="material-meta">
          <div class="author-info" @click="goToUserProfile(material.userId)">
            <el-avatar :size="32" :src="normalizeAvatar(material.userAvatar)" />
            <span class="author-name">{{ material.nickname || material.username || '未知用户' }}</span>
          </div>
          <span class="create-time">{{ formatTime(material.createTime) }}</span>
        </div>
      </div>
      
      <div class="material-info">
        <div class="material-cover-preview">
          <el-image
            v-if="coverImageUrl"
            :src="coverImageUrl"
            fit="cover"
            :preview-src-list="[coverImageUrl]"
            preview-teleported
            class="cover-image"
          />
          <div v-else class="cover-fallback" :style="getFallbackCoverStyle(material)">
            <div class="fallback-overlay">
              <p class="fallback-title">{{ getMaterialName(material) }}</p>
            </div>
          </div>
        </div>

        <div class="file-info">
          <el-icon :size="32"><Document /></el-icon>
          <div class="file-details">
            <span class="file-name">{{ material.filename || '未知文件' }}</span>
            <span class="file-type">{{ material.fileType ? material.fileType.toUpperCase() : '未知类型' }}</span>
            <span class="file-size">{{ formatFileSize(material.fileSize || 0) }}</span>
          </div>
        </div>
        
        <div class="material-stats">
          <span><el-icon><View /></el-icon> {{ material.viewCount || 0 }} 浏览</span>
          <span><el-icon><Download /></el-icon> {{ material.downloadCount || 0 }} 下载</span>
          <span><el-icon><Star /></el-icon> {{ material.likeCount || 0 }} 点赞</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ material.commentCount || 0 }} 评论</span>
        </div>
      </div>
      
      <div class="material-description">
        <h3>资料描述</h3>
        <p>{{ material.description }}</p>
      </div>
      
      <div class="material-actions">
        <el-button type="primary" @click="downloadMaterialFile">
          <el-icon><Download /></el-icon>
          下载资料
        </el-button>
        <el-button :type="isLiked ? 'danger' : 'default'" @click="handleLike">
          <el-icon><Star /></el-icon>
          {{ isLiked ? '取消点赞' : '点赞' }} ({{ material.likeCount || 0 }})
        </el-button>
        <el-button :type="isCollected ? 'warning' : 'default'" @click="handleCollect">
          <el-icon><CollectionTag /></el-icon>
          {{ isCollected ? '取消收藏' : '收藏' }} ({{ material.collectCount || 0 }})
        </el-button>
        <el-button v-if="currentUserId === material.userId || userStore.userInfo?.role === 'admin'" type="danger" @click="deleteMaterial">
          <el-icon><Delete /></el-icon>
          删除资料
        </el-button>
      </div>
    </el-card>

    <DetailCommentSection
      v-if="material && material.id"
      target-type="material"
      :target-id="route.params.id"
      :focus-comment-id="route.query.commentId"
      variant="post"
      :show-sort="true"
      :external-total="Number(material?.commentCount) || 0"
      @update:total="onCommentTotalUpdate"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  getMaterialDetail, downloadMaterial,
  likeMaterial, unlikeMaterial, collectMaterial, uncollectMaterial, checkMaterialLikeStatus, checkMaterialCollectStatus,
  deleteMaterial as deleteMaterialApi
} from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Download, View, ChatDotRound, Delete, Star, CollectionTag } from '@element-plus/icons-vue'
import { normalizeAvatar } from '@/utils/avatar'
import { BACKEND_BASE_URL, BACKEND_HOST_PREFIX } from '@/config/backend'
import DetailCommentSection from '@/components/comment/DetailCommentSection.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const material = ref({})
const isLiked = ref(false)
const isCollected = ref(false)
const emitEngagementSync = (payload) => {
  window.dispatchEvent(new CustomEvent('engagement-updated', { detail: payload }))
}

const currentUserId = computed(() => userStore.userInfo?.id)
const coverImageUrl = computed(() => normalizeImageUrl(material.value?.coverImage))

const fetchDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getMaterialDetail(id)
    if (res.code === 200) {
      material.value = res.data
      if (currentUserId.value) {
        const [likeRes, collectRes] = await Promise.all([
          checkMaterialLikeStatus(id).catch(() => ({ code: 500 })),
          checkMaterialCollectStatus(id).catch(() => ({ code: 500 }))
        ])
        if (likeRes.code === 200) {
          isLiked.value = Boolean(likeRes.data?.liked)
        }
        if (collectRes.code === 200) {
          isCollected.value = Boolean(collectRes.data?.collected)
        }
      } else {
        isLiked.value = false
        isCollected.value = false
      }
    }
  } catch (e) {
    console.error('获取资料详情失败', e)
    ElMessage.error('获取资料详情失败')
  } finally {
    loading.value = false
  }
}

const handleLike = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }
  const prevLiked = isLiked.value
  const prevCount = Number(material.value.likeCount || 0)
  isLiked.value = !prevLiked
  material.value.likeCount = Math.max(prevCount + (isLiked.value ? 1 : -1), 0)
  try {
    const res = isLiked.value ? await likeMaterial(route.params.id) : await unlikeMaterial(route.params.id)
    if (res.code !== 200) {
      isLiked.value = prevLiked
      material.value.likeCount = prevCount
      ElMessage.error(res.message || '操作失败')
      return
    }
    if (typeof res.data?.liked === 'boolean') {
      isLiked.value = res.data.liked
    }
    if (res.data && res.data.likeCount !== undefined) {
      material.value.likeCount = Number(res.data.likeCount || 0)
    }
    emitEngagementSync({ type: 'material', action: 'like', id: Number(route.params.id) })
  } catch (e) {
    isLiked.value = prevLiked
    material.value.likeCount = prevCount
    ElMessage.error('操作失败')
  }
}

const handleCollect = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }
  const prevCollected = isCollected.value
  const prevCount = Number(material.value.collectCount || 0)
  isCollected.value = !prevCollected
  material.value.collectCount = Math.max(prevCount + (isCollected.value ? 1 : -1), 0)
  try {
    const res = isCollected.value ? await collectMaterial(route.params.id) : await uncollectMaterial(route.params.id)
    if (res.code !== 200) {
      isCollected.value = prevCollected
      material.value.collectCount = prevCount
      ElMessage.error(res.message || '操作失败')
      return
    }
    if (typeof res.data?.collected === 'boolean') {
      isCollected.value = res.data.collected
    }
    if (res.data && res.data.collectCount !== undefined) {
      material.value.collectCount = Number(res.data.collectCount || 0)
    }
    emitEngagementSync({ type: 'material', action: 'collect', id: Number(route.params.id) })
  } catch (e) {
    isCollected.value = prevCollected
    material.value.collectCount = prevCount
    ElMessage.error('操作失败')
  }
}

const onCommentTotalUpdate = (n) => {
  if (material.value) {
    material.value.commentCount = n
  }
}

const downloadMaterialFile = async () => {
  try {
    const id = route.params.id
    const fallbackFilename = material.value.filename || 'download'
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
    const downloadFilename = decodedFilename || fallbackFilename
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

const deleteMaterial = async () => {
  try {
    await ElMessageBox.confirm('确定要删除此资料吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const id = route.params.id
    const res = await deleteMaterialApi(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      router.push('/material')
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除资料失败', e)
      ElMessage.error('删除失败')
    }
  }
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

const formatTime = (time) => {
  if (!time) return '未知时间'
  return new Date(time).toLocaleString()
}

const normalizeImageUrl = (url) => {
  if (!url || typeof url !== 'string') return ''
  return url.trim()
    .replace('http://localhost:', BACKEND_HOST_PREFIX)
    .replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)
}

const getMaterialName = (item) => {
  const rawName = String(item?.filename || item?.title || '学习资料').trim()
  return rawName.replace(/\.[^/.]+$/, '').trim() || '学习资料'
}

const getFallbackCoverStyle = (item) => {
  const type = String(item?.fileType || '').toLowerCase()
  const map = {
    pdf: 'linear-gradient(145deg, #dbeafe 0%, #bfdbfe 100%)',
    doc: 'linear-gradient(145deg, #cffafe 0%, #a5f3fc 100%)',
    docx: 'linear-gradient(145deg, #cffafe 0%, #a5f3fc 100%)',
    ppt: 'linear-gradient(145deg, #ffedd5 0%, #fed7aa 100%)',
    pptx: 'linear-gradient(145deg, #ffedd5 0%, #fed7aa 100%)',
    xls: 'linear-gradient(145deg, #dcfce7 0%, #bbf7d0 100%)',
    xlsx: 'linear-gradient(145deg, #dcfce7 0%, #bbf7d0 100%)'
  }
  return { background: map[type] || 'linear-gradient(145deg, #e2e8f0 0%, #cbd5e1 100%)' }
}

const goToUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.material-detail-page {
  padding: 20px 0;
  
  .material-card {
    margin-bottom: 30px;
    border-radius: 16px;
    
    .material-header {
      margin-bottom: 24px;
      
      .material-title {
        font-size: 24px;
        font-weight: 600;
        color: #333;
        margin-bottom: 12px;
      }
      
      .material-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .author-info {
          display: flex;
          align-items: center;
          gap: 10px;
          cursor: pointer;
          
          .author-name {
            font-weight: 500;
            color: #333;
            
            &:hover {
              color: #667eea;
            }
          }
        }
        
        .create-time {
          font-size: 12px;
          color: #999;
        }
      }
    }
    
    .material-info {
      display: flex;
      flex-direction: column;
      align-items: stretch;
      gap: 16px;
      margin-bottom: 24px;
      padding: 20px;
      background: #f8f9fa;
      border-radius: 12px;

      .material-cover-preview {
        width: 100%;
        aspect-ratio: 16 / 9;
        border-radius: 12px;
        overflow: hidden;
        border: 1px solid rgba(148, 163, 184, 0.2);

        .cover-image {
          width: 100%;
          height: 100%;
        }

        .cover-fallback {
          position: relative;
          width: 100%;
          height: 100%;

          .fallback-overlay {
            position: relative;
            z-index: 1;
            width: 100%;
            height: 100%;
            padding: 16px;
            display: flex;
            align-items: flex-start;
          }

          .fallback-title {
            margin: 0;
            color: #0f172a;
            font-weight: 700;
            font-size: 32px;
            line-height: 1.2;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }
        }
      }
      
      .file-info {
        display: flex;
        align-items: center;
        gap: 16px;
        
        .file-details {
          display: flex;
          gap: 16px;
          
          .file-name {
            font-weight: 500;
            color: #333;
          }
          
          .file-type {
            font-size: 12px;
            color: #667eea;
            background: rgba(102, 126, 234, 0.1);
            padding: 4px 12px;
            border-radius: 12px;
          }
          
          .file-size {
            font-size: 12px;
            color: #999;
          }
        }
      }
      
      .material-stats {
        display: flex;
        gap: 20px;
        
        span {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 14px;
          color: #666;
        }
      }
    }
    
    .material-description {
      margin-bottom: 24px;
      
      h3 {
        font-size: 16px;
        font-weight: 600;
        color: #333;
        margin-bottom: 12px;
      }
      
      p {
        font-size: 14px;
        color: #666;
        line-height: 1.6;
      }
    }
    
    .material-actions {
      display: flex;
      gap: 12px;
    }
  }
}
</style>