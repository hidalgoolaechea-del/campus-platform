<template>
  <div class="publish-page">
    <el-card class="publish-card">
      <template #header>
        <div class="card-header">
          <h2>发布内容</h2>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="发布帖子" name="post">
          <el-form :model="postForm" :rules="postRules" ref="postFormRef" label-width="80px">
            <el-form-item label="标题" prop="title">
              <el-input v-model="postForm.title" placeholder="请输入帖子标题" maxlength="100" show-word-limit />
            </el-form-item>

            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="postForm.categoryId" placeholder="请选择分类">
                <el-option
                  v-for="cat in postCategories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="内容" prop="content">
              <el-input
                v-model="postForm.content"
                type="textarea"
                :rows="6"
                placeholder="请输入帖子内容..."
                maxlength="2000"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="图片">
              <div class="upload-container">
                <el-upload
                  action="#"
                  :auto-upload="false"
                  :on-change="handlePostFileChange"
                  :on-remove="handlePostFileRemove"
                  :file-list="postFileList"
                  list-type="picture-card"
                  :limit="9"
                  accept="image/*"
                >
                  <el-icon><Plus /></el-icon>
                </el-upload>
                <div class="upload-tip">最多上传9张图片，支持JPG、PNG、GIF、WebP格式，单张不超过10MB</div>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="submitPost" :loading="submitting">
                发布帖子
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="发布商品" name="goods">
          <el-form :model="goodsForm" :rules="goodsRules" ref="goodsFormRef" label-width="80px">
            <el-form-item label="标题" prop="title">
              <el-input v-model="goodsForm.title" placeholder="请输入商品标题" maxlength="100" show-word-limit />
            </el-form-item>

            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="goodsForm.categoryId" placeholder="请选择分类">
                <el-option
                  v-for="cat in goodsCategories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="价格" prop="price">
              <el-input-number v-model="goodsForm.price" :min="0" :precision="2" />
            </el-form-item>

            <el-form-item label="原价">
              <el-input-number v-model="goodsForm.originalPrice" :min="0" :precision="2" />
            </el-form-item>

            <el-form-item label="成色" prop="itemCondition">
              <el-select v-model="goodsForm.itemCondition" placeholder="请选择成色">
                <el-option label="全新" value="new" />
                <el-option label="几乎全新" value="almost_new" />
                <el-option label="良好" value="good" />
                <el-option label="一般" value="fair" />
              </el-select>
            </el-form-item>

            <el-form-item label="描述" prop="description">
              <el-input
                v-model="goodsForm.description"
                type="textarea"
                :rows="4"
                placeholder="请描述商品详情..."
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="交易地点">
              <el-input v-model="goodsForm.location" placeholder="请输入交易地点" />
            </el-form-item>

            <el-form-item label="联系方式">
              <el-input v-model="goodsForm.contact" placeholder="请输入联系方式" />
            </el-form-item>

            <el-form-item label="图片">
              <div class="upload-container">
                <el-upload
                  action="#"
                  :auto-upload="false"
                  :on-change="handleGoodsFileChange"
                  :on-remove="handleGoodsFileRemove"
                  :file-list="goodsFileList"
                  list-type="picture-card"
                  :limit="9"
                  accept="image/*"
                >
                  <el-icon><Plus /></el-icon>
                </el-upload>
                <div class="upload-tip">最多上传9张图片，支持JPG、PNG、GIF、WebP格式，单张不超过10MB</div>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="submitGoods" :loading="submitting">
                发布商品
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="发布学习资料" name="material">
          <el-form class="material-form" :model="materialForm" :rules="materialRules" ref="materialFormRef" label-width="80px">
            <el-form-item label="标题" prop="title">
              <el-input v-model="materialForm.title" placeholder="请输入资料标题" maxlength="100" show-word-limit />
            </el-form-item>

            <el-form-item label="描述" prop="description">
              <el-input
                v-model="materialForm.description"
                type="textarea"
                :rows="4"
                placeholder="请描述资料内容..."
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="文件">
              <div class="upload-container">
                <el-upload
                  action="#"
                  :auto-upload="false"
                  :on-change="handleMaterialFileChange"
                  :on-remove="handleMaterialFileRemove"
                  :file-list="materialFileList"
                  :limit="1"
                  accept=".pdf,.doc,.docx,.ppt,.pptx"
                >
                  <el-button type="primary">
                    <el-icon><Plus /></el-icon>
                    选择文件
                  </el-button>
                </el-upload>
                <div class="upload-tip">支持PDF、Word、PowerPoint格式，文件大小不超过50MB</div>
              </div>
            </el-form-item>

            <el-form-item label="封面图">
              <div class="upload-container">
                <el-upload
                  action="#"
                  :auto-upload="false"
                  :on-change="handleMaterialCoverChange"
                  :on-remove="handleMaterialCoverRemove"
                  :file-list="materialCoverFileList"
                  :limit="1"
                  list-type="picture-card"
                  accept="image/*"
                >
                  <div class="cover-upload-trigger">
                    <el-icon><Plus /></el-icon>
                    <span>上传图片</span>
                  </div>
                </el-upload>
                <div class="upload-tip">可选，支持JPG、PNG、GIF、WebP，单张不超过10MB；不上传时使用默认封面</div>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="submitMaterial" :loading="submitting">
                发布资料
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoryList, createPost, createGoods, uploadFiles, uploadFile, uploadMaterialFile, createMaterial } from '@/api'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()

const activeTab = ref('post')
const submitting = ref(false)
const postFormRef = ref(null)
const goodsFormRef = ref(null)
const materialFormRef = ref(null)

const postCategories = ref([])
const goodsCategories = ref([])

const postForm = reactive({
  title: '',
  categoryId: null,
  content: '',
  images: ''
})

const goodsForm = reactive({
  title: '',
  categoryId: null,
  price: 0,
  originalPrice: null,
  itemCondition: 'almost_new',
  description: '',
  location: '',
  contact: '',
  images: ''
})

const materialForm = reactive({
  title: '',
  description: '',
  filename: '',
  fileUrl: '',
  fileType: '',
  fileSize: 0,
  coverImage: ''
})

const postFileList = ref([])
const goodsFileList = ref([])
const materialFileList = ref([])
const materialCoverFileList = ref([])

const postRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const goodsRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  itemCondition: [{ required: true, message: '请选择成色', trigger: 'change' }]
}

const materialRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }]
}

const handlePostFileChange = (file, fileList) => {
  postFileList.value = fileList
}

const handlePostFileRemove = (file, fileList) => {
  postFileList.value = fileList
}

const handleGoodsFileChange = (file, fileList) => {
  goodsFileList.value = fileList
}

const handleGoodsFileRemove = (file, fileList) => {
  goodsFileList.value = fileList
}

const handleMaterialFileChange = (file, fileList) => {
  materialFileList.value = fileList
}

const handleMaterialFileRemove = (file, fileList) => {
  materialFileList.value = fileList
  // 清空文件信息
  materialForm.filename = ''
  materialForm.fileUrl = ''
  materialForm.fileType = ''
  materialForm.fileSize = 0
}

const handleMaterialCoverChange = (file, fileList) => {
  materialCoverFileList.value = fileList
}

const handleMaterialCoverRemove = (file, fileList) => {
  materialCoverFileList.value = fileList
  materialForm.coverImage = ''
}

const uploadImages = async (fileList) => {
  if (!fileList || fileList.length === 0) {
    return ''
  }

  const files = fileList
    .filter(item => item.raw)
    .map(item => item.raw)

  if (files.length === 0) {
    return ''
  }

  try {
    const res = await uploadFiles(files)

    if (res.code === 200) {
      const urls = res.data.map(item => item.url)
      return urls.join(',')
    } else {
      throw new Error(res.message || '图片上传失败')
    }
  } catch (e) {
    console.error('图片上传错误:', e)
    throw new Error(e.message || '图片上传失败')
  }
}

const fetchCategories = async () => {
  try {
    const [postRes, goodsRes] = await Promise.all([
      getCategoryList('post'),
      getCategoryList('goods')
    ])

    if (postRes.code === 200) {
      postCategories.value = postRes.data
    }
    if (goodsRes.code === 200) {
      goodsCategories.value = goodsRes.data
    }
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const submitPost = async () => {
  const valid = await postFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let imagesUrl = ''
    if (postFileList.value.length > 0) {
      ElMessage.info('正在上传图片...')
      imagesUrl = await uploadImages(postFileList.value)
    }
    postForm.images = imagesUrl

    const res = await createPost(postForm)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      router.push('/')
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
    console.error('发布失败', e)
  } finally {
    submitting.value = false
  }
}

const submitGoods = async () => {
  const valid = await goodsFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let imagesUrl = ''
    if (goodsFileList.value.length > 0) {
      ElMessage.info('正在上传图片...')
      imagesUrl = await uploadImages(goodsFileList.value)
    }
    goodsForm.images = imagesUrl

    const res = await createGoods(goodsForm)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      router.push('/goods')
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
    console.error('发布失败', e)
  } finally {
    submitting.value = false
  }
}

const submitMaterial = async () => {
  const valid = await materialFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (materialFileList.value.length === 0) {
      ElMessage.error('请选择文件')
      return
    }

    const file = materialFileList.value[0].raw
    if (!file) {
      ElMessage.error('文件格式错误')
      return
    }

    ElMessage.info('正在上传文件...')
    const uploadRes = await uploadMaterialFile(file)
    
    if (uploadRes.code !== 200) {
      ElMessage.error(uploadRes.message || '文件上传失败')
      return
    }

    const fileInfo = uploadRes.data
    materialForm.filename = fileInfo.filename
    materialForm.fileUrl = fileInfo.fileUrl
    materialForm.fileType = fileInfo.fileType
    materialForm.fileSize = fileInfo.fileSize

    // 可选：上传封面图
    if (materialCoverFileList.value.length > 0 && materialCoverFileList.value[0]?.raw) {
      ElMessage.info('正在上传封面图...')
      const coverFile = materialCoverFileList.value[0].raw
      const coverRes = await uploadFile(coverFile)
      if (coverRes.code !== 200 || !coverRes.data?.url) {
        ElMessage.error(coverRes.message || '封面图上传失败')
        return
      }
      materialForm.coverImage = coverRes.data.url
    } else {
      materialForm.coverImage = ''
    }

    const res = await createMaterial(materialForm)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      router.push('/material')
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
    console.error('发布失败', e)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.publish-page {
  padding: 20px 0;
}

.publish-card {
  border-radius: 16px;

  .card-header {
    h2 {
      font-size: 20px;
      font-weight: 600;
      color: #333;
    }
  }
}

.upload-container {
  width: 100%;
  .upload-tip {
    font-size: 12px;
    color: #999;
    margin-top: 8px;
    line-height: 1.5;
  }
}

.cover-upload-trigger {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #667085;
  font-size: 12px;
}

:deep(.el-tabs__item) {
  font-size: 16px;

  &.is-active {
    color: #667eea;
  }
}

:deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.material-form {
  :deep(.el-form-item__content) {
    align-items: flex-start;
  }
}
</style>