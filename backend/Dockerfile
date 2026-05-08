# 学生管理系统后端 Dockerfile
# 多阶段构建，支持 ARM64 和 AMD64

# ============ 构建阶段 ============
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 配置 Maven 使用阿里云镜像（加速国内下载）
RUN mkdir -p /root/.m2 && \
    echo '<?xml version="1.0" encoding="UTF-8"?>\n\
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"\n\
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"\n\
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">\n\
  <mirrors>\n\
    <mirror>\n\
      <id>aliyun</id>\n\
      <mirrorOf>central</mirrorOf>\n\
      <name>Aliyun Maven Mirror</name>\n\
      <url>https://maven.aliyun.com/repository/public</url>\n\
    </mirror>\n\
  </mirrors>\n\
</settings>' > /root/.m2/settings.xml

# 复制 pom.xml 先下载依赖（利用缓存）
COPY pom.xml .

# 下载依赖，添加重试机制
RUN --mount=type=cache,target=/root/.m2/repository \
    mvn dependency:resolve -B || \
    mvn dependency:resolve -B || \
    mvn dependency:resolve -B

# 复制源代码并构建
COPY src ./src
RUN --mount=type=cache,target=/root/.m2/repository \
    mvn clean package -DskipTests -B

# ============ 运行阶段 ============
FROM eclipse-temurin:17-jre

LABEL maintainer="CampusHub"
LABEL description="学生管理系统后端服务"

WORKDIR /app

# 创建数据目录
RUN mkdir -p /app/data

# 从构建阶段复制 jar 包
COPY --from=builder /app/target/app.jar app.jar

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/ || exit 1

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
