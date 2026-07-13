# 🚢 02-Deployment — 运维部署

## 📋 前置依赖

部署前确保以下中间件已就绪：

| 服务 | 默认地址 | 用途 |
|------|----------|------|
| Nacos | `127.0.0.1:8848` | 服务注册 & 配置中心 |
| PostgreSQL | `127.0.0.1:5432` | 业务数据库 |
| Redis | `127.0.0.1:6379` | 缓存 & 分布式锁 |
> 默认 PostgreSQL 密码，Redis 无密码。可通过环境变量 `PG_PASSWORD` / `REDIS_PASSWORD` 覆盖。
> 高德地图 API Key 通过 `AMAP_KEY` 传入（可选，不影响启动），用于登录日志逆地理编码。
> RocketMQ、Elasticsearch、Seata、Zipkin 为非必需中间件，未启动不影响微服务运行，仅控制台打印连接失败日志。
> RocketMQ NameServer 地址通过 `ROCKETMQ_NAMESRV` 覆盖，ES 地址通过 `ES_HOST` / `ES_PORT` / `ES_USERNAME` / `ES_PASSWORD` 覆盖。

## 🗺️ 部署地址总览

> 本地开发环境统一地址记录，方便查阅。

| 类型 | 名称 | 地址 | 说明 |
|------|------|------|------|
| 🌐 微服务 | yolen-gateway | `http://localhost:9000` | 统一入口网关，JWT 鉴权 / 路由 |
| 🔐 微服务 | yolen-auth | `http://localhost:9001` | 登录注册 / Token 签发 |
| ⚙️ 微服务 | yolen-system | `http://localhost:9002` | 菜单 / 角色 / 权限 |
| 🤖 微服务 | yolen-ai | `http://localhost:9003` | AI 对话 / SSE 流式 |
| 📋 中间件 | Nacos | `http://localhost:8848` | 服务注册 & 配置中心（v3.2.2） |
| 🗄️ 中间件 | PostgreSQL | `localhost:5432` | 业务数据库（18.4） |
| ⚡ 中间件 | Redis | `localhost:6379` | 缓存 & 分布式锁（8.8.0） |
| 📨 中间件 | RocketMQ | `localhost:9876` | NameServer（5.5.0） |
| 🔍 中间件 | Elasticsearch | `https://localhost:9200` | 全文搜索引擎（9.4.3） |
| 🛡️ 中间件 | Seata NamingServer | `http://localhost:8081` | Seata 服务发现（v2.5.0） |
| 🛡️ 中间件 | Seata Server | `http://localhost:8091` | Seata TC 控制台（v2.5.0） |
| 🔀 中间件 | Sentinel Dashboard | `http://localhost:8180` | 流量监控 & 熔断降级（8180 / sentinel / sentinel） |
| 🔍 中间件 | Zipkin | `http://localhost:9411` | 链路追踪可视化（3.6.1） |
| 📊 监控 | Prometheus | `http://localhost:9090` | 指标采集 & 时序数据库 |
| 📈 监控 | Grafana | `http://localhost:3000` | 可视化面板（admin / admin） |

## 🗄️ 数据库初始化

> 数据库变更由 Flyway 管理，应用启动时自动执行 `yolen-framework/src/main/resources/db/migration/` 下的迁移脚本。
> 首次启动即为最新表结构 + 种子数据（3 个用户 + 3 个角色 + 22 条菜单树 + 字典数据 + 角色-菜单关联）。无需手动执行 SQL。

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123 | 超级管理员 |
| ops | 123456 | 运营管理员 |
| tourist | 123456 | 游客 |

## 📦 构建打包

```bash
# 全量编译
mvn clean package -T 1C -DskipTests

# 产物位置
yolen-gateway/target/yolen-gateway-1.3.1.jar
yolen-auth/target/yolen-auth-1.3.1.jar
yolen-system/target/yolen-system-1.3.1.jar
yolen-ai/target/yolen-ai-1.3.1.jar
```

## ▶️ 启动服务

### 🚀 方式一：Windows 脚本（双击即用，推荐本地演示）

```cmd
# 先确保已打包
mvn clean package -DskipTests

# 双击 deploy\start.cmd  →  一键后台启动全部服务
# 双击 deploy\stop.cmd   →  一键停止全部服务
```

### 🐧 方式二：Linux 脚本（自动杀旧进程）

```bash
# 一键启动全部微服务（自动杀旧进程 + 按序启动）
bash deploy/start.sh

# 单独启动某个服务
bash deploy/start.sh gateway
bash deploy/start.sh auth
bash deploy/start.sh system
bash deploy/start.sh ai
```

> 脚本自动查找 `target/*.jar`，按端口 + jar 名双重检测并杀掉旧进程，再启动新服务。

### ☕ 方式三：java -jar（手动）

```bash
# 按顺序启动
java -jar yolen-gateway/target/yolen-gateway-1.3.1.jar &
java -jar yolen-auth/target/yolen-auth-1.3.1.jar &
java -jar yolen-system/target/yolen-system-1.3.1.jar &
java -jar yolen-ai/target/yolen-ai-1.3.1.jar &
```

### 🔨 方式四：Maven 插件（IDE 开发）

```bash
# 各模块目录下执行
mvn spring-boot:run -pl yolen-gateway
mvn spring-boot:run -pl yolen-auth
mvn spring-boot:run -pl yolen-system
mvn spring-boot:run -pl yolen-ai
```

### 💻 方式五：IDEA 运行配置（推荐本地调试）

1. 打开 `Run/Debug Configurations`（顶部工具栏 → 下拉框 → `Edit Configurations...`）
2. 左侧选中服务启动类（如 `SystemApplication`）
3. 在 `Environment variables` 输入框中填写环境变量：
   ```
   PG_USER=postgres;PG_PASSWORD=yolen888;PG_HOST=127.0.0.1;PG_PORT=5432;PG_DB=yolen_cloud;ROCKETMQ_NAMESRV=127.0.0.1:9876;ES_HOST=127.0.0.1;ES_PORT=9200;ES_USERNAME=elastic;ES_PASSWORD=your_password
   ```
4. 点击 `Apply` → `OK` 保存

> 默认 PostgreSQL 密码为 `yolen888`，可通过 `PG_PASSWORD` 环境变量覆盖。默认 Redis 无密码。

## 🔧 JVM 参数建议

```bash
java -Xms256m -Xmx512m \
     -XX:+UseG1GC \
     -Dfile.encoding=UTF-8 \
     -jar yolen-auth-1.3.1.jar
```

## ⚙️ 配置覆盖

配置文件优先级（由高到低，注意 Spring Boot 3.5+ `spring.config.import` 导入的配置优先级**高于**主配置文件）：

1. **命令行参数** `--server.port=9001`
2. **Nacos 远程配置** `yolen-{service}.yaml`（Data ID = 服务名 + `.yaml`）
3. **`application-common.yml`**（yolen-framework 资源目录，通过 `spring.config.import` 导入，优先级高于本地 application.yml）
4. **本地 `application.yml`**（各模块独有配置，优先级最低）

### 📋 Nacos 配置管理

`nacos-config/` 目录下有 5 个配置文件，需导入 Nacos 控制台：

| Data ID | Group | 用途 |
|---------|-------|------|
| `yolen-common.yaml` | DEFAULT_GROUP | 全服务共享配置（数据库、Druid、MyBatis-Plus、JWT、BCrypt、Dubbo、RocketMQ、Elasticsearch、API 文档等） |
| `yolen-gateway.yaml` | DEFAULT_GROUP | 网关专属（路由规则、跨域、鉴权白名单、过滤器顺序） |
| `yolen-auth.yaml` | DEFAULT_GROUP | 认证服务专属（Redis、Dubbo 应用名、安全白名单 `/auth/login`） |
| `yolen-system.yaml` | DEFAULT_GROUP | 系统服务专属（Dubbo 应用名、安全白名单） |
| `yolen-ai.yaml` | DEFAULT_GROUP | AI 服务专属（大模型 API 地址/密钥/模型、Redis、安全白名单） |

> Nacos 配置通过 `spring.config.import: optional:nacos:{dataId}` 引入。本地启动时 Nacos 为 optional，缺失不影响启动。

## 📝 日志

日志默认输出到各模块的 `./log/{module}/` 目录：

```
log/
├── gateway/
│   └── yolen-gateway.log
├── auth/
│   └── yolen-auth.log
├── system/
│   └── yolen-system.log
└── ai/
    └── yolen-ai.log
```

## 💚 健康检查

Actuator 已默认开启，端点：`health` `info` `prometheus`（Gateway 额外开启 `gateway`）。

各服务已集成 Micrometer，通过 `/actuator/prometheus` 暴露 JVM、CPU、内存、GC、HTTP 请求等指标，由 Prometheus 定时抓取。

| 服务 | 健康检查 | Prometheus 指标 |
|------|----------|-----------------|
| Gateway | `http://localhost:9000/actuator/health` | `http://localhost:9000/actuator/prometheus` |
| Auth | `http://localhost:9001/actuator/health` | `http://localhost:9001/actuator/prometheus` |
| System | `http://localhost:9002/actuator/health` | `http://localhost:9002/actuator/prometheus` |
| AI | `http://localhost:9003/actuator/health` | `http://localhost:9003/actuator/prometheus` |

### 📊 Prometheus + Grafana 监控

`docker-compose up -d` 已包含 Prometheus 和 Grafana，启动后访问：

| 服务 | 地址 |
|------|------|
| Prometheus | [http://localhost:9090](http://localhost:9090) |
| Grafana | [http://localhost:3000](http://localhost:3000)（admin / admin） |

> Grafana 首次使用需添加 Prometheus 数据源（`http://prometheus:9090`），然后导入 JVM / Spring Boot 面板（推荐 ID: 4701 / 12900）。

### 🔍 Zipkin 链路追踪

各服务已集成 Micrometer Tracing，启动后自动将请求链路上报到 Zipkin。访问 `http://localhost:9411` 查看追踪数据。

> 本地启动 Zipkin：`java -jar zipkin.jar`（默认端口 9411），docker-compose 已包含 Zipkin 服务。

### 🩺 Druid SQL 监控面板

| 服务 | 监控面板 |
|------|----------|
| Auth | `http://localhost:9001/druid/`（admin / admin123） |
| System | `http://localhost:9002/druid/`（admin / admin123） |

## 🐳 Docker 部署

### 构建镜像

每个微服务有独立的 Dockerfile，无需 ARG 参数：

```bash
# 构建四个微服务镜像
docker build -t yolen-gateway:latest -f yolen-gateway/Dockerfile .
docker build -t yolen-auth:latest    -f yolen-auth/Dockerfile    .
docker build -t yolen-system:latest  -f yolen-system/Dockerfile  .
docker build -t yolen-ai:latest      -f yolen-ai/Dockerfile      .
```

### Docker Compose 一键编排

```bash
# 启动全部（Nacos + PostgreSQL + Redis + 4 微服务 + Prometheus + Grafana + Zipkin）
docker-compose -f deploy/docker-compose.yml up -d

# 查看状态
docker-compose -f deploy/docker-compose.yml ps

# 停止
docker-compose -f deploy/docker-compose.yml down
```

> 首次启动 Flyway 会自动建表并插入种子数据。
> Prometheus 配置文件为 `deploy/prometheus.yml`，Grafana 首次使用需手动添加 Prometheus 数据源。

## ☸️ K8s 部署

```bash
# 1. 编辑 deploy/k8s-deployment.yaml，替换 <REGISTRY>/<TAG>/<BASE64> 占位符
# 2. 部署
kubectl apply -f deploy/k8s-deployment.yaml

# 3. 查看状态
kubectl get pods -n yolen
kubectl get svc -n yolen
```

## 🛠️ 常用运维命令

```bash
# 查看 Nacos 注册服务
curl http://127.0.0.1:8848/nacos/v1/ns/service/list

# 健康检查
curl http://localhost:9001/actuator/health

# Prometheus 指标
curl http://localhost:9001/actuator/prometheus | head -20

# 查看 JVM 信息
jinfo <pid>
jstat -gc <pid> 1000

# 查看 Prometheus 采集目标
curl http://localhost:9090/api/v1/targets
```

---

## 📚 文档导航

- [🏛️ 架构设计](./01-Architecture.md)
- [🚢 运维部署](./02-Deployment.md)
- [📋 更新日志](./03-Changelog.md)
- [🏠 返回首页](../README.md)
