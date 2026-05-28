import request from '@/utils/request'

export const login = (data) => request.post('/api/user/login', data)
export const register = (data) => request.post('/api/user/register', data)
export const getUserInfo = () => request.get('/api/user/info')
export const updateUserInfo = (data) => request.put('/api/user/info', data)
export const updatePassword = (data) => request.put('/api/user/password', data)
export const checkUsername = (username) => request.get(`/api/user/check-username?username=${encodeURIComponent(username)}`)
export const getStatistics = () => request.get('/api/admin/statistics')
export const getUserList = () => Promise.resolve({ code: 200, data: [] })
export const updateUser = (id, data) => request.put(`/api/admin/users/${id}`, data)
export const deleteUser = (id) => request.delete(`/api/admin/users/${id}`)
export const getAdminPostList = () => request.get('/api/admin/posts')
export const adminDeletePost = (id) => request.delete(`/api/admin/posts/${id}`)
export const getAdminGoodsList = () => request.get('/api/admin/goods')
export const adminDeleteGoods = (id) => request.delete(`/api/admin/goods/${id}`)
export const getAdminUserList = () => request.get('/api/admin/users')
export const muteUser = (id) => request.put(`/api/admin/users/${id}/muted`, { isMuted: 1 })
export const unmuteUser = (id) => request.put(`/api/admin/users/${id}/muted`, { isMuted: 0 })
export const replyComment = (data) => request.post('/api/comment/reply', data)
export const followUser = (userId) => request.post(`/api/follow/${userId}`)
export const unfollowUser = (userId) => request.delete(`/api/follow/${userId}`)
export const getFollowing = () => request.get('/api/follow/following')
export const getFollowers = () => request.get('/api/follow/followers')
export const getFollowStats = (userId) => request.get(`/api/follow/stats/${userId}`)
export const checkFollowStatus = (userId) => request.get(`/api/follow/check/${userId}`)
export const getFollowingIds = () => request.get('/api/follow/following/ids')
export const getInteractionSummary = () => request.get('/api/interactions/summary')
export const getInteractionLikes = (page = 1, pageSize = 20) => request.get('/api/interactions/likes', { params: { page, pageSize } })
export const getInteractionReplies = (page = 1, pageSize = 20) => request.get('/api/interactions/replies', { params: { page, pageSize } })
export const getInteractionFollowers = (page = 1, pageSize = 20) => request.get('/api/interactions/followers', { params: { page, pageSize } })
export const sendMessage = (data) => request.post('/api/message/send', data)
export const getConversations = () => request.get('/api/message/conversations')
export const getChatHistory = (userId) => request.get(`/api/message/history/${userId}`)
export const markAsRead = (userId) => request.put(`/api/message/read/${userId}`)
export const getUnreadCount = () => request.get('/api/message/unread-count')
export const deleteConversation = (userId) => request.delete(`/api/message/conversation/${userId}`)
export const clearConversations = () => request.delete('/api/message/clear')
export const deleteChatMessage = (id) => request.delete(`/api/message/item/${id}`)
export const getUserDetail = (id) => request.get(`/api/user/profile/${id}`)
export const getUserPosts = (userId) => request.get(`/api/posts/user/${userId}`)
export const getUserGoods = (userId) => request.get(`/api/goods/user/${userId}`)
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/file/upload', formData)
}
export const uploadFiles = (files) => {
  const formData = new FormData()
  files.forEach(file => formData.append('files', file))
  return request.post('/api/file/uploads', formData)
}
export const uploadMaterialFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/material/upload', formData)
}
export const createMaterial = (data) => request.post('/api/material', data)

export const getCategoryList = (type) => request.get('/api/category/list', { params: { type } })
export const getPostList = (params) => request.get('/api/posts', { params })
export const getPostDetail = (id) => request.get(`/api/posts/${id}`)
export const getHotPosts = (limit = 5) => request.get('/api/posts/hot', { params: { limit } })
export const getMyPosts = () => request.get('/api/posts/my')
export const createPost = (data) => request.post('/api/posts', data)
export const updatePost = (data) => request.put(`/api/posts/${data.id}`, data)
export const deletePost = (id) => request.delete(`/api/posts/${id}`)
export const likePost = (id) => request.post(`/api/posts/${id}/like`)
export const unlikePost = (id) => request.post(`/api/posts/${id}/like`)
export const collectPost = (id) => request.post(`/api/posts/${id}/collect`)
export const uncollectPost = (id) => request.post(`/api/posts/${id}/collect`)
export const getMyLikes = () => request.get('/api/posts/likes')
export const getMyCollects = () => request.get('/api/posts/collects')

export const getGoodsList = (params) => request.get('/api/goods/list', { params })
export const getGoodsDetail = (id) => request.get(`/api/goods/detail/${id}`)
export const getMyGoods = () => request.get('/api/goods/my')
export const getMyGoodsLikes = () => request.get('/api/goods/likes')
export const getMyGoodsCollects = () => request.get('/api/goods/collects')
export const createGoods = (data) => request.post('/api/goods/create', data)
export const updateGoods = (data) => request.put('/api/goods/update', data)
export const deleteGoods = (id) => request.delete(`/api/goods/${id}`)
export const likeGoods = (id) => request.post(`/api/goods/${id}/like`)
export const unlikeGoods = (id) => request.post(`/api/goods/${id}/like`)
export const collectGoods = (id) => request.post(`/api/goods/collect/${id}`)
export const uncollectGoods = (id) => request.post(`/api/goods/collect/${id}`)

export const getCommentList = (targetType, targetId, sort = 'time') =>
  request.get(`/api/comment/list/${targetType}/${targetId}`, { params: { sort } })
export const getMyComments = () => request.get('/api/comment/my')
export const createComment = (data) => request.post('/api/comment/create', data)
export const deleteComment = (id) => request.delete(`/api/comment/${id}`)
export const likeComment = (id) =>
  request.post(`/api/comment/${id}/like`).catch((error) => {
    if (error?.response?.status === 404) {
      return request.post(`/api/comment/like/${id}`)
    }
    throw error
  })

export const getMaterialList = (params) => request.get('/api/material', { params })
export const getMaterialDetail = (id) => request.get(`/api/material/detail/${id}`)
export const downloadMaterial = (id) => request.get(`/api/material/download-file/${id}`)
export const likeMaterial = (id) => request.post(`/api/material/${id}/like`)
export const unlikeMaterial = (id) => request.post(`/api/material/${id}/like`)
export const collectMaterial = (id) => request.post(`/api/material/${id}/collect`)
export const uncollectMaterial = (id) => request.post(`/api/material/${id}/collect`)
export const checkMaterialLikeStatus = (id) => request.get(`/api/material/${id}/like-status`)
export const checkMaterialCollectStatus = (id) => request.get(`/api/material/${id}/collect-status`)
export const getMyMaterialLikes = () => request.get('/api/material/my/likes')
export const getMyMaterialCollects = () => request.get('/api/material/my/collects')
export const getMyMaterials = () => request.get('/api/material/my')
export const getUserMaterials = (userId) => request.get(`/api/material/user/${userId}`)
export const deleteMaterial = (id) => request.delete(`/api/material/delete/${id}`)

export const startPomodoro = (studyType) => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo'))
  return request.post('/api/study/pomodoro/start', { studyType })
}
export const endPomodoro = (recordId, duration, studyType) => {
  return request.post('/api/study/pomodoro/end', { recordId, duration, studyType })
}
export const clockIn = () => request.post('/api/study/clock-in')
export const getClockInfo = () => request.get('/api/study/clock-info')
export const getStudyStats = () => request.get('/api/study/stats')
export const getStudyTypeStats = () => request.get('/api/study/stats/type')
export const getStudyRecords = (startDate, endDate) => request.get(`/api/study/records?startDate=${startDate}&endDate=${endDate}`)
export const getStudyTasks = () => request.get('/api/study/tasks')
export const createStudyTask = (data) => request.post('/api/study/tasks', data)
export const updateStudyTaskStatus = (id, data) => request.put(`/api/study/tasks/${id}/complete`, data)
export const deleteStudyTask = (id) => request.delete(`/api/study/tasks/${id}`)
export const getWeekRank = () => request.get('/api/study/rank/week')
export const getMonthRank = () => request.get('/api/study/rank/month')
export const getTotalRank = () => request.get('/api/study/rank/total')
export const getMyRank = () => request.get('/api/study/rank/my')
export const getAdminStudyStats = () => request.get('/api/study/admin/stats')
export const getAdminStudyRecords = () => request.get('/api/study/admin/records')
export const getAdminMaterialList = () => request.get('/api/admin/materials')
export const updateMaterialStatus = (id, status) => request.put(`/api/admin/materials/${id}/status`, { status })
export const adminDeleteMaterial = (id) => request.delete(`/api/admin/materials/${id}`)
export const getAdminCommentList = () => request.get('/api/admin/comments')
export const adminDeleteComment = (id) => request.delete(`/api/admin/comments/${id}`)

// 课表管理
export const getScheduleCourses = (week) => request.get('/api/schedule', { params: { week } })
export const getScheduleCourseDetail = (id) => request.get(`/api/schedule/${id}`)
export const createScheduleCourse = (data) => request.post('/api/schedule', data)
export const updateScheduleCourse = (id, data) => request.put(`/api/schedule/${id}`, data)
export const deleteScheduleCourse = (id) => request.delete(`/api/schedule/${id}`)
export const ocrSchedule = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/schedule/ocr', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
}

// 校园活动
export const getActivityList = (params) => request.get('/api/activities', { params })
export const getActivityDetail = (id) => request.get(`/api/activities/${id}`)
export const createActivity = (data) => request.post('/api/activities', data)
export const updateActivity = (id, data) => request.put(`/api/activities/${id}`, data)
export const deleteActivity = (id) => request.delete(`/api/activities/${id}`)
export const signupActivity = (id, data) => request.post(`/api/activities/${id}/signup`, data)
export const cancelActivitySignup = (id) => request.post(`/api/activities/${id}/cancel`)
export const getMyActivities = () => request.get('/api/activities/my')
export const getSignedActivities = () => request.get('/api/activities/signed')

// 管理员 - 活动管理
export const getAdminActivityList = () => request.get('/api/admin/activities')
export const adminDeleteActivity = (id) => request.delete(`/api/admin/activities/${id}`)
export const getAdminActivitySignups = () => request.get('/api/admin/activity-signups')
export const adminDeleteActivitySignup = (id) => request.delete(`/api/admin/activity-signups/${id}`)

// AI 职业测评相关
export const careerEvaluate = (data) => request.post('/api/ai/career-evaluate/public', data)
export const getCareerReports = () => request.get('/api/ai/career-reports')
export const getCareerReportById = (id) => request.get(`/api/ai/career-report/${id}`)

// AI 模拟面试相关
export const generateInterviewQuestion = (data) => request.post('/api/ai/interview/generate-question', data)
export const evaluateInterviewAnswer = (data) => request.post('/api/ai/interview/evaluate-answer', data)
export const generateInterviewSummary = (data) => request.post('/api/ai/interview/generate-summary', data)

// 校园性格测评相关
export const analyzeCampusPersonality = (data) => request.post('/api/ai/campus-personality/analyze', data)

// 学习习惯诊断相关
export const analyzeStudyHabits = (data) => request.post('/api/ai/study-habit/analyze', data)

// AI 成长计划生成器相关
export const generateGrowthPlan = (data) => request.post('/api/ai/growth-plan/generate', data)

// AI 简历优化相关
export const uploadResume = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/resume/upload', formData)
}

export const analyzeResume = (data) => request.post('/api/ai/resume/analyze/public', data)

export const analyzeResumeWithFile = (file, targetPosition) => {
  const formData = new FormData()
  formData.append('file', file)
  if (targetPosition) {
    formData.append('targetPosition', targetPosition)
  }
  return request.post('/api/resume/analyze', formData)
}

// 生成完整面试评价
export const generateInterviewEvaluation = (data) => request.post('/api/ai/interview/generate-evaluation', data)

// 面试聊天接口
export const interviewChat = (data) => {
  // 如果后端接口不存在，返回模拟数据
  return request.post('/api/ai/interview/chat', data).catch(() => ({
    code: 200,
    data: `很好！这个回答很到位。接下来我们聊聊下一个话题...`
  }))
}

// 面试评价接口
export const evaluateInterview = (data) => {
  // 如果后端接口不存在，返回模拟数据
  return request.post('/api/ai/interview/evaluate', data).catch(() => ({
    code: 200,
    data: null
  }))
}