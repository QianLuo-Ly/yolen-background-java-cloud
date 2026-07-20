plugins {
    id("org.springframework.boot")
}

// ==========================================
// 🔐 yolen-auth — 认证服务
// ==========================================
description = "认证服务：登录注册、JWT 签发、用户管理"

dependencies {
    // Spring Web
    implementation("org.springframework.boot:spring-boot-starter-web")

    // 数据层
    implementation("org.postgresql:postgresql:${property("postgresqlVersion")}")

    // Nacos 服务治理
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-nacos-discovery")
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-nacos-config")

    // 内部模块
    implementation(project(":yolen-framework"))
    implementation(project(":yolen-api"))
    implementation(project(":yolen-middleware"))

    // Dubbo RPC
    implementation("org.apache.dubbo:dubbo-spring-boot-starter:${property("dubboVersion")}")
}
