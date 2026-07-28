# 🏛️ 01-Architecture — 架构设计

## 整体架构

```mermaid
graph TB
    Client["🖥️ Client"]

    subgraph GW["网关层"]
        Gateway["🌐 Gateway :9000"]
    end

    subgraph SVC["服务层"]
        Auth["🔐 yolen-auth :9001"]
        System["⚙️ yolen-system :9002"]
        AI["🤖 yolen-ai :9003"]
    end

    subgraph INFRA["基础设施"]
        Nacos["📋 Nacos :8848"]
        PG[("🗄️ PostgreSQL")]
        Redis[("⚡ Redis :6379")]
        Zipkin["🔍 Zipkin :9411"]
    end

    Client --> Gateway
    Gateway --> Auth
    Gateway --> System
    Gateway --> AI
    Auth <--> System

    Auth --> PG
    System --> PG
    AI --> PG
    Auth --> Redis
    System --> Redis
    AI --> Redis
    Auth -.-> Nacos
    System -.-> Nacos
    AI -.-> Nacos
    Auth -.-> Zipkin
    System -.-> Zipkin
```

## 📦 模块职责

### 模块总览（189 个 Java 类）

| 模块 | 端口 | 文件数 | 职责 |
|------|------|--------|------|
| **yolen-common** | — | 16 | 纯工具包（零框架依赖）：8 个工具类 + 2 个公共枚举 + 统一响应体（Result / PageResult）+ PageQuery 分页基类 + ExcelUtils 等 |
| **yolen-framework** | — | 35 | 框架基础设施：9 个配置类（含 JWT / Druid / MyBatis / Sentinel / Amap 等）+ 4 种业务异常 + 全局异常处理 + 权限注解/AOP + 3 个 MyBatis 拦截器 + 审计日志 + 启动 Banner + 文件上传 + 静态资源映射 + 数据脱敏 + JWT 过滤器 + Flyway 迁移脚本 |
| **yolen-middleware** | — | 5 | 中间件集成模块：Elasticsearch / RocketMQ / Redisson 的配置与工具封装 |
| **yolen-api** | — | 9 | Dubbo RPC 接口定义（`UserRpcService`、`SysRoleRpcService`、`SysUserRpcService`）+ DTO + VO + SysUserPageQuery |
| **yolen-gateway** | 9000 | 7 | `AuthGlobalFilter`（JWT 鉴权）+ `AccessLogFilter`（访问日志）+ `XssFilter`（XSS 清洗）+ `GatewayProperties` 配置类 + 全局异常兜底 |
| **yolen-auth** | 9001 | 8 | 登录/退出 + 刷新令牌（`IAuthService`）+ 异步登录日志记录（`LoginLogAsyncService`）+ `AsyncConfig` 线程池配置 + Dubbo RPC 暴露 `UserRpcServiceImpl` |
| **yolen-system** | 9002 | 89 | 菜单 CRUD、角色管理、部门管理、用户角色分配、角色菜单分配、权限查询、登录日志查询、Excel 导出、系统定时任务；7 个 Service 接口 + 7 个 Impl + Dubbo RPC 暴露 `SysRoleRpcServiceImpl` + 分页查询统一重构 + 数据权限支持 |
| **yolen-ai** | 9003 | 20 | AI 对话（SSE 流式调用大模型 API），MyBatis-Plus IService 规范会话管理，Redis 缓存对话上下文，智能异步标题生成，DB+Redis 双存储策略 |

## 🔧 技术选型

| 类别 | 技术 | 版本 | 用途 |
|------|------|------|------|
| 基础框架 | Spring Boot | 3.5.16 | 应用框架 |
| 基础框架 | JDK | 21 | 运行时 + 虚拟线程 |
| 构建工具 | Gradle | 9.6.1 | 构建打包 |
| 微服务治理 | Spring Cloud + Alibaba | 2025.0.3 / 2025.0.0.0 | 服务注册/配置/网关 |
| 注册 & 配置 | Nacos | — | 服务发现 + 配置中心 |
| RPC 通信 | Apache Dubbo | 3.3.6 | 跨服务远程调用 |
| ORM | MyBatis-Plus | 3.5.16 | 数据库操作 + 分页 + 逻辑删除 |
| 数据库 | PostgreSQL | — | 关系型存储 |
| 缓存 & 锁 | Redis + Redisson | 4.6.1 | 缓存 + 分布式锁 |
| 连接池 | Druid | 1.2.28 | 连接池 + SQL 监控 + 防火墙 |
| 认证 | JWT (jjwt) | 0.13.0 | 无状态令牌 |
| 接口文档 | SpringDoc | 2.8.17 | OpenAPI 文档 |
| 工具库 | Hutool | 5.8.44 | 文件/加密/JSON/HTTP 客户端等 |
| 工具库 | commons-lang3 | 3.18.0 | 增强字符串/反射/类操作 |
| 服务容错 | Sentinel | — | 流量控制、熔断降级 |
| 消息队列 | RocketMQ | 2.3.6 | 分布式消息 |
| 搜索引擎 | Elasticsearch | 9.4.3 | 全文搜索 + 日志分析 |
| 指标采集 | Prometheus + Micrometer | — | JVM / CPU / 内存 / GC / HTTP 指标 |
| 链路追踪 | Micrometer Tracing + Zipkin | — | 分布式链路追踪，traceId 自动注入日志 |
| 可视化监控 | Grafana | — | Prometheus 数据源可视化面板 |

## 🔗 调用链路

### 🔑 登录认证

```mermaid
sequenceDiagram
    participant C as 🖥️ 客户端
    participant G as 🌐 Gateway
    participant A as 🔐 yolen-auth
    participant R as ⚡ Redis
    participant S as ⚙️ yolen-system
    participant M as 🗺️ 高德API

    C->>G: POST /auth/login (含经纬度)
    Note over G: 白名单放行
    G->>A: 转发请求
    A->>A: BCryptUtil 校验密码
    alt 密码错误
        A-->>C: 400 用户名或密码错误
    else 账号禁用
        A-->>C: 403 账号已被禁用
    else 校验通过
        A->>A: JwtUtil 签发 Token
        A->>R: 缓存 Token
        A->>S: Dubbo RPC 获取权限
        S-->>A: 权限标识集合
        A->>R: 缓存权限集合
        A-->>C: Token + 用户信息
        Note over A: ⚡ 异步记录登录日志（不阻塞响应）
        par 异步线程
            A->>M: 逆地理编码（坐标 → 省市区街道）
            M-->>A: 地理位置
            A->>S: Dubbo RPC 保存登录日志
        end
    end
```

### 📡 业务请求（需鉴权）

```mermaid
sequenceDiagram
    participant C as 🖥️ 客户端
    participant G as 🌐 Gateway
    participant S as ⚙️ 下游服务

    C->>G: GET /system/menu<br/>Authorization: Bearer xxx
    G->>G: 校验 Bearer Token
    alt Token 无效/过期
        G-->>C: 401 未授权
    else Token 有效
        G->>G: 解析用户 ID
        Note over G: 写入 X-UserId Header
        G->>S: 路由转发（携带 Header）
        S-->>C: 返回业务数据
    end
```

### 🤖 AI 对话

```mermaid
sequenceDiagram
    participant C as 🖥️ 客户端
    participant G as 🌐 Gateway
    participant AI as 🤖 yolen-ai
    participant LLM as 🧠 大模型 API
    participant DB as 🗄️ PostgreSQL
    participant R as ⚡ Redis

    C->>G: POST /ai/sessions
    G->>AI: 创建会话
    AI->>DB: 持久化会话记录
    AI->>R: 缓存会话信息
    AI-->>C: {"sessionId": "xxx"}

    C->>G: POST /ai/chat?sessionId=xxx&message=你好
    Note over G: 白名单放行（无需鉴权）
    G->>AI: 转发请求
    AI->>R: 拉取历史消息上下文
    AI->>AI: 组装消息列表
    AI->>LLM: POST /chat/completions (SSE)
    LLM-->>AI: 逐 Token 流式推送
    AI-->>C: SSE 事件流（逐字推送）
    Note over AI,DB: 异步：增量保存对话
    AI->>DB: 持久化消息到数据库
    AI->>R: 缓存消息到 Redis
```

## 🗃️ 数据模型

> 数据库变更由 Flyway 管理，迁移脚本位于 `yolen-framework/src/main/resources/db/migration/`，启动时自动执行。

所有表统一在 **yolen_cloud** 单库下：`sys_user`（含 dept_id 部门归属）+ `sys_dept`（4 个种子部门：YoLen科技/研发部/运营部/测试部）+ `sys_audit_log`（审计）+ `sys_menu`（22 条菜单树）+ `sys_role`（3 个角色，含 data_scope 数据权限）+ `sys_user_role` + `sys_role_menu` + `sys_login_log`（登录日志）+ `sys_dict`（10 个字典类型）+ `sys_dict_data`（31 条字典数据）+ `ai_session`（AI 对话会话）+ `ai_message`（AI 对话消息）

### 系统权限域

```mermaid
erDiagram
    sys_user ||--o{ sys_user_role : "拥有"
    sys_role ||--o{ sys_user_role : "被分配"
    sys_role ||--o{ sys_role_menu : "拥有"
    sys_menu ||--o{ sys_role_menu : "被分配"
    sys_user ||--o{ sys_login_log : "登录记录"

    sys_user {
        bigint id PK "自增主键"
        varchar username "用户名"
        varchar password "BCrypt密文"
        varchar nickname "昵称"
        varchar phone "手机号"
        varchar email "邮箱"
        int status "状态(0启用1禁用)"
        varchar avatar "头像URL"
    }

    sys_role {
        bigint id PK "自增主键"
        varchar role_name "角色名称"
        varchar role_code "角色编码"
        int status "状态(0启用1禁用)"
    }

    sys_menu {
        bigint id PK "自增主键"
        bigint parent_id "父菜单ID"
        varchar name "菜单名称"
        varchar path "路由路径"
        varchar icon "图标"
        int sort "排序"
        int type "类型(0目录1菜单2按钮)"
        varchar permission "权限标识"
    }

    sys_user_role {
        bigint id PK
        bigint user_id FK
        bigint role_id FK
    }

    sys_role_menu {
        bigint id PK
        bigint role_id FK
        bigint menu_id FK
    }

    sys_dict {
        bigint id PK "自增主键"
        varchar dict_name "字典名称"
        varchar dict_type "字典类型编码"
        int status "状态(0启用1禁用)"
    }

    sys_dict_data {
        bigint id PK "自增主键"
        varchar dict_type FK "字典类型编码"
        varchar label "字典标签"
        varchar value "字典值"
        int sort "排序"
    }

    sys_login_log {
        bigint id PK "自增主键"
        bigint user_id FK "用户ID"
        varchar username "用户名"
        varchar ip "登录IP"
        varchar location "地理位置（省市区街道）"
        varchar longitude "经度"
        varchar latitude "纬度"
        datetime login_time "登录时间"
    }
```

### AI 对话域

> `ai_session.user_id` 逻辑关联上图 `sys_user.id`

```mermaid
erDiagram
    ai_session ||--o{ ai_message : "包含消息"

    ai_session {
        bigint id PK "自增主键"
        varchar session_id "会话唯一标识（UUID）"
        varchar user_id "用户ID"
        varchar title "会话标题"
        datetime create_time "创建时间"
        datetime update_time "最后更新时间"
    }

    ai_message {
        bigint id PK "自增主键"
        varchar session_id FK "会话ID"
        varchar role "角色：system/user/assistant"
        text content "消息内容"
        datetime create_time "创建时间"
    }
```

## ⚙️ 配置分层

三层配置体系，公共项集中管理，各服务只保留独有内容：

- 🔹 **`application-common.yml` / `yolen-common.yaml`（公共层，位于 yolen-framework）**：数据库连接、MyBatis-Plus、Druid、JWT、BCrypt、Dubbo 注册、RocketMQ、Elasticsearch（HTTPS + Basic Auth）、Sentinel 服务容错、Micrometer + Prometheus 指标暴露、Zipkin 链路追踪（采样率 100%）、API 文档等
- 🔸 **`application.yml` / 服务专属 Nacos 配置**：端口、日志路径、Redis、Dubbo 应用名、安全白名单等服务独有内容
- 🟢 **`@ConfigurationProperties`（yolen-framework）**：`JwtProperties`、`CacheProperties`、`FileUploadProperties`、`AuditProperties`、`SlowSqlProperties`、`BCryptProperties`、`SecurityProperties`、`GatewayProperties`

> Nacos 配置导入格式：`spring.config.import: optional:nacos:{dataId}`（Spring Cloud 2025.0+ 要求显式声明 dataId）

### 🐳 容器编排

| 方案 | 文件 | 说明 |
|------|------|------|
| Docker Compose | `deploy/docker-compose.yml` | 一键启动全部中间件 + 微服务，含健康检查 + 资源限制 |
| Kubernetes | `deploy/k8s-deployment.yaml` | 完整部署清单：Nacos/PG/Redis + 4 个业务模块 + Prometheus/Grafana/Zipkin，配 HPA + ResourceQuota |

---

## 📚 文档导航

- [🏛️ 架构设计](./01-Architecture.md)
- [🚢 运维部署](./02-Deployment.md)
- [📋 更新日志](./03-Changelog.md)
- [🏠 返回首页](../README.md)
