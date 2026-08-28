# 🏗️ YoLen Cloud

> ☕ Java 21 + 🍃 Spring Cloud Alibaba 分布式微服务后台骨架

## ⚙️ 技术栈

- **Spring Boot 3.5** · **Spring Cloud 2025** · **Spring Cloud Alibaba 2025**
- **Nacos** 注册中心 & 配置中心 · **Spring Cloud Gateway** 网关
- **Dubbo 3.3** RPC 通信 · **MyBatis-Plus 3.5** ORM
- **Redis + Redisson** 缓存 & 分布式锁 · **JWT** 无状态认证
- **RocketMQ** 消息队列 · **Elasticsearch 9.4** 全文搜索引擎
- **SpringDoc** 接口文档 · **Hutool** 工具库

## 🧩 模块结构

```mermaid
graph LR
    subgraph 入口层
        GW["🌐 yolen-gateway<br/>:9000<br/>JWT 鉴权 / 路由"]
    end

    subgraph 业务层
        Auth["🔐 yolen-auth<br/>:9001<br/>登录 / 用户管理"]
        Sys["⚙️ yolen-system<br/>:9002<br/>菜单 / 角色 / 权限"]
        AI["🤖 yolen-ai<br/>:9003<br/>AI 对话 / SSE 流式"]
    end

    subgraph 支撑层
        API["📦 yolen-api<br/>RPC 接口 / DTO"]
        COM["🛠️ yolen-common<br/>工具 / 异常 / 拦截器 / 配置"]
    end

    GW -->|"/auth/**"| Auth
    GW -->|"/system/**"| Sys
    GW -->|"/ai/**"| AI
    Auth <-->|"Dubbo RPC"| Sys
    Auth -.-> API
    Sys -.-> API
    Auth -.-> COM
    Sys -.-> COM
    GW -.-> COM
```

## 🚀 快速启动

```bash
# 一键启动全部微服务
bash deploy/start.sh
```

## ✨ 核心特性

- ✅ 188 个 Java 类 · 8 模块 · 20+ 工具类 · 4 种业务异常 · 16 个 Service 接口
- ✅ 统一响应体 [`Result<T>`](yolen-common/src/main/java/com/yolen/common/response/Result.java) + `PageResult<T>` + 全局异常拦截
- ✅ JWT 无状态认证 + 网关层 Bearer Token 校验 + 用户 ID 透传 + 白名单放行
- ✅ Spring Security `@PreAuthorize` 方法级权限控制（用户-角色-菜单三级权限体系）
- ✅ Dubbo RPC 跨服务调用（认证 ↔ 系统），接口统一定义在 api 模块
- ✅ MyBatis-Plus 自动填充 + 逻辑删除 + 审计日志 + 慢 SQL 监控
- ✅ 组织架构管理：部门树 + 数据权限（四种范围：全部/本部门及子部门/仅本部门/仅本人）
- ✅ Redis（Lettuce 连接池）+ Redisson 分布式锁 + CacheProperties 统一 Key 前缀
- ✅ 20+ 工具类：加密/JSON/HTTP/文件/二维码/雪花ID/树形/Bean转换/日期/IP/字符串/高德逆地理编码等
- ✅ 数据库 Flyway 自动迁移（Flyway 管理建表 + admin 管理员 + 20 条菜单树 + 角色种子数据）
- ✅ RocketMQ 消息队列（启动时自动检测 NameServer 连接状态）+ Elasticsearch 全文搜索（HTTPS + Basic Auth，启动时自动检测连接状态）
- ✅ Sentinel 服务容错（Dashboard 限流/熔断/降级配置）+ Prometheus 指标采集 + Grafana 可视化面板
- ✅ Docker / Docker Compose / K8s 全套部署方案

## 📚 接口文档

启动后访问 `http://localhost:{port}/swagger-ui.html`

---

📖 详细文档见 [markdown/](markdown/) · 🐳 [部署方案](markdown/02-Deployment.md) · 🚀 `bash deploy/start.sh`

## 📚 文档导航

- [🏛️ 架构设计](markdown/01-Architecture.md)
- [🚢 运维部署](markdown/02-Deployment.md)
- [📋 更新日志](markdown/03-Changelog.md)

---

## 💔 讨口饭吃

> 如果您觉得项目对您有帮助，欢迎点个 ⭐ Star 推荐给更多人～
>
> 如果手头宽裕的话，可以支持一下孩子的生活费嘛，孩子都快揭不开锅了 😭😭😭 非强制，纯自愿 ❤️
>
> 有任何功能建议或合作想法，欢迎联系作者 ✉️ **1079468778@qq.com**

<div align="center">
  <table>
    <tr>
      <td align="center">
        <img src="image/微信赞赏.png" alt="微信赞赏码" width="240"/>
        <br/>
        <b>微信赞赏</b>
      </td>
      <td align="center">
        <img src="image/支付宝收款.jpg" alt="支付宝收款码" width="240"/>
        <br/>
        <b>支付宝收款</b>
      </td>
    </tr>
  </table>
</div>
