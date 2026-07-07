# AI Resume Platform

AI Resume Platform 是一个面向求职场景的 AI 简历优化与模拟面试 Agent 平台。系统围绕“简历解析、JD 分析、岗位匹配、简历优化、模拟面试、答案评估、报告生成”构建完整求职训练闭环，并引入 Agent 编排和 RAG 知识检索增强大模型输出质量。

## 核心功能

- 用户注册、登录与 JWT 鉴权
- 简历文本录入、PDF / Word 文件上传与文本解析
- 简历版本管理、AI 诊断、AI 优化与版本回滚
- JD 创建、解析、关键词提取与岗位要求分析
- 简历与岗位匹配分析，生成匹配分数和优化建议
- 模拟面试会话、题目生成、回答提交、AI 评分与反馈
- Agent 全流程编排：JD 分析 -> 简历诊断 -> 简历优化 -> 面试题生成
- RAG 知识库增强：简历最佳实践、常见岗位要求、技术/行为面试题库
- 前端可视化工作台，支持简历、JD、Agent、面试、报告等模块

## 技术架构

### 总体架构

```text
┌──────────────────────────────────────────────────────────────┐
│                         Vue 3 Frontend                        │
│  Login / Dashboard / Resume / JD / Agent / Interview / Report │
└───────────────────────────────┬──────────────────────────────┘
                                │ Axios + JWT
┌───────────────────────────────▼──────────────────────────────┐
│                    Spring Boot 3 REST API                     │
│ Controller -> Service -> Mapper -> MySQL                      │
│ Unified Result / Global Exception / Knife4j OpenAPI           │
└───────────────┬─────────────────────┬────────────────────────┘
                │                     │
┌───────────────▼──────────────┐      │
│        Agent Orchestrator     │      │
│ JD Agent / Resume Agent       │      │
│ Interview Agent / Eval Agent  │      │
└───────────────┬──────────────┘      │
                │                     │
┌───────────────▼──────────────┐      │
│         RAG Retrieval         │      │
│ Document Loader / Splitter    │      │
│ Embedding / Vector Store      │      │
└───────────────┬──────────────┘      │
                │                     │
┌───────────────▼──────────────┐      ┌▼───────────────────────┐
│ OpenAI-compatible Model API   │      │ MySQL / Redis / MQ      │
│ Qwen or other compatible LLM  │      │ Business data / Cache   │
└──────────────────────────────┘      └────────────────────────┘
```

### 前端架构

前端位于 `frontend/`，使用 Vue 3 + Vite + Element Plus 构建单页应用。

```text
frontend
├─ src
│  ├─ api          API 请求封装，按业务模块拆分
│  ├─ components   通用组件，例如 Markdown 渲染组件
│  ├─ router       Vue Router 路由与登录守卫
│  ├─ utils        Axios 实例、请求/响应拦截器
│  └─ views        页面视图
├─ package.json
└─ vite.config.js
```

前端页面模块：

| 页面 | 功能 |
| --- | --- |
| Login | 用户登录、注册 |
| Dashboard | 首页工作台 |
| Resume | 简历上传、解析、优化、版本管理 |
| Jd | JD 创建、解析、管理 |
| Agent | 一键运行 Agent 全流程 |
| Interview | 模拟面试、题目展示、回答提交 |
| Report | 匹配分析、面试反馈和综合报告 |

前端请求通过 `frontend/src/utils/request.js` 统一封装 Axios，自动携带 `localStorage` 中的 JWT token，并在 401 时跳转登录页。

### 后端架构

后端位于 `src/main/java/com/sweettest2/airesumeplatform`，采用 Spring Boot 3 + MyBatis-Plus 分层架构。

```text
backend
├─ controller      REST API 控制层
├─ service         业务接口
├─ service/impl    业务实现
├─ mapper          MyBatis-Plus 数据访问层
├─ entity          数据库实体
├─ agent           Agent 编排上下文与节点
├─ rag             RAG 文档加载、切分、检索、向量存储
├─ config          Web、Redis、RabbitMQ、Knife4j、AI 模型配置
└─ common          统一返回、异常处理、JWT 工具、常量
```

后端核心技术：

| 分类 | 技术 |
| --- | --- |
| Web 框架 | Spring Boot 3.2 |
| 数据访问 | MyBatis-Plus |
| 数据库 | MySQL |
| 缓存/扩展 | Redis |
| 消息队列/扩展 | RabbitMQ |
| 鉴权 | JWT |
| 文档解析 | Apache PDFBox、Apache POI |
| API 文档 | Knife4j / OpenAPI |
| AI 调用 | OkHttp / RestTemplate，兼容 OpenAI Chat Completions 格式 |
| 前端 | Vue 3、Vite、Element Plus、Axios、Vue Router |

### Agent 架构

Agent 模块位于 `src/main/java/com/sweettest2/airesumeplatform/agent`。

```text
agent
├─ orchestrator
│  └─ AgentOrchestrator.java
├─ context
│  ├─ AgentContext.java
│  └─ GeneratedQuestion.java
└─ node
   ├─ AgentNode.java
   ├─ JdAnalysisAgent.java
   ├─ ResumeAgent.java
   ├─ InterviewAgent.java
   └─ EvaluationAgent.java
```

Agent 全流程：

```text
输入简历 + 输入 JD
        │
        ▼
JD 分析 Agent：提取岗位职责、硬技能、软技能、关键词
        │
        ▼
简历 Agent：结合 JD 和 RAG 知识进行简历诊断与优化
        │
        ▼
面试 Agent：生成技术题、行为题、追问方向和期望得分点
        │
        ▼
评估 Agent：对用户回答进行评分、优缺点分析和改进建议
```

### RAG 架构

RAG 模块位于 `src/main/java/com/sweettest2/airesumeplatform/rag`，知识库资源位于 `src/main/resources/kb`。

```text
rag
├─ loader       文档加载
├─ splitter     文本切分
├─ embedding    文本向量化
├─ store        内存向量存储，支持余弦相似度检索
└─ retriever    统一检索入口，向量检索失败时降级关键词检索
```

知识库内容：

| 文件 | 内容 |
| --- | --- |
| resume-best-practices.txt | 简历撰写与优化最佳实践 |
| jd-common-roles.txt | 常见岗位 JD 和能力要求 |
| interview-questions-tech.txt | 技术面试题知识库 |
| interview-questions-behavioral.txt | 行为面试题知识库 |

RAG 检索流程：

```text
用户问题 / 当前任务上下文
        │
        ▼
EmbeddingService 生成 query embedding
        │
        ▼
VectorStoreService 进行 TopK 相似度检索
        │
        ▼
检索结果拼接到 Prompt
        │
        ▼
大模型生成增强后的分析、优化或面试反馈
```

如果未配置 `AI_API_KEY` 或 embedding 调用失败，系统会降级为关键词检索，保证核心流程仍可运行。

### 数据库设计

数据库初始化脚本位于 `src/main/resources/schema.sql` 和 `src/main/resources/db/init.sql`。

核心表：

| 表名 | 作用 |
| --- | --- |
| user | 用户账号、密码、邮箱、手机号等信息 |
| resume | 简历主表，保存原始内容、结构化数据、当前版本、文件地址 |
| resume_version | 简历版本表，保存每次优化后的版本和变更记录 |
| job_description | JD 表，保存岗位名称、公司、JD 原文、解析结果和关键词 |
| interview_session | 模拟面试会话表，保存用户、简历、JD、轮次、状态、总分 |
| interview_question | 面试题表，保存题目、类型、难度、期望得分点 |
| interview_answer | 面试回答表，保存用户回答、评分、优缺点、建议和参考答案 |
| analysis_report | 分析报告表，保存匹配分数、优化建议、JD 分析、面试总结 |

主要关系：

```text
user 1 - N resume
user 1 - N job_description
resume 1 - N resume_version
user 1 - N interview_session
interview_session 1 - N interview_question
interview_session 1 - N interview_answer
resume + job_description -> analysis_report
```

### API 模块

| 模块 | 接口前缀 | 说明 |
| --- | --- | --- |
| 用户 | `/api/user` | 注册、登录、获取用户信息 |
| 简历 | `/api/resume` | 上传、解析、查询、优化、删除、版本管理 |
| JD | `/api/jd` | 创建、查询、解析、更新、删除 JD |
| 报告 | `/api/report` | 生成和查询分析报告 |
| 匹配分析 | `/api/match` | 简历与 JD 匹配分析 |
| 面试 | `/api/interview` | 面试会话、题目、回答评估、报告 |
| Agent | `/api/test/agent` | Agent 全流程和单步骤测试接口 |
| AI 测试 | `/api/test/ai` | 大模型连通性测试 |

Knife4j 文档地址：

```text
http://localhost:8081/doc.html
http://localhost:8081/swagger-ui.html
```

## 本地运行

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8+
- 可选：Redis、RabbitMQ

### 1. 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS ai_resume DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

然后执行：

```text
src/main/resources/schema.sql
```

或：

```text
src/main/resources/db/init.sql
```

### 2. 配置环境变量

复制 `.env.example`，按需配置：

```text
DB_USERNAME=root
DB_PASSWORD=your_db_password
JWT_SECRET=replace_with_a_secret_key_at_least_32_chars_long
AI_API_KEY=your_api_key_here
AI_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
AI_MODEL_NAME=qwen-plus
```

### 3. 启动后端

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

后端默认运行在：

```text
http://localhost:8081
```

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在：

```text
http://localhost:5173
```

## 上传 GitHub 前注意事项

- 不要提交 `.env`、真实 API Key、数据库密码、JWT 私钥等敏感信息。
- 不要提交 `frontend/node_modules/`、`frontend/dist/`、`target/`、`uploads/`。
- `uploads/` 中可能包含用户简历文件，公开仓库前必须排除。
- 生产环境建议将 Redis、RabbitMQ、文件存储和向量库替换为更稳定的托管服务或持久化实现。

