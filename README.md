# 校园智友 Campus Smart Friend

智慧校园综合服务平台，为大学生提供一站式校园生活服务。

## 功能模块

| 模块 | 说明 |
|------|------|
| 社区帖子 | 校园动态发布与互动 |
| 二手商品 | 校园二手交易 |
| 学习资料 | 学习资源共享 |
| AI 职业规划 | 基于豆包AI的职业测评、成长规划、模拟面试 |
| 学习打卡 | 番茄钟计时、学习记录、排行榜 |
| 用户系统 | 注册登录、个人主页、关注系统 |
| 消息通知 | 评论、点赞等互动通知 |

## 技术架构

```
campus-platform/
├── backend/          # 后端 (Spring Boot 2.7 + MyBatis)
├── frontend/         # 前端 (Vue 3 + Vite)
└── .gitignore
```

- **后端**: Spring Boot 2.7.18 + MyBatis + JWT + H2/MySQL
- **前端**: Vue 3 + Vite + Vue Router + Pinia
- **AI**: 豆包 (DouBao) API 集成

## 快速启动

### 后端
```bash
cd backend
mvn spring-boot:run
```

### 前端
```bash
cd frontend
npm install
npm run dev
```
