// ==========================================
// 📦 yolen-common — 公共工具模块
// ==========================================
description = "公共工具模块：纯工具类、统一响应体、公共枚举"

dependencies {
    // 工具库
    api("cn.hutool:hutool-all:${property("hutoolVersion")}")
    api("com.squareup.okhttp3:okhttp:${property("okhttpVersion")}")
    api("com.google.zxing:core:${property("zxingVersion")}")
    api("com.google.zxing:javase:${property("zxingVersion")}")

    // JSON 序列化
    api("com.fasterxml.jackson.core:jackson-databind")
    api("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

    // 日志门面
    api("org.slf4j:slf4j-api")

    // MyBatis-Plus 注解
    api("com.baomidou:mybatis-plus-annotation:${property("mybatisPlusVersion")}")

    // Swagger 注解
    api("io.swagger.core.v3:swagger-annotations:${property("swaggerApiVersion")}")
}
