# ==========================================
# 多阶段构建 Dockerfile — yolen-ai
# AI 对话服务，端口 9003
#
# 构建：docker build -t yolen-ai:latest -f yolen-ai/Dockerfile .
# ==========================================

# ========== 第一阶段：Maven 构建 ==========
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 1. 先复制 POM 文件（利用 Docker 缓存层，依赖不变则跳过下载）
COPY pom.xml .
COPY yolen-common/pom.xml     yolen-common/
COPY yolen-framework/pom.xml  yolen-framework/
COPY yolen-ai/pom.xml         yolen-ai/

RUN mvn dependency:go-offline -B -pl yolen-ai -am

# 2. 复制源码
COPY yolen-common/src     yolen-common/src
COPY yolen-framework/src  yolen-framework/src
COPY yolen-ai/src         yolen-ai/src

# 3. 编译指定模块（跳过测试）
RUN mvn clean package -DskipTests -B -pl yolen-ai -am

# ========== 第二阶段：运行镜像 ==========
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="yolen-team"
LABEL description="YoLen Cloud - AI 对话服务"

WORKDIR /app

# 安全：创建非 root 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# 从构建阶段复制 JAR
COPY --from=builder /build/yolen-ai/target/yolen-ai-*.jar app.jar

# 创建日志目录
RUN mkdir -p /app/logs && chown -R appuser:appgroup /app

USER appuser

# 健康检查（端口 9003）
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:9003/actuator/health || exit 1

# JVM 参数
ENV JAVA_OPTS="-Xms256m -Xmx512m \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -Djava.security.egd=file:/dev/./urandom"

ENV SERVER_PORT=9003

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
