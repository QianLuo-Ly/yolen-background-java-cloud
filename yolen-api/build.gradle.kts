// ==========================================
// 📡 yolen-api — API 模块
// ==========================================
description = "API 模块：DTO 定义 + RPC 接口声明（无业务逻辑）"

dependencies {
    // 内部模块（仅依赖 common，不依赖 framework 以保持纯净）
    api(project(":yolen-common"))

    // Jakarta Validation（api 透传，供下游模块在 DTO 上使用 @NotBlank/@NotNull 等注解）
    api("jakarta.validation:jakarta.validation-api")
}
