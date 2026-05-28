<template>
  <div class="profile-page">
    <el-row :gutter="24">
      <el-col :xs="24" :md="8">
        <el-card class="profile-card">
          <div class="avatar-section">
            <div class="avatar-wrapper" @click="showAvatarDialog">
              <el-avatar :size="100" :src="normalizeAvatar(userInfo?.avatar)" />
              <div class="avatar-overlay">
                <el-icon><Camera /></el-icon>
              </div>
            </div>
            <h3>{{ userInfo?.nickname }}</h3>
            <p>{{ userInfo?.phone || '未设置手机' }}</p>
            <el-tag v-if="userInfo?.role === 'admin'" type="danger">管理员</el-tag>
            <div class="follow-stats">
              <div class="stat-item clickable" @click="showFollowing">
                <span class="stat-number">{{ followingCount }}</span>
                <span class="stat-label">关注</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item clickable" @click="showFollowers">
                <span class="stat-number">{{ followersCount }}</span>
                <span class="stat-label">粉丝</span>
              </div>
            </div>
          </div>

          <div class="info-section">
            <p><el-icon><Message /></el-icon> {{ userInfo?.email || '未设置邮箱' }}</p>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="16">
        <el-card class="content-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="个人信息" name="info">
              <el-form
                ref="infoFormRef"
                :model="infoForm"
                :rules="infoRules"
                label-width="80px"
                class="info-form"
              >
                <el-form-item label="昵称" prop="nickname">
                  <el-input
                    v-model="infoForm.nickname"
                    placeholder="请输入昵称"
                    maxlength="20"
                    show-word-limit
                  />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input
                    v-model="infoForm.email"
                    placeholder="请输入邮箱"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="updateInfo" :loading="updating">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="100px"
                class="password-form"
              >
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    show-password
                    placeholder="请输入原密码"
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    show-password
                    placeholder="请输入新密码（6-20位）"
                  />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    show-password
                    placeholder="请再次输入新密码"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="updatePassword" :loading="updating">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="我的帖子" name="posts">
              <div class="tab-toolbar">
                <el-input v-model="postKeyword" clearable placeholder="搜索我发布的帖子（标题/内容）" />
              </div>
              <div class="my-list" v-loading="loadingPosts">
                <el-empty v-if="filteredMyPosts.length === 0" description="暂无帖子" />
                <div v-for="post in filteredMyPosts" :key="post.id" class="list-item" @click="$router.push(`/post/detail/${post.id}`)">
                  <div class="item-info">
                    <h4>{{ post.title }}</h4>
                    <p>{{ post.content?.substring(0, 50) }}...</p>
                  </div>
                  <div class="item-stats">
                    <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                    <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的商品" name="goods">
              <div class="my-list" v-loading="loadingGoods">
                <el-empty v-if="myGoods.length === 0" description="暂无商品" />
                <div v-for="goods in myGoods" :key="goods.id" class="list-item" @click="$router.push(`/goods/detail/${goods.id}`)">
                  <div class="item-info">
                    <h4>{{ goods.title }}</h4>
                    <p class="price">¥{{ goods.price }}</p>
                  </div>
                  <div class="item-stats">
                    <el-tag :type="goods.status === 1 ? 'success' : 'info'">
                      {{ goods.status === 1 ? '在售' : '已下架' }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的点赞" name="likes">
              <div class="tab-toolbar">
                <el-input v-model="likesKeyword" clearable placeholder="搜索我的点赞（标题/内容）" />
              </div>
              <div class="sub-category-tabs">
                <button
                  v-for="tab in subCategoryTabs"
                  :key="`likes-${tab.value}`"
                  type="button"
                  class="sub-tab-btn"
                  :class="{ active: likesCategory === tab.value }"
                  @click="likesCategory = tab.value"
                >
                  {{ tab.label }}
                  <span class="count">{{ likesCounts[tab.value] || 0 }}</span>
                </button>
              </div>
              <transition name="fade-slide" mode="out-in">
                <div :key="`likes-${likesCategory}`" class="my-list" v-loading="loadingLikes">
                  <el-empty
                    v-if="filteredMyLikes.length === 0"
                    :description="`暂无${subCategoryLabelMap[likesCategory]}点赞记录`"
                  />
                  <div v-for="item in filteredMyLikes" :key="`${item.type || 'post'}-${item.id}`" class="list-item" @click="goToDetail(item)">
                    <div class="item-info">
                      <h4>{{ item.title }}</h4>
                      <p>{{ (item.content || item.description || '').substring(0, 50) }}...</p>
                    </div>
                    <div class="item-stats">
                      <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                      <span><el-icon><Star /></el-icon> {{ item.likeCount || 0 }}</span>
                    </div>
                  </div>
                </div>
              </transition>
            </el-tab-pane>

            <el-tab-pane label="我的收藏" name="collects">
              <div class="tab-toolbar">
                <el-input v-model="collectsKeyword" clearable placeholder="搜索我的收藏（标题/内容）" />
              </div>
              <div class="sub-category-tabs">
                <button
                  v-for="tab in subCategoryTabs"
                  :key="`collects-${tab.value}`"
                  type="button"
                  class="sub-tab-btn"
                  :class="{ active: collectsCategory === tab.value }"
                  @click="collectsCategory = tab.value"
                >
                  {{ tab.label }}
                  <span class="count">{{ collectsCounts[tab.value] || 0 }}</span>
                </button>
              </div>
              <transition name="fade-slide" mode="out-in">
                <div :key="`collects-${collectsCategory}`" class="my-list" v-loading="loadingCollects">
                  <el-empty
                    v-if="filteredMyCollects.length === 0"
                    :description="`暂无${subCategoryLabelMap[collectsCategory]}收藏记录`"
                  />
                  <div v-for="item in filteredMyCollects" :key="`${item.type || 'post'}-${item.id}`" class="list-item" @click="goToDetail(item)">
                    <div class="item-info">
                      <h4>{{ item.title }}</h4>
                      <p>{{ (item.content || item.description || '').substring(0, 50) }}...</p>
                    </div>
                    <div class="item-stats">
                      <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                      <span><el-icon><Star /></el-icon> {{ item.likeCount || 0 }}</span>
                      <span>收藏 {{ item.collectCount || 0 }}</span>
                    </div>
                  </div>
                </div>
              </transition>
            </el-tab-pane>


            <el-tab-pane label="我的学习资料" name="materials">
              <div class="my-list" v-loading="loadingMaterials">
                <el-empty v-if="myMaterials.length === 0" description="暂无学习资料" />
                <div v-for="material in myMaterials" :key="material.id" class="list-item" @click="$router.push(`/material/detail/${material.id}`)">
                  <div class="item-info">
                    <h4>{{ material.title }}</h4>
                    <p>{{ material.description?.substring(0, 50) }}...</p>
                  </div>
                  <div class="item-stats">
                    <span class="file-info">{{ material.fileType?.toUpperCase() || 'FILE' }}</span>
                    <span><el-icon><Download /></el-icon> {{ material.downloadCount || 0 }}</span>
                    <span><el-icon><Star /></el-icon> {{ material.likeCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的评论" name="comments">
              <div class="tab-toolbar">
                <el-input v-model="commentsKeyword" clearable placeholder="搜索我的评论内容" />
              </div>
              <div class="my-list" v-loading="loadingComments">
                <el-empty v-if="filteredMyComments.length === 0" description="暂无评论记录" />
                <div v-for="comment in filteredMyComments" :key="comment.id" class="list-item comment-item" @click="goToCommentTarget(comment)">
                  <div class="user-avatar">
                    <el-avatar :size="44" :src="normalizeAvatar(comment.userAvatar || comment.user_avatar || comment.avatar)" />
                  </div>
                  <div class="item-info">
                    <h4>{{ commentTargetLabel(comment) }}</h4>
                    <p>{{ comment.content }}</p>
                  </div>
                  <div class="item-stats comment-actions">
                    <span>{{ formatTime(comment.createTime) }}</span>
                    <el-button type="danger" size="small" text @click.stop="handleDeleteMyComment(comment)">
                      删除
                    </el-button>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showFollowDialog" :title="followDialogTitle" width="500px">
      <div class="follow-dialog-content">
        <el-empty v-if="followDialogList.length === 0" :description="followDialogType === 'following' ? '暂无关注' : '暂无粉丝'" />
        <div
          v-for="(row, index) in followDialogList"
          :key="followPeerId(row) ?? index"
          class="list-item user-item"
          @click="$router.push(`/user/${followPeerId(row)}`)"
        >
          <div class="user-avatar">
            <el-avatar :size="50" :src="normalizeAvatar(row.userAvatar || row.avatar)" />
          </div>
          <div class="user-info">
            <h4>{{ row.nickname || row.username || '用户' }}</h4>
            <p>@{{ row.username || '—' }}</p>
          </div>
          <div class="user-actions">
            <el-button
              v-if="followDialogType === 'following'"
              size="small"
              @click.stop="handleUnfollow(unfollowTargetId(row))"
            >
              取消关注
            </el-button>
            <el-button
              size="small"
              type="primary"
              @click.stop="openPrivateChat(followPeerId(row))"
            >
              发私信
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="avatarDialogVisible" title="更换头像" width="400px" @close="handleAvatarDialogClose">
      <div class="avatar-upload-container">
        <div class="avatar-preview" v-if="avatarPreview">
          <el-avatar :size="120" :src="avatarPreview" />
        </div>
        <div class="avatar-placeholder" v-else>
          <el-avatar :size="120" :src="normalizeAvatar(userInfo?.avatar)" />
        </div>
        <div class="upload-tip">支持 JPG、PNG、GIF、WebP 格式，大小不超过 10MB</div>
        <el-upload
          ref="avatarUploadRef"
          class="avatar-uploader"
          :auto-upload="false"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload"
          :on-change="handleAvatarChange"
          accept="image/jpeg,image/png,image/gif,image/webp"
        >
          <el-button type="primary" size="large">
            <el-icon><Upload /></el-icon>
            选择图片
          </el-button>
        </el-upload>
      </div>
      <template #footer>
        <el-button @click="avatarDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAvatarUpload" :loading="uploadingAvatar" :disabled="!selectedAvatarFile">
          上传新头像
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { updateUserInfo, updatePassword as updatePasswordApi, getMyPosts, getMyGoods, getMyLikes, getMyGoodsLikes, getMyMaterialLikes, getMyCollects, getMyGoodsCollects, getMyMaterialCollects, getFollowing, getFollowers, followUser, unfollowUser, getMyMaterials, getMyComments, deleteComment, uploadFile } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Star, Download, Camera, Upload, Message } from '@element-plus/icons-vue'
import { normalizeAvatar } from '@/utils/avatar'

const router = useRouter()
const userStore = useUserStore()

const userInfo = ref(userStore.userInfo)
const activeTab = ref('info')
const loadingPosts = ref(false)
const loadingGoods = ref(false)
const loadingLikes = ref(false)
const loadingCollects = ref(false)
const loadingFollowing = ref(false)
const loadingFollowers = ref(false)
const loadingMaterials = ref(false)
const loadingComments = ref(false)
const updating = ref(false)
const followingCount = ref(0)
const followersCount = ref(0)
const myPosts = ref([])
const myGoods = ref([])
const myLikes = ref([])
const myCollects = ref([])
const myMaterials = ref([])
const myComments = ref([])
const myFollowing = ref([])
const myFollowers = ref([])
const showFollowDialog = ref(false)
const followDialogTitle = ref('')
const followDialogType = ref('')
const followDialogList = ref([])
const postKeyword = ref('')
const likesKeyword = ref('')
const collectsKeyword = ref('')
const commentsKeyword = ref('')
const likesCategory = ref('post')
const collectsCategory = ref('post')
const likesByCategory = reactive({
  post: [],
  goods: [],
  material: []
})
const likesLoaded = reactive({
  post: false,
  goods: false,
  material: false
})
const collectsByCategory = reactive({
  post: [],
  goods: [],
  material: []
})
const collectsLoaded = reactive({
  post: false,
  goods: false,
  material: false
})
const subCategoryTabs = [
  { label: '帖子', value: 'post' },
  { label: '二手市场', value: 'goods' },
  { label: '学习资料', value: 'material' }
]
const subCategoryLabelMap = {
  post: '帖子',
  goods: '二手市场',
  material: '学习资料'
}

const avatarDialogVisible = ref(false)
const uploadingAvatar = ref(false)
const avatarPreview = ref('')
const selectedAvatarFile = ref(null)
const avatarUploadRef = ref(null)

const infoFormRef = ref(null)
const passwordFormRef = ref(null)

const validateEmail = (rule, value, callback) => {
  if (value && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
    callback(new Error('请输入正确的邮箱格式'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const infoForm = reactive({
  nickname: userInfo.value?.nickname || '',
  email: userInfo.value?.email || ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const infoRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const filteredMyPosts = computed(() => {
  const keyword = postKeyword.value.trim().toLowerCase()
  if (!keyword) return myPosts.value
  return myPosts.value.filter(item => {
    const title = String(item.title || '').toLowerCase()
    const content = String(item.content || '').toLowerCase()
    return title.includes(keyword) || content.includes(keyword)
  })
})

const filteredMyLikes = computed(() => {
  const keyword = likesKeyword.value.trim().toLowerCase()
  const list = likesByCategory[likesCategory.value] || []
  if (!keyword) return list
  return list.filter(item => {
    const title = String(item.title || '').toLowerCase()
    const content = String(item.content || item.description || '').toLowerCase()
    return title.includes(keyword) || content.includes(keyword)
  })
})

const filteredMyCollects = computed(() => {
  const keyword = collectsKeyword.value.trim().toLowerCase()
  const list = collectsByCategory[collectsCategory.value] || []
  if (!keyword) return list
  return list.filter(item => {
    const title = String(item.title || '').toLowerCase()
    const content = String(item.content || item.description || '').toLowerCase()
    return title.includes(keyword) || content.includes(keyword)
  })
})

const likesCounts = computed(() => ({
  post: (likesByCategory.post || []).length,
  goods: (likesByCategory.goods || []).length,
  material: (likesByCategory.material || []).length
}))

const collectsCounts = computed(() => ({
  post: (collectsByCategory.post || []).length,
  goods: (collectsByCategory.goods || []).length,
  material: (collectsByCategory.material || []).length
}))

const filteredMyComments = computed(() => {
  const keyword = commentsKeyword.value.trim().toLowerCase()
  if (!keyword) return myComments.value
  return myComments.value.filter(item => String(item.content || '').toLowerCase().includes(keyword))
})

const showAvatarDialog = () => {
  avatarDialogVisible.value = true
}

const handleAvatarDialogClose = () => {
  avatarPreview.value = ''
  selectedAvatarFile.value = null
}

const beforeAvatarUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传 JPG、PNG、GIF、WebP 格式的图片!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  return true
}

const handleAvatarChange = (file) => {
  selectedAvatarFile.value = file.raw
  avatarPreview.value = URL.createObjectURL(file.raw)
}

const handleAvatarUpload = async () => {
  if (!selectedAvatarFile.value) {
    ElMessage.warning('请先选择图片')
    return
  }

  uploadingAvatar.value = true
  try {
    const res = await uploadFile(selectedAvatarFile.value)
    if (res.code === 200) {
      const newAvatarUrl = res.data.url
      const updateRes = await updateUserInfo({ avatar: newAvatarUrl })
      if (updateRes.code === 200) {
        userStore.setUserInfo({ ...userStore.userInfo, avatar: newAvatarUrl })
        userInfo.value = { ...userInfo.value, avatar: newAvatarUrl }
        ElMessage.success('头像更换成功')
        avatarDialogVisible.value = false
      } else {
        ElMessage.error(updateRes.message || '头像保存失败')
      }
    } else {
      ElMessage.error(res.message || '头像上传失败')
    }
  } catch (e) {
    console.error('头像上传失败', e)
    ElMessage.error('头像上传失败，请重试')
  } finally {
    uploadingAvatar.value = false
  }
}

const updateInfo = async () => {
  if (!infoFormRef.value) return

  await infoFormRef.value.validate(async (valid) => {
    if (valid) {
      updating.value = true
      try {
        const res = await updateUserInfo(infoForm)
        if (res.code === 200) {
          const latestUser = res.data || { ...userStore.userInfo, ...infoForm }
          userStore.setUserInfo(latestUser)
          userInfo.value = latestUser
          infoForm.nickname = latestUser?.nickname || ''
          infoForm.email = latestUser?.email || ''
          ElMessage.success('修改成功')
        } else {
          ElMessage.error(res.message || '修改失败')
        }
      } catch (e) {
        console.error('修改失败', e)
        ElMessage.error('修改失败，请重试')
      } finally {
        updating.value = false
      }
    }
  })
}

const updatePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      updating.value = true
      try {
        const res = await updatePasswordApi({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        if (res.code === 200) {
          ElMessage.success('密码修改成功')
          passwordForm.oldPassword = ''
          passwordForm.newPassword = ''
          passwordForm.confirmPassword = ''
        } else {
          ElMessage.error(res.message || '密码修改失败')
        }
      } catch (e) {
        console.error('修改失败', e)
        ElMessage.error('修改失败，请重试')
      } finally {
        updating.value = false
      }
    }
  })
}

const fetchMyPosts = async () => {
  loadingPosts.value = true
  try {
    const res = await getMyPosts()
    if (res.code === 200) {
      myPosts.value = res.data
    }
  } catch (e) {
    console.error('获取帖子失败', e)
  } finally {
    loadingPosts.value = false
  }
}

const fetchMyGoods = async () => {
  loadingGoods.value = true
  try {
    const res = await getMyGoods()
    if (res.code === 200) {
      myGoods.value = res.data
    }
  } catch (e) {
    console.error('获取商品失败', e)
  } finally {
    loadingGoods.value = false
  }
}

const fetchMyLikesByCategory = async (type) => {
  if (!['post', 'goods', 'material'].includes(type)) return
  loadingLikes.value = true
  try {
    const reqMap = {
      post: getMyLikes,
      goods: getMyGoodsLikes,
      material: getMyMaterialLikes
    }
    const res = await reqMap[type]()
    if (res.code === 200) {
      likesByCategory[type] = (res.data || []).map(item => ({ ...item, type }))
      likesLoaded[type] = true
      myLikes.value = [...likesByCategory.post, ...likesByCategory.goods, ...likesByCategory.material]
    } else {
      ElMessage.error(res.message || `获取${subCategoryLabelMap[type]}点赞失败`)
    }
  } catch (e) {
    console.error(`获取${type}点赞记录失败`, e)
    ElMessage.error(`获取${subCategoryLabelMap[type]}点赞失败，请稍后重试`)
  } finally {
    loadingLikes.value = false
  }
}

const fetchMyCollectsByCategory = async (type) => {
  if (!['post', 'goods', 'material'].includes(type)) return
  loadingCollects.value = true
  try {
    const reqMap = {
      post: getMyCollects,
      goods: getMyGoodsCollects,
      material: getMyMaterialCollects
    }
    const res = await reqMap[type]()
    if (res.code === 200) {
      collectsByCategory[type] = (res.data || []).map(item => ({ ...item, type }))
      collectsLoaded[type] = true
      myCollects.value = [...collectsByCategory.post, ...collectsByCategory.goods, ...collectsByCategory.material]
    } else {
      ElMessage.error(res.message || `获取${subCategoryLabelMap[type]}收藏失败`)
    }
  } catch (e) {
    console.error(`获取${type}收藏记录失败`, e)
    ElMessage.error(`获取${subCategoryLabelMap[type]}收藏失败，请稍后重试`)
  } finally {
    loadingCollects.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return date.toLocaleDateString()
}

/** 关注列表为「被关注人」的 id；粉丝列表为「粉丝」的 id */
const followPeerId = (row) => {
  if (!row) return null
  if (followDialogType.value === 'following') {
    return row.followingId ?? row.following_id
  }
  if (followDialogType.value === 'followers') {
    return row.followerId ?? row.follower_id
  }
  return null
}

/** 取消关注接口需要「被关注方」用户 id */
const unfollowTargetId = (row) => {
  if (!row) return null
  const id = row.followingId ?? row.following_id
  return id != null && id !== '' ? Number(id) : null
}

const openPrivateChat = (userId) => {
  if (userId == null) return
  router.push({ name: 'MessageDetail', params: { id: String(userId) } })
}

const handleUnfollow = async (rawId) => {
  const targetId = rawId != null ? Number(rawId) : NaN
  if (Number.isNaN(targetId) || targetId <= 0) {
    ElMessage.error('无法识别要取消关注的用户，请刷新页面后重试')
    return
  }
  try {
    await ElMessageBox.confirm('确定取消关注该用户吗？', '提示', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
    const res = await unfollowUser(targetId)
    if (res.code === 200) {
      ElMessage.success(res.message || '取消关注成功')
      await fetchFollowing()
      await fetchFollowers()
      if (showFollowDialog.value) {
        followDialogList.value =
          followDialogType.value === 'following'
            ? [...(myFollowing.value || [])]
            : [...(myFollowers.value || [])]
      }
    } else {
      ElMessage.error(res.message || '取消关注失败')
    }
  } catch (e) {
    if (e === 'cancel' || e === 'close') return
    console.error('取消关注失败', e)
    ElMessage.error('取消关注失败，请稍后重试')
  }
}

const showFollowing = () => {
  followDialogTitle.value = '我的关注'
  followDialogType.value = 'following'
  followDialogList.value = myFollowing.value
  showFollowDialog.value = true
}

const showFollowers = () => {
  followDialogTitle.value = '我的粉丝'
  followDialogType.value = 'followers'
  followDialogList.value = myFollowers.value
  showFollowDialog.value = true
}

const fetchFollowing = async () => {
  loadingFollowing.value = true
  try {
    const res = await getFollowing()
    if (res.code === 200) {
      myFollowing.value = res.data || []
      followingCount.value = (res.data || []).length
    }
  } catch (e) {
    console.error('获取关注失败', e)
  } finally {
    loadingFollowing.value = false
  }
}

const fetchFollowers = async () => {
  loadingFollowers.value = true
  try {
    const res = await getFollowers()
    if (res.code === 200) {
      myFollowers.value = res.data || []
      followersCount.value = (res.data || []).length
    }
  } catch (e) {
    console.error('获取粉丝失败', e)
  } finally {
    loadingFollowers.value = false
  }
}

const fetchMyMaterials = async () => {
  loadingMaterials.value = true
  try {
    const res = await getMyMaterials()
    if (res.code === 200) {
      myMaterials.value = res.data || []
    }
  } catch (e) {
    console.error('获取学习资料失败', e)
  } finally {
    loadingMaterials.value = false
  }
}

const fetchMyComments = async () => {
  loadingComments.value = true
  try {
    const res = await getMyComments()
    if (res.code === 200) {
      myComments.value = res.data || []
    }
  } catch (e) {
    console.error('获取评论记录失败', e)
  } finally {
    loadingComments.value = false
  }
}

const goToDetail = (item) => {
  if (item.type === 'post') {
    router.push(`/post/detail/${item.id}`)
  } else if (item.type === 'goods') {
    router.push(`/goods/detail/${item.id}`)
  } else if (item.type === 'material') {
    router.push(`/material/detail/${item.id}`)
  }
}

const goToCommentTarget = (comment) => {
  if (comment.targetType === 'goods') {
    router.push(`/goods/detail/${comment.targetId}?commentId=${comment.id}`)
    return
  }
  if (comment.targetType === 'material') {
    router.push(`/material/detail/${comment.targetId}?commentId=${comment.id}`)
    return
  }
  const commentId = Number(comment?.id || 0)
  if (commentId > 0) {
    router.push(`/post/detail/${comment.targetId}?commentId=${commentId}`)
    return
  }
  router.push(`/post/detail/${comment.targetId}`)
}

const commentTargetLabel = (comment) => {
  if (comment?.targetType === 'goods') return '商品评论'
  if (comment?.targetType === 'material') return '资料评论'
  return '帖子评论'
}

const handleDeleteMyComment = async (comment) => {
  const commentId = Number(comment?.id || 0)
  if (commentId <= 0) return
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？删除后不可恢复。', '提示', { type: 'warning' })
    const res = await deleteComment(commentId)
    if (res.code === 200) {
      ElMessage.success('评论已删除')
      myComments.value = (myComments.value || []).filter(item => Number(item.id) !== commentId)
      window.dispatchEvent(new CustomEvent('engagement-updated', {
        detail: {
          type: comment.targetType,
          action: 'comment-delete',
          id: Number(comment.targetId)
        }
      }))
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

const handleEngagementUpdated = () => {
  likesLoaded.post = false
  likesLoaded.goods = false
  likesLoaded.material = false
  collectsLoaded.post = false
  collectsLoaded.goods = false
  collectsLoaded.material = false
  fetchMyLikesByCategory(likesCategory.value)
  fetchMyCollectsByCategory(collectsCategory.value)
}

watch(activeTab, (tab) => {
  if (tab === 'likes') {
    likesCategory.value = 'post'
    fetchMyLikesByCategory('post')
    fetchMyLikesByCategory('goods')
    fetchMyLikesByCategory('material')
    return
  }
  if (tab === 'collects') {
    collectsCategory.value = 'post'
    fetchMyCollectsByCategory('post')
    fetchMyCollectsByCategory('goods')
    fetchMyCollectsByCategory('material')
    return
  }
  if (tab === 'posts') {
    fetchMyPosts()
    return
  }
  if (tab === 'goods') {
    fetchMyGoods()
    return
  }
  if (tab === 'materials') {
    fetchMyMaterials()
  }
})

watch(likesCategory, () => {
  if (activeTab.value === 'likes' && !likesLoaded[likesCategory.value]) {
    fetchMyLikesByCategory(likesCategory.value)
  }
})

watch(collectsCategory, () => {
  if (activeTab.value === 'collects' && !collectsLoaded[collectsCategory.value]) {
    fetchMyCollectsByCategory(collectsCategory.value)
  }
})

onMounted(() => {
  infoForm.nickname = userInfo.value?.nickname || ''
  infoForm.email = userInfo.value?.email || ''
  fetchMyPosts()
  fetchMyGoods()
  fetchMyLikesByCategory('post')
  fetchMyLikesByCategory('goods')
  fetchMyLikesByCategory('material')
  fetchMyCollectsByCategory('post')
  fetchMyCollectsByCategory('goods')
  fetchMyCollectsByCategory('material')
  fetchMyMaterials()
  fetchMyComments()
  fetchFollowing()
  fetchFollowers()
  window.addEventListener('engagement-updated', handleEngagementUpdated)
})

onUnmounted(() => {
  window.removeEventListener('engagement-updated', handleEngagementUpdated)
})
</script>

<style lang="scss" scoped>
.profile-page {
  padding: 20px 0;
}

.profile-card {
  border-radius: 16px;

  .avatar-section {
    text-align: center;
    padding: 20px 0;

    .avatar-wrapper {
      position: relative;
      display: inline-block;
      cursor: pointer;

      .avatar-overlay {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.5);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s;
        color: white;
        font-size: 24px;
      }

      &:hover .avatar-overlay {
        opacity: 1;
      }
    }

    h3 {
      margin: 16px 0 8px;
      font-size: 20px;
      color: #333;
    }

    p {
      color: #999;
      font-size: 14px;
      margin-bottom: 8px;
    }

    .follow-stats {
      display: flex;
      justify-content: center;
      align-items: center;
      margin-top: 15px;

      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 0 20px;

        .stat-number {
          font-size: 18px;
          font-weight: bold;
          color: #333;
        }

        .stat-label {
          font-size: 14px;
          color: #666;
          margin-top: 4px;
        }

        &.clickable {
          cursor: pointer;
          transition: opacity 0.3s;

          &:hover {
            opacity: 0.7;
          }
        }
      }

      .stat-divider {
        width: 1px;
        height: 20px;
        background-color: #e0e0e0;
      }
    }
  }

  .info-section {
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;

    p {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #666;
      margin: 12px 0;
      font-size: 14px;
    }
  }
}

.content-card {
  border-radius: 16px;
}

.tab-toolbar {
  margin-bottom: 12px;
}

.sub-category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;

  .sub-tab-btn {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    border: 1px solid #e5e7eb;
    background: #f5f7fa;
    color: #909399;
    padding: 6px 14px;
    border-radius: 999px;
    cursor: pointer;
    transition: all 0.25s ease;
    font-size: 13px;

    .count {
      min-width: 18px;
      height: 18px;
      line-height: 18px;
      border-radius: 9px;
      text-align: center;
      background: rgba(144, 147, 153, 0.15);
      padding: 0 5px;
      font-size: 12px;
    }

    &:hover {
      color: #409eff;
      border-color: #b3d8ff;
      background: #ecf5ff;
    }

    &.active {
      color: #fff;
      border-color: transparent;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.25);

      .count {
        background: rgba(255, 255, 255, 0.2);
      }
    }
  }
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.25s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

.info-form, .password-form {
  max-width: 500px;
  padding: 20px 0;
}

.avatar-upload-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;

  .avatar-preview, .avatar-placeholder {
    margin-bottom: 20px;
    border-radius: 50%;
    overflow: hidden;
  }

  .upload-tip {
    font-size: 12px;
    color: #999;
    margin-bottom: 20px;
    text-align: center;
  }

  .avatar-uploader {
    text-align: center;
  }
}

.my-list {
  .list-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      background: #f5f7fa;
    }

    &.user-item {
      gap: 16px;
    }

    .user-avatar {
      position: relative;
      flex-shrink: 0;

      .unread-badge {
        position: absolute;
        top: -4px;
        right: -4px;
        background: #f5576c;
        color: #fff;
        font-size: 10px;
        padding: 2px 6px;
        border-radius: 10px;
        min-width: 18px;
        text-align: center;
      }
    }

    .user-info {
      flex: 1;
      min-width: 0;

      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 4px;
      }

      p {
        font-size: 13px;
        color: #999;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

    .user-actions {
      display: flex;
      gap: 8px;
      flex-shrink: 0;

      .time-text {
        font-size: 12px;
        color: #999;
      }
    }

    .item-info {
      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 8px;
      }

      p {
        font-size: 13px;
        color: #999;

        &.price {
          color: #f5576c;
          font-weight: bold;
        }
      }
    }

    .item-stats {
      display: flex;
      gap: 16px;
      color: #999;
      font-size: 13px;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }

    .comment-actions {
      align-items: center;
      gap: 10px;
    }
  }
}

.follow-dialog-content {
  max-height: 400px;
  overflow-y: auto;

  .user-item {
    display: flex;
    align-items: center;
    padding: 12px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: background 0.3s;

    &:hover {
      background: #f5f7fa;
    }

    &:last-child {
      border-bottom: none;
    }

    .user-avatar {
      flex-shrink: 0;
    }

    .user-info {
      flex: 1;
      margin-left: 12px;
      overflow: hidden;

      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 4px;
      }

      p {
        font-size: 13px;
        color: #999;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

    .user-actions {
      flex-shrink: 0;
      margin-left: 12px;
    }
  }
}

@media (max-width: 768px) {
  .sub-category-tabs {
    gap: 8px;

    .sub-tab-btn {
      padding: 6px 12px;
      font-size: 12px;
    }
  }
}
</style>
