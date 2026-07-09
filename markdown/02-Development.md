# 🛠️ 开发指南

## 环境要求

| 组件 | 版本 |
|------|------|
| JDK | 17+ |
| PostgreSQL | 17+ |
| Redis | 8.x |
| Nacos | 3.2.x |
| Maven | 3.9+ |

## 本地开发

```bash
# 1. 启动基础设施
docker-compose up -d nacos postgresql redis

# 2. 编译项目
mvn clean compile -DskipTests

# 3. 启动服务（需要 IDE 或命令行）
#    yolen-gateway → :8081（依赖 Nacos）
#    yolen-auth   → :9001（依赖 PostgreSQL + Redis）
#    yolen-system → :9002（依赖 PostgreSQL）
#    yolen-ai     → :9003（依赖 PostgreSQL + Redis）
```

## IDEA 运行配置

数据库连接参数通过环境变量传入，推荐的启动方式：

### 方式一：IDEA 运行配置（推荐）

1. 打开 `Run/Debug Configurations`（顶部工具栏 → 下拉框 → `Edit Configurations...`）
2. 左侧选中服务启动类（如 `SystemApplication`）
3. 在 `Environment variables` 输入框中填写环境变量：
   ```
   PG_USER=postgres;PG_PASSWORD=yolen888;PG_HOST=127.0.0.1;PG_PORT=5432;PG_DB=yolen_cloud
   ```
4. 点击 `Apply` → `OK` 保存

> 默认 PostgreSQL 密码为 `yolen888`，可通过 `PG_PASSWORD` 环境变量覆盖。默认 Redis 无密码。

## Docker 部署

```bash
# 一键启动全部服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```
