// ==========================================
// 🏗️ YoLen Cloud — Gradle 根构建脚本
// ==========================================

// 全局插件：java-library 启用 api/implementation 语义
// spring-boot 只在子模块 apply，根模块不启用（apply false）
plugins {
    id("java-library")
    id("org.springframework.boot") version "3.5.16" apply false
}

// ===== 全局配置：适用于根模块 + 所有子模块 =====
allprojects {
    group = "com.yolen"

    repositories {
        // 阿里云镜像（优先使用，加速国内下载）
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://maven.aliyun.com/repository/spring") }
        mavenCentral()
        // Spring 里程碑/快照仓库：Spring AI 等尚未正式发布的版本
        maven { url = uri("https://repo.spring.io/milestone") }
        maven { url = uri("https://repo.spring.io/snapshot") }
    }
}

// ===== 子模块公共配置 =====
subprojects {
    pluginManager.apply("java-library")

    // Java 21 + 源码包（发布到仓库时方便他人查看源码）
    java {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        withSourcesJar()
    }

    // ===== Gradle 原生 BOM 版本管理（替代已弃用的 spring-dependency-management 插件） =====
    dependencies {
        // Spring Boot BOM 使用 enforcedPlatform 锁定版本，防止第三方依赖意外冲高
        implementation(enforcedPlatform("org.springframework.boot:spring-boot-dependencies:${property("springBootVersion")}"))
        implementation(platform("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}"))
        implementation(platform("com.alibaba.cloud:spring-cloud-alibaba-dependencies:${property("springCloudAlibabaVersion")}"))
        implementation(platform("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}"))

        // annotationProcessor、compileOnly 等也需要 BOM 版本管理
        annotationProcessor(enforcedPlatform("org.springframework.boot:spring-boot-dependencies:${property("springBootVersion")}"))
    }

    // 某些依赖需要覆盖 enforcedPlatform 的严格约束
    configurations.all {
        resolutionStrategy {
            eachDependency {
                when (requested.group) {
                    "co.elastic.clients" if requested.name == "elasticsearch-java" -> {
                        useVersion(property("elasticsearchVersion") as String)
                        because("ElasticsearchConfig 使用 rest5_client API (9.x)，Spring Boot BOM 仅提供 8.x")
                    }
                    // Flyway 12.x：PG18 需要 Flyway 12+，Spring Boot BOM 仅提供 10.x
                    "org.flywaydb" if (requested.name == "flyway-core" || requested.name == "flyway-database-postgresql") -> {
                        useVersion(property("flywayVersion") as String)
                        because("PG18 需要 Flyway 12.x+，Spring Boot BOM 仅提供 10.x")
                    }
                    // javassist：锁定传递依赖版本
                    "org.javassist" if requested.name == "javassist" -> {
                        useVersion(property("javassistVersion") as String)
                        because("锁定 javassist 版本避免传递依赖冲突")
                    }
                    // grpc-api：Nacos 传递引入，锁定版本与 grpc-netty 一致
                    "io.grpc" if requested.name == "grpc-api" -> {
                        useVersion(property("grpcVersion") as String)
                        because("Nacos 传递引入 grpc-api，锁定版本避免与 grpc-netty 冲突")
                    }
                    // POI：EasyExcel 传递引入，修复 CVE-2025-31672
                    "org.apache.poi" if requested.name == "poi-ooxml" -> {
                        useVersion(property("poiVersion") as String)
                        because("修复 EasyExcel 传递的 poi-ooxml CVE-2025-31672")
                    }
                    // commons-lang 2.x：Seata 传递引入 2.6
                    // 注意：CVE-2025-48924 影响所有 commons-lang 2.x，但无官方修复版本
                    // 20030203.000129 版本（2003年）缺少 Seata 所需的 substringBeforeLast 方法
                    // 因此保留 2.6 版本，接受该 Medium (5.3) 风险
                    "commons-lang" if requested.name == "commons-lang" -> {
                        useVersion("2.6")
                        because("Seata 需要 2.6 的 StringUtils.substringBeforeLast")
                    }
                    // commons-lang3：修复 CVE-2025-48924（ClassUtils.getClass 不受控递归）
                    "org.apache.commons" if requested.name == "commons-lang3" -> {
                        useVersion("3.18.0")
                        because("CVE-2025-48924：ClassUtils.getClass 存在不受控递归漏洞，Spring Boot BOM 仅提供 3.17.0")
                    }
                    // commons-compress：EasyExcel/POI 传递引入，修复 CVE-2024-25710（8.1）和 CVE-2024-26308（5.5）
                    "org.apache.commons" if requested.name == "commons-compress" -> {
                        useVersion("1.27.1")
                        because("CVE-2024-25710（8.1）：无限循环漏洞；CVE-2024-26308（5.5）：资源不受限分配漏洞")
                    }
                    // commons-beanutils：RocketMQ 传递引入（commons-validator），修复 CVE-2025-48734（分数 8.8）
                    "commons-beanutils" if requested.name == "commons-beanutils" -> {
                        useVersion("1.11.0")
                        because("CVE-2025-48734：enum 的 declaredClass 属性可绕过访问控制访问 ClassLoader，RocketMQ 传递引入 1.9.4")
                    }
                    // grpc-netty-shaded：RocketMQ 传递引入，修复 CVE-2025-55163（MadeYouReset DDoS，分数 7.5）
                    "io.grpc" if requested.name == "grpc-netty-shaded" -> {
                        useVersion("1.75.0")
                        because("CVE-2025-55163：Netty HTTP/2 并发流限制被绕过导致资源耗尽 DDoS，RocketMQ-common 传递引入 1.53.0")
                    }
                    // protobuf-java：RocketMQ 传递引入（protobuf-java-util），修复 CVE-2022-3171/3509/3510（7.5）和 CVE-2024-7254（7.5）
                    "com.google.protobuf" if requested.name == "protobuf-java" -> {
                        useVersion("3.25.9")
                        because("CVE-2022-3171/3509/3510：解析非重复嵌入消息导致 GC 暂停 DoS；CVE-2024-7254：嵌套 groups 栈溢出 DoS，RocketMQ-acl 传递引入 3.20.1")
                    }
                    // protobuf-java-util：随 protobuf-java 同步升级保持兼容
                    "com.google.protobuf" if requested.name == "protobuf-java-util" -> {
                        useVersion("3.25.9")
                        because("随 protobuf-java 同步升级至 3.25.9，修复多项 CVE")
                    }
                }
            }
        }
        // lz4-java：RocketMQ 传递引入，原项目 org.lz4:lz4-java 已停止维护（最大 1.8.1 仍存漏洞）
        // 替换为修复分支 at.yawk.lz4:lz4-java:1.10.1（修复 CVE-2025-66566，分数 7.5）
        resolutionStrategy.dependencySubstitution {
            substitute(module("org.lz4:lz4-java")).using(module("at.yawk.lz4:lz4-java:1.10.1"))
        }
    }

    // commons-lang 2.x 已通过 resolutionStrategy 升级至 20030203.000129 修复 CVE-2025-48924
    // 参见：SeataPropertiesLoader 依赖 NestableRuntimeException

    // ===== 公共依赖（所有子模块都需要） =====
    dependencies {
        compileOnly("org.projectlombok:lombok:${property("lombokVersion")}")
        annotationProcessor("org.projectlombok:lombok:${property("lombokVersion")}")
        testCompileOnly("org.projectlombok:lombok:${property("lombokVersion")}")
        testAnnotationProcessor("org.projectlombok:lombok:${property("lombokVersion")}")
    }

    // ===== 编译配置 =====
    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Jar> {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    // boot 模块只保留可执行 JAR，关掉 -plain.jar
    plugins.withId("org.springframework.boot") {
        // 只关掉 plain JAR，不影响 bootJar（BootJar 继承自 Jar，用 withType 会连 bootJar 一起禁用）
        tasks.named<Jar>("jar") {
            enabled = false
        }
    }
}
