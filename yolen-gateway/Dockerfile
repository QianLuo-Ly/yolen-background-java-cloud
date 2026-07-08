# ==========================================
# 多阶段构建 Dockerfile — yolen-gateway
# 网关服务，端口 8080
#
# 构建：docker build -t yolen-gateway:latest -f yolen-gateway/Dockerfile .
# ==========================================

# ========== 第一阶段：Maven 构建 ==========
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 1. 先复制 POM 文件（利用 Docker 缓存层，依赖不变则跳过下载）
COPY pom.xml .
COPY yolen-common/pom.xml   yolen-common/
COPY yolen-api/pom.xml      yolen-api/
COPY yolen-gateway/pom.xml  yolen-gateway/
COPY yolen-auth/pom.xml     yolen-auth/
COPY yolen-system/pom.xml   yolen-system/
COPY yolen-ai/pom.xml       yolen-ai/

RUN mvn dependency:go-offline -B -pl yolen-gateway -am

# 2. 复制源码
COPY yolen-common/src   yolen-common/src
COPY yolen-api/src      yolen-api/src
COPY yolen-gateway/src  yolen-gateway/src
COPY yolen-auth/src     yolen-auth/src
COPY yolen-system/src   yolen-system/src
COPY yolen-ai/src       yolen-ai/src

# 3. 编译指定模块（跳过测试）
RUN mvn clean package -DskipTests -B -pl yolen-gateway -am

# ========== 第二阶段：运行镜像 ==========
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="yolen-team"
LABEL description="YoLen Cloud - Gateway 网关服务"

WORKDIR /app

# 安全：创建非 root 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# 从构建阶段复制 JAR
COPY --from=builder /build/yolen-gateway/target/yolen-gateway-*.jar app.jar

# 创建日志目录
RUN mkdir -p /app/logs && chown -R appuser:appgroup /app

USER appuser

# 健康检查（端口 8080）
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# JVM 参数
ENV JAVA_OPTS="-Xms256m -Xmx512m \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -Djava.security.egd=file:/dev/./urandom"

ENV SERVER_PORT=8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
