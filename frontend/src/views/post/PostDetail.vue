<template>
  <div class="post-detail-page">
    <template v-if="loading">
      <el-card class="post-card">
        <el-skeleton animated :rows="8" />
      </el-card>
      <el-card class="comment-card">
        <el-skeleton animated :rows="5" />
      </el-card>
    </template>
    <template v-else-if="post">
      <el-card class="post-card">
        <div class="post-header">
          <div class="category-tag">
            <el-tag>{{ post.categoryName }}</el-tag>
          </div>
          <h1 class="post-title">{{ post.title }}</h1>
          <div class="post-meta">
            <div class="author-info" @click="goToUserProfile(post.userId)">
              <el-avatar :size="40" :src="normalizeAvatar(post.userAvatar)" />
              <div class="author-detail">
                <span class="author-name username-link">{{ post.nickname || post.username }}</span>
                <span class="post-time">{{ formatTime(post.createTime) }}</span>
              </div>
            </div>
            <div class="post-stats">
              <span><el-icon><View /></el-icon> {{ post.viewCount || 0 }}</span>
              <span><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
              <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
            </div>
          </div>
          <div class="author-actions" v-if="canInteractWithAuthor">
            <el-button size="small" :loading="followLoading" @click="handleFollow">
              {{ isFollowing ? '已关注' : '+ 关注' }}
            </el-button>
            <el-button size="small" type="primary" @click="goToMessage(post.userId)">发私信</el-button>
          </div>
        </div>

        <el-divider v-if="isOwner" />
        <div class="owner-actions" v-if="isOwner">
          <el-button type="danger" @click="handleDeletePost">
            <el-icon><Delete /></el-icon>
            删除帖子
          </el-button>
        </div>

        <el-divider />

        <div class="post-content">
          <p>{{ post.content }}</p>
        </div>

        <div v-if="images.length" class="post-images" :class="imageLayoutClass">
          <el-image
            v-for="(img, idx) in images"
            :key="`${img}-${idx}`"
            :src="img"
            fit="cover"
            class="post-image-item"
            :preview-src-list="images"
            :initial-index="idx"
            preview-teleported
          />
        </div>

        <el-divider />

        <div class="post-actions">
          <el-button
            :type="isLiked ? 'danger' : 'default'"
            @click="handleLike"
          >
            <el-icon><Star /></el-icon>
            {{ isLiked ? '取消点赞' : '点赞' }} ({{ post.likeCount || 0 }})
          </el-button>

          <el-button
            :type="isCollected ? 'warning' : 'default'"
            @click="handleCollect"
          >
            <el-icon><CollectionTag /></el-icon>
            {{ isCollected ? '取消收藏' : '收藏' }} ({{ post.collectCount || 0 }})
          </el-button>
        </div>
      </el-card>

      <DetailCommentSection
        target-type="post"
        :target-id="route.params.id"
        :focus-comment-id="route.query.commentId"
        variant="post"
        :show-sort="true"
        :external-total="Number(post?.commentCount) || 0"
        @update:total="onCommentTotalUpdate"
      />
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getPostDetail, likePost, unlikePost, collectPost, uncollectPost, deletePost, followUser, unfollowUser, checkFollowStatus } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Star, CollectionTag, Delete, ChatDotRound } from '@element-plus/icons-vue'
import { goToLogin } from '@/utils/auth'
import { normalizeAvatar } from '@/utils/avatar'
import { BACKEND_HOST_PREFIX } from '@/config/backend'
import DetailCommentSection from '@/components/comment/DetailCommentSection.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const post = ref(null)
const isLiked = ref(false)
const isCollected = ref(false)
const liking = ref(false)
const collecting = ref(false)
const isFollowing = ref(false)
const followLoading = ref(false)
const emitEngagementSync = (payload) => {
  window.dispatchEvent(new CustomEvent('engagement-updated', { detail: payload }))
}

const isOwner = computed(() => {
  return userStore.userInfo?.id === post.value?.userId
})
const canInteractWithAuthor = computed(() => {
  return userStore.isLoggedIn && post.value?.userId && userStore.userInfo?.id !== post.value.userId
})

const images = computed(() => {
  if (!post.value) return []
  if (post.value.images) {
    if (typeof post.value.images === 'string') {
      if (post.value.images.includes(',')) {
        return post.value.images.split(',')
          .map(item => item.trim().replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX))
          .filter(Boolean)
      }
      try {
        const parsed = JSON.parse(post.value.images)
        if (Array.isArray(parsed)) return parsed.map(item => String(item).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX))
        return [String(post.value.images).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)]
      } catch {
        return [String(post.value.images).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)]
      }
    }
    if (Array.isArray(post.value.images)) return post.value.images.map(item => String(item).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX))
  }
  return []
})
const imageLayoutClass = computed(() => {
  const len = images.value.length
  if (len <= 1) return 'single'
  if (len <= 3) return 'triple'
  return 'grid'
})
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getPostDetail(route.params.id)
    if (res.code === 200) {
      post.value = res.data.post || res.data
      isLiked.value = res.data.isLiked || false
      isCollected.value = res.data.isCollected || false
    } else {
      ElMessage.error(res.message || '该帖子不存在')
      router.push('/')
    }
  } catch (e) {
    console.error('获取帖子详情失败', e)
    ElMessage.error('获取帖子详情失败')
  } finally {
    loading.value = false
  }
}

const fetchFollowStatus = async () => {
  if (!canInteractWithAuthor.value) {
    isFollowing.value = false
    return
  }
  try {
    const res = await checkFollowStatus(post.value.userId)
    if (res.code === 200) {
      isFollowing.value = Boolean(res.data?.isFollowing)
    }
  } catch (e) {
    // ignore
  }
}

const onCommentTotalUpdate = (n) => {
  if (post.value) {
    post.value.commentCount = n
  }
}

const handleLike = async () => {
  if (liking.value) return
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  const prevLiked = Boolean(isLiked.value)
  const prevCount = Number(post.value?.likeCount || 0)
  isLiked.value = !prevLiked
  post.value.likeCount = Math.max(prevCount + (isLiked.value ? 1 : -1), 0)
  liking.value = true
  try {
    const res = isLiked.value ? await likePost(route.params.id) : await unlikePost(route.params.id)
    if (res.code === 200) {
      if (res.data) {
        if (typeof res.data.liked === 'boolean') {
          isLiked.value = res.data.liked
        }
        post.value.likeCount = Number(res.data.likeCount ?? post.value.likeCount ?? 0)
      }
      emitEngagementSync({ type: 'post', action: 'like', id: Number(route.params.id) })
      ElMessage.success(res.message)
    } else {
      isLiked.value = prevLiked
      post.value.likeCount = prevCount
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e) {
    isLiked.value = prevLiked
    post.value.likeCount = prevCount
    console.error('操作失败', e)
    ElMessage.error('操作失败，请重试')
  } finally {
    liking.value = false
  }
}

const handleCollect = async () => {
  if (collecting.value) return
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  const prevCollected = Boolean(isCollected.value)
  const prevCount = Number(post.value?.collectCount || 0)
  isCollected.value = !prevCollected
  post.value.collectCount = Math.max(prevCount + (isCollected.value ? 1 : -1), 0)
  collecting.value = true
  try {
    const res = isCollected.value ? await collectPost(route.params.id) : await uncollectPost(route.params.id)
    if (res.code === 200) {
      if (res.data) {
        if (typeof res.data.collected === 'boolean') {
          isCollected.value = res.data.collected
        }
        post.value.collectCount = Number(res.data.collectCount ?? post.value.collectCount ?? 0)
      }
      emitEngagementSync({ type: 'post', action: 'collect', id: Number(route.params.id) })
      ElMessage.success(res.message)
    } else {
      isCollected.value = prevCollected
      post.value.collectCount = prevCount
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e) {
    isCollected.value = prevCollected
    post.value.collectCount = prevCount
    console.error('操作失败', e)
    ElMessage.error('操作失败，请重试')
  } finally {
    collecting.value = false
  }
}

const handleDeletePost = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这个帖子吗？', '提示', { type: 'warning' })
    const res = await deletePost(route.params.id)
    if (res.code === 200) {
      emitEngagementSync({ type: 'post', action: 'delete', id: Number(route.params.id) })
      ElMessage.success('删除成功')
      router.push('/')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败', e)
    }
  }
}

const handleFollow = async () => {
  if (!canInteractWithAuthor.value) return
  followLoading.value = true
  try {
    const res = isFollowing.value ? await unfollowUser(post.value.userId) : await followUser(post.value.userId)
    if (res.code === 200) {
      isFollowing.value = !isFollowing.value
      ElMessage.success(isFollowing.value ? '关注成功' : '已取消关注')
    }
  } finally {
    followLoading.value = false
  }
}

const goToUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}
const goToMessage = (userId) => {
  router.push({ name: 'MessageDetail', params: { id: String(userId) } })
}

onMounted(async () => {
  await fetchDetail()
  await fetchFollowStatus()
})
</script>

<style lang="scss" scoped>
.post-detail-page {
  padding: 20px 0;
}

.post-card {
  border-radius: 16px;
  margin-bottom: 20px;
  padding: 4px 2px;
}

.post-header {
  .category-tag {
    margin-bottom: 12px;
  }

  .post-title {
    font-size: 28px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
    line-height: 1.4;
  }

  .post-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .author-info {
      display: flex;
      align-items: center;
      gap: 12px;
      cursor: pointer;

      .author-detail {
        display: flex;
        flex-direction: column;

        .author-name {
          font-weight: 600;
          color: #333;
        }

        .post-time {
          font-size: 12px;
          color: #999;
        }
      }
    }

    .post-stats {
      display: flex;
      gap: 16px;
      color: #999;
      font-size: 14px;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }

  .author-actions {
    margin-top: 12px;
    display: flex;
    gap: 10px;
  }
}

.owner-actions {
  display: flex;
  gap: 12px;
}

.post-content {
  margin-top: 8px;
  margin-bottom: 18px;
  p {
    color: #333;
    line-height: 1.8;
    font-size: 16px;
    white-space: pre-wrap;
    margin: 0;
  }
}

.post-images {
  margin: 8px auto 16px;
  width: 100%;
  display: grid;
  gap: 12px;

  .post-image-item {
    width: 100%;
    overflow: hidden;
    border-radius: 12px;
    box-shadow: 0 6px 18px rgba(15, 23, 42, 0.08);
    background: #f8fafc;
  }

  &.single {
    display: flex;
    justify-content: center;
    .post-image-item {
      width: min(90%, 800px);
      max-height: 520px;
      :deep(img) {
        object-fit: contain;
        background: #f8fafc;
      }
    }
  }

  &.triple {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    .post-image-item {
      aspect-ratio: 4 / 3;
    }
  }

  &.grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    .post-image-item {
      aspect-ratio: 4 / 3;
    }
  }
}

.post-actions {
  display: flex;
  gap: 12px;
  margin-top: 4px;
  margin-bottom: 6px;
}

@media (max-width: 768px) {
  .post-detail-page {
    padding: 10px 0;
  }

  .post-header {
    .post-title {
      font-size: 22px;
    }
    .post-meta {
      flex-direction: column;
      align-items: flex-start;
      gap: 10px;
    }
  }

  .post-actions {
    flex-wrap: wrap;
    .el-button {
      flex: 1;
      min-width: 140px;
    }
  }

  .post-images {
    gap: 8px;
    margin: 6px auto 12px;
    &.single {
      .post-image-item {
        width: 100%;
        max-height: 360px;
      }
    }
    &.triple {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
}
</style>