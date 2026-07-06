# 📋 更新日志

---

## v1.2.1 `2026-07-06`

- 🕐 LocalDateTime 序列化全局配置：新增 `JacksonConfig`，统一 `yyyy-MM-dd HH:mm:ss` 格式，消除前端显示的 `T` 分隔符
- 🗄️ 种子数据完善：Flyway `V1.0.2__fix_seed_audit_fields.sql`，补充 `sys_user`/`sys_menu`/`sys_role` 种子数据的 `create_by` / `update_by` 审计字段
- 🌳 菜单树接口：新增 `GET /menu/tree`，后端递归构建树形结构（`children` 嵌套），同级按 `sort` 升序
- 🔒 用户数据脱敏：`SysUserRpcVO` 的 `phone` / `email` 字段添加 `@Mask` 注解，Jackson 序列化时自动脱敏（手机号 → `138****5678`，邮箱 → `zh****@qq.com`）
- 📦 yolen-api 依赖补充：新增 `yolen-framework`（`provided` 范围），支撑 `@Mask` 等框架注解在 API 模块的编译
- 🐛 修复 Dubbo `register-mode=all` 导致 Nacos 双注册冲突：改为 `register-mode: interface`，仅接口级注册，网关不再误路由到 Dubbo 端口

## v1.2.0 `2026-07-03`

- 🗄️ Flyway 数据库版本迁移：引入 `flyway-core` + `flyway-mysql`，`init.sql` 拆为 `db/migration/V1.0.0__init_schema.sql` + `V1.0.1__seed_data.sql`，启动即自动建表
- 🛡️ Actuator 端点收紧：移除 `metrics` 端点暴露，`health.show-details` 改为 `when-authorized`（需登录查看详情）
- 🐳 docker-compose 清理：移除已删除 `init.sql` 的 volume 挂载，MySQL 初始化由 Flyway 接管
- 🧹 Entity 去除 @Schema：BaseEntity + 5 个 Sys*Entity 的 `@Schema` 注解统一替换为 Javadoc 注释，与 Result/PageResult 风格一致
- 🚀 Windows 启停脚本：新增 `deploy/start.cmd`（一键后台启动）+ `deploy/stop.cmd`（一键停止），双击即用
- 🧩 **模块拆分**：`yolen-common` 拆分为 `yolen-common`（12 个纯工具类，零框架依赖）+ `yolen-framework`（37 个框架基础设施，含配置类/异常/拦截器/安全过滤器等）
- 📦 依赖精简：`yolen-common` 仅保留 jackson-databind、slf4j-api、mybatis-plus-annotation 等 6 个轻量依赖
- 🔗 引用修正：全量 `com.yolen.framework.util.*` → `com.yolen.common.util.*` 包路径迁移（DateUtils、JsonUtil、StringUtils 等归入 common）
- 🐛 修复 `swagger-annotations:2.2.28` 与 `springdoc-openapi:2.8.17`（swagger-api:2.2.47）版本不一致导致 `/v3/api-docs` 500 错误
- 🐛 修复 yolen-api 缺失 `jakarta.validation-api` 依赖导致 DTO 校验注解编译失败
- 📝 文档同步：架构设计、开发指南同步模块拆分后结构
- 🔧 `application-common.yml` 从 yolen-common 迁移至 yolen-framework（公共配置归属 Spring 模块，IDEA 恢复小绿叶图标）
- 🛡️ 安全加固：修复 CORS `allowCredentials: true` + `allowedOriginPatterns: "*"` 违规组合，改为明确域名列表（`localhost:*` / `*.yolen.com`）
- 🔒 防暴力破解：登录接口新增 Redis 计数限流，15 分钟内失败 5 次锁定 15 分钟，可通过 `cache.login-fail-*` 配置
- 📦 DeletedEnum 归属调整：从 `yolen-common` 迁移至 `yolen-framework`（供所有业务模块共用，`type-enums-package` 同步新增 `com.yolen.framework.enums`）
- ⏱️ 权限缓存 TTL 独立：权限缓存过期时间与 JWT 解耦（`cache.perm-ttl` 默认 1800s），角色变更后最多 30 分钟生效
- 🔧 JWT 配置统一：Gateway 移除本地 `jwt.*` 重复配置，统一由 Nacos `yolen-common.yaml` 管理
- ⚡ AuditLogInterceptor 性能优化：className→simpleName 加入 `ConcurrentHashMap` 缓存，消除每次增删改的 `Class.forName()` 反射开销
- 🧹 RedisUtil 类型规范：`JwtAuthenticationFilter.loadAuthorities()` `Object cached` → `String cached`，消灭不必要的 `.toString()`
- 📦 Result/PageResult 纯净化：移除 `io.swagger.v3.oas.annotations.media.Schema` 依赖，common 层彻底零框架依赖
- 🔄 BeanConvertUtil 语义化重命名：`toVO()` → `convert()`，`toList()` → `convertList()`，`toSet()` → `convertSet()`，`toPage()` → `convertPage()`
- 🧹 角色变更实时生效：`SysUserServiceImpl.assignRoles()` / `SysMenuServiceImpl.assignMenus()` 主动清理 Redis 权限缓存，无需等待 TTL 过期
- 🔗 REST 风格优化：`SysUserController.assignRoles` `POST /user/assignRoles?userId=X` → `PUT /user/{userId}/roles`
- ⚡ AccessLogFilter 性能优化：跳过扩展名判断改用 HashSet O(1) 查表
- 🧹 AccessLogFilter 日志级别判断消除魔法数字：`status >= 500/400` → `HttpStatus.Series.SERVER_ERROR/CLIENT_ERROR`
- 🔒 日志参数脱敏：新增 `SensitiveMaskUtil`，`SlowSqlInterceptor` / `AuditLogInterceptor` 中的 SQL 参数自动屏蔽密码、手机号等敏感字段值

## v1.1.0 `2026-07-02`

- 🗄️ 数据库合并：`yolen_auth` + `yolen_system` 合并为单库 `yolen_cloud`，统一由 `sql/init.sql` 管理
- ⚙️ 配置集中化：`datasource.url/username/password/driver`、`jwt`、`mybatis-plus.type-enums-package` 等公共配置提取到 `application-common.yml` / `yolen-common.yaml`
- 🔧 网关适配 Spring Cloud 2025.0+：网关 starter 更名 `spring-cloud-starter-gateway-server-webflux`，属性前缀迁移至 `spring.cloud.gateway.server.webflux.*`
- 🔌 Nacos 配置导入机制适配：`spring.config.import: optional:nacos:{dataId}` 显式声明（Spring Cloud 2025.0+）
- 🔍 网关排除不必要自动配置：DataSource、MyBatis-Plus、Druid、Redis、Security 等非网关所需组件
- 🐛 修复 Redisson 空密码 AUTH 错误（`${REDIS_PASSWORD:}` 空默认值注释为可选）
- 🐛 修复 yolen-auth 缺失 `mysql-connector-j` 依赖导致 Druid 驱动加载失败
- 📚 部署文档新增启动前必备步骤（MySQL 初始化 → Nacos → Redis）和服务启动顺序
- 📋 Nacos 配置文件体系完善：4 个 dataId（`yolen-common/gateway/auth/system.yaml`）各司其职
- 🔒 类型安全配置改造：全量 `@Value` 替换为 `@ConfigurationProperties`，新增 `AuditProperties`、`SlowSqlProperties`、`BCryptProperties`、`SecurityProperties`、`GatewayProperties` 5 个配置类 + `spring-boot-configuration-processor` 元数据支持
- 📝 网关访问日志过滤器：新增 `AccessLogFilter` 记录请求方法/路径/状态码/耗时，支持跳过路径和文件后缀配置
- 🛡️ 网关 XSS 过滤器：新增 `XssFilter` 对请求参数进行 XSS 清洗
- 🗑️ 逻辑删除枚举化：`DeletedEnum` 替代硬编码 0/1，MyBatis-Plus `@TableLogic` 绑定枚举
- 📖 API 文档统一升级：SpringDoc OpenAPI 3 规范，Knife4j 4.5 增强
- 📨 RocketMQ 工具类：新增 `RocketMQUtil` 统一消息发送
- 🔐 安全扩展名白名单：文件上传后缀白名单配置化管理
- 🔧 gRPC 依赖版本锁定：统一 gRPC 相关 jar 版本管理
- 🐛 修复 Gateway Bean 命名冲突：`GatewayProperties` 与 Spring Cloud Gateway 内置同名 Bean 冲突，指定 `@Component("yolenGatewayProperties")` 避让
- 🐛 压制 Nacos 客户端日志：Gateway 模块补充 `com.alibaba.nacos: WARN` 日志级别配置
- 📊 全局异常处理日志优化：统一异常日志输出格式
- 🔐 安全白名单配置独立化：`security.ignore-paths` 从 `application-common.yml` 移除，改由各服务 `application.yml` 独立定义（Spring Boot 3.5 `spring.config.import` 导入配置优先级高于主配置，导致 common 的白名单覆盖服务专属的）
- 🔧 SecurityConfig 适配 Spring Security 6.5+：废弃的 `AntPathRequestMatcher` 替换为 `PathPatternRequestMatcher`（`org.springframework.security.web.servlet.util.matcher` 包）

## v1.0.0 `2026-07-01`

- 🎉 项目骨架：Java 17 + Spring Boot 3.5 + Spring Cloud 2025 + Spring Cloud Alibaba 2025 微服务分布式架构
- 🧩 模块拆分：common（公共工具/异常/拦截器）、api（RPC 接口/DTO）、gateway（网关鉴权）、auth（认证服务）、system（系统服务）
- 🔐 认证鉴权：JWT 无状态认证 + 网关 Bearer Token 校验 + 白名单放行 + 用户 ID 透传
- 🔌 RPC 通信：Apache Dubbo 3.3 跨服务远程调用（auth ↔ system），统一 RPC 接口定义在 api 模块
- 🗄️ 数据层：MyBatis-Plus 3.5 + 逻辑删除 + 自动填充（MyMetaObjectHandler）+ 分页插件
- ⚡ 缓存与锁：Redis（Lettuce 连接池）+ Redisson 3.40 分布式锁 + CacheProperties 统一 Key 前缀管理
- ⚙️ 配置中心：Nacos 服务注册 & 配置中心，bootstrap 远程优先 + application.yml 本地兜底
- 🛠️ 18 个通用工具类：AesUtil、BCryptUtil、BeanConvertUtil、DateUtils、FileUploadUtil、HttpUtil、IdGeneratorUtils、IpUtil、JsonUtil、JwtUtil、PageUtils、QrCodeUtil、RedisUtil、RedissonLockUtil、RequestUtil、SpringContextUtil、StringUtils、TreeUtils
- 🚦 统一响应：Result<T> + PageResult<T> + ResultCodeEnum 枚举错误码 + GlobalExceptionHandler 全局异常拦截（4 种异常：400/401/403/500）
- 🔐 权限控制：RequirePermission 自定义注解 + PermissionAspect AOP 切面（基于 Redis 缓存权限校验）
- 📋 业务枚举：UserStatusEnum、MenuTypeEnum、RoleStatusEnum
- 🔍 SQL 监控：AuditLogInterceptor 审计日志 + SlowSqlInterceptor 慢 SQL 告警 + MyMetaObjectHandler 自动填充
- 🎨 启动美化：StartupBanner 自定义 Banner 打印
- 📖 API 文档：Knife4j 4.5 + SpringDoc OpenAPI 3 规范，在线调试
- 📁 文件上传：FileUploadUtil + 后缀白名单校验 + 大小限制（FileUploadProperties 配置化）
- 🌳 树形工具：TreeUtils 通用树结构构建（支持菜单/组织等递归场景）
- 🔢 ID 生成：IdGeneratorUtils 雪花算法增强（兼容前端 JS 精度）
- 🔒 数据加密：AesUtil AES 对称加解密 + BCryptUtil BCrypt 密码编码
- 📱 二维码：QrCodeUtil（ZXing + 自定义 Logo 叠加）
- 🗄️ 数据库：`sql/init.sql` 统一初始化脚本（幂等，建库+建表+种子数据：admin用户/admin角色/20条菜单树/角色菜单关联）
- 📝 日志：logback-spring.xml 按模块独立输出到 log/{module}/ 目录
- 🧹 代码规范：全量方法 Javadoc 补充（@param/@return/@throws）、消除硬编码、@ConfigurationProperties 分组配置、@Value 可变参数外置
- 📚 文档体系：README 门面 + markdown/ 四篇（架构/开发/部署/日志）+ 全量 emoji 点缀
