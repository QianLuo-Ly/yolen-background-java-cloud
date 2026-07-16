// ==========================================
// 📋 YoLen Cloud — 多模块项目定义
// ==========================================

rootProject.name = "yolen-cloud"

include(
    "yolen-common",   // 公共工具：枚举、工具类、统一响应体
    "yolen-framework", // 框架层：安全、AOP、数据层、中间件集成
    "yolen-api",      // API 层：DTO、RPC 接口
    "yolen-gateway",  // 网关：路由、鉴权、限流
    "yolen-auth",     // 认证服务
    "yolen-system",   // 系统管理服务
    "yolen-ai"        // AI 对话服务
)
