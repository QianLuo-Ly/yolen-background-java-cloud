plugins {
    id("org.springframework.boot")
}

// ==========================================
// ⚙️ yolen-system — 系统服务
// ==========================================
description = "系统服务：菜单管理、角色管理、权限控制、文件上传"

dependencies {
    // Spring Web
    implementation("org.springframework.boot:spring-boot-starter-web")

    // 数据层
    implementation("com.baomidou:mybatis-plus-spring-boot3-starter:${property("mybatisPlusVersion")}")
    implementation("org.postgresql:postgresql:${property("postgresqlVersion")}")

    // Excel（导出使用）
    implementation("com.alibaba:easyexcel:${property("easyexcelVersion")}")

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
