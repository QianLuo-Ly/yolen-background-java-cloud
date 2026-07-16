// ==========================================
// ⚙️ yolen-framework — 框架模块
// ==========================================
description = "框架模块：全局异常处理、安全过滤器、AOP切面、拦截器、基础配置"

dependencies {
    // 内部模块
    api(project(":yolen-common"))

    // Spring 核心（api 暴露给下游模块，对标 Maven 默认 scope）
    api("org.springframework.boot:spring-boot-starter")
    api("org.springframework.boot:spring-boot-starter-aop")
    api("org.springframework:spring-web")
    compileOnly("jakarta.servlet:jakarta.servlet-api")

    // 安全认证（api 暴露给下游模块排除自动配置等场景）
    api("org.springframework.boot:spring-boot-starter-security")
    implementation("io.jsonwebtoken:jjwt-api:${property("jjwtVersion")}")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:${property("jjwtVersion")}")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:${property("jjwtVersion")}")

    // 数据层（api 暴露 MyBatis-Plus 给下游模块使用 Mapper/IService 等）
    implementation("org.flywaydb:flyway-core:${property("flywayVersion")}")
    implementation("org.flywaydb:flyway-database-postgresql:${property("flywayVersion")}")
    api("com.baomidou:mybatis-plus-spring-boot3-starter:${property("mybatisPlusVersion")}")
    api("com.baomidou:mybatis-plus-jsqlparser:${property("mybatisPlusVersion")}")
    implementation("com.alibaba:druid-spring-boot-3-starter:${property("druidVersion")}")

    // Redis + 分布式锁
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.apache.commons:commons-pool2")
    implementation("org.redisson:redisson-spring-boot-starter:${property("redissonVersion")}")

    // 消息队列 + 搜索引擎 + 分布式事务 + 服务容错
    implementation("org.apache.rocketmq:rocketmq-spring-boot-starter:${property("rocketmqVersion")}")
    implementation("co.elastic.clients:elasticsearch-java:${property("elasticsearchVersion")}")
    implementation("org.apache.httpcomponents.client5:httpclient5")
    implementation("org.apache.seata:seata-spring-boot-starter:${property("seataVersion")}")
    implementation("com.alibaba.cloud:spring-cloud-starter-alibaba-sentinel")

    // 工具库（api 透传，下游模块直接使用 Hutool/OkHttp 等工具类）
    api("cn.hutool:hutool-all:${property("hutoolVersion")}")
    api("com.squareup.okhttp3:okhttp:${property("okhttpVersion")}")
    api("com.google.zxing:core:${property("zxingVersion")}")
    api("com.google.zxing:javase:${property("zxingVersion")}")

    // Excel（api 透传，下游模块的 VO 直接引用 @ExcelProperty）
    api("com.alibaba:easyexcel:${property("easyexcelVersion")}")

    // 接口文档
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${property("springdocVersion")}")

    // 运维监控（actuator 暴露给下游模块用于 SecurityAutoConfiguration 排除等）
    api("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("io.micrometer:micrometer-tracing-bridge-brave")
    implementation("io.zipkin.reporter2:zipkin-reporter-brave")

    // 配置处理器
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
}
