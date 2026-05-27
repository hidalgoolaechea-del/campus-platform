# 前端 Frontend

Vue 3 + Vite 前端应用。

## 技术栈

- Vue 3（Composition API）
- Vite 构建工具
- Vue Router 路由管理
- Pinia 状态管理
- SCSS 样式

## 目录结构

```
frontend/
├── index.html             # 入口 HTML
├── package.json           # 依赖配置
├── vite.config.js         # Vite 配置
└── src/
    ├── main.js            # 应用入口
    ├── App.vue            # 根组件
    ├── api/               # API 请求封装
    │   ├── index.js       # 接口定义
    │   └── mock.js        # Mock 数据
    ├── router/
    │   └── index.js       # 路由配置
    ├── store/
    │   └── user.js        # 用户状态管理
    ├── config/
    │   └── backend.js     # 后端地址配置
    ├── utils/             # 工具函数
    │   ├── auth.js        # 认证工具
    │   ├── request.js     # Axios 封装
    │   └── ...
    ├── styles/
    │   └── index.scss     # 全局样式
    ├── components/        # 公共组件
    │   ├── common/        # 通用组件
    │   ├── comment/       # 评论组件
    │   ├── study/         # 学习组件
    │   └── ui/            # UI 组件
    └── views/             # 页面视图
        ├── Layout.vue     # 布局框架
        ├── home/          # 首页
        ├── user/          # 登录、注册、个人主页
        ├── post/          # 帖子发布与详情
        ├── goods/         # 二手商品
        ├── material/      # 学习资料
        ├── study/         # 学习打卡
        ├── ai/            # AI 职业规划
        ├── message/       # 消息通知
        └── admin/         # 管理后台
```

## 页面路由

| 路径 | 页面 | 说明 |
|------|------|------|
| `/` | Home | 首页 |
| `/login` | Login | 登录 |
| `/register` | Register | 注册 |
| `/profile` | Profile | 个人主页 |
| `/user/:id` | UserProfile | 用户主页 |
| `/publish` | Publish | 发布帖子 |
| `/post/:id` | PostDetail | 帖子详情 |
| `/goods` | Goods | 二手商品列表 |
| `/goods/:id` | GoodsDetail | 商品详情 |
| `/material` | MaterialList | 学习资料列表 |
| `/material/:id` | MaterialDetail | 资料详情 |
| `/material/publish` | MaterialPublish | 发布资料 |
| `/study` | Study | 学习打卡 |
| `/study/clock` | StudyClock | 番茄钟 |
| `/study/rank` | StudyRank | 排行榜 |
| `/study/stats` | StudyStats | 学习统计 |
| `/ai/test` | CampusPersonalityTest | 性格测试 |
| `/ai/career` | CareerEvaluate | 职业测评 |
| `/ai/growth` | GrowthPlanGenerator | 成长规划 |
| `/ai/interview` | InterviewSimulator | 模拟面试 |
| `/ai/study-habit` | StudyHabitTest | 学习习惯测试 |
| `/message` | Message | 消息中心 |
| `/admin` | Admin | 管理后台 |
