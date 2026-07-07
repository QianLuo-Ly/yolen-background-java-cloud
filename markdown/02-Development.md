# 💻 02-Development — 开发指南

## 🛠️ 环境要求

| 工具 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Redis | 7.0+ |
| Nacos | 2.3+ |

## 🏁 项目初始化

```bash
# 克隆项目
git clone <repo-url>
cd YoLen-Background-Java-Cloud

# 编译
mvn clean compile -T 1C

# 初始化数据库（单一脚本，幂等可重复执行）
mysql -u root -p < sql/init.sql
```

## 🧩 模块依赖关系

```
yolen-common  ◄── yolen-framework ◄── yolen-gateway
     ▲              ▲                   yolen-auth
     │              │                   yolen-system
     │              │
yolen-api ◄─────────┘ (RPC 接口)
```

- `yolen-common` 纯工具包（零框架依赖），被所有模块依赖
- `yolen-framework` 框架基础设施（依赖 Spring），被 gateway/auth/system 依赖
- `yolen-api` 定义 RPC 接口，auth 和 system 共同依赖
- Gateway 依赖 `yolen-framework`（JWT 鉴权 + 工具类）

## 🚀 启动顺序

> ⚠️ **启动前必须先准备好以下基础设施**，否则服务会启动失败。

```
1. MySQL      → 先执行 sql/init.sql 建库建表 + 种子数据
2. Nacos      → 127.0.0.1:8848（服务注册 & 配置中心）
3. Redis      → 127.0.0.1:6379（缓存 & 分布式锁）
4. yolen-gateway  → :8080
5. yolen-auth     → :9001（依赖 MySQL + Redis）
6. yolen-system   → :9002（依赖 MySQL）
```

> 默认 MySQL 密码为 `123456`，可通过 `MYSQL_PASSWORD` 环境变量覆盖。默认 Redis 无密码。
> 
> 高德地图 API Key 通过 `AMAP_KEY` 环境变量传入（登录日志逆地理编码用），若未配置不影响启动，只是登录日志无法记录地理位置。Key 获取：https://lbs.amap.com/

## 🔑 环境变量配置（IntelliJ IDEA）

项目中有部分敏感配置（如高德 Key、数据库密码等）通过环境变量传入，不设置直接启动也不会报错，但相关功能不可用。

### AMAP_KEY 配置步骤

1. **打开运行配置**：顶部工具栏，点击 `yolen-auth` 旁边的下拉箭头 → **编辑配置**（Edit Configurations...）

2. **找到环境变量**：在「配置」选项卡下方，找到 **环境变量**（Environment variables）输入框（有个 `xxx=yyy` 的图标）

3. **填入 Key**：点右侧的 `...` 按钮打开编辑框，填入：
   ```
   AMAP_KEY=你的Key
   ```
   或者直接一行输入：`AMAP_KEY=你的Key`

4. **点 OK 保存**，以后启动 `yolen-auth` 时会自动带上这个环境变量

> 📌 其他环境变量同理（如 `MYSQL_PASSWORD`、`REDIS_PASSWORD`），按需添加即可。
> 如果其他服务也需要同一个环境变量，每个服务的运行配置都要单独配一次。

## 📁 包结构规范

### 业务模块（auth / system）

```
com.yolen.{module}
├── controller/    # REST 控制器
├── service/
│   ├── I*Service.java     # 服务接口（继承 IService<T>）
│   └── impl/*ServiceImpl  # 服务实现
├── mapper/        # MyBatis Mapper
├── entity/        # 数据库实体（继承 BaseEntity）
├── dto/           # 请求/响应 DTO
├── vo/            # 视图对象
├── enums/         # 枚举（以 Enum 结尾）
├── rpc/           # Dubbo RPC 实现
└── {Module}Application.java  # 启动类
```

### yolen-common 纯工具模块

```
com.yolen.common
├── enums/         # 公共枚举（ResultCodeEnum、UserStatusEnum、MaskTypeEnum）
├── response/      # Result<T> + PageResult<T> 统一响应体
└── util/          # 8 个纯工具类（BCryptUtil、DateUtils、HttpUtil、IdGeneratorUtils、JsonUtil、QrCodeUtil、StringUtils、TreeUtils）
```

### yolen-framework 框架模块

```
com.yolen.framework
├── annotation/    # 自定义注解（RequirePermission、Mask）
├── aspect/        # AOP 切面（PermissionAspect）
├── config/        # @ConfigurationProperties 配置类（8 个）
├── controller/    # 公共控制器（文件上传/下载）
├── enums/         # 框架层枚举（DeletedEnum，供所有业务模块共用）
├── entity/        # 公共实体（BaseEntity） + 审计日志
├── exception/     # 4 种业务异常
├── handler/       # GlobalExceptionHandler
├── interceptor/   # MyBatis 拦截器（审计/慢SQL/自动填充）
├── listener/      # StartupBanner
├── mapper/        # 公共 Mapper（审计日志）
├── plugin/        # MybatisPlusConfig 分页插件
├── security/      # JwtAuthenticationFilter
├── serializer/    # MaskSerializer 脱敏序列化器
└── util/          # 10 个 Spring 依赖工具类（AesUtil、BeanConvertUtil(convert/convertList/convertSet)、FileUploadUtil、IpUtil、JwtUtil、PageUtils、RedisUtil、RedissonLockUtil、RequestUtil、RocketMQUtil）
```

## 📐 核心约定

### ✅ 统一响应体

```java
// 成功
Result.ok(data)
// 失败（使用枚举错误码）
Result.fail(ResultCodeEnum.BAD_REQUEST, "参数错误")
```

### ❌ 异常处理

| 异常类 | HTTP 状态码 | 场景 |
|--------|------------|------|
| `BadRequestException` | 400 | 参数校验失败 |
| `UnauthorizedException` | 401 | 未登录/Token过期 |
| `ForbiddenException` | 403 | 权限不足 |
| `BusinessException` | 500 | 业务逻辑错误 |

> 所有异常由 `GlobalExceptionHandler` 统一拦截，转为 `Result` 响应。

### 🏷️ 实体规范

- 所有实体继承 `BaseEntity`（自动获得 `id`、`createTime`、`updateTime`）
- 逻辑删除字段 `deleted` 使用 `DeletedEnum` 枚举（0-正常，1-删除）由 MyBatis-Plus `@TableLogic` 自动处理
- 创建人/更新人由 `MyMetaObjectHandler` 自动填充
- 实体分布：`SysUserEntity` 在 yolen-auth，菜单/角色/关联实体/登录日志在 yolen-system，`BaseEntity` + `SysAuditLogEntity` 在 yolen-framework

### 🔌 Service 层规范

所有 Service 接口继承 MyBatis-Plus 的 `IService<T>`，实现类继承 `ServiceImpl<M, T>`：

| 模块 | Service 接口 | 核心方法 |
|------|-------------|---------|
| auth | `IAuthService` | `login()` / `logout()` |
| auth | `LoginLogAsyncService` | `recordLoginLog()`（@Async 异步） |
| system | `ISysMenuService` | 树形菜单查询 |
| system | `ISysRoleService` | `assignMenus()` / `assignRoles()` / `getUserPermissions()` |
| system | `ISysRoleMenuService` | 角色菜单关联维护 |
| system | `ISysUserRoleService` | 用户角色关联维护 |
| system | `ISysUserService` | 用户信息查询 |
| system | `ISysLoginLogService` | 登录日志记录/查询 |

> 方法命名：assign 表示分配关联（先删后插），get 表示查询。

### 🔌 Dubbo RPC 使用

```java
// 消费者（yolen-auth）
@DubboReference
private SysRoleRpcService sysRoleRpcService;

// 提供者（yolen-system）
@DubboService
public class SysRoleRpcServiceImpl implements SysRoleRpcService { ... }
```

### 🔴 Redis Key 规范

| Key 模式 | 用途 | 实现 |
|----------|------|------|
| `auth:token:{userId}` | 用户 Token | `CacheProperties.tokenKey` |
| `auth:perms:{userId}` | 用户权限集合 | `CacheProperties.permsKey`（角色/菜单变更时主动清理） |
| `auth:login:fail:{username}` | 登录失败计数 | `CacheProperties.loginFailKey` |
| `auth:login:lock:{username}` | 登录锁定标记 | `CacheProperties.loginLockKey` |

> Key 前缀与 TTL 通过 `CacheProperties` 配置类统一管理，禁止硬编码。权限缓存过期时间（`perm-ttl`）独立于 JWT，默认 30 分钟。

### 🔐 JWT

- 签名算法：HmacSHA256（可通过 `jwt.algorithm` 配置）
- 过期时间：604800000ms（7天，可通过 `jwt.expire` 配置）
- 密钥通过 `jwt.secret` 配置，由 Nacos `yolen-common.yaml` 统一管理（Gateway + 业务服务共享同一份，消除配置重复）
- 权限缓存 TTL 独立配置（`cache.perm-ttl`，默认 1800s），短于 JWT 过期时间，权限变更后最多 30 分钟生效
- 登录防暴力破解：15 分钟内失败 5 次锁定 15 分钟（可通过 `cache.login-fail-*` 配置）

## 📚 接口文档

启动任一服务后访问：

```
http://localhost:9001/doc.html   # Auth 服务
http://localhost:9002/doc.html   # System 服务
```

使用 Knife4j + OpenAPI 3 规范，可直接在线调试。

## ➕ 新增业务模块

1. 📝 在父 pom `<modules>` 中添加新模块
2. 📦 模块 pom 中依赖 `yolen-common`（工具类 + 响应体）和 `yolen-framework`（如需框架能力）
3. 🔌 如需 RPC，依赖 `yolen-api`
4. 🌐 如需注册到网关，在 Gateway `application.yml` 的 `spring.cloud.gateway.server.webflux.routes` 添加路由规则

---

## 📚 文档导航

- [🏛️ 架构设计](./01-Architecture.md)
- [💻 开发指南](./02-Development.md)
- [🚢 运维部署](./03-Deployment.md)
- [📋 更新日志](./04-Changelog.md)
- [🏠 返回首页](../README.md)
