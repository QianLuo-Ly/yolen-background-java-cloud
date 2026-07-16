plugins {
    id("org.springframework.boot")
}

// ==========================================
// 🌐 yolen-gateway — 网关服务
// ==========================================
description = "网关模块：统一鉴权、路由转发、限流熔断"

dependencies {
    // Gateway（WebFlux）
    implementation("org.springframework.cloud:spring-cloud-starter-gateway-server-webflux")
    implementation("io.grpc:grpc-netty:${property("grpcVersion")}")

    // Nacos 服务治理
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-nacos-discovery")
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-nacos-config")

    // 负载均衡
    implementation("org.springframework.cloud:spring-cloud-starter-loadbalancer")

    // Druid（GatewayApplication 排除 DruidDataSourceAutoConfigure 需要编译时引用）
    implementation("com.alibaba:druid-spring-boot-3-starter:${property("druidVersion")}")

    // 内部模块（排除 Seata）
    implementation(project(":yolen-framework")) {
        exclude(group = "org.apache.seata", module = "seata-spring-boot-starter")
    }
}
