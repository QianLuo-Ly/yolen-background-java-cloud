# 📋 更新日志

---

## v1.6.4 `2026-07-29`

### 🔒 安全漏洞修复
- 🔒 批量修复 7 个 CVE 安全漏洞：commons-lang/l3、commons-compress、commons-beanutils、grpc、protobuf、lz4-java 升级至修复版本

### 🧹 代码治理
- 🧹 11 个工具类统一命名规范：XxxUtil → XxxUtils

---

## v1.6.3 `2026-07-28`

### 🔐 认证模块
- 🔐 JWT 双Token有效期分离：AccessToken 30分钟 + RefreshToken 7天，轮转机制真正生效

### 🏗️ 架构升级
- 🏗️ JDK 17 → JDK 21 升级，启用虚拟线程，应用 Pattern Matching 及 Sequenced Collections 新特性

### 🧹 代码治理
- 🧹 移除与 commons-lang3/Hutool 重复的工具方法及依赖，累计净减 553 行代码

---

## v1.6.2 `2026-07-24`

### 🏗️ 架构治理
- 🏗️ 创建 PageQuery 分页查询抽象基类，全量分页接口统一重构
- 🧹 DTO/VO 命名规范落地，AI 模块 ChatRequest 规范治理
- 🏗️ 新增部门管理 + 数据权限，枚举/注释规范统一

### 🐳 部署与运维
- 🐳 启动脚本健康检查增强：start.sh/start.cmd 改为轮询 /actuator/health 确认服务就绪，替代固定时长等待

---

## v1.6.1 `2026-07-22`

### 🔐 认证模块
- 🔧 JwtProperties 新增 refreshToken 过期时间配置，网关过滤器同步适配
- 🧹 缓存 Key 前缀配置优化，统一纳管

### ⏰ 系统模块
- ⏰ 新增系统定时任务支持：@EnableScheduling + SystemScheduledTask 定时任务框架

### 🌐 国际化
- 🌐 新增 i18n 国际化支持：基于 Spring MessageSource + Accept-Language 请求头自动切换中英文
- 🏗️ 创建 MessageKey 接口，ResultCodeEnum 实现该接口，消息键类型安全化
- 🏗️ 创建 I18nUtil 工具类（@Component + 构造器注入），提供静态 getMessage 门面
- 🏗️ 创建 I18nConfig 配置类：自动扫描 classpath*:i18n/*.properties 发现资源包，多模块零配置接入
- 🔧 Locale 解析多策略：?lang=en 查询参数 → Accept-Language 请求头 → zh_CN 默认
- 📦 i18n 资源包按领域拆分：error（状态码）、exception（异常消息），支持中英双语
- 🔄 GlobalExceptionHandler 全局异常处理器全面迁移至 I18nUtil，所有框架级消息实现国际化
- 🧹 消除 @PostConstruct 静态字段注入模式，改用 Spring 构造器注入

---

## v1.6.0 `2026-07-20`

### 🏗️ 模块重构
- 🏗️ 中间件模块拆分：Elasticsearch/RocketMQ/Redisson 配置与工具类迁至新模块 yolen-middleware
- 🧹 Framework 模块依赖瘦身：移除 ES/RocketMQ/Redisson 相关配置和工具类，剔除分布式锁及消息队列依赖
- ➕ yolen-ai、yolen-auth、yolen-system 模块新增 yolen-middleware 依赖
- 🔧 Framework 补充 Spring WebMvc 依赖以支持 WebMvcConfigurer
- 🔒 修复 CVE-2025-48924：commons-lang3 升级至修复版本
- 🧹 commons-lang 2.x 全局排除回退：因 Seata 运行时依赖 NestableRuntimeException，排除导致启动失败
- 📝 补充 commons-lang 保留注释，标注 Seata 依赖关联

### 🤖 AI 模块
- 🤖 新增手搓 Agent Demo（HandCraftedAgent），纯循环调用 LLM 实现，不依赖任何 AI 框架
- 🔧 实现两个工具：获取当前时间 + 数学表达式计算，支持多轮对话与工具调用结果回传继续推理
- 📐 添加极简表达式解析器，支持加减乘除和括号运算

### 🐳 部署与运维
- 🐳 启动脚本增强：自动创建日志目录，日志重定向到文件方便排查；通过端口+窗口标题双重方式杀旧进程
- 🛑 停止脚本重构：新增按端口及窗口标题杀进程操作，改进提示信息明确日志存放位置
- ☸️ K8s 配置适配本机环境：移除集群内部 Nacos/PostgreSQL/Redis 部署配置，指向 host.docker.internal，网关改用 LoadBalancer 类型
- 🛠️ gradlew 脚本优化：优先使用本地 Gradle 避免下载

### 📝 文档与配置
- 📝 README 核心特性更新：Java 类数 166→168，模块数 7→8；新增 .gitignore 忽略注解处理器生成目录
- 📝 文档版本号从 1.5.0 统一更新至 1.6.0
- 📝 架构文档模块统计重算：总类数 158→169，各模块文件数同步更新
- 📝 技术选型表新增 commons-lang3（3.18.0）条目
- 📝 架构文档新增 yolen-middleware 模块描述

---

## v1.5.1 `2026-07-17`

### 🧹 依赖与构建治理
- 🧹 Nacos 配置治理：删除本地 nacos-config 重复文件，配置仍从 Nacos 服务器拉取
- 🏗️ Framework 依赖瘦身：剔除重复工具库透传，AOP/EasyExcel 改为 implementation
- 🔗 API 模块依赖解耦：移除 compileOnly framework，@Mask 脱敏注解迁至 common
- 🔒 修复 CVE-2025-31672：EasyExcel 传递的 poi-ooxml 升级至修复版本

### ⚡ 构建优化
- 🧹 Maven → Gradle 迁移收尾：清理配置文件、部署脚本、CI/CD 中的 Maven 残留
- ⚡ 启用 Gradle 配置缓存，加速增量构建
- 🔧 IDEA 委托 Gradle 构建，消除冗余 out 编译目录

### 📝 文档更新
- 📝 部署文档同步更新：产物路径修正为 Gradle 输出格式，移除已过时的 TODO 注释

---

## v1.5.0 `2026-07-16`

### 🏗️ 构建迁移
- 🏗️ Maven → Gradle 构建迁移：根构建脚本、多模块统一 BOM 管理、依赖透传治理
- 🔧 Gradle 9.6.1 Wrapper 升级，IDEA 面板原生支持
- 🧹 移除 Gradle `-plain.jar`，boot 模块仅保留可执行 JAR
- 📝 Gradle 构建文件补充完整注释

---

## v1.4.1 `2026-07-14`

### 🔐 认证与安全
- 🔐 JWT 增强：Token 新增 username 字段，网关解析并透传 `X-Username` 头至下游服务
- 🛡️ 登录递进锁定：失败 5 次触发锁定，锁定时长按轮次递进（5 分钟 → 10 分钟 → 30 分钟 → 1 小时封顶），登录成功后自动清零

### 🚨 异常处理
- 🚨 全局异常兜底：新增 405/400/415/404/413 五类 HTTP 异常统一处理

### 🧹 代码优化
- 🧹 序列化器与 WebMvc 配置代码结构优化

### 🐳 部署
- 🐳 部署脚本补全 yolen-ai 服务启停，网关端口修正为 9000

---

## v1.4.0 `2026-07-13`

### 🏗️ 分布式事务
- 🏗️ 集成 Seata 2.5.0 分布式事务 AT 模式
- 🗄️ Flyway 新增 undo_log 表迁移脚本
- 🔧 Seata 注册模式统一为 file 直连
- 🧹 Gateway 排除 Seata 依赖，网关不参与分布式事务
- 🔌 Seata 数据源代理开关化，支持按需启用

### ⚡ 服务容错
- ⚡ 集成 Sentinel 服务容错：启动即接入本地 Dashboard
- 🔀 Sentinel Dashboard 管理入口：流量监控 & 熔断降级配置可视化

### 📊 监控与链路追踪
- 📊 集成 Prometheus 指标采集 + Grafana 可视化面板
- 📈 Actuator 暴露 prometheus 端点，Micrometer 注册全局
- 🔍 集成 Micrometer Tracing + Zipkin 链路追踪：请求自动上报，traceId 注入日志，docker-compose 同步新增 Zipkin 服务（:9411）

### 🐳 部署与运维
- 🐳 docker-compose 所有微服务新增内存限制（Gateway/Auth/System 上限 512M，AI 上限 1G）
- ☸️ k8s 补全基础设施部署（Nacos、PostgreSQL、Redis），新增 AI 模块 HPA

---

## v1.3.3 `2026-07-11`

### 🔍 Elasticsearch
- 🔐 Elasticsearch 9.4.3 适配 HTTPS：协议从 http 切换为 https，配置自签名证书信任（TrustAll + NoopHostnameVerifier）
- 🔑 ES 账号密码配置化：支持 Basic Auth 认证，环境变量 `ES_USERNAME` / `ES_PASSWORD` 可覆盖
- 🧹 HC client5 5.5+ API 适配：弃用 `ClientTlsStrategyBuilder.build()`，改用 `buildAsync()`
- ♻️ ES 连接池资源管理：`PoolingAsyncClientConnectionManager` 通过 `@PreDestroy` 显式关闭，避免资源泄漏

---

## v1.3.2 `2026-07-10`

### 🗄️ 数据库
- 🗃️ Flyway 迁移脚本整合：10 个碎片脚本（V1.0.0~V1.0.9）合并为单一 `V2.0.0__baseline.sql`，baseline-version 调整为 0
- 👥 种子数据完善：3 个测试用户（admin / ops / tourist）对应 3 个角色（超级管理员/运营管理员/游客）
- 🗄️ 新增字典表结构（sys_dict + sys_dict_data）+ 10 个字典类型 + 31 条字典数据种子

### 📝 注释规范
- 📝 全量注释规范治理：7 个模块 134+ 个 Java 文件逐一审查，补齐缺失方法 Javadoc
- 🧹 Javadoc 三段式规范化：描述与 @param/@return/@throws 之间不留空行（framework 模块批量修复 75 处）
- 📋 新增 javadoc-spec Skill：类头注释、方法注释、字段注释、行内注释等 7 大类规范沉淀
- 📝 全项目字段注释整改：7 个模块约 40 个文件，310 处字段补齐 `/** */` 注释 + 字段间空行
- 🧹 注释规范补充：枚举成员字段、内部静态类字段统一纳入 `/** */` 注释覆盖范围

### 📚 文档重构
- 🏛️ 架构图重构：Mermaid 按 subgraph 三层分层（网关层 / 服务层 / 基础设施层），去除冗余连接标签
- 🗃️ ER 图按业务域拆分：系统权限域 + AI 对话域，表名去除 `_entity` 后缀
- 📚 文档结构精简：`02-Development.md` 并入 `02-Deployment.md`，四篇缩三篇
- 📝 ER 图补字典表、avatar 字段、路由图同步更新

### 🖼️ 用户头像
- 🖼️ sys_user 表新增 avatar 字段（Flyway V2.1.0），实体/VO/DTO 同步跟进
- 📝 个人中心接口支持更新头像：先调文件上传拿 URL，再随个人信息提交
- 🗂️ 新增 WebMvcConfig 映射 /file/download/**，头像可直接通过 URL 访问
- 🔓 安全白名单 + 网关放行 /file/download/**，头像无需登录即可访问

### 🔍 Elasticsearch & RocketMQ
- 🔍 集成 Elasticsearch 9.4.3：官方 Java API Client，支持索引管理、文档 CRUD、全文搜索
- 🛠️ 新增 ElasticsearchUtil 工具类：封装常用 ES 操作，构造器注入
- ⚙️ ElasticsearchConfig 配置类：支持 Basic Auth 认证，启动时自动检测连接状态
- 🩺 RocketMQConfig 连接检测：启动时 TCP 探测 NameServer，控制台打印连接状态

---

## v1.3.1 `2026-07-09`

### 🏗️ 基础设施升级
- 🏗️ Nacos 升级至 3.2.2，Docker 镜像版本同步更新
- 🐳 Redis 镜像更新至 8-alpine
- 🌐 网关端口 8080 → 8081，避免与 Nacos Console 冲突

### 🧹 代码治理
- 🧹 硬编码治理：统一使用 StringUtils 常量替代魔法字符串
- 🗄️ MyBatis-Plus 分页插件自动识别数据库方言，不再硬编码 DbType

### 🤖 AI 模块
- 🗃️ AI 对话持久化：新增会话与消息实体、Mapper 及 Flyway 建表脚本
- 🤖 AI 会话管理重构：接口标准化、实现类分层、双存储策略（Redis + DB）
- 🤖 AI 智能标题：首条消息自动摘要，异步 AI 生成精简标题

### 📝 文档更新
- 📝 架构文档同步更新

---

## v1.3.0 `2026-07-08`

### 🤖 AI 模块
- 🤖 新增 AI 聊天模块（yolen-ai），SSE 流式调用大模型 API，支持多轮对话
- 🛡️ AI 模块启动报错修复：排除冲突自动配置、接口统一返回、补充注释
- 🏗️ AI 模块代码规范化：服务层 IService/ServiceImpl 标准化、实体继承 BaseEntity

### 📊 功能增强
- 📊 新增 Excel 导出接口，支持用户/角色/菜单导出及敏感字段自动脱敏

### 🧹 代码治理
- 🧹 代码清理：TreeUtils 泛型重构、移除废弃工具类、修复空值检查
- 🔧 修复网关 CORS 拦截及 SSE 流式响应解析异常

---

## v1.2.2 `2026-07-07`

### 🗄️ 数据库迁移
- 🗄️ 数据库从 MySQL 切换到 PostgreSQL，全面适配 PostgreSQL 语法与类型
- 🚀 Flyway 升级至 12.10.0，解决 PostgreSQL 18.4 兼容问题
- 🩹 种子数据改用 `WHERE NOT EXISTS` 幂等插入，消除 `ON CONFLICT` 对主键约束的依赖
- 🗃️ 新增数据库迁移 V1.0.4，自动修复因旧表缺失的主键约束与序列
- 🐛 修复 Flyway checksum 校验失败问题

### 🗺️ 日志功能
- 🗄️ 新增登录日志记录，登录时自动记录 IP 与地理位置
- 🗺️ 集成高德逆地理编码 API，坐标转为省市区街道
- ⚡ 登录日志异步写入，不影响登录主流程

### 🔧 网关治理
- 🔧 网关路由治理：修复路由配置，清理无效白名单

### 📝 文档更新
- 📝 文档更新：MySQL 相关描述全部替换为 PostgreSQL

---

## v1.2.1 `2026-07-06`

### 🔧 功能优化
- 🕐 时间序列化全局配置：统一日期格式，消除前端显示的 `T` 分隔符
- 🗄️ 种子数据完善：补充用户、菜单、角色等种子数据的审计字段
- 🌳 菜单树接口：新增树形菜单接口，后端递归构建树结构，同级按排序字段升序

### 🔒 安全增强
- 🔒 用户数据脱敏：手机号、邮箱等敏感字段序列化时自动脱敏（手机号 → `138****5678`，邮箱 → `zh****@qq.com`）

### 🏗️ 模块治理
- 📦 API 模块依赖补充，支撑框架注解在接口模块的编译
- 🐛 修复 RPC 与网关路由冲突：微服务注册模式收敛，避免网关误路由

---

## v1.2.0 `2026-07-03`

### 🗄️ 数据库与配置
- 🗄️ 数据库版本迁移：引入迁移工具，启动即自动建表，告别手动执行 SQL
- 🛡️ 应用健康检查端点收紧权限，敏感信息需登录查看
- 🐳 容器编排配置清理，数据库初始化由迁移工具接管
- 🧹 实体类注解统一替换，整体风格一致

### 🧩 模块拆分
- 🧩 **模块拆分**：公共模块拆分为"纯工具"层（零框架依赖）+ "框架基础设施"层（配置/异常/拦截器/安全等）
- 📦 公共工具层精简为核心依赖，极轻量
- 🔗 工具类包路径归整，归属更清晰
- 📝 文档同步模块拆分后的结构变化
- 🔧 公共配置归属调整，各归其位
- 📦 统一响应体去除文档注解依赖，公共层彻底零框架

### 🚀 部署脚本
- 🚀 Windows 启停脚本：新增 `deploy/start.cmd`（一键后台启动）+ `deploy/stop.cmd`（一键停止），双击即用

### 🔒 安全加固
- 🛡️ 安全加固：修复跨域配置的安全违规组合，改为明确域名白名单
- 🔒 登录接口新增防暴力破解限流机制
- 🔐 日志输出自动屏蔽密码、手机号等敏感字段值

### 🧹 代码优化
- 🐛 修复文档注解版本冲突导致接口文档 500 错误
- 🐛 补充校验注解编译依赖
- 📦 逻辑删除枚举归属调整，供所有业务模块共用
- ⏱️ 权限缓存过期时间独立配置，角色变更后自动生效
- 🔧 认证配置统一纳管，消除重复配置
- ⚡ 操作审计拦截器性能优化（缓存反射结果）
- 🧹 缓存读取类型规范化
- 🔄 BeanConvertUtil 语义化重命名：`toVO()` → `convert()`，`toList()` → `convertList()` 等
- 🧹 角色/菜单变更后主动清理缓存，实时生效，无需等待过期
- 🔗 角色分配接口 REST 风格优化
- ⚡ 网关访问日志性能优化（跳过判断 O(1) 查表）
- 🧹 访问日志级别判断消除魔法数字，改用标准枚举

---

## v1.1.0 `2026-07-02`

### 🏗️ 架构调整
- 🗄️ 多数据库合并为单库，统一管理
- ⚙️ 公共配置提取至统一配置文件，一处修改全局生效
- 🔧 网关适配新版 Spring Cloud，组件重命名 & 配置前缀迁移
- 🔌 配置中心接入机制适配新版声明式导入
- 🔍 网关排除不必要自动配置（数据源、ORM、缓存等非网关组件）
- 📋 配置中心配置文件体系完善，各模块配置各司其职
- 🔒 类型安全配置改造：全量消除魔法字符串，改用强类型配置绑定 + IDE 元数据提示
- 🔧 RPC 框架依赖版本锁定，统一管理
- 📖 API 文档统一升级为 OpenAPI 3 规范

### 🔐 安全与网关
- 🛡️ 网关 XSS 过滤器：对请求参数进行 XSS 清洗
- 🔐 文件上传后缀白名单配置化管理
- 🔐 安全白名单各服务独立管理，避免公共配置覆盖
- 🔧 安全框架适配新版 API（废弃匹配器 → 新模式匹配器）

### 🐛 问题修复
- 🐛 修复 Redis 空密码连接异常
- 🐛 补充数据库驱动依赖
- 🐛 修复网关组件命名冲突
- 🐛 压制配置中心客户端冗余日志

### 📝 文档与工具
- 📚 部署文档新增启动前必备步骤和服务启动顺序
- 📝 网关访问日志：记录请求方法/路径/状态码/耗时
- 🗑️ 逻辑删除枚举化，告别硬编码 0/1
- 📨 消息队列工具类：统一消息发送入口
- 📊 全局异常处理日志格式统一

---

## v1.0.0 `2026-07-01`

### 🎉 项目骨架
- 🎉 项目骨架：Java 17 + Spring Boot 3 + Spring Cloud 微服务分布式架构
- 🧩 模块拆分：公共工具、RPC 接口、网关鉴权、认证服务、系统服务

### 🔐 认证鉴权
- 🔐 认证鉴权：JWT 无状态认证 + 网关 Token 校验
- 🔌 RPC 通信：跨服务远程调用，统一接口定义在 API 模块

### 🗄️ 数据与缓存
- 🗄️ 数据层：ORM 框架 + 逻辑删除 + 自动填充 + 分页插件
- ⚡ 缓存与锁：Redis + 分布式锁 + 统一 Key 前缀管理
- ⚙️ 配置中心：服务注册 & 配置中心，远程优先 + 本地兜底

### 🛠️ 工具与基础设施
- 🛠️ 18 个通用工具类：加解密、密码编码、对象转换、日期、文件上传、HTTP、ID生成、IP、JSON、JWT、分页、二维码、缓存、分布式锁、请求、Spring上下文、字符串、树结构
- 🚦 统一响应：`Result<T>` + `PageResult<T>` + 枚举错误码 + 全局异常拦截
- 🔐 权限控制：自定义注解 + AOP 切面，基于缓存校验
- 📋 业务枚举：用户状态、菜单类型、角色状态
- 🔍 SQL 监控：操作审计 + 慢 SQL 告警 + 自动填充
- 🎨 启动美化：自定义 Banner 打印
- 📖 API 文档：在线调试，OpenAPI 3 规范
- 📁 文件上传：后缀白名单校验 + 大小限制配置化
- 🌳 树形工具：通用树结构构建，支持菜单、组织等递归场景
- 🔢 ID 生成：雪花算法增强，兼容前端精度
- 🔒 数据加密：对称加解密 + 密码编码
- 📱 二维码生成，支持自定义 Logo 叠加
- 🗄️ 数据库初始化脚本（幂等，含种子数据）

### 📝 工程规范
- 📝 按模块独立输出日志
- 🧹 代码规范：全量方法文档注释、消除硬编码、强类型配置、可变参数外置
- 📚 文档体系：README 门面 + 架构/部署/更新日志三篇
