# success-hospital

医院管理系统 monorepo：Spring Boot 后端 + Vue 2 前端。

## 目录结构

```
success-hospital/
├── backend/          # Spring Boot API（端口 8091）
├── fronted/          # Vue 2 前端（开发端口 8090，代理 /api → 8091）
├── docker-compose.yml
└── README.md
```

## 环境要求

- JDK 8+
- Maven 3.6+
- Node.js 14–17（推荐 14 或 16）
- MySQL 5.7+
- Redis（缓存与号源）

## 后端启动

```bash
cd backend
# 配置 src/main/resources/application.yml 中的数据库与 Redis
mvn spring-boot:run
```

默认端口：**8091**。数据库脚本：`backend/sql/database.sql`。

## 前端启动

```bash
cd fronted
npm install
npm run serve
```

开发访问：**http://localhost:8090**。API 通过 `/api` 代理到后端，PDF 导出使用 `VUE_APP_PDF_BASE`（见 `fronted/.env.development`）。

## Docker（可选）

根目录 `docker-compose.yml` 可启动 MySQL、Redis 与应用容器；需先构建 `backend` 并放置 JAR。
