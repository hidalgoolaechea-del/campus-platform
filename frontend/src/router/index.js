import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/Home.vue'),
        meta: { title: '首页', module: '首页', modulePath: '/', showBack: false, showNavigator: false }
      },
      {
        path: 'goods',
        name: 'Goods',
        component: () => import('@/views/goods/Goods.vue'),
        meta: { title: '二手市场', module: '二手市场', modulePath: '/goods', showBack: false }
      },
      {
        path: 'goods/detail/:id',
        name: 'GoodsDetail',
        component: () => import('@/views/goods/GoodsDetail.vue'),
        meta: { title: '商品详情', module: '二手市场', modulePath: '/goods' }
      },
      {
        path: 'post/detail/:id',
        name: 'PostDetail',
        component: () => import('@/views/post/PostDetail.vue'),
        meta: { title: '帖子详情', module: '首页', modulePath: '/' }
      },
      {
        path: 'publish',
        name: 'Publish',
        component: () => import('@/views/post/Publish.vue'),
        meta: { title: '发布', module: '首页', modulePath: '/', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', module: '个人中心', modulePath: '/profile', requiresAuth: true }
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/admin/Admin.vue'),
        meta: { title: '管理后台', module: '管理后台', modulePath: '/admin', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/Message.vue'),
        meta: { title: '私信', module: '消息中心', modulePath: '/message', requiresAuth: true }
      },
      {
        path: 'message/:id',
        name: 'MessageDetail',
        component: () => import('@/views/message/Message.vue'),
        meta: { title: '私信', module: '消息中心', modulePath: '/message', requiresAuth: true }
      },
      {
        path: 'user/:id',
        name: 'UserProfile',
        component: () => import('@/views/user/UserProfile.vue'),
        meta: { title: '用户主页', module: '社交主页', modulePath: '/profile' }
      },
      {
        path: 'material',
        name: 'MaterialList',
        component: () => import('@/views/material/MaterialList.vue'),
        meta: { title: '学习资料', module: '学习资料', modulePath: '/material', showBack: false }
      },
      {
        path: 'material/publish',
        name: 'MaterialPublish',
        component: () => import('@/views/material/MaterialPublish.vue'),
        meta: { title: '发布资料', module: '学习资料', modulePath: '/material', requiresAuth: true }
      },
      {
        path: '/material/detail/:id',
        name: 'MaterialDetail',
        component: () => import('@/views/material/MaterialDetail.vue'),
        meta: { title: '资料详情', module: '学习资料', modulePath: '/material' }
      },
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('@/views/schedule/Schedule.vue'),
        meta: { title: '课表管理', module: '课表管理', modulePath: '/schedule', requiresAuth: true }
      },
      {
        path: 'activities',
        name: 'ActivityList',
        component: () => import('@/views/activity/ActivityList.vue'),
        meta: { title: '校园活动', module: '校园活动', modulePath: '/activities' }
      },
      {
        path: 'activities/detail/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/activity/ActivityDetail.vue'),
        meta: { title: '活动详情', module: '校园活动', modulePath: '/activities' }
      },
      {
        path: 'activities/create',
        name: 'ActivityCreate',
        component: () => import('@/views/activity/ActivityCreate.vue'),
        meta: { title: '发起活动', module: '校园活动', modulePath: '/activities', requiresAuth: true }
      },
      {
        path: 'ai/career-evaluate',
        name: 'CareerEvaluate',
        component: () => import('@/views/ai/CareerEvaluate.vue'),
        meta: { title: 'AI 职业测评', module: '生涯规划', modulePath: '/ai/career-evaluate' }
      },
      {
        path: 'ai/interview-simulator',
        name: 'InterviewSimulator',
        component: () => import('@/views/ai/InterviewSimulator.vue'),
        meta: { title: 'AI 模拟面试', module: '生涯规划', modulePath: '/ai/career-evaluate' }
      },
      {
        path: 'ai/campus-personality-test',
        name: 'CampusPersonalityTest',
        component: () => import('@/views/ai/CampusPersonalityTest.vue'),
        meta: { title: '校园性格&社交适配测评', module: '生涯规划', modulePath: '/ai/career-evaluate' }
      },
      {
        path: 'ai/study-habit-test',
        name: 'StudyHabitTest',
        component: () => import('@/views/ai/StudyHabitTest.vue'),
        meta: { title: '学习习惯与自律能力诊断', module: '生涯规划', modulePath: '/ai/career-evaluate' }
      },
      {
        path: 'ai/growth-plan-generator',
        name: 'GrowthPlanGenerator',
        component: () => import('@/views/ai/GrowthPlanGenerator.vue'),
        meta: { title: 'AI专属校园成长计划生成器', module: '生涯规划', modulePath: '/ai/career-evaluate' }
      }
    ]
  },
  {
    path: '/study',
    name: 'Study',
    component: () => import('@/views/study/Study.vue'),
    meta: { title: '学习中心', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '注册' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园智友` : '校园智友'
  
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.meta.requiresAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.requiresAdmin && role !== 'admin') {
    next('/')
    return
  }
  
  next()
})

export default router
