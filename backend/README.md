# 后端 Backend

Spring Boot 2.7.18 + MyBatis 后端服务。

## 技术栈

- Spring Boot 2.7.18
- MyBatis
- JWT 认证
- H2 数据库（开发）/ MySQL（生产）

## 目录结构

```
backend/
├── pom.xml                    # Maven 项目配置
├── sql/                       # 生产环境 SQL 修复脚本
│   └── fix_prod_schema.sql
└── src/
    └── main/
        ├── java/com/campus/
        │   ├── CampusApplication.java   # 启动入口
        │   ├── config/                  # 配置（CORS、拦截器、异常处理）
        │   ├── controller/             # 控制器层
        │   ├── service/                # 业务逻辑层
        │   ├── mapper/                 # MyBatis 数据访问层
        │   ├── entity/                 # 实体类
        │   └── utils/                  # 工具类（JWT、Result）
        └── resources/
            ├── mapper/                 # MyBatis XML 映射
            ├── sql/                    # 数据库初始化 SQL
            │   └── like_collect_reconcile.sql
            └── application.yml         # 应用配置

```

## 模块说明

| 层 | 包 | 说明 |
|------|------|------|
| Controller | `controller/` | REST API 端点，共 16 个控制器 |
| Service | `service/` | 业务逻辑接口与实现 |
| Mapper | `mapper/` | MyBatis 数据访问接口 |
| Entity | `entity/` | 数据实体类，共 17 个 |
| Config | `config/` | CORS、JWT 拦截器、全局异常处理 |
| Utils | `utils/` | JWT 工具、统一返回结果 |

## 主要 API 模块

- `/api/user/*` — 用户注册、登录、个人资料
- `/api/post/*` — 社区帖子
- `/api/goods/*` — 二手商品
- `/api/material/*` — 学习资料
- `/api/study/*` — 学习打卡、排行榜
- `/api/ai/*` — AI 职业规划（豆包AI）
- `/api/comment/*` — 评论
- `/api/message/*` — 消息通知
- `/api/follow/*` — 关注系统
- `/api/admin/*` — 管理后台
