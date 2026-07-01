# 🚢 03-Deployment — 运维部署

## 📋 前置依赖

部署前确保以下中间件已就绪：

| 服务 | 默认地址 | 用途 |
|------|----------|------|
| Nacos | `127.0.0.1:8848` | 服务注册 & 配置中心 |
| MySQL | `127.0.0.1:3306` | 业务数据库 |
| Redis | `127.0.0.1:6379` | 缓存 & 分布式锁 |

## 🗄️ 数据库初始化

```bash
# 执行统一初始化脚本（幂等，含建库 + 建表 + 种子数据）
mysql -u root -p < sql/init.sql

# 种子数据：admin/admin123 管理员、admin 角色、20 条菜单树、角色-菜单关联
```

## 📦 构建打包

```bash
# 全量编译
mvn clean package -T 1C -DskipTests

# 产物位置
yolen-gateway/target/yolen-gateway-1.0.0-SNAPSHOT.jar
yolen-auth/target/yolen-auth-1.0.0-SNAPSHOT.jar
yolen-system/target/yolen-system-1.0.0-SNAPSHOT.jar
```

## ▶️ 启动服务

### 🚀 方式一：启动脚本（推荐，自动杀旧进程）

```bash
# 一键启动全部微服务（自动杀旧进程 + 按序启动）
bash deploy/start.sh

# 单独启动某个服务
bash deploy/start.sh gateway
bash deploy/start.sh auth
bash deploy/start.sh system
```

> 脚本自动查找 `target/*.jar`，按端口 + jar 名双重检测并杀掉旧进程，再启动新服务。

### ☕ 方式二：java -jar（手动）

```bash
# 按顺序启动
java -jar yolen-gateway/target/yolen-gateway-1.0.0-SNAPSHOT.jar &
java -jar yolen-auth/target/yolen-auth-1.0.0-SNAPSHOT.jar &
java -jar yolen-system/target/yolen-system-1.0.0-SNAPSHOT.jar &
```

### 🔨 方式三：Maven 插件（本地开发）

```bash
# 各模块目录下执行
mvn spring-boot:run -pl yolen-gateway
mvn spring-boot:run -pl yolen-auth
mvn spring-boot:run -pl yolen-system
```

## 🔧 JVM 参数建议

```bash
java -Xms256m -Xmx512m \
     -XX:+UseG1GC \
     -Dfile.encoding=UTF-8 \
     -jar yolen-auth-1.0.0-SNAPSHOT.jar
```

## ⚙️ 配置覆盖

配置文件优先级（由高到低）：

1. **命令行参数** `--server.port=9001`
2. **Nacos 远程配置** `yolen-auth.yaml`（Data ID = 服务名 + `-` + profile + `.yaml`）
3. **本地 `application.yml`**（各模块独有配置）
4. **`application-common.yml`**（yolen-common 资源目录，Nacos/MyBatis-Plus/Dubbo/文件上传等公共配置）

### 📋 Nacos 配置管理

在 Nacos 控制台创建配置：

- **Data ID**：`yolen-auth.yaml`
- **Group**：`DEFAULT_GROUP`
- **内容**：可覆盖数据源、Redis 等环境敏感配置

## 📝 日志

日志默认输出到各模块的 `./log/{module}/` 目录：

```
log/
├── gateway/
│   └── yolen-gateway.log
├── auth/
│   └── yolen-auth.log
└── system/
    └── yolen-system.log
```

## 💚 健康检查

Actuator 已默认开启，端点：`health` `info` `metrics`（Gateway 额外开启 `gateway`）。

| 服务 | 健康检查 | 指标 |
|------|----------|------|
| Gateway | `http://localhost:8080/actuator/health` | `http://localhost:8080/actuator/metrics` |
| Auth | `http://localhost:9001/actuator/health` | `http://localhost:9001/actuator/metrics` |
| System | `http://localhost:9002/actuator/health` | `http://localhost:9002/actuator/metrics` |

### 🩺 Druid SQL 监控面板

启动后访问（账号 `admin` / 密码 `admin123`）：

| 服务 | 监控面板 |
|------|----------|
| Auth | `http://localhost:9001/druid/` |
| System | `http://localhost:9002/druid/` |

## 🐳 Docker 部署

### 构建镜像

```bash
# 多阶段构建，ARG 指定模块
docker build --build-arg SERVICE_MODULE=yolen-gateway -t yolen-gateway:latest -f deploy/Dockerfile .
docker build --build-arg SERVICE_MODULE=yolen-auth    -t yolen-auth:latest    -f deploy/Dockerfile .
docker build --build-arg SERVICE_MODULE=yolen-system  -t yolen-system:latest  -f deploy/Dockerfile .
```

### Docker Compose 一键编排

```bash
# 启动全部（Nacos + MySQL + Redis + 3 微服务）
docker-compose -f deploy/docker-compose.yml up -d

# 查看状态
docker-compose -f deploy/docker-compose.yml ps

# 停止
docker-compose -f deploy/docker-compose.yml down
```

> 首次启动会自动执行 `sql/init.sql` 初始化数据库。

## ☸️ K8s 部署

```bash
# 1. 编辑 deploy/k8s-deployment.yaml，替换 <REGISTRY>/<TAG>/<BASE64> 占位符
# 2. 部署
kubectl apply -f deploy/k8s-deployment.yaml

# 3. 查看状态
kubectl get pods -n yolen
kubectl get svc -n yolen
```

## 🔄 GitLab CI/CD

流水线定义在 `.gitlab-ci.yml`，6 个阶段：

```mermaid
graph LR
    A["🔨 编译测试"] --> B["🔍 代码质量"]
    B --> C["🐳 Docker 镜像"]
    C --> D["🚀 测试部署"]
    D --> E["🧪 集成测试"]
    E -.->|"手动确认"| F["🏭 生产部署"]
```

需要在 GitLab Settings → CI/CD → Variables 配置 `DOCKER_REGISTRY`、`CI_REGISTRY_USER`、`CI_REGISTRY_PASSWORD`、`KUBE_CONFIG`。

## 🛠️ 常用运维命令

```bash
# 查看 Nacos 注册服务
curl http://127.0.0.1:8848/nacos/v1/ns/service/list

# 健康检查
curl http://localhost:9001/actuator/health

# 查看 JVM 信息
jinfo <pid>
jstat -gc <pid> 1000
```

---

## 📚 文档导航

- [🏛️ 架构设计](./01-Architecture.md)
- [💻 开发指南](./02-Development.md)
- [🚢 运维部署](./03-Deployment.md)
- [📋 更新日志](./04-Changelog.md)
- [🏠 返回首页](../README.md)
