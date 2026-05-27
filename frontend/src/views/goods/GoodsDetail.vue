<template>
  <div class="goods-detail-page" v-loading="loading">
    <template v-if="goods">
      <el-row :gutter="24">
        <el-col :xs="24" :md="12">
          <div class="image-section">
            <el-image
              :src="currentImage"
              fit="contain"
              class="main-image"
              :preview-src-list="images"
            >
              <template #error>
                <div class="image-fallback">
                  <el-icon :size="80"><ShoppingBag /></el-icon>
                </div>
              </template>
            </el-image>

            <div class="image-list" v-if="images.length > 1">
              <div
                v-for="(img, index) in images"
                :key="index"
                class="image-thumb"
                :class="{ active: currentImage === img }"
                @click="currentImage = img"
              >
                <el-image :src="img" fit="cover" />
              </div>
            </div>
          </div>
        </el-col>

        <el-col :xs="24" :md="12">
          <div class="info-section">
            <h1 class="goods-title">{{ goods.title }}</h1>

            <div class="price-section">
              <span class="current-price">¥{{ goods.price }}</span>
              <span class="original-price" v-if="goods.originalPrice">
                原价 ¥{{ goods.originalPrice }}
              </span>
            </div>

            <div class="meta-section">
              <el-tag :type="conditionMeta.tagType">
                {{ conditionMeta.text }}
              </el-tag>
              <span class="category">{{ goods.categoryName }}</span>
            </div>

            <div class="stats-section">
              <span><el-icon><View /></el-icon> {{ goods.viewCount || 0 }} 浏览</span>
              <span><el-icon><Star /></el-icon> {{ goods.collectCount || 0 }} 收藏</span>
            </div>

            <div class="location-section" v-if="goods.location">
              <el-icon><Location /></el-icon>
              <span>交易地点：{{ goods.location }}</span>
            </div>

            <div class="owner-actions" v-if="isOwner">
              <el-button type="danger" @click="handleDeleteGoods">
                <el-icon><Delete /></el-icon>
                删除商品
              </el-button>
            </div>

            <div class="action-section">
              <el-button
                :type="isCollected ? 'warning' : 'primary'"
                size="large"
                @click="handleCollect"
              >
                <el-icon><Star /></el-icon>
                {{ isCollected ? '取消收藏' : '收藏商品' }}
              </el-button>

              <el-button
                type="success"
                size="large"
                @click="handleContact"
              >
                <el-icon><Phone /></el-icon>
                联系卖家
              </el-button>
            </div>

            <div class="seller-section">
              <div class="seller-info" @click="goToUserProfile(goods.userId)">
                <el-avatar :size="48" :src="normalizeAvatar(goods.userAvatar)" />
                <div class="seller-detail">
                  <span class="seller-name username-link">{{ goods.nickname || goods.username }}</span>
                  <span class="seller-time">发布于 {{ formatTime(goods.createTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <div class="description-section">
        <h3>商品描述</h3>
        <p>{{ goods.description || '暂无描述' }}</p>
      </div>

      <el-divider />

      <DetailCommentSection
        v-if="goods"
        target-type="goods"
        :target-id="route.params.id"
        :focus-comment-id="route.query.commentId"
        variant="goods"
        :show-sort="false"
        :external-total="0"
      />
    </template>

    <el-dialog v-model="showContact" title="联系方式" width="400px">
      <div class="contact-info">
        <p><strong>联系人：</strong>{{ goods?.nickname || goods?.username }}</p>
        <p><strong>联系方式：</strong>{{ goods?.contact || '暂无' }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getGoodsDetail, collectGoods, uncollectGoods, deleteGoods } from '@/api'
import { goToLogin } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Star, ShoppingBag, Location, Phone, Delete } from '@element-plus/icons-vue'
import { resolveGoodsCondition } from '@/utils/resolveGoodsCondition'
import { normalizeAvatar } from '@/utils/avatar'
import { BACKEND_HOST_PREFIX } from '@/config/backend'
import DetailCommentSection from '@/components/comment/DetailCommentSection.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const goods = ref(null)
const isCollected = ref(false)
const currentImage = ref('')
const showContact = ref(false)
const emitEngagementSync = (payload) => {
  window.dispatchEvent(new CustomEvent('engagement-updated', { detail: payload }))
}

const isOwner = computed(() => {
  return userStore.userInfo?.id === goods.value?.userId
})

const images = computed(() => {
  if (!goods.value) return []
  if (goods.value.images) {
    if (typeof goods.value.images === 'string') {
      if (goods.value.images.includes(',')) {
        return goods.value.images.split(',')
          .map(item => item.trim().replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX))
          .filter(Boolean)
      }
      try {
        const parsed = JSON.parse(goods.value.images)
        if (Array.isArray(parsed)) return parsed.map(item => String(item).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX))
        return [String(goods.value.images).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)]
      } catch {
        return [String(goods.value.images).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)]
      }
    }
    if (Array.isArray(goods.value.images)) return goods.value.images.map(item => String(item).replace('http://localhost:', BACKEND_HOST_PREFIX).replace('http://127.0.0.1:', BACKEND_HOST_PREFIX))
  }
  return []
})

const conditionMeta = computed(() => resolveGoodsCondition(goods.value?.itemCondition))

const handleContact = () => {
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  showContact.value = true
}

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
    const res = await getGoodsDetail(route.params.id)
    if (res.code === 200) {
      goods.value = res.data.goods || res.data
      isCollected.value = res.data.isCollected || false
      if (images.value.length > 0) {
        currentImage.value = images.value[0]
      }
    } else {
      ElMessage.error(res.message || '该商品不存在')
      router.push('/goods')
    }
  } catch (e) {
    console.error('获取商品详情失败', e)
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

const handleCollect = async () => {
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  const prevCollected = Boolean(isCollected.value)
  const prevCount = Number(goods.value?.collectCount || 0)
  isCollected.value = !prevCollected
  goods.value.collectCount = Math.max(prevCount + (isCollected.value ? 1 : -1), 0)
  try {
    const res = isCollected.value ? await collectGoods(route.params.id) : await uncollectGoods(route.params.id)
    if (res.code === 200) {
      if (typeof res.data?.collected === 'boolean') {
        isCollected.value = res.data.collected
      }
      if (res.data && res.data.collectCount !== undefined) {
        goods.value.collectCount = Number(res.data.collectCount || 0)
      }
      emitEngagementSync({ type: 'goods', action: 'collect', id: Number(route.params.id) })
      ElMessage.success(res.message)
    } else {
      isCollected.value = prevCollected
      goods.value.collectCount = prevCount
      ElMessage.error(res.message || '收藏失败')
    }
  } catch (e) {
    isCollected.value = prevCollected
    goods.value.collectCount = prevCount
    console.error('收藏失败', e)
    ElMessage.error('收藏失败')
  }
}

const handleDeleteGoods = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '提示', { type: 'warning' })
    const res = await deleteGoods(route.params.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      router.push('/goods')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败', e)
    }
  }
}

const goToUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.goods-detail-page {
  padding: 20px 0;
}

.image-section {
  .main-image {
    width: 100%;
    height: 400px;
    background: #f5f7fa;
    border-radius: 16px;
  }

  .image-list {
    display: flex;
    gap: 10px;
    margin-top: 16px;
    overflow-x: auto;

    .image-thumb {
      width: 80px;
      height: 80px;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      border: 2px solid transparent;
      transition: all 0.3s ease;

      &.active {
        border-color: #667eea;
      }

      &:hover {
        transform: scale(1.05);
      }
    }
  }
}

.info-section {
  .goods-title {
    font-size: 24px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
  }

  .price-section {
    margin-bottom: 16px;

    .current-price {
      font-size: 32px;
      font-weight: bold;
      color: #f5576c;
    }

    .original-price {
      font-size: 16px;
      color: #999;
      text-decoration: line-through;
      margin-left: 12px;
    }
  }

  .meta-section {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;

    .category {
      color: #666;
      font-size: 14px;
    }
  }

  .stats-section {
    display: flex;
    gap: 20px;
    color: #999;
    font-size: 14px;
    margin-bottom: 16px;

    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }

  .location-section {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #666;
    margin-bottom: 24px;
  }

  .owner-actions {
    margin-bottom: 16px;
  }

  .action-section {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
  }

  .seller-section {
    padding: 16px;
    background: #f5f7fa;
    border-radius: 12px;

    .seller-info {
      display: flex;
      align-items: center;
      gap: 12px;
      cursor: pointer;
    }

    .seller-detail {
      display: flex;
      flex-direction: column;

      .seller-name {
        font-weight: 600;
        color: #333;
      }

      .seller-time {
        font-size: 12px;
        color: #999;
      }
    }
    
    .username-link {
      cursor: pointer;
      
      &:hover {
        color: #667eea;
        text-decoration: underline;
      }
    }
  }
}

.description-section {
  h3 {
    font-size: 18px;
    margin-bottom: 16px;
    color: #333;
  }

  p {
    color: #666;
    line-height: 1.8;
    white-space: pre-wrap;
  }
}

.contact-info {
  p {
    margin: 12px 0;
    font-size: 15px;
  }
}
</style>