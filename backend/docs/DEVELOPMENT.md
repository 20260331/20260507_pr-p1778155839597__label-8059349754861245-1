# 开发指南

## 目录
1. [开发环境搭建](#开发环境搭建)
2. [项目架构](#项目架构)
3. [代码规范](#代码规范)
4. [开发流程](#开发流程)
5. [常用开发任务](#常用开发任务)
6. [调试技巧](#调试技巧)
7. [扩展开发](#扩展开发)

---

## 开发环境搭建

### 必需工具

| 工具 | 版本要求 | 用途 |
|------|----------|------|
| JDK | 17+ | Java运行环境 |
| Maven | 3.8+ | 项目构建 |
| Git | 2.30+ | 版本控制 |
| IDE | IntelliJ IDEA / VS Code | 代码编辑 |

### 推荐IDE配置

#### IntelliJ IDEA
1. 安装插件：Lombok, Spring Boot Assistant
2. 启用注解处理：Settings → Build → Compiler → Annotation Processors → Enable
3. 配置代码风格：Settings → Editor → Code Style → Java → Import Scheme

#### VS Code
推荐扩展：
- Extension Pack for Java
- Spring Boot Extension Pack
- Lombok Annotations Support

### 首次运行

```bash
# 1. 克隆项目
git clone <repository-url>
cd student-management/backend

# 2. 安装依赖
mvn clean install -DskipTests

# 3. 运行项目
mvn spring-boot:run

# 4. 访问系统
# http://localhost:8081
```

---

## 项目架构

### 目录结构

```
backend/
├── src/main/java/com/studentmgmt/
│   ├── StudentManagementApplication.java  # 启动类
│   ├── common/                            # 通用类
│   │   └── Result.java                    # 统一响应封装
│   ├── config/                            # 配置类
│   │   ├── DataSourceConfig.java          # 数据源配置
│   │   ├── DatabaseInitializer.java       # 数据库初始化
│   │   ├── MybatisPlusConfig.java         # MyBatis-Plus配置
│   │   ├── OpenApiConfig.java             # Swagger配置
│   │   └── WebMvcConfig.java              # Web MVC配置
│   ├── controller/                        # 控制器层
│   │   ├── AuthController.java            # 认证控制器
│   │   ├── StudentController.java         # 学生管理
│   │   ├── CourseController.java          # 课程管理
│   │   ├── EnrollmentController.java      # 选课管理
│   │   ├── ScoreController.java           # 成绩管理
│   │   ├── UserController.java            # 用户管理
│   │   ├── ExportController.java          # 数据导出
│   │   ├── LogController.java             # 日志查看
│   │   └── DashboardController.java       # 仪表盘
│   ├── entity/                            # 实体类
│   │   ├── User.java                      # 用户
│   │   ├── Student.java                   # 学生
│   │   ├── Course.java                    # 课程
│   │   ├── Enrollment.java                # 选课记录
│   │   ├── Score.java                     # 成绩
│   │   ├── ClassInfo.java                 # 班级
│   │   └── OperationLog.java              # 操作日志
│   ├── mapper/                            # 数据访问层
│   │   ├── UserMapper.java
│   │   ├── StudentMapper.java
│   │   ├── CourseMapper.java
│   │   ├── EnrollmentMapper.java
│   │   ├── ScoreMapper.java
│   │   ├── ClassMapper.java
│   │   └── OperationLogMapper.java
│   ├── service/                           # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── StudentService.java
│   │   ├── CourseService.java
│   │   ├── EnrollmentService.java
│   │   ├── ScoreService.java
│   │   ├── ClassService.java
│   │   ├── ExportService.java
│   │   └── OperationLogService.java
│   ├── interceptor/                       # 拦截器
│   │   └── AuthInterceptor.java           # 认证拦截器
│   ├── filter/                            # 过滤器
│   │   ├── CsrfFilter.java                # CSRF防护
│   │   └── XssFilter.java                 # XSS防护
│   ├── exception/                         # 异常处理
│   │   ├── BusinessException.java         # 业务异常
│   │   └── GlobalExceptionHandler.java    # 全局异常处理
│   └── util/                              # 工具类
│       ├── MD5Util.java                   # MD5加密
│       ├── PasswordUtil.java              # 密码工具
│       └── SqlInjectionUtil.java          # SQL注入防护
├── src/main/resources/
│   ├── application.yml                    # 主配置文件
│   ├── logback-spring.xml                 # 日志配置
│   ├── schema.sql                         # 数据库初始化脚本
│   ├── static/                            # 静态资源
│   │   ├── css/style.css                  # 样式文件
│   │   └── js/common.js                   # 公共脚本
│   └── templates/                         # Thymeleaf模板
│       ├── layout.html                    # 布局模板
│       ├── login.html                     # 登录页
│       ├── dashboard.html                 # 仪表盘
│       ├── student/                       # 学生管理页面
│       ├── course/                        # 课程管理页面
│       ├── enrollment/                    # 选课管理页面
│       ├── score/                         # 成绩管理页面
│       ├── user/                          # 用户管理页面
│       ├── export/                        # 导出页面
│       └── log/                           # 日志页面
└── src/test/java/                         # 测试代码
```

### 分层架构

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │ Controllers │  │  Templates  │  │ Static Assets   │  │
│  └─────────────┘  └─────────────┘  └─────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                     Business Layer                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │  Services   │  │   Filters   │  │  Interceptors   │  │
│  └─────────────┘  └─────────────┘  └─────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                   Data Access Layer                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐  │
│  │   Mappers   │  │  Entities   │  │  MyBatis-Plus   │  │
│  └─────────────┘  └─────────────┘  └─────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                     Database Layer                       │
│  ┌─────────────────────────────────────────────────────┐│
│  │                     SQLite                          ││
│  └─────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────┘
```

### 请求处理流程

```
HTTP Request
     │
     ▼
┌─────────────┐
│   Filter    │ ← XssFilter, CsrfFilter
└─────────────┘
     │
     ▼
┌─────────────┐
│ Interceptor │ ← AuthInterceptor (认证检查)
└─────────────┘
     │
     ▼
┌─────────────┐
│ Controller  │ ← 处理请求，调用Service
└─────────────┘
     │
     ▼
┌─────────────┐
│  Service    │ ← 业务逻辑处理
└─────────────┘
     │
     ▼
┌─────────────┐
│   Mapper    │ ← 数据库操作
└─────────────┘
     │
     ▼
┌─────────────┐
│  Database   │
└─────────────┘
```

---

## 代码规范

### 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 类名 | 大驼峰 | `StudentService` |
| 方法名 | 小驼峰 | `findByStudentNo` |
| 变量名 | 小驼峰 | `studentList` |
| 常量 | 全大写下划线 | `ROLE_ADMIN` |
| 包名 | 全小写 | `com.studentmgmt.service` |

### Controller规范

```java
@Slf4j
@Controller
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {
    
    private final StudentService studentService;
    
    /**
     * 学生列表页面
     */
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            HttpSession session,
            Model model) {
        
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 业务逻辑
        IPage<Student> pageResult = studentService.findPage(page, size, keyword, null);
        
        // 设置模型属性
        model.addAttribute("students", pageResult.getRecords());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageResult.getPages());
        
        return "student/list";
    }
}
```

### Service规范

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
    private final StudentMapper studentMapper;
    
    /**
     * 创建学生
     * 
     * @param student 学生信息
     * @param createAccount 是否创建账号
     * @return 是否成功
     */
    @Transactional
    public boolean createStudent(Student student, boolean createAccount) {
        // 参数校验
        if (existsByStudentNo(student.getStudentNo())) {
            log.warn("学号已存在: {}", student.getStudentNo());
            return false;
        }
        
        // 业务逻辑
        student.setCreatedAt(LocalDateTime.now());
        
        // 保存数据
        return save(student);
    }
}
```

### Mapper规范

```java
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    /**
     * 根据学号查询学生
     */
    @Select("SELECT * FROM tb_student WHERE student_no = #{studentNo}")
    Student findByStudentNo(@Param("studentNo") String studentNo);
    
    /**
     * 分页查询（带班级信息）
     */
    @Select("""
        <script>
        SELECT s.*, c.class_name, c.grade, c.major
        FROM tb_student s
        LEFT JOIN tb_class c ON s.class_id = c.id
        WHERE 1=1
        <if test="keyword != null and keyword != ''">
            AND (s.student_no LIKE CONCAT('%', #{keyword}, '%')
                 OR s.name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        ORDER BY s.created_at DESC
        </script>
    """)
    IPage<Student> findPageWithClass(Page<Student> page, @Param("keyword") String keyword);
}
```

### 注释规范

```java
/**
 * 用户服务
 * 
 * <p>处理用户认证、授权等核心业务逻辑
 * 
 * @author Developer
 * @since 1.0.0
 */
@Service
public class UserService {
    
    /**
     * 用户登录
     * 
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录成功返回用户对象，失败返回null
     * @throws BusinessException 账号被禁用时抛出
     */
    public User login(String username, String password) {
        // 实现...
    }
}
```

---

## 开发流程

### 新增功能流程

1. **需求分析** - 明确功能需求和边界
2. **数据库设计** - 设计表结构，更新schema.sql
3. **实体类** - 创建Entity类
4. **Mapper层** - 创建Mapper接口和SQL
5. **Service层** - 实现业务逻辑
6. **Controller层** - 处理HTTP请求
7. **前端页面** - 创建Thymeleaf模板
8. **测试** - 编写单元测试和集成测试
9. **文档** - 更新API文档

### Git工作流

```bash
# 1. 创建功能分支
git checkout -b feature/new-feature

# 2. 开发并提交
git add .
git commit -m "feat: 添加新功能"

# 3. 推送分支
git push origin feature/new-feature

# 4. 创建Pull Request

# 5. 合并后删除分支
git checkout main
git pull
git branch -d feature/new-feature
```

### 提交信息规范

```
<type>: <subject>

类型(type):
- feat: 新功能
- fix: 修复bug
- docs: 文档更新
- style: 代码格式调整
- refactor: 重构
- test: 测试相关
- chore: 构建/工具相关

示例:
feat: 添加学生批量导入功能
fix: 修复选课人数统计错误
docs: 更新API文档
```

---

## 常用开发任务

### 添加新的实体

```java
// 1. 创建实体类
@Data
@TableName("tb_new_entity")
public class NewEntity {
    @TableId(type = IdType.NONE)
    private Integer id;
    private String name;
    private LocalDateTime createdAt;
}

// 2. 创建Mapper
@Mapper
public interface NewEntityMapper extends BaseMapper<NewEntity> {
}

// 3. 创建Service
@Service
@RequiredArgsConstructor
public class NewEntityService extends ServiceImpl<NewEntityMapper, NewEntity> {
}

// 4. 更新schema.sql
CREATE TABLE IF NOT EXISTS tb_new_entity (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### 添加新的API接口

```java
// Controller中添加
@PostMapping("/api/new-endpoint")
@ResponseBody
public Result<String> newEndpoint(@RequestBody NewRequest request) {
    // 业务逻辑
    return Result.success("操作成功");
}
```

### 添加新的页面

```html
<!-- templates/new/page.html -->
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout"
      layout:decorate="~{layout}">
<head>
    <title>新页面</title>
</head>
<body>
    <span layout:fragment="page-title">新页面</span>
    
    <div layout:fragment="content">
        <div class="page-card">
            <!-- 页面内容 -->
        </div>
    </div>
</body>
</html>
```

### 添加权限控制

```java
// 在Controller方法中检查权限
@GetMapping("/admin-only")
public String adminOnly(HttpSession session) {
    User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
    if (!user.isAdmin()) {
        throw new BusinessException("无权限访问");
    }
    return "admin/page";
}

// 或在模板中控制显示
<div th:if="${user.role eq 'ADMIN'}">
    <!-- 仅管理员可见 -->
</div>
```

---

## 调试技巧

### 日志调试

```java
@Slf4j
public class MyService {
    public void myMethod() {
        log.debug("调试信息: {}", variable);
        log.info("一般信息");
        log.warn("警告信息");
        log.error("错误信息", exception);
    }
}
```

### 配置开发环境日志级别

```yaml
# application.yml
logging:
  level:
    com.studentmgmt: DEBUG
    org.springframework.web: DEBUG
```

### 数据库调试

```bash
# 直接查看SQLite数据库
sqlite3 data/student_management.db

# 常用命令
.tables              # 列出所有表
.schema tb_student   # 查看表结构
SELECT * FROM tb_student LIMIT 10;  # 查询数据
```

### 远程调试

```bash
# 启动时添加调试参数
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -jar app.jar

# IDE中配置Remote Debug，连接5005端口
```

---

## 扩展开发

### 添加新的数据库支持

1. 添加数据库驱动依赖到pom.xml
2. 修改DataSourceConfig配置
3. 调整SQL语法兼容性

### 添加缓存支持

```java
// 1. 添加依赖
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>

// 2. 启用缓存
@EnableCaching
@SpringBootApplication
public class Application { }

// 3. 使用缓存
@Cacheable("students")
public Student findById(Integer id) {
    return studentMapper.selectById(id);
}
```

### 添加消息队列

```java
// 异步处理示例
@Async
public void asyncProcess(Data data) {
    // 异步处理逻辑
}
```

### 添加定时任务

```java
@Component
public class ScheduledTasks {
    
    @Scheduled(cron = "0 0 2 * * ?")  // 每天凌晨2点
    public void dailyTask() {
        // 定时任务逻辑
    }
}
```

---

## 常见问题

### Q: 如何重置开发数据库？
A: 删除 `data/student_management.db` 文件，重启应用即可。

### Q: 如何修改默认端口？
A: 修改 `application.yml` 中的 `server.port` 配置。

### Q: 如何添加新的静态资源？
A: 放入 `src/main/resources/static/` 目录，通过 `/资源路径` 访问。

### Q: 如何处理跨域请求？
A: 在 `WebMvcConfig` 中配置CORS：
```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
            .allowedOrigins("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE");
}
```

### Q: 如何自定义错误页面？
A: 创建 `templates/error/404.html`、`templates/error/500.html` 等模板。
