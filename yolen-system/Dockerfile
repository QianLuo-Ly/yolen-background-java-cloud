# ==========================================
# 🐳 多阶段构建 Dockerfile — yolen-system
# 系统业务服务，端口 9002
#
# 构建：docker build -t yolen-system:local -f yolen-system/Dockerfile .
# ==========================================

# ========== 第一阶段：Gradle 构建 ==========
FROM gradle:8.12-jdk21 AS builder

WORKDIR /build

# 1. 复制 Gradle 配置层（利用 Docker 缓存）
COPY build.gradle.kts settings.gradle.kts gradle.properties gradlew ./
COPY gradle ./gradle
COPY yolen-common/build.gradle.kts yolen-common/
COPY yolen-api/build.gradle.kts yolen-api/
COPY yolen-framework/build.gradle.kts yolen-framework/
COPY yolen-system/build.gradle.kts yolen-system/

# 2. 预下载依赖
RUN ./gradlew :yolen-system:dependencies --no-daemon || true

# 3. 复制源码
COPY yolen-common/src   yolen-common/src
COPY yolen-api/src      yolen-api/src
COPY yolen-framework/src yolen-framework/src
COPY yolen-system/src   yolen-system/src

# 4. 编译（跳过测试）
RUN ./gradlew :yolen-system:bootJar -x test --no-daemon

# ========== 第二阶段：运行镜像 ==========
FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="yolen-team"
LABEL description="YoLen Cloud - System 系统业务服务"

WORKDIR /app

# 安全：创建非 root 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# 从构建阶段复制 JAR
COPY --from=builder /build/yolen-system/build/libs/yolen-system-*.jar app.jar

# 创建日志目录
RUN mkdir -p /app/logs && chown -R appuser:appgroup /app

USER appuser

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:9002/actuator/health || exit 1

# JVM 参数
ENV JAVA_OPTS="-Xms256m -Xmx512m \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -Djava.security.egd=file:/dev/./urandom"

ENV SERVER_PORT=9002

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
