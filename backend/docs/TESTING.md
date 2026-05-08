# 测试指南

## 测试概述

本项目包含三个层次的测试：
- **单元测试**: 测试单个类或方法的功能
- **集成测试**: 测试多个组件协同工作
- **端到端测试**: 测试完整的用户流程

## 测试结构

```
src/test/java/com/studentmgmt/
├── controller/           # 控制器测试
│   └── AuthControllerTest.java       # 认证控制器测试
├── service/              # 服务层单元测试
│   ├── UserServiceTest.java
│   ├── StudentServiceTest.java
│   ├── CourseServiceTest.java
│   ├── EnrollmentServiceTest.java
│   └── ScoreServiceTest.java
├── entity/               # 实体类测试
│   ├── UserTest.java
│   ├── CourseTest.java
│   ├── EnrollmentTest.java
│   └── ScoreTest.java
├── util/                 # 工具类测试
│   ├── MD5UtilTest.java
│   ├── PasswordUtilTest.java
│   └── SqlInjectionUtilTest.java
├── integration/          # 集成测试
│   └── ApiIntegrationTest.java
└── e2e/                  # 端到端测试
    ├── LoginFlowTest.java
    └── StudentManagementFlowTest.java
```

## 运行测试

### 运行所有测试
```bash
cd backend
mvn test
```

### 运行特定测试类
```bash
mvn test -Dtest=UserServiceTest
```

### 运行特定测试方法
```bash
mvn test -Dtest=UserServiceTest#login_Success
```

### 运行特定包的测试
```bash
# 只运行单元测试
mvn test -Dtest="com.studentmgmt.service.*"

# 只运行E2E测试
mvn test -Dtest="com.studentmgmt.e2e.*"
```

### 生成测试报告
```bash
mvn test surefire-report:report
# 报告位置: target/site/surefire-report.html
```

### 测试覆盖率
```bash
mvn test jacoco:report
# 报告位置: target/site/jacoco/index.html
```

---

## 单元测试

### 服务层测试示例

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("登录成功")
    void login_Success() {
        // Given
        User mockUser = new User();
        mockUser.setUsername("admin");
        mockUser.setPassword(MD5Util.md5("admin123"));
        when(userMapper.findByUsername("admin")).thenReturn(mockUser);

        // When
        User result = userService.login("admin", "admin123");

        // Then
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
    }
}
```

### 实体类测试示例

```java
@DisplayName("用户实体测试")
class UserTest {

    @Test
    @DisplayName("管理员角色判断")
    void isAdmin() {
        User user = new User();
        user.setRole(User.ROLE_ADMIN);
        
        assertTrue(user.isAdmin());
        assertFalse(user.isTeacher());
        assertFalse(user.isStudent());
    }
}
```

---

## 集成测试

### 控制器集成测试

```java
@WebMvcTest(AuthController.class)
@DisplayName("认证控制器测试")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    @DisplayName("登录成功重定向")
    void login_Success() throws Exception {
        when(userService.authenticate("admin", "admin123"))
            .thenReturn(new User());

        mockMvc.perform(post("/login")
                .param("username", "admin")
                .param("password", "admin123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }
}
```

### 数据库集成测试

```java
@SpringBootTest
@DisplayName("API集成测试")
class ApiIntegrationTest {

    @Autowired
    private UserService userService;

    @Test
    @DisplayName("用户登录集成测试")
    void loginIntegration() {
        // 使用真实数据库
        User user = userService.login("admin", "admin123");
        assertNotNull(user);
    }
}
```

---

## 端到端测试

### 完整流程测试

```java
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("登录流程E2E测试")
class LoginFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("完整登录流程")
    void completeLoginFlow() throws Exception {
        // 1. 访问登录页
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk());

        // 2. 执行登录
        MvcResult result = mockMvc.perform(post("/login")
                .param("username", "admin")
                .param("password", "admin123"))
            .andExpect(status().is3xxRedirection())
            .andReturn();

        // 3. 访问受保护资源
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession();
        mockMvc.perform(get("/").session(session))
            .andExpect(status().isOk());

        // 4. 登出
        mockMvc.perform(get("/logout").session(session))
            .andExpect(redirectedUrl("/login"));
    }
}
```

---

## 测试最佳实践

### 1. 命名规范
- 测试类: `XxxTest.java`
- 测试方法: `methodName_Scenario_ExpectedResult`
- 使用 `@DisplayName` 提供中文描述

### 2. 测试结构 (AAA模式)
```java
@Test
void testMethod() {
    // Arrange (准备)
    // 设置测试数据和Mock

    // Act (执行)
    // 调用被测方法

    // Assert (断言)
    // 验证结果
}
```

### 3. Mock使用
```java
// 使用Mockito模拟依赖
@Mock
private UserMapper userMapper;

// 设置Mock行为
when(userMapper.findByUsername("admin")).thenReturn(mockUser);

// 验证调用
verify(userMapper, times(1)).findByUsername("admin");
```

### 4. 测试数据隔离
- 每个测试方法独立
- 使用 `@BeforeEach` 初始化测试数据
- 避免测试之间的依赖

---

## 测试覆盖目标

| 模块 | 目标覆盖率 |
|------|-----------|
| Service层 | > 80% |
| Controller层 | > 70% |
| Entity层 | > 90% |
| Util层 | > 90% |

---

## CI/CD集成

### GitHub Actions示例
```yaml
name: Test
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run tests
        run: cd backend && mvn test
      - name: Upload coverage
        uses: codecov/codecov-action@v3
```

---

## 常见问题

### Q: 测试数据库如何处理？
A: 测试使用内存SQLite数据库，每次测试自动初始化。

### Q: 如何跳过测试？
A: 使用 `mvn package -DskipTests`

### Q: 测试失败如何调试？
A: 
1. 查看测试报告: `target/surefire-reports/`
2. 使用IDE调试模式
3. 添加日志输出
