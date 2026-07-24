# 🏗️ YoLen Cloud

> ☕ Java 17 + 🍃 Spring Cloud Alibaba 分布式微服务后台骨架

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

- ✅ 190 个 Java 类 · 8 模块 · 20+ 工具类 · 4 种业务异常 · 8 个 Service 接口
- ✅ 统一响应体 [`Result<T>`](yolen-common/src/main/java/com/yolen/common/core/response/Result.java) + `PageResult<T>` + 全局异常拦截
- ✅ JWT 无状态认证 + 网关层 Bearer Token 校验 + 用户 ID 透传 + 白名单放行
- ✅ `@RequirePermission` 注解 + AOP 切面实现方法级权限控制
- ✅ Dubbo RPC 跨服务调用（认证 ↔ 系统），接口统一定义在 api 模块
- ✅ MyBatis-Plus 自动填充 + 逻辑删除 + 审计日志 + 慢 SQL 监控
- ✅ 组织架构管理：部门树 + 数据权限（四种范围：全部/本部门及子部门/仅本部门/仅本人）
- ✅ Redis（Lettuce 连接池）+ Redisson 分布式锁 + CacheProperties 统一 Key 前缀
- ✅ 20+ 工具类：加密/JSON/HTTP/文件/二维码/雪花ID/树形/Bean转换/日期/IP/字符串/高德逆地理编码等
- ✅ 数据库 Flyway 自动迁移（Flyway 管理建表 + admin 管理员 + 20 条菜单树 + 角色种子数据）
- ✅ RocketMQ 消息队列（启动时自动检测 NameServer 连接状态）+ Elasticsearch 全文搜索（HTTPS + Basic Auth，启动时自动检测连接状态）
- ✅ Sentinel 服务容错（Dashboard 限流/熔断/降级配置）+ Prometheus 指标采集 + Grafana 可视化面板
- ✅ Docker / Docker Compose / K8s 全套部署方案

---

## ⚔️ 对比同类开源项目

> 🤖 以下对比由 AI 辅助整理，仅供参考，如有错漏欢迎指正。

### YoLen-Cloud vs 若依（RuoYi）

| 维度 | YoLen Cloud | 若依 |
|------|------------|------|
| 技术栈 | Spring Boot 3.5 + Gradle | Spring Boot 2.x/3.x/4.x + Maven |
| 数据库 | PostgreSQL | MySQL |
| 消息队列 | RocketMQ | 无 |
| 搜索引擎 | Elasticsearch 9.4 | 无 |
| 分布式事务 | Seata AT | 无 |
| 监控栈 | Prometheus + Grafana | 无 |
| 链路追踪 | Zipkin | 无 |
| 国际化 | i18n 按领域拆分 | 无 |
| AI 集成 | SSE 流式对话 + Function Calling | 无 |
| 部署脚本 | 健康检查轮询确认就绪 | 固定等待 |
| ✅ 若依优势 | — | 社区庞大（36.9k Star）、文档丰富、代码生成器、Vue3 前端配套、在线定时任务、多数据源支持 |

### YoLen-Cloud vs 芋道（Yudao）

| 维度 | YoLen Cloud | 芋道 |
|------|------------|------|
| 数据库 | PostgreSQL | MySQL |
| 搜索引擎 | Elasticsearch 9.4 | 无 |
| 监控栈 | Prometheus + Grafana | 无 |
| 国际化 | i18n 按领域拆分 | 无 |
| ✅ 芋道优势 | — | 116+ 功能模块、多租户、工作流（Flowable）、代码生成器、Vue3 前端、支付/短信/OSS、商城/CRM/ERP、AI 大模型集成、RocketMQ、SkyWalking 链路追踪 |

---

## 📚 接口文档

启动后访问 `http://localhost:{port}/swagger-ui.html`

---

📖 详细文档见 [markdown/](markdown/) · 🐳 [部署方案](markdown/02-Deployment.md) · 🚀 `bash deploy/start.sh`

## 📚 文档导航

- [🏛️ 架构设计](markdown/01-Architecture.md)
- [🚢 运维部署](markdown/02-Deployment.md)
- [📋 更新日志](markdown/03-Changelog.md)

---

## 🍼 赏点奶粉钱

> 作者是一个艰苦勤俭持家的好男人，如果您觉得项目还不错，欢迎点个 ⭐ Star 推荐一下。不介意的话也可以给孩子赏点奶粉钱 🍼，非强制，纯自愿 ❤️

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
