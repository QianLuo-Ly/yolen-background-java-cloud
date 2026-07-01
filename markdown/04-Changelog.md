# 📋 更新日志

---

## v1.0.1 `2026-07-01`

- 🐳 Docker 支持：多阶段构建 Dockerfile（Maven 编译 → JRE 运行），ARG 按模块切换
- 📦 Docker Compose：一键编排 Nacos + MySQL + Redis + 3 个微服务（含健康检查、数据卷持久化）
- ☸️ K8s 部署：Namespace + ConfigMap + Secret + Deployment ×3 + Service ×3，就绪/存活探针
- 🔄 GitLab CI/CD：6 阶段流水线（编译→质量→镜像→测试部署→集成测试→生产部署，手动确认）
- 🚀 启动脚本 `deploy/start.sh`：自动杀旧进程（端口+jar双重检测）→ 按序启动 3 服务，emoji 美化
- 📐 包结构重构：interceptor/ listener/ response/ entity/ 子包拆分、plugin/ → interceptor/ 重命名
- 🏷️ 枚举命名规范：ResultCode→ResultCodeEnum 等 4 个枚举统一 Enum 后缀
- 🎨 文档体系美化：全量 emoji 点缀、Mermaid 架构图、README 模块依赖图
- 📋 更新日志重构：扁平化风格对齐老项目，精简 58%
- ✅ 文档全面盘点：修正工具类数量、SQL脚本路径、Service层接口清单等 inaccurate 描述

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
