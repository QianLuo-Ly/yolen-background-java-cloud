# 🏗️ YoLen Cloud

> ☕ Java 17 + 🍃 Spring Cloud Alibaba 分布式微服务后台骨架

## ⚙️ 技术栈

- **Spring Boot 3.5** · **Spring Cloud 2025** · **Spring Cloud Alibaba 2025**
- **Nacos** 注册中心 & 配置中心 · **Spring Cloud Gateway** 网关
- **Dubbo 3.3** RPC 通信 · **MyBatis-Plus 3.5** ORM
- **Redis + Redisson** 缓存 & 分布式锁 · **JWT** 无状态认证
- **Knife4j** 接口文档 · **Hutool** 工具库

## 🧩 模块结构

```mermaid
graph LR
    subgraph 入口层
        GW["🌐 yolen-gateway<br/>:8080<br/>JWT 鉴权 / 路由"]
    end

    subgraph 业务层
        Auth["🔐 yolen-auth<br/>:9001<br/>登录 / 用户管理"]
        Sys["⚙️ yolen-system<br/>:9002<br/>菜单 / 角色 / 权限"]
    end

    subgraph 支撑层
        API["📦 yolen-api<br/>RPC 接口 / DTO"]
        COM["🛠️ yolen-common<br/>工具 / 异常 / 拦截器 / 配置"]
    end

    GW -->|"/auth/**"| Auth
    GW -->|"/system/**"| Sys
    Auth <-->|"Dubbo RPC"| Sys
    Auth -.-> API
    Sys -.-> API
    Auth -.-> COM
    Sys -.-> COM
    GW -.-> COM
```

## 🚀 快速启动

```bash
# 1. 启动 Nacos（8848）、MySQL（3306）、Redis（6379）
# 2. 初始化数据库（含建库+建表+种子数据）
mysql -u root -p < sql/init.sql
# 3. 一键启动全部微服务
bash deploy/start.sh
```

## ✨ 核心特性

- ✅ 116 个 Java 类 · 6 模块 · 20+ 工具类 · 4 种业务异常 · 8 个 Service 接口
- ✅ 统一响应体 [`Result<T>`](yolen-common/src/main/java/com/yolen/common/core/response/Result.java) + `PageResult<T>` + 全局异常拦截
- ✅ JWT 无状态认证 + 网关层 Bearer Token 校验 + 用户 ID 透传 + 白名单放行
- ✅ `@RequirePermission` 注解 + AOP 切面实现方法级权限控制
- ✅ Dubbo RPC 跨服务调用（认证 ↔ 系统），接口统一定义在 api 模块
- ✅ MyBatis-Plus 自动填充 + 逻辑删除 + 审计日志 + 慢 SQL 监控
- ✅ Redis（Lettuce 连接池）+ Redisson 分布式锁 + CacheProperties 统一 Key 前缀
- ✅ 20+ 工具类：加密/JSON/HTTP/文件/二维码/雪花ID/树形/Bean转换/日期/IP/字符串/高德逆地理编码等
- ✅ 数据库 `sql/init.sql` 幂等初始化（admin 管理员 + 20 条菜单树 + 角色种子数据）
- ✅ Docker / Docker Compose / K8s / GitLab CI/CD 全套部署方案

## 📚 接口文档

启动后访问 `http://localhost:{port}/doc.html`

---

📖 详细文档见 [markdown/](markdown/) · 🐳 [部署方案](markdown/03-Deployment.md) · 🚀 `bash deploy/start.sh`

## 📚 文档导航

- [🏛️ 架构设计](markdown/01-Architecture.md)
- [💻 开发指南](markdown/02-Development.md)
- [🚢 运维部署](markdown/03-Deployment.md)
- [📋 更新日志](markdown/04-Changelog.md)
