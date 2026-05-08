# 学生管理系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph 前端层[前端层 - Thymeleaf]
        A[登录页面] --> B[仪表盘首页]
        B --> C[学生管理]
        B --> D[课程管理]
        B --> E[成绩管理]
        B --> F[选课管理]
        B --> G[用户管理]
        B --> H[数据导出]
    end
    
    subgraph 控制层[Controller层]
        C1[AuthController]
        C2[DashboardController]
        C3[StudentController]
        C4[CourseController]
        C5[ScoreController]
        C6[EnrollmentController]
        C7[UserController]
        C8[ExportController]
    end
    
    subgraph 服务层[Service层]
        S1[AuthService]
        S2[DashboardService]
        S3[StudentService]
        S4[CourseService]
        S5[ScoreService]
        S6[EnrollmentService]
        S7[UserService]
        S8[ExportService]
    end
    
    subgraph 数据层[Mapper层]
        M1[UserMapper]
        M2[StudentMapper]
        M3[CourseMapper]
        M4[ScoreMapper]
        M5[EnrollmentMapper]
    end
    
    subgraph 数据库[SQLite Database]
        DB[(SQLite)]
    end
    
    前端层 --> 控制层
    控制层 --> 服务层
    服务层 --> 数据层
    数据层 --> 数据库
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o| STUDENT : "关联"
    USER {
        int id PK
        string username UK
        string password
        string role "ADMIN/TEACHER/STUDENT"
        string real_name
        datetime created_at
        datetime updated_at
        int enabled
    }
    
    STUDENT {
        int id PK
        string student_no UK
        string name
        string gender
        date birth_date
        string phone
        string email
        string address
        int class_id
        int user_id FK
        datetime created_at
        datetime updated_at
    }
    
    CLASS {
        int id PK
        string class_name
        string grade
        string major
        datetime created_at
    }
    
    COURSE {
        int id PK
        string course_code UK
        string course_name
        int credit
        int hours
        string teacher_name
        int max_students
        string semester
        datetime created_at
        datetime updated_at
    }
    
    ENROLLMENT {
        int id PK
        int student_id FK
        int course_id FK
        datetime enroll_time
        int status "0-待审核 1-已通过 2-已退选"
    }
    
    SCORE {
        int id PK
        int student_id FK
        int course_id FK
        decimal score
        string grade_level "A/B/C/D/F"
        int exam_type "1-期中 2-期末 3-平时"
        datetime recorded_at
        string recorded_by
    }
    
    OPERATION_LOG {
        int id PK
        int user_id FK
        string operation
        string module
        string detail
        string ip
        datetime created_at
    }
    
    STUDENT }o--|| CLASS : "属于"
    STUDENT ||--o{ ENROLLMENT : "选课"
    COURSE ||--o{ ENROLLMENT : "被选"
    STUDENT ||--o{ SCORE : "成绩"
    COURSE ||--o{ SCORE : "课程成绩"
    USER ||--o{ OPERATION_LOG : "操作日志"
```

## 3. 接口清单

### 3.1 AuthController - 认证模块
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /login | 登录页面 |
| POST | /login | 用户登录 |
| GET | /logout | 用户登出 |

### 3.2 DashboardController - 仪表盘
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | / | 首页仪表盘 |
| GET | /api/dashboard/stats | 获取统计数据 |
| GET | /api/dashboard/score-distribution | 成绩分布数据 |

### 3.3 StudentController - 学生管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /students | 学生列表页 |
| GET | /students/add | 添加学生页 |
| POST | /students/save | 保存学生 |
| GET | /students/edit/{id} | 编辑学生页 |
| POST | /students/update | 更新学生 |
| POST | /students/delete/{id} | 删除学生 |

### 3.4 CourseController - 课程管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /courses | 课程列表页 |
| GET | /courses/add | 添加课程页 |
| POST | /courses/save | 保存课程 |
| GET | /courses/edit/{id} | 编辑课程页 |
| POST | /courses/update | 更新课程 |
| POST | /courses/delete/{id} | 删除课程 |

### 3.5 EnrollmentController - 选课管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /enrollments | 选课列表页 |
| GET | /enrollments/available | 可选课程页 |
| POST | /enrollments/enroll | 学生选课 |
| POST | /enrollments/drop/{id} | 退选课程 |
| POST | /enrollments/approve/{id} | 审批选课 |

### 3.6 ScoreController - 成绩管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /scores | 成绩列表页 |
| GET | /scores/input | 成绩录入页 |
| POST | /scores/save | 保存成绩 |
| GET | /scores/analysis | 成绩分析页 |
| GET | /scores/student/{id} | 学生成绩详情 |

### 3.7 UserController - 用户管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /users | 用户列表页 |
| GET | /users/add | 添加用户页 |
| POST | /users/save | 保存用户 |
| POST | /users/toggle/{id} | 启用/禁用用户 |
| POST | /users/reset-password/{id} | 重置密码 |

### 3.8 ExportController - 数据导出
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /export | 导出页面 |
| GET | /export/students | 导出学生Excel |
| GET | /export/scores | 导出成绩Excel |
| GET | /export/courses | 导出课程Excel |

## 4. UI/UX 规范

### 4.1 色彩系统
- 主色调: `#4A90D9` (科技蓝)
- 成功色: `#52C41A`
- 警告色: `#FAAD14`
- 错误色: `#F5222D`
- 背景色: `#F0F2F5`
- 卡片背景: `#FFFFFF`
- 文字主色: `#333333`
- 文字次色: `#666666`
- 边框色: `#E8E8E8`

### 4.2 字体规范
- 主字体: `-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Microsoft YaHei'`
- 标题字号: 24px / 20px / 16px
- 正文字号: 14px
- 辅助字号: 12px

### 4.3 间距规范
- 页面边距: 24px
- 卡片内边距: 20px
- 元素间距: 16px
- 紧凑间距: 8px

### 4.4 圆角规范
- 卡片圆角: 8px
- 按钮圆角: 4px
- 输入框圆角: 4px
- 标签圆角: 2px

### 4.5 阴影规范
- 卡片阴影: `0 2px 8px rgba(0, 0, 0, 0.08)`
- 悬浮阴影: `0 4px 12px rgba(0, 0, 0, 0.12)`

## 5. 权限矩阵

| 功能模块 | 管理员 | 教师 | 学生 |
|---------|--------|------|------|
| 仪表盘 | ✓ | ✓ | ✓(受限) |
| 学生管理 | ✓ | ✓(只读) | ✗ |
| 课程管理 | ✓ | ✓ | ✗ |
| 选课管理 | ✓(审批) | ✓(查看) | ✓(选课) |
| 成绩管理 | ✓ | ✓(录入) | ✓(查看自己) |
| 用户管理 | ✓ | ✗ | ✗ |
| 数据导出 | ✓ | ✓ | ✗ |
