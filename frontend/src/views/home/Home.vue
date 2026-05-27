<template>
  <div class="home-page">
    <div class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索帖子..."
        size="large"
        clearable
        @keyup.enter="handleSearch"
        class="search-input"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </template>
      </el-input>
    </div>
    
    <div class="category-tabs">
      <el-radio-group v-model="currentCategory" @change="handleCategoryChange">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button 
          v-for="cat in categories" 
          :key="cat.id" 
          :label="cat.id"
        >
          {{ cat.name }}
        </el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="post-list" v-loading="loading">
      <AppEmpty v-if="!loading && posts.length === 0" description="暂无帖子" />
      
      <div class="post-grid">
        <el-card 
          v-for="post in posts" 
          :key="resolvePostId(post) || post.id || post.postId" 
          class="post-card"
          shadow="hover"
          @click="goToDetail(post)"
        >
          <div class="post-card-inner">
            <div class="post-image">
            <ListCoverImage :images="post.images" placeholder="/images/post-placeholder.svg" />
            </div>
          
            <div class="post-content">
              <div class="post-category">
                <el-tag size="small" type="info">{{ post.categoryName }}</el-tag>
              </div>

              <h3 class="post-title">{{ post.title }}</h3>

              <p class="post-desc text-ellipsis-2">{{ post.content }}</p>

              <div class="post-footer">
                <div class="post-author" @click.stop="goToUserProfile(post.userId)">
                  <el-avatar :size="24" :src="normalizeAvatar(post.userAvatar)" />
                  <span class="username-link">{{ post.nickname || post.username }}</span>
                </div>

                <div class="post-stats">
                  <span><el-icon><View /></el-icon> {{ post.viewCount || 0 }}</span>
                  <span><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
                  <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
                </div>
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
import { getPostList, getCategoryList } from '@/api'
import { ElMessage } from 'element-plus'
import ListCoverImage from '@/components/common/ListCoverImage.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import { normalizeAvatar } from '@/utils/avatar'

const router = useRouter()

const loading = ref(false)
const loadingMore = ref(false)
const posts = ref([])
const categories = ref([])
const currentCategory = ref(null)
const searchKeyword = ref('')
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const hasMore = ref(true)

const resolvePostId = (post) => {
  if (!post || typeof post !== 'object') return null
  const raw = post.id ?? post.postId ?? post.post_id ?? null
  if (raw === null || raw === undefined || raw === '') return null
  const normalized = Number(raw)
  if (Number.isFinite(normalized) && normalized > 0) return normalized
  return String(raw).trim() || null
}


const fetchCategories = async () => {
  console.log('开始获取分类数据')
  try {
    const res = await getCategoryList('post')
    console.log('获取分类数据成功:', res)
    if (res.code === 200) {
      categories.value = res.data
      console.log('分类数据:', categories.value)
    }
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const fetchPosts = async (isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
    page.value = 1
  }
  
  try {
    const res = await getPostList({
      categoryId: currentCategory.value,
      keyword: searchKeyword.value,
      page: page.value,
      pageSize: pageSize.value
    })
    
    if (res.code === 200) {
      const nextList = (res.data.list || []).map(item => ({
        ...item,
        id: resolvePostId(item)
      }))
      if (isLoadMore) {
        posts.value = [...posts.value, ...nextList]
      } else {
        posts.value = nextList
      }
      total.value = res.data.total
      hasMore.value = posts.value.length < total.value
    }
  } catch (e) {
    console.error('获取帖子失败', e)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleCategoryChange = () => {
  fetchPosts()
}

const handleSearch = () => {
  fetchPosts()
}

const loadMore = () => {
  page.value++
  fetchPosts(true)
}

const goToDetail = (post) => {
  const id = resolvePostId(post)
  if (!id) {
    ElMessage.error('帖子数据异常，无法打开详情')
    return
  }
  router.push({
    name: 'PostDetail',
    params: { id: String(id) }
  }).catch(() => {
    window.location.href = `/post/detail/${id}`
  })
}

const goToUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}

onMounted(() => {
  fetchCategories()
  fetchPosts()
})
</script>

<style lang="scss" scoped>
.home-page {
  padding: 20px 0;
}

.search-section {
  margin-bottom: 24px;
  
  .search-input {
    max-width: 600px;
    margin: 0 auto;
    display: block;
  }
}

.category-tabs {
  margin-bottom: 24px;
  display: flex;
  justify-content: center;
  
  :deep(.el-radio-button__inner) {
    border-radius: 20px !important;
    border: none;
    padding: 10px 24px;
    margin: 0 4px;
    background: #f5f7fa;
    color: #666;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(102, 126, 234, 0.1);
      color: #667eea;
    }
  }
  
  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  }
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.post-card {
  cursor: pointer;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
  }
  
  :deep(.el-card__body) {
    padding: 0;
  }
}

.post-card-inner {
  width: 100%;
  height: 100%;
}

.post-image {
  height: 180px;
  overflow: hidden;
  
  .el-image {
    width: 100%;
    height: 100%;
    transition: transform 0.3s ease;
  }
  
  &:hover .el-image {
    transform: scale(1.05);
  }
}

.post-content {
  padding: 16px;
}

.post-category {
  margin-bottom: 8px;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  line-height: 1.4;
  
  &:hover {
    color: #667eea;
  }
}

.post-desc {
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  margin-bottom: 12px;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.post-author {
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

.post-stats {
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

.load-more {
  text-align: center;
  padding: 30px 0;
}
</style>
