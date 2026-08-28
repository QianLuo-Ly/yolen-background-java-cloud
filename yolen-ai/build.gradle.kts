plugins {
    id("org.springframework.boot")
}

// ==========================================
// 🤖 yolen-ai — AI 对话服务
// ==========================================
description = "AI 服务：大模型对话、SSE 流式响应、多轮对话管理"

dependencies {
    // Spring Web
    implementation("org.springframework.boot:spring-boot-starter-web")

    // Spring Security（JWT 认证，复用 framework 的 JwtAuthenticationFilter）
    implementation("org.springframework.boot:spring-boot-starter-security")

    // Nacos 服务治理
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-nacos-discovery")
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-nacos-config")

    // 数据层
    implementation("org.postgresql:postgresql:${property("postgresqlVersion")}")

    // 内部模块
    implementation(project(":yolen-framework"))
    implementation(project(":yolen-middleware"))

    // Spring AI
    implementation("org.springframework.ai:spring-ai-starter-model-openai")
}
