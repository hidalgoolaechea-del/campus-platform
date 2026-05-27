<template>
  <div class="user-profile-page">
    <el-card class="profile-card">
      <div class="profile-header">
        <el-avatar :size="120" :src="displayAvatar" />
        <div class="user-info">
          <h1 class="username">{{ userInfo?.nickname || userInfo?.username }}</h1>
          <p v-if="userInfo?.email" class="user-meta">{{ userInfo.email }}</p>
          <el-tag v-if="userInfo?.role === 'admin'" type="danger">管理员</el-tag>
          <div v-if="!isSelfProfile" class="action-buttons">
            <el-button type="primary" @click="handleFollow" :loading="loadingFollow">
              {{ isFollowing ? '已关注' : '关注' }}
            </el-button>
            <el-button @click="handleMessage">私信</el-button>
          </div>
        </div>
      </div>
    </el-card>
    
    <el-tabs v-model="activeTab" class="profile-tabs">
      <el-tab-pane label="帖子" name="posts">
        <div class="content-list" v-loading="loadingPosts">
          <el-empty v-if="!loadingPosts && userPosts.length === 0" description="暂无帖子" />
          <el-card 
            v-for="post in userPosts" 
            :key="post.id" 
            class="content-card"
            shadow="hover"
            @click="goToPostDetail(post.id)"
          >
            <h3 class="content-title">{{ post.title }}</h3>
            <p class="content-desc">{{ post.content?.substring(0, 100) }}...</p>
            <div class="content-footer">
              <span>{{ post.viewCount || 0 }}浏览</span>
              <span>{{ post.likeCount || 0 }}点赞</span>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="商品" name="goods">
        <div class="content-list" v-loading="loadingGoods">
          <el-empty v-if="!loadingGoods && userGoods.length === 0" description="暂无商品" />
          <el-card 
            v-for="item in userGoods" 
            :key="item.id" 
            class="content-card"
            shadow="hover"
            @click="goToGoodsDetail(item.id)"
          >
            <h3 class="content-title">{{ item.title }}</h3>
            <p class="price">¥{{ item.price }}</p>
            <div class="content-footer">
              <span>{{ item.viewCount || 0 }}浏览</span>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="资料" name="materials">
        <div class="content-list" v-loading="loadingMaterials">
          <el-empty v-if="!loadingMaterials && userMaterials.length === 0" description="暂无资料" />
          <el-card 
            v-for="material in userMaterials" 
            :key="material.id" 
            class="content-card"
            shadow="hover"
            @click="goToMaterialDetail(material.id)"
          >
            <h3 class="content-title">{{ material.title }}</h3>
            <p class="content-desc">{{ material.description?.substring(0, 100) }}...</p>
            <div class="content-footer">
              <span>{{ material.viewCount || 0 }}浏览</span>
              <span>{{ material.downloadCount || 0 }}下载</span>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserDetail, getUserPosts, getUserGoods, getUserMaterials, followUser, unfollowUser, checkFollowStatus } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { normalizeAvatar } from '@/utils/avatar'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('posts')
const userInfo = ref({})
const userPosts = ref([])
const userGoods = ref([])
const userMaterials = ref([])
const loadingPosts = ref(false)
const loadingGoods = ref(false)
const loadingMaterials = ref(false)
const isFollowing = ref(false)
const loadingFollow = ref(false)
const currentUserId = computed(() => {
  const storeId = userStore.userInfo?.id
  const localId = localStorage.getItem('userId')
  return storeId != null ? String(storeId) : (localId ? String(localId) : '')
})
const targetUserId = computed(() => String(route.params.id || ''))
const isSelfProfile = computed(() => {
  // 缺少有效目标用户时默认按本人处理，避免显示无意义操作按钮
  if (!targetUserId.value || targetUserId.value === 'undefined' || targetUserId.value === 'null') {
    return true
  }
  return Boolean(currentUserId.value) && currentUserId.value === targetUserId.value
})
const displayAvatar = computed(() => normalizeAvatar(userInfo.value?.avatar || userInfo.value?.userAvatar))

const fetchUserInfo = async () => {
  const fallbackToCurrentUser = () => {
    if (isSelfProfile.value && userStore.userInfo) {
      userInfo.value = { ...userStore.userInfo }
    }
  }
  try {
    if (!targetUserId.value || targetUserId.value === 'undefined' || targetUserId.value === 'null') {
      fallbackToCurrentUser()
      return
    }
    const res = await getUserDetail(route.params.id)
    if (res.code === 200 && res.data) {
      userInfo.value = res.data
      // 仅查看他人主页时才需要检查关注状态
      if (!isSelfProfile.value) {
        await checkFollowStatusFunc()
      } else {
        isFollowing.value = false
      }
    } else {
      fallbackToCurrentUser()
    }
  } catch (e) {
    fallbackToCurrentUser()
  }
}

const checkFollowStatusFunc = async () => {
  try {
    const res = await checkFollowStatus(route.params.id)
    if (res.code === 200) {
      isFollowing.value = res.data
    }
  } catch (e) {
    console.error('检查关注状态失败', e)
  }
}

const handleFollow = async () => {
  loadingFollow.value = true
  try {
    let res
    if (isFollowing.value) {
      res = await unfollowUser(route.params.id)
    } else {
      res = await followUser(route.params.id)
    }
    if (res.code === 200) {
      isFollowing.value = !isFollowing.value
      ElMessage.success(isFollowing.value ? '关注成功' : '取消关注成功')
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e) {
    console.error('关注操作失败', e)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loadingFollow.value = false
  }
}

const handleMessage = () => {
  // 跳转到私信页面
  router.push(`/message/${route.params.id}`)
}

const fetchUserPosts = async () => {
  loadingPosts.value = true
  try {
    const res = await getUserPosts(route.params.id)
    if (res.code === 200) {
      userPosts.value = res.data || []
    }
  } catch (e) {
    console.error('获取用户帖子失败', e)
  } finally {
    loadingPosts.value = false
  }
}

const fetchUserGoods = async () => {
  loadingGoods.value = true
  try {
    const res = await getUserGoods(route.params.id)
    if (res.code === 200) {
      userGoods.value = res.data || []
    }
  } catch (e) {
    console.error('获取用户商品失败', e)
  } finally {
    loadingGoods.value = false
  }
}

const fetchUserMaterials = async () => {
  loadingMaterials.value = true
  try {
    const res = await getUserMaterials(route.params.id)
    if (res.code === 200) {
      userMaterials.value = res.data || []
    }
  } catch (e) {
    console.error('获取用户资料失败', e)
  } finally {
    loadingMaterials.value = false
  }
}

const goToPostDetail = (id) => {
  router.push(`/post/detail/${id}`)
}

const goToGoodsDetail = (id) => {
  router.push(`/goods/detail/${id}`)
}

const goToMaterialDetail = (id) => {
  router.push(`/material/detail/${id}`)
}

onMounted(() => {
  if (!userStore.userInfo?.id) {
    userStore.fetchUserInfo().catch(() => {})
  }
  fetchUserInfo()
  fetchUserPosts()
  fetchUserGoods()
  fetchUserMaterials()
})

watch(
  () => route.params.id,
  () => {
    fetchUserInfo()
    fetchUserPosts()
    fetchUserGoods()
    fetchUserMaterials()
  }
)
</script>

<style lang="scss" scoped>
.user-profile-page {
  padding: 20px 0;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-card {
  margin-bottom: 24px;
  border-radius: 16px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px;
}

.user-info {
  .username {
    font-size: 28px;
    font-weight: 700;
    margin: 0 0 12px 0;
    color: #333;
  }
  
  .user-meta {
    color: #666;
    font-size: 14px;
    margin-bottom: 12px;
  }

  .action-buttons {
    margin-top: 16px;
    display: flex;
    gap: 12px;
  }

}

.profile-tabs {
  :deep(.el-tabs__content) {
    padding-top: 24px;
  }
}

.content-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.content-card {
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.content-title {
  font-size: 16px;
  margin-bottom: 8px;
  color: #333;
}

.content-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.content-footer {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.price {
  color: #ff6b6b;
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
}
</style>
