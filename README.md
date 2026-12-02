# 逐梦智能应用生成 项目说明

逐梦智能应用生成是一个通过自然语言生成前端应用的 AI 代码生成平台。用户在 Web 页面中输入需求，系统通过流式 AI 对话生成 HTML 页面或 Vue 项目，提供实时预览、代码质量检查、部署、下载和应用管理能力。项目当前同时包含一个可直接运行的 Spring Boot 单体后端，以及按领域拆分的 Spring Cloud/Dubbo 微服务工程。

## 1. 项目目标

- 将自然语言需求转换为可运行的前端页面或 Vue 项目。
- 通过 SSE 将模型输出和工具调用过程实时推送到前端。
- 生成代码后执行代码解析、质量检查和 Vue 项目构建。
- 管理用户创建的应用、聊天记录、精选应用和管理员数据。
- 为生成结果提供静态预览、部署地址和 ZIP 下载。
- 采集 AI 模型调用次数、Token、响应时间和错误信息，并通过 Prometheus/Grafana 展示。

## 2. 总体架构

```mermaid
flowchart LR
    Browser[浏览器 Vue 3 前端]
    Vite[Vite 开发服务器 / 反向代理]
    API[Spring Boot 主应用<br/>/api : 8123]
    User[用户与权限模块]
    App[应用与聊天记录模块]
    Workflow[LangGraph4j 代码生成工作流]
    AI[LangChain4j<br/>OpenAI / DashScope 模型]
    Parser[代码解析器与文件保存器]
    Builder[Vue 项目构建器]
    Static[静态预览与部署目录]
    MySQL[(MySQL<br/>user / app / chat_history)]
    Redis[(Redis<br/>Session / Cache / Chat Memory)]
    COS[(腾讯云 COS<br/>封面与截图对象存储)]
    Selenium[Selenium + WebDriver<br/>网页截图]
    Prometheus[Prometheus]
    Grafana[Grafana 看板]

    Browser --> Vite --> API
    API --> User
    API --> App
    App --> Workflow
    Workflow --> AI
    Workflow --> Parser
    Parser --> Builder
    Builder --> Static
    API --> Static
    User --> MySQL
    App --> MySQL
    API --> Redis
    API --> COS
    Static --> Selenium
    Selenium --> COS
    API --> Prometheus
    Prometheus --> Grafana
```

### 2.1 代码生成工作流

```mermaid
flowchart TD
    Start([用户提示词]) --> Image[图片素材收集]
    Image --> Enhance[提示词增强]
    Enhance --> Route[生成类型路由]
    Route --> Generate[代码生成]
    Generate --> Quality[代码质量检查]
    Quality -->|检查失败| Generate
    Quality -->|HTML| End([返回生成结果])
    Quality -->|Vue 项目| Build[执行 npm 构建]
    Build --> End

    Image -.并发工作流.-> Content[内容图片]
    Image -.并发工作流.-> Illustration[插画]
    Image -.并发工作流.-> Diagram[Mermaid 架构图]
    Image -.并发工作流.-> Logo[Logo]
    Content --> Aggregate[图片聚合]
    Illustration --> Aggregate
    Diagram --> Aggregate
    Logo --> Aggregate
    Aggregate --> Enhance
```

生产代码使用 `CodeGenWorkflow` 作为完整工作流，同时保留 `CodeGenConcurrentWorkflow` 和 `CodeGenSubgraphWorkflow` 用于并发图片采集、子图编排和实验验证。质量检查失败时会回到代码生成节点，Vue 项目通过后进入项目构建节点，HTML 结果直接结束工作流。

## 3. 功能模块

### 3.1 用户端

| 模块 | 功能 |
| --- | --- |
| 用户认证 | 注册、登录、登出、获取当前登录用户 |
| 应用创建 | 输入提示词创建应用并进入 AI 对话页 |
| AI 对话生成 | 使用 SSE 接收模型输出、工具调用信息和完成事件 |
| 实时预览 | 在应用对话页查看生成的网站效果 |
| 应用管理 | 查看、修改名称、删除自己的应用 |
| 应用部署 | 将生成结果发布到静态目录并返回访问地址 |
| 代码下载 | 下载本人应用的源代码 ZIP 包 |
| 精选应用 | 分页浏览管理员设置的精选应用 |
| 聊天历史 | 查看应用对应的历史对话记录 |

### 3.2 管理端

- 用户分页查询和删除。
- 应用分页查询、详情查看、编辑、删除和精选设置。
- 聊天记录分页查询。
- 基于 `ADMIN` 角色的接口权限控制。

### 3.3 AI 生成能力

- 根据提示词规划图片素材。
- 调用图片搜索、插画、Mermaid 图表和 Logo 工具。
- 自动判断生成类型，目前支持 HTML 和 Vue 项目。
- 生成单文件 HTML 或多文件 Vue 项目。
- 通过文件读写、目录读取、文件修改、文件删除等工具支持后续对话修改项目。
- 对生成结果执行代码质量检查，必要时自动重新生成。

### 3.4 平台支撑能力

- Redis Session、缓存和 LangChain4j 聊天记忆。
- MySQL 持久化用户、应用和聊天记录。
- 腾讯云 COS 保存应用封面、截图等对象。
- Selenium 对部署后的页面截图。
- Spring Boot Actuator、Micrometer、Prometheus 和 Grafana 监控模型调用。
- Knife4j/OpenAPI 接口文档。
- 用户级 AI 请求限流和统一异常处理。

## 4. 技术选型

| 层次 | 技术 | 用途 |
| --- | --- | --- |
| 前端框架 | Vue 3 + TypeScript | 构建用户端和管理端页面 |
| 前端构建 | Vite 7 | 本地开发、代理和生产构建 |
| UI | Ant Design Vue 4 | 表单、表格、弹窗和布局组件 |
| 前端状态 | Pinia | 登录用户状态管理 |
| 前端通信 | Axios、EventSource、Fetch | REST 请求和 SSE 流式请求 |
| 后端框架 | Spring Boot 3.5.x | Web API、依赖注入和运行管理 |
| AI 编排 | LangChain4j 1.1.x、LangGraph4j 1.6.0-rc2 | 模型调用、工具调用和状态工作流 |
| 模型接入 | OpenAI Spring Boot Starter、阿里 DashScope SDK | 对接大语言模型和推理模型 |
| 响应式流 | Project Reactor | 生成内容的 Flux 流式处理 |
| 数据访问 | MyBatis-Flex | MySQL 查询、分页和实体映射 |
| 数据库 | MySQL | 业务数据持久化 |
| 缓存与会话 | Redis、Redisson、Spring Session、Caffeine | 会话、缓存、限流和聊天记忆 |
| 文件存储 | 腾讯云 COS | 图片、封面和截图存储 |
| 网页渲染 | Selenium、WebDriverManager | 页面截图和渲染验证 |
| 监控 | Actuator、Micrometer、Prometheus、Grafana | 健康检查和 AI 模型指标 |
| 微服务治理 | Spring Cloud Alibaba、Dubbo、Nacos | 微服务版本中的服务注册与 RPC |
| 文档与测试 | Knife4j、JUnit 5、Spring Boot Test | API 文档和自动化测试 |

## 5. 目录结构

```text
ai-code-zero/
├── src/main/java/com/xiaozhang/aicodezero/  # 可直接运行的主应用后端
│   ├── controller/                          # REST、SSE、静态资源接口
│   ├── service/                             # 用户、应用、聊天、截图和下载服务
│   ├── ai/                                  # AI 服务、模型路由、工具和流式消息
│   ├── langgraph4j/                         # 代码生成工作流、节点、状态和工具
│   ├── core/                                # 代码解析器、文件保存器、生成门面
│   ├── model/                               # DTO、实体、VO 和枚举
│   ├── mapper/                              # MyBatis-Flex Mapper
│   ├── config/                              # Redis、COS、模型和 JSON 配置
│   ├── monitor/                             # AI 模型 Prometheus 指标
│   └── ratelimter/                          # 用户级限流切面和配置
├── src/main/resources/
│   ├── application.yml                      # 主应用配置
│   ├── prompt/                               # AI 系统提示词
│   ├── mapper/                               # MyBatis XML
│   └── static/                               # 流式工作流测试页面
├── zhang-ai-code-zero-frontend/             # Vue 3 前端
│   └── src/
│       ├── pages/                            # 首页、对话、编辑、登录和管理页面
│       ├── components/                       # 全局头部、卡片、预览和弹窗组件
│       ├── api/                              # OpenAPI 生成的接口封装
│       ├── router/                           # 前端路由
│       ├── stores/                           # Pinia 状态
│       └── request.ts                        # Axios 实例
├── ai-code-microservice/                    # 微服务拆分工程
│   ├── ai-code-common/                       # 公共异常、工具、COS 和基础能力
│   ├── ai-code-model/                        # 公共实体、DTO、VO 和枚举
│   ├── ai-code-client/                       # Dubbo 内部服务接口
│   ├── ai-code-app/                          # 应用和聊天业务服务
│   ├── ai-code-user/                         # 用户业务服务
│   ├── ai-code-ai/                           # AI 模型与提示词服务
│   └── ai-code-screenshot/                   # 网页截图服务
├── sql/create_table.sql                     # MySQL 建表脚本
├── prometheus.yml                            # Prometheus 抓取配置
└── grafana/ai_model_grafana_config.json     # AI 模型监控看板
```

## 6. 主要接口

主应用默认使用上下文路径 `/api`，端口为 `8123`。

| 路径 | 说明 |
| --- | --- |
| `POST /api/user/register` | 用户注册 |
| `POST /api/user/login` | 用户登录并建立 Session |
| `GET /api/user/get/login` | 获取当前登录用户 |
| `POST /api/user/logout` | 用户登出 |
| `POST /api/app/add` | 创建应用 |
| `GET /api/app/chat/gen/code` | 使用 SSE 流式生成代码 |
| `POST /api/app/deploy` | 部署应用并返回访问 URL |
| `GET /api/app/download/{appId}` | 下载应用源代码 ZIP |
| `POST /api/app/my/list/page/vo` | 查询我的应用 |
| `POST /api/app/good/list/page/vo` | 查询精选应用 |
| `GET /api/chatHistory/app/{appId}` | 查询应用聊天记录 |
| `GET /api/static/{deployKey}/**` | 访问部署后的静态资源 |
| `GET /api/health/` | 健康检查 |
| `GET /api/workflow/execute-flux` | 流式执行工作流测试接口 |

完整接口参数和响应结构以 Knife4j/OpenAPI 生成结果为准。

## 7. 关键业务流程

### 7.1 创建并生成应用

1. 前端调用 `/app/add` 创建应用，后端保存应用基本信息。
2. 前端进入 `/app/chat/:id`，通过 `EventSource` 请求 `/app/chat/gen/code`。
3. 后端加载应用上下文和聊天记录，执行 LangGraph4j 工作流。
4. 工作流调用模型和图片工具，经过类型路由后生成 HTML 或 Vue 项目文件。
5. 代码质量检查通过后，Vue 项目执行构建，HTML 结果直接进入可预览状态。
6. 后端通过 SSE 发送文本片段、工具执行结果和 `done` 事件，前端更新对话与预览区域。

### 7.2 部署与预览

1. 用户在对话页点击部署。
2. 后端根据生成类型定位代码目录，Vue 项目使用构建产物 `dist`。
3. 系统生成部署标识并映射静态资源路径。
4. 前端打开返回的部署 URL，必要时由 Selenium 访问页面并上传截图到 COS。

### 7.3 后续修改

后续对话会将应用 ID 作为工具记忆标识。AI 可以读取目录和文件，使用文件写入、修改、删除工具更新生成项目，再通过流式响应向用户展示变更过程。

## 8. 本地运行

### 8.1 环境要求

- JDK 21。
- Maven  Wrapper 或 Maven 3.9+。
- Node.js 22+ 和 npm。
- MySQL 8.x、Redis 6.x 以上。
- 需要使用 AI 生成功能时配置模型 API Key。
- 需要截图功能时准备可用的 Chrome/Chromedriver 环境。

### 8.2 初始化数据库

执行 `sql/create_table.sql` 创建 `zhang_ai_code_zero` 数据库及业务表，并根据本机环境修改 `src/main/resources/application.yml` 中的 MySQL 和 Redis 连接信息。

### 8.3 启动后端

```bash
./mvnw spring-boot:run
```

Windows 环境使用：

```powershell
.\\mvnw.cmd spring-boot:run
```

后端默认地址为 `http://localhost:8123/api`，Knife4j 通常可通过 `/doc.html` 访问。

### 8.4 启动前端

```bash
cd zhang-ai-code-zero-frontend
npm install
npm run dev
```

前端开发服务器通过 `vite.config.ts` 将 `/api` 代理到后端。也可以通过 `VITE_API_BASE_URL` 指定后端地址。

### 8.5 构建与测试

```bash
./mvnw test
cd zhang-ai-code-zero-frontend
npm run type-check
npm run build
```

微服务版本在 `ai-code-microservice` 目录下执行 Maven 多模块构建，运行时需要额外准备 Nacos 和 Dubbo 相关配置。

## 9. 配置与部署注意事项

- `application.yml` 当前包含本地数据库连接示例，生产环境应通过环境变量或配置中心注入凭据。
- Redis 同时承担 Session、缓存和聊天记忆，生产部署应启用密码、持久化和高可用策略。
- COS、模型 API Key、部署目录和截图浏览器参数需要按部署环境配置。
- 生成目录由应用 ID 和生成类型组成，部署服务需要保证目录权限和静态资源隔离。
- SSE 连接需要经过网关或反向代理时，关闭响应缓冲并提高超时时间。
- AI 请求已配置用户级限流，模型供应商和业务网关仍应设置整体配额。
- 微服务工程和根目录单体工程存在重复领域代码，选择一种运行形态时应统一数据库、缓存、对象存储和服务发现配置。

## 10. 监控指标

主应用暴露 Actuator 指标和 Prometheus 端点，可采集以下维度：

- `ai_model_requests_total`：模型调用次数及成功/失败状态。
- `ai_model_tokens_total`：输入、输出和总 Token 消耗。
- `ai_model_response_duration_seconds`：模型响应耗时。
- `ai_model_errors_total`：错误率及错误类型。

Prometheus 使用 `prometheus.yml` 抓取后端指标，Grafana 导入 `grafana/ai_model_grafana_config.json` 可查看调用趋势、Token 分布、响应时间、应用/用户排行和错误分析。

## 11. 测试范围

后端测试位于 `src/test/java`，覆盖代码解析器、AI 代码生成门面、生成类型路由、LangGraph4j 工作流、图片工具和网页截图工具。前端提供 TypeScript 类型检查、ESLint 和 Vite 生产构建检查。涉及真实模型、MySQL、Redis、COS 或浏览器的测试需要准备对应外部依赖。

