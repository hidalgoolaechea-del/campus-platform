<template>
  <div class="admin-page">
    <h2 class="page-title">管理后台</h2>

    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon user">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.userCount || 0 }}</span>
            <span class="stat-label">用户总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon post">
            <el-icon :size="32"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.postCount || 0 }}</span>
            <span class="stat-label">帖子总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon goods">
            <el-icon :size="32"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.goodsCount || 0 }}</span>
            <span class="stat-label">商品总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon comment">
            <el-icon :size="32"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.commentCount || 0 }}</span>
            <span class="stat-label">评论总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon material">
            <el-icon :size="32"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.materialCount || 0 }}</span>
            <span class="stat-label">学习资料总数</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon activity">
            <el-icon :size="32"><Trophy /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.activityCount || 0 }}</span>
            <span class="stat-label">活动总数</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stats-row secondary-stats">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon signup">
            <el-icon :size="32"><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.activitySignupCount || 0 }}</span>
            <span class="stat-label">活动总报名</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon ongoing">
            <el-icon :size="32"><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.activityOngoingCount || 0 }}</span>
            <span class="stat-label">进行中活动</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon views">
            <el-icon :size="32"><View /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.activityTotalViews || 0 }}</span>
            <span class="stat-label">活动总浏览</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon avg">
            <el-icon :size="32"><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.avgParticipants || 0 }}</span>
            <span class="stat-label">平均报名人数</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="manage-card" style="margin-top: 20px;">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="用户管理" name="users">
          <div class="tab-search">
            <el-input v-model="usersKeyword" placeholder="搜索手机号/昵称/邮箱" clearable />
          </div>
          <el-table :data="filteredUsers" v-loading="loadingUsers" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="phone" label="手机号" width="130" />
            <el-table-column prop="nickname" label="昵称" />
            <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
                  {{ row.role === 'admin' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isMuted" label="禁言状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isMuted ? 'danger' : 'success'">
                  {{ row.isMuted ? '已禁言' : '正常' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  :disabled="row.id === currentUserId"
                  @click="editUser(row)"
                >
                  编辑
                </el-button>
                <el-button
                  v-if="row.role !== 'admin'"
                  size="small"
                  :type="row.isMuted ? 'success' : 'warning'"
                  @click="toggleMuteUser(row)"
                >
                  {{ row.isMuted ? '解除禁言' : '禁言' }}
                </el-button>
                <el-button
                  v-if="row.role !== 'admin'"
                  size="small"
                  type="danger"
                  @click="handleDeleteUser(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="帖子管理" name="posts">
          <div class="tab-search">
            <el-input v-model="postsKeyword" placeholder="搜索帖子标题/分类/发布者" clearable />
          </div>
          <el-table :data="filteredPosts" v-loading="loadingPosts" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" show-overflow-tooltip />
            <el-table-column prop="categoryName" label="分类" width="120" />
            <el-table-column prop="nickname" label="发布者" width="120" />
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column prop="likeCount" label="点赞数" width="100" />
            <el-table-column prop="createTime" label="发布时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="deletePost(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="商品管理" name="goods">
          <div class="tab-search">
            <el-input v-model="goodsKeyword" placeholder="搜索商品标题/成色" clearable />
          </div>
          <el-table :data="filteredGoods" v-loading="loadingGoods" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" show-overflow-tooltip />
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">
                ¥{{ row.price }}
              </template>
            </el-table-column>
            <el-table-column prop="itemCondition" label="成色" width="100">
              <template #default="{ row }">
                {{ getConditionText(row.itemCondition) }}
              </template>
            </el-table-column>
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column prop="collectCount" label="收藏数" width="100" />
            <el-table-column prop="createTime" label="发布时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="deleteGoods(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="学习资料管理" name="materials">
          <div class="tab-search">
            <el-input v-model="materialsKeyword" placeholder="搜索资料标题/类型/发布者" clearable />
          </div>
          <el-table :data="filteredMaterials" v-loading="loadingMaterials" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" show-overflow-tooltip />
            <el-table-column prop="fileType" label="文件类型" width="100" />
            <el-table-column prop="nickname" label="发布者" width="120" />
            <el-table-column prop="downloadCount" label="下载数" width="100" />
            <el-table-column prop="createTime" label="发布时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="deleteMaterial(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="评论管理" name="comments">
          <div class="tab-search">
            <el-input v-model="commentsKeyword" placeholder="搜索评论内容/评论者" clearable />
          </div>
          <el-table :data="filteredComments" v-loading="loadingComments" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="content" label="评论内容" show-overflow-tooltip />
            <el-table-column prop="nickname" label="评论者" width="120" />
            <el-table-column prop="targetType" label="类型" width="80">
              <template #default="{ row }">
                <el-tag type="info">{{ row.targetType === 'post' ? '帖子' : '商品' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="targetId" label="目标ID" width="80" />
            <el-table-column prop="createTime" label="评论时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="deleteComment(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="活动管理" name="activities">
          <div class="tab-search">
            <el-input v-model="activitiesKeyword" placeholder="搜索活动标题/创建者" clearable />
          </div>
          <el-table :data="filteredAdminActivities" v-loading="loadingAdminActivities" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="title" label="活动标题" min-width="160" show-overflow-tooltip />
            <el-table-column prop="nickname" label="创建者" width="100" />
            <el-table-column prop="location" label="地点" width="120" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="row.type === 'club' ? 'warning' : 'primary'">
                  {{ row.type === 'club' ? '社团' : '活动' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="80" />
            <el-table-column prop="currentParticipants" label="报名人数" width="90" />
            <el-table-column prop="viewCount" label="浏览量" width="80" />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 'upcoming' ? '' : row.status === 'ongoing' ? 'success' : 'info'">
                  {{ row.status === 'upcoming' ? '即将开始' : row.status === 'ongoing' ? '进行中' : '已结束' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="viewActivitySignups(row)">查看报名</el-button>
                <el-button size="small" type="danger" @click="deleteAdminActivity(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane name="signups">
          <template #label>
            <span class="tab-label-with-badge">
              报名记录
              <el-badge v-if="signupTabBadgeCount > 0" :value="signupTabBadgeCount" :max="99" type="primary" />
            </span>
          </template>
          <div class="signup-toolbar">
            <div class="signup-summary">
              <span>共 <strong>{{ filteredActivitySignups.length }}</strong> 条</span>
              <span v-if="incompleteSignupCount" class="incomplete-hint">（{{ incompleteSignupCount }} 条信息不完整）</span>
            </div>
            <div class="signup-filters">
              <el-select
                v-model="selectedSignupActivityId"
                placeholder="按活动筛选"
                clearable
                filterable
                style="width: 220px"
              >
                <el-option
                  v-for="opt in signupActivityOptions"
                  :key="opt.id"
                  :label="opt.title"
                  :value="opt.id"
                />
              </el-select>
              <el-input
                v-model="signupsKeyword"
                placeholder="搜索姓名/班级/学号/活动"
                clearable
                style="width: 240px"
              />
              <el-button @click="fetchActivitySignups">刷新</el-button>
              <el-button type="primary" plain @click="exportSignupsCsv">导出 CSV</el-button>
            </div>
          </div>
          <el-table
            :data="filteredActivitySignups"
            v-loading="loadingActivitySignups"
            stripe
            highlight-current-row
            @row-click="openSignupDetail"
            class="signup-table"
          >
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="activityTitle" label="活动标题" min-width="150" show-overflow-tooltip />
            <el-table-column prop="realName" label="报名姓名" width="100">
              <template #default="{ row }">
                <span :class="{ 'text-muted': !row.realName }">{{ row.realName || '未填写' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="className" label="班级" width="130" show-overflow-tooltip>
              <template #default="{ row }">{{ row.className || '-' }}</template>
            </el-table-column>
            <el-table-column prop="studentId" label="学号" width="120">
              <template #default="{ row }">{{ row.studentId || '-' }}</template>
            </el-table-column>
            <el-table-column prop="nickname" label="系统账号" width="100">
              <template #default="{ row }">{{ row.nickname || row.username || '-' }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="报名时间" width="160">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="danger" link @click.stop="deleteActivitySignup(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loadingActivitySignups && filteredActivitySignups.length === 0" description="暂无报名记录" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="signupDetailVisible" title="报名详情" width="480px">
      <div v-if="currentSignup" class="signup-detail">
        <div class="detail-row"><span class="label">活动</span><span>{{ currentSignup.activityTitle || '-' }}</span></div>
        <div class="detail-row"><span class="label">姓名</span><span>{{ currentSignup.realName || '未填写' }}</span></div>
        <div class="detail-row"><span class="label">班级</span><span>{{ currentSignup.className || '-' }}</span></div>
        <div class="detail-row"><span class="label">学号</span><span>{{ currentSignup.studentId || '-' }}</span></div>
        <div class="detail-row"><span class="label">系统账号</span><span>{{ currentSignup.nickname || currentSignup.username || '-' }}</span></div>
        <div class="detail-row"><span class="label">报名时间</span><span>{{ formatTime(currentSignup.createTime) }}</span></div>
      </div>
    </el-dialog>

    <!-- 编辑用户对话框 -->
    <el-dialog
      v-model="userDialogVisible"
      title="编辑用户"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="editUserForm" label-width="80px">
        <el-form-item label="手机号">
          <el-input v-model="editUserForm.phone" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editUserForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editUserForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editUserForm.role" placeholder="请选择角色">
            <el-option label="普通用户" value="user" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editUserForm.status" placeholder="请选择状态">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="savingUser">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import {
  getStatistics, getAdminUserList, updateUser, deleteUser,
  getAdminPostList, adminDeletePost,
  getAdminGoodsList, adminDeleteGoods,
  getAdminMaterialList, adminDeleteMaterial,
  getAdminCommentList, adminDeleteComment,
  muteUser, unmuteUser,
  getAdminActivityList, adminDeleteActivity,
  getAdminActivitySignups, adminDeleteActivitySignup
} from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { resolveGoodsCondition } from '@/utils/resolveGoodsCondition'

const activeTab = ref('users')
const stats = ref({})
const users = ref([])
const posts = ref([])
const goodsList = ref([])
const materials = ref([])
const comments = ref([])
const adminActivities = ref([])
const activitySignups = ref([])
const loadingUsers = ref(false)
const loadingPosts = ref(false)
const loadingGoods = ref(false)
const loadingMaterials = ref(false)
const loadingComments = ref(false)
const loadingAdminActivities = ref(false)
const loadingActivitySignups = ref(false)
const usersKeyword = ref('')
const postsKeyword = ref('')
const goodsKeyword = ref('')
const materialsKeyword = ref('')
const commentsKeyword = ref('')
const activitiesKeyword = ref('')
const signupsKeyword = ref('')
const selectedSignupActivityId = ref(null)
const signupDetailVisible = ref(false)
const currentSignup = ref(null)
const goodsFilterStatus = ref(null)
const materialFilterStatus = ref(null)
const lastSeenSignupCount = ref(0)

const signupSeenStorageKey = () => {
  const uid = localStorage.getItem('userId')
  return uid ? `admin_signup_last_seen_${uid}` : 'admin_signup_last_seen'
}

const loadLastSeenSignupCount = () => {
  try {
    const raw = localStorage.getItem(signupSeenStorageKey())
    return raw != null ? Number(raw) || 0 : 0
  } catch {
    return 0
  }
}

const markSignupsTabRead = () => {
  lastSeenSignupCount.value = activitySignups.value.length
  localStorage.setItem(signupSeenStorageKey(), String(lastSeenSignupCount.value))
}

const signupTabBadgeCount = computed(() =>
  Math.max(0, activitySignups.value.length - lastSeenSignupCount.value)
)

const filteredUsers = computed(() => {
  const keyword = usersKeyword.value.trim().toLowerCase()
  if (!keyword) return users.value
  return users.value.filter(item =>
    String(item.phone || '').toLowerCase().includes(keyword) ||
    String(item.nickname || '').toLowerCase().includes(keyword) ||
    String(item.email || '').toLowerCase().includes(keyword)
  )
})

const filteredPosts = computed(() => {
  const keyword = postsKeyword.value.trim().toLowerCase()
  if (!keyword) return posts.value
  return posts.value.filter(item =>
    String(item.title || '').toLowerCase().includes(keyword) ||
    String(item.categoryName || '').toLowerCase().includes(keyword) ||
    String(item.nickname || '').toLowerCase().includes(keyword)
  )
})

const filteredGoods = computed(() => {
  const keyword = goodsKeyword.value.trim().toLowerCase()
  if (!keyword) return goodsList.value
  return goodsList.value.filter(item =>
    String(item.title || '').toLowerCase().includes(keyword) ||
    String(getConditionText(item.itemCondition) || '').toLowerCase().includes(keyword)
  )
})

const filteredMaterials = computed(() => {
  const keyword = materialsKeyword.value.trim().toLowerCase()
  if (!keyword) return materials.value
  return materials.value.filter(item =>
    String(item.title || '').toLowerCase().includes(keyword) ||
    String(item.fileType || '').toLowerCase().includes(keyword) ||
    String(item.nickname || '').toLowerCase().includes(keyword)
  )
})

const filteredComments = computed(() => {
  const keyword = commentsKeyword.value.trim().toLowerCase()
  if (!keyword) return comments.value
  return comments.value.filter(item =>
    String(item.content || '').toLowerCase().includes(keyword) ||
    String(item.nickname || '').toLowerCase().includes(keyword)
  )
})

const filteredAdminActivities = computed(() => {
  const keyword = activitiesKeyword.value.trim().toLowerCase()
  if (!keyword) return adminActivities.value
  return adminActivities.value.filter(item =>
    String(item.title || '').toLowerCase().includes(keyword) ||
    String(item.nickname || '').toLowerCase().includes(keyword)
  )
})

const filteredActivitySignups = computed(() => {
  let list = activitySignups.value
  if (selectedSignupActivityId.value) {
    list = list.filter(item => item.activityId === selectedSignupActivityId.value)
  }
  const keyword = signupsKeyword.value.trim().toLowerCase()
  if (!keyword) return list
  return list.filter(item =>
    String(item.activityTitle || '').toLowerCase().includes(keyword) ||
    String(item.realName || '').toLowerCase().includes(keyword) ||
    String(item.className || '').toLowerCase().includes(keyword) ||
    String(item.studentId || '').toLowerCase().includes(keyword) ||
    String(item.nickname || '').toLowerCase().includes(keyword) ||
    String(item.username || '').toLowerCase().includes(keyword)
  )
})

const signupActivityOptions = computed(() => {
  const map = new Map()
  activitySignups.value.forEach(item => {
    if (item.activityId && item.activityTitle) {
      map.set(item.activityId, item.activityTitle)
    }
  })
  return Array.from(map.entries()).map(([id, title]) => ({ id, title }))
})

const incompleteSignupCount = computed(() => {
  return activitySignups.value.filter(item =>
    !item.realName || !item.className || !item.studentId
  ).length
})

const userDialogVisible = ref(false)
const savingUser = ref(false)
const editingUserId = ref(null)
const editUserForm = ref({
  nickname: '',
  email: '',
  phone: '',
  role: 'user',
  status: 1
})

const getCurrentUserId = () => {
  try {
    const userInfo = localStorage.getItem('userInfo')
    if (userInfo) {
      return JSON.parse(userInfo).id
    }
  } catch (e) {
    console.error('获取用户信息失败:', e)
  }
  return null
}
const currentUserId = ref(getCurrentUserId())

const getConditionText = (condition) => resolveGoodsCondition(condition).text

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchStats = async () => {
  try {
    const res = await getStatistics()
    if (res.code === 200 && res.data) {
      stats.value = res.data
    }
  } catch (e) {
    console.error('获取统计失败', e)
  }
}

const fetchUsers = async () => {
  loadingUsers.value = true
  try {
    const res = await getAdminUserList()
    if (res.code === 200 && res.data) {
      // 检查后端返回的数据结构
      if (Array.isArray(res.data)) {
        // 后端直接返回列表
        users.value = res.data
      } else if (res.data.list && Array.isArray(res.data.list)) {
        // 后端返回带list字段的对象
        users.value = res.data.list
      }
    }
  } catch (e) {
    console.error('获取用户失败', e)
  } finally {
    loadingUsers.value = false
  }
}

const fetchPosts = async () => {
  loadingPosts.value = true
  try {
    const res = await getAdminPostList()
    if (res.code === 200) {
      posts.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (e) {
    console.error('获取帖子失败', e)
  } finally {
    loadingPosts.value = false
  }
}

const fetchGoods = async () => {
  loadingGoods.value = true
  try {
    const res = await getAdminGoodsList()
    if (res.code === 200) {
      goodsList.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (e) {
    console.error('获取商品失败', e)
  } finally {
    loadingGoods.value = false
  }
}

const fetchMaterials = async () => {
  loadingMaterials.value = true
  try {
    const res = await getAdminMaterialList()
    if (res.code === 200) {
      materials.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (e) {
    console.error('获取学习资料失败', e)
  } finally {
    loadingMaterials.value = false
  }
}

const fetchComments = async () => {
  loadingComments.value = true
  try {
    const res = await getAdminCommentList()
    if (res.code === 200) {
      comments.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (e) {
    console.error('获取评论失败', e)
  } finally {
    loadingComments.value = false
  }
}

const toggleMuteUser = async (row) => {
  const action = row.isMuted ? '解除禁言' : '禁言'
  try {
    await ElMessageBox.confirm(`确定要${action}用户 ${row.nickname || row.phone} 吗？`, '提示', { type: 'warning' })
    
    const res = row.isMuted ? await unmuteUser(row.id) : await muteUser(row.id)
    if (res.code === 200) {
      row.isMuted = !row.isMuted
      ElMessage.success(`${action}成功`)
    } else {
      ElMessage.error(res.message || `${action}失败`)
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('操作失败', e)
      ElMessage.error('操作失败')
    }
  }
}

const editUser = (row) => {
  editingUserId.value = row.id
  editUserForm.value = {
    nickname: row.nickname || '',
    email: row.email || '',
    phone: row.phone || '',
    role: row.role,
    status: row.status
  }
  userDialogVisible.value = true
}

const saveUser = async () => {
  savingUser.value = true
  try {
    const res = await updateUser(editingUserId.value, editUserForm.value)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      userDialogVisible.value = false
      fetchUsers()
      fetchStats()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败')
    console.error('保存失败', e)
  } finally {
    savingUser.value = false
  }
}

const handleDeleteUser = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户 ${row.nickname || row.phone} 吗？`, '提示', { type: 'warning' })
    const res = await deleteUser(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchUsers()
      fetchStats()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除失败', e)
    }
  }
}

const deletePost = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该帖子吗？此操作不可恢复！', '提示', { type: 'warning' })
    const res = await adminDeletePost(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchPosts()
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const deleteGoods = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？此操作不可恢复！', '提示', { type: 'warning' })
    const res = await adminDeleteGoods(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchGoods()
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const approveMaterial = async (row) => {
  try {
    await ElMessageBox.confirm('确定要通过该学习资料的审核吗？', '提示', { type: 'success' })
    const res = await updateMaterialStatus(row.id, 1)
    if (res.code === 200) {
      row.status = 1
      ElMessage.success('审核通过')
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('操作失败', e)
    }
  }
}

const toggleMaterialStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    const res = await updateMaterialStatus(row.id, newStatus)
    if (res.code === 200) {
      row.status = newStatus
      ElMessage.success('操作成功')
      fetchStats()
    }
  } catch (e) {
    console.error('操作失败', e)
  }
}

const deleteMaterial = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该学习资料吗？此操作不可恢复！', '提示', { type: 'warning' })
    const res = await adminDeleteMaterial(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      // 直接从本地数组中移除被删除的项，不需要重新获取所有数据
      const index = materials.value.findIndex(item => item.id === row.id)
      if (index !== -1) {
        materials.value.splice(index, 1)
      }
      // 更新统计数据
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const deleteComment = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该评论吗？此操作不可恢复！', '提示', { type: 'warning' })
    const res = await adminDeleteComment(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchComments()
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const fetchAdminActivities = async () => {
  loadingAdminActivities.value = true
  try {
    const res = await getAdminActivityList()
    if (res.code === 200) {
      adminActivities.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (e) {
    console.error('获取活动失败', e)
  } finally {
    loadingAdminActivities.value = false
  }
}

const fetchActivitySignups = async () => {
  loadingActivitySignups.value = true
  try {
    const res = await getAdminActivitySignups()
    if (res.code === 200) {
      activitySignups.value = Array.isArray(res.data) ? res.data : []
      if (activeTab.value === 'signups') {
        markSignupsTabRead()
      }
    }
  } catch (e) {
    console.error('获取报名记录失败', e)
  } finally {
    loadingActivitySignups.value = false
  }
}

const deleteAdminActivity = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该活动吗？此操作不可恢复！', '提示', { type: 'warning' })
    const res = await adminDeleteActivity(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchAdminActivities()
      fetchActivitySignups()
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const deleteActivitySignup = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该报名记录吗？', '提示', { type: 'warning' })
    const res = await adminDeleteActivitySignup(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchActivitySignups()
      fetchAdminActivities()
      fetchStats()
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const viewActivitySignups = (row) => {
  selectedSignupActivityId.value = row.id
  signupsKeyword.value = ''
  activeTab.value = 'signups'
}

const openSignupDetail = (row) => {
  currentSignup.value = row
  signupDetailVisible.value = true
}

const exportSignupsCsv = () => {
  const rows = filteredActivitySignups.value
  if (!rows.length) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  const header = ['ID', '活动标题', '姓名', '班级', '学号', '系统账号', '报名时间']
  const escape = (val) => `"${String(val ?? '').replace(/"/g, '""')}"`
  const lines = rows.map(row => [
    row.id,
    row.activityTitle,
    row.realName,
    row.className,
    row.studentId,
    row.nickname || row.username,
    formatTime(row.createTime)
  ].map(escape).join(','))
  const csv = '\ufeff' + [header.map(escape).join(','), ...lines].join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `活动报名记录_${new Date().toISOString().slice(0, 10)}.csv`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

watch(activeTab, (tab) => {
  if (tab === 'signups') {
    markSignupsTabRead()
  }
})

onMounted(() => {
  lastSeenSignupCount.value = loadLastSeenSignupCount()
  fetchStats()
  fetchUsers()
  fetchPosts()
  fetchGoods()
  fetchMaterials()
  fetchComments()
  fetchAdminActivities()
  fetchActivitySignups()
})
</script>

<style lang="scss" scoped>
.admin-page {
  padding: 20px;

  .page-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 24px;
    color: #333;
  }

  .stats-row {
    margin-bottom: 0;

    .stat-card {
      border-radius: 12px;
      display: flex;
      align-items: center;
      padding: 20px;

      .stat-icon {
        width: 64px;
        height: 64px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;

        &.user {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
        }

        &.post {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
          color: white;
        }

        &.goods {
          background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
          color: white;
        }

        &.comment {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
          color: white;
        }

        &.material {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
        }

        &.activity {
          background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
          color: white;
        }

        &.signup {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
        }

        &.ongoing {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
          color: white;
        }

        &.views {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
          color: white;
        }

        &.avg {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
          color: white;
        }

        &.pending {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
          color: white;
        }
      }

      .stat-info {
        display: flex;
        flex-direction: column;

        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #333;
        }

        .stat-label {
          font-size: 14px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
  }

  .manage-card {
    border-radius: 16px;

    .filter-bar {
      margin-bottom: 16px;
    }

    .tab-search {
      margin-bottom: 12px;
      max-width: 360px;
    }

    .tab-label-with-badge {
      display: inline-flex;
      align-items: center;
      gap: 6px;
    }

    .signup-toolbar {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      margin-bottom: 16px;

      .signup-summary {
        font-size: 14px;
        color: #666;

        strong {
          color: var(--el-color-primary);
          font-size: 16px;
        }

        .incomplete-hint {
          margin-left: 8px;
          color: #e6a23c;
          font-size: 13px;
        }
      }

      .signup-filters {
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        gap: 10px;
      }
    }

    .signup-table {
      :deep(.el-table__row) {
        cursor: pointer;
      }
    }

    .text-muted {
      color: #c0c4cc;
      font-style: italic;
    }
  }

  .signup-detail {
    .detail-row {
      display: flex;
      padding: 10px 0;
      border-bottom: 1px solid #f0f0f0;
      font-size: 14px;

      &:last-child {
        border-bottom: none;
      }

      .label {
        width: 80px;
        flex-shrink: 0;
        color: #999;
      }
    }
  }

  .secondary-stats {
    margin-top: 20px;
  }
}
</style>