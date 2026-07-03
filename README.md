# Digital Garden — AI 知识花园

Spring Boot 3 + Vue 3 前后端分离项目：双向链接笔记、Neo4j 知识图谱、pgvector 语义搜索、AI 标签/摘要/每日回顾。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.3、JPA、Neo4j、Redis、MinIO、JWT |
| 前端 | Vue 3、Vite、Pinia、TipTap、D3.js、Tailwind |
| 数据 | PostgreSQL + pgvector、Neo4j、Redis |

## 快速开始

### 1. 启动基础设施

```bash
docker compose up -d
```

服务：PostgreSQL `5432`、Neo4j `7474/7687`、Redis `6379`、MinIO `9000/9001`。

在 MinIO 控制台创建 bucket：`digital-garden-attachments`。

### 2. 配置 AI（可选）

设置环境变量（兼容 OpenAI / DeepSeek / 通义等 OpenAI 格式 API）：

```bash
set AI_API_KEY=sk-xxx
set AI_BASE_URL=https://api.openai.com/v1
```

未配置时：笔记 CRUD、图谱、登录仍可用；语义搜索与 AI 功能会提示未配置。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认 `http://localhost:8080`，开发配置见 `application-dev.yml`。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`。

## 项目结构

```
digital-garden/
├── backend/          # Spring Boot API
├── frontend/         # Vue 3 SPA
├── docker/           # Nginx 配置
├── docker-compose.yml
└── README.md
```

## 主要 API

- `POST /auth/register`、`POST /auth/login`
- `GET/POST/PUT/DELETE /notes`
- `POST /notes/search/semantic`
- `GET /graph/nodes`、`GET /graph/path?from=&to=`
- `POST /ai/tags`、`POST /ai/summary`
- `GET /reviews/today`

## 与原规划差异（已修正）

1. **移除 Spring AI Milestone 依赖**，改用 `AiClient` + RestTemplate 调用 OpenAI 兼容接口，避免 Maven 拉包失败。
2. **统一 `is_deleted` 字段映射**，JPA 与 SQL 一致。
3. **向量参数**通过 `VectorUtils.toPgVector()` 转为 PostgreSQL vector 字符串。
4. **异步链接解析**独立为 `LinkSyncService`，避免 `@Async` 同类调用失效。
5. **Neo4j** 创建笔记时同步 `User-[:OWNS]->Note`。
6. **前端布局**：登录/编辑/图谱等页使用 `hideLayout`，避免双重侧边栏。

## 答辩演示建议

1. 注册登录 → 创建 3 篇笔记，用 `[[标题]]` 互链  
2. 打开知识图谱 → 拖拽节点、路径发现  
3. 语义搜索自然语言查询  
4. 每日回顾生成 AI 问题  
