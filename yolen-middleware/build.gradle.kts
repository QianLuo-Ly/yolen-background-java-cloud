// ==========================================
// ⚙️ yolen-middleware — 中间件集成
// ==========================================
description = "中间件集成：ES/RocketMQ/Redisson 配置、文件上传、EasyExcel、高德地图"

dependencies {
    api(project(":yolen-framework"))

    // Elasticsearch
    implementation("co.elastic.clients:elasticsearch-java:${property("elasticsearchVersion")}")
    implementation("org.apache.httpcomponents.client5:httpclient5")

    // RocketMQ
    implementation("org.apache.rocketmq:rocketmq-spring-boot-starter:${property("rocketmqVersion")}") {
        exclude(group = "commons-beanutils", module = "commons-beanutils")
    }
    // commons-beanutils：RocketMQ 传递引入（commons-validator），显式锁定 1.11.0 修复 CVE-2025-48734
    implementation("commons-beanutils:commons-beanutils:1.11.0")

    // Redisson 分布式锁
    implementation("org.redisson:redisson-spring-boot-starter:${property("redissonVersion")}")

    // 配置处理器
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
}
