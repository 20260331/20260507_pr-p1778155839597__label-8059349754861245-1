# CampusHub Backend - 学生管理系统后端

基于 SpringBoot 3 + Thymeleaf + SQLite 的学生管理系统后端服务。

## 技术栈

- Java 17
- Spring Boot 3.2
- MyBatis-Plus 3.5
- SQLite
- Thymeleaf
- Apache POI

## 本地运行

```bash
# 使用 Maven 运行
mvn spring-boot:run

# 或打包后运行
mvn clean package -DskipTests
java -jar target/app.jar
```

## Docker 构建

```bash
docker build -t campushub-backend .
docker run -p 8080:8080 campushub-backend
```

## 配置说明

配置文件位于 `src/main/resources/application.yml`

## 默认账号

- 管理员: admin / admin123
- 教师: teacher / teacher123
