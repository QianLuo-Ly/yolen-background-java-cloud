// ==========================================
// 🏗️ YoLen Cloud — Gradle 根构建脚本
// ==========================================

// 全局插件：java 为基础，java-library 启用 api/implementation 语义
// spring-boot 只在子模块 apply，根模块不启用（apply false）
plugins {
    id("java")
    id("java-library")
    id("org.springframework.boot") version "3.5.16" apply false
}

// ===== 全局配置：适用于根模块 + 所有子模块 =====
allprojects {
    group = "com.yolen"

    repositories {
        mavenCentral()
        // Spring 里程碑/快照仓库：Spring AI 等尚未正式发布的版本
        maven { url = uri("https://repo.spring.io/milestone") }
        maven { url = uri("https://repo.spring.io/snapshot") }
    }
}

// ===== 子模块公共配置 =====
subprojects {
    pluginManager.apply("java-library")

    // Java 17 + 源码包（发布到仓库时方便他人查看源码）
    java {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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
                    // commons-lang3：修复 CVE-2025-48924（ClassUtils.getClass 不受控递归）
                    "org.apache.commons" if requested.name == "commons-lang3" -> {
                        useVersion("3.18.0")
                        because("CVE-2025-48924：ClassUtils.getClass 存在不受控递归漏洞，Spring Boot BOM 仅提供 3.17.0")
                    }
                }
            }
        }
    }

    // commons-lang 2.x 保留给 Seata 运行时使用（CVE-2025-48924 在 Seata 场景下不可被利用）
    // 参见：SeataPropertiesLoader 依赖 NestableRuntimeException
    // configurations.all {
    //     exclude(group = "commons-lang", module = "commons-lang")
    // }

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
