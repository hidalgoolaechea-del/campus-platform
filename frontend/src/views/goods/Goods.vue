<template>
  <div class="goods-page">
    <div class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索商品..."
        size="large"
        clearable
        @keyup.enter="handleSearch"
        class="search-input"
      >
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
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
    
    <div class="goods-list" v-loading="loading">
      <AppEmpty v-if="!loading && goods.length === 0" description="暂无商品" />
      
      <div class="goods-grid">
        <div
          v-for="item in goods"
          :key="resolveGoodsId(item) || item.id || item.goodsId"
          class="goods-card-wrap"
          @click="goToDetail(item)"
        >
          <el-card
            class="goods-card"
            shadow="hover"
          >
            <div class="goods-card-inner">
            <div class="goods-image">
              <ListCoverImage :images="item.images" placeholder="/images/post-placeholder.svg" />
            </div>
          
            <div class="goods-content">
              <h3 class="goods-title">{{ item.title }}</h3>
            
              <div class="goods-price">
                <span class="price-number">¥{{ item.price }}</span>
              </div>
            
              <div class="goods-footer">
                <div class="goods-condition">
                  <el-tag size="small" :type="resolveGoodsCondition(item.itemCondition).tagType">
                    {{ resolveGoodsCondition(item.itemCondition).text }}
                  </el-tag>
                </div>
                <div class="goods-stats">
                  <span>{{ item.viewCount || 0 }}浏览</span>
                </div>
              </div>
            </div>
            </div>
          </el-card>
        </div>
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
import { getGoodsList, getCategoryList } from '@/api'
import { ElMessage } from 'element-plus'
import ListCoverImage from '@/components/common/ListCoverImage.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import { resolveGoodsCondition } from '@/utils/resolveGoodsCondition'

const router = useRouter()

const loading = ref(false)
const loadingMore = ref(false)
const goods = ref([])
const categories = ref([])
const currentCategory = ref(null)
const searchKeyword = ref('')
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const hasMore = ref(true)

const resolveGoodsId = (item) => {
  if (!item || typeof item !== 'object') return null
  const raw = item.id ?? item.goodsId ?? item.goods_id ?? null
  if (raw === null || raw === undefined || raw === '') return null
  const normalized = Number(raw)
  if (Number.isFinite(normalized) && normalized > 0) return normalized
  return String(raw).trim() || null
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryList('goods')
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const fetchGoods = async (isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
    page.value = 1
  }
  
  try {
    const res = await getGoodsList({
      categoryId: currentCategory.value,
      keyword: searchKeyword.value,
      page: page.value,
      pageSize: pageSize.value
    })
    
    if (res.code === 200) {
      const nextList = (res.data.list || []).map(item => ({
        ...item,
        id: resolveGoodsId(item)
      }))
      if (isLoadMore) {
        goods.value = [...goods.value, ...nextList]
      } else {
        goods.value = nextList
      }
      total.value = res.data.total
      hasMore.value = goods.value.length < total.value
    }
  } catch (e) {
    console.error('获取商品失败', e)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleCategoryChange = () => {
  fetchGoods()
}

const handleSearch = () => {
  fetchGoods()
}

const loadMore = () => {
  page.value++
  fetchGoods(true)
}

const goToDetail = (item) => {
  const id = resolveGoodsId(item)
  if (!id) {
    ElMessage.error('商品数据异常，无法打开详情')
    return
  }
  router.push({
    name: 'GoodsDetail',
    params: { id: String(id) }
  }).catch(() => {
    window.location.href = `/goods/detail/${id}`
  })
}

onMounted(() => {
  fetchCategories()
  fetchGoods()
})
</script>

<style lang="scss" scoped>
.goods-page {
  padding: 20px 0;
  max-width: 1200px;
  margin: 0 auto;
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

.goods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.goods-card {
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

.goods-card-wrap {
  width: 100%;
  height: 100%;
}

.goods-card-inner {
  width: 100%;
  height: 100%;
}

.goods-image {
  height: 200px;
  overflow: hidden;
  background: #f5f7fa;
  
  .el-image {
    width: 100%;
    height: 100%;
    transition: transform 0.3s ease;
  }
  
  &:hover .el-image {
    transform: scale(1.05);
  }
}

.goods-content {
  padding: 16px;
}

.goods-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  line-height: 1.4;
  height: 42px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.goods-price {
  margin-bottom: 12px;
  
  .price-number {
    font-size: 24px;
    color: #ff6b6b;
    font-weight: 700;
  }
}

.goods-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.goods-stats {
  font-size: 12px;
  color: #999;
}

.load-more {
  text-align: center;
  padding: 30px 0;
}
</style>
