# CampusHub 学生管理系统

## How to Run

### 使用 Docker Compose（推荐）

```bash
# 构建并启动服务
docker-compose up --build -d

# 查看服务状态
docker-compose ps

# 查看实时日志
docker-compose logs -f backend

# 停止服务
docker-compose down
```

### 本地开发运行

```bash
cd backend

# 方式1: Maven直接运行
mvn spring-boot:run

# 方式2: 打包后运行
mvn clean package -DskipTests
java -jar target/app.jar
```

---

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| backend | 8080 | 后端管理系统（本地运行） |
| backend | 8081 | 后端管理系统（Docker运行） |

访问地址：
- 本地运行：http://localhost:8080
- Docker运行：http://localhost:8081

---

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | teacher | teacher123 |
| 学生 | student | student123 |

---

## 题目内容

基于SpringBoot+javaweb实现学生管理系统，并用SQLite进行数据持久化，功能你来完善


基于 Spring Boot + Thymeleaf + SQLite 的智慧校园学生管理系统，实现以下功能：

1. **用户认证** - 登录/登出，支持管理员、教师、学生三种角色
2. **学生管理** - 学生信息的增删改查，支持创建关联账号
3. **课程管理** - 课程信息管理，教师只能管理自己的课程
4. **选课管理** - 学生选课/退课，管理员审批选课申请
5. **成绩管理** - 成绩录入和查询，自动计算等级（A/B/C/D/F）
6. **数据导出** - 导出学生、课程、成绩信息为Excel文件
7. **操作日志** - 记录系统操作日志（仅管理员可查看）
8. **仪表盘** - 展示统计数据和快捷操作入口

---

## 系统要求

### 最低配置
| 项目 | 要求 |
|------|------|
| CPU | 1核心 |
| 内存 | 512MB |
| 磁盘 | 500MB 可用空间 |
| Java | 17+ (本地运行) |
| Docker | 20.10+ (容器运行) |

### 推荐配置
| 项目 | 要求 |
|------|------|
| CPU | 2核心+ |
| 内存 | 1GB+ |
| 磁盘 | 1GB+ 可用空间 |

---

## 功能模块

### 权限矩阵

| 功能模块 | 管理员 | 教师 | 学生 |
|---------|--------|------|------|
| 仪表盘 | ✓ | ✓ | ✓(受限) |
| 学生管理 | ✓ | ✓(只读) | ✗ |
| 课程管理 | ✓ | ✓(仅自己) | ✗ |
| 选课管理 | ✓(审批) | ✓(查看) | ✓(选课) |
| 成绩管理 | ✓ | ✓(录入) | ✓(查看自己) |
| 用户管理 | ✓ | ✗ | ✗ |
| 数据导出 | ✓ | ✓ | ✗ |
| 操作日志 | ✓ | ✗ | ✗ |

### 技术栈

- **后端**: Java 17 + Spring Boot 3.2 + MyBatis-Plus
- **前端**: Thymeleaf + 原生 CSS
- **数据库**: SQLite
- **导出**: Apache POI
- **安全**: BCrypt密码加密 + CSRF防护 + XSS过滤
- **容器化**: Docker + Docker Compose

---

## 项目结构

```
.
├── backend/
│   ├── src/main/java/         # Java源代码
│   ├── src/main/resources/    # 配置和模板
│   ├── src/test/              # 测试代码
│   ├── docs/                  # 项目文档
│   ├── Dockerfile
│   └── pom.xml
├── docker-compose.yml
└── README.md
```

---

## 文档索引

| 文档 | 说明 |
|------|------|
| [API文档](backend/docs/API.md) | 完整的API接口说明 |
| [部署指南](backend/docs/DEPLOYMENT.md) | 生产环境部署和维护 |
| [测试指南](backend/docs/TESTING.md) | 测试套件使用说明 |
| [开发指南](backend/docs/DEVELOPMENT.md) | 开发环境搭建和代码规范 |
| [系统架构](backend/docs/ARCHITECTURE.md) | 系统架构设计和数据模型 |
| [用户手册](backend/docs/USER_MANUAL.md) | 用户操作指南 |

---

## Swagger API文档

启动应用后访问:
- 本地运行：http://localhost:8080/swagger-ui/index.html
- Docker运行：http://localhost:8081/swagger-ui/index.html

---

## 故障排查

### 端口冲突
```bash
# Windows
netstat -ano | findstr :8081

# Linux/macOS
lsof -i :8081
```

### 重置数据库
```bash
rm -rf backend/data/student_management.db
docker-compose down -v
docker-compose up --build -d
```

---

## License

MIT License
