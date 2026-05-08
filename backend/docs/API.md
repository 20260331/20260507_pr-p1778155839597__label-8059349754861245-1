# CampusHub API 接口文档

## 概述

本文档描述了学生管理系统的所有API接口。系统采用传统的MVC架构，大部分接口返回HTML页面，部分接口返回JSON数据。

- **基础URL**: `http://localhost:8081`
- **认证方式**: Session Cookie
- **CSRF保护**: 所有POST请求需要携带CSRF Token

## 接口规范

### 请求格式

| 类型 | Content-Type |
|------|--------------|
| 表单提交 | application/x-www-form-urlencoded |
| JSON请求 | application/json |
| 文件上传 | multipart/form-data |

### 响应格式

#### 页面响应
返回HTML页面，HTTP状态码200。

#### JSON响应
```json
{
    "code": 200,
    "message": "操作成功",
    "data": { ... }
}
```

#### 错误响应
```json
{
    "code": 500,
    "message": "错误描述"
}
```

### 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 302 | 重定向 |
| 400 | 请求参数错误 |
| 401 | 未认证 |
| 403 | 无权限/CSRF验证失败 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 认证相关

### 登录页面
```
GET /login
```
返回登录页面HTML。

### 用户登录
```
POST /login
Content-Type: application/x-www-form-urlencoded

参数:
- username: 用户名 (必填)
- password: 密码 (必填)

响应:
- 成功: 302 重定向到 /
- 失败: 302 重定向到 /login?error
```

### 用户登出
```
GET /logout

响应:
- 302 重定向到 /login
```

---

## 仪表盘

### 首页
```
GET /

权限: 所有已登录用户
响应: 仪表盘HTML页面
```

### 获取统计数据 (JSON)
```
GET /api/dashboard/stats

权限: 所有已登录用户
响应:
{
    "code": 200,
    "data": {
        "studentCount": 100,
        "courseCount": 20,
        "teacherCount": 10,
        "passRate": 85.5
    }
}
```

---

## 学生管理

### 学生列表
```
GET /students

参数:
- page: 页码 (默认1)
- size: 每页数量 (默认10)
- keyword: 搜索关键词 (可选)
- classId: 班级ID筛选 (可选)

权限: 管理员、教师
响应: 学生列表HTML页面
```

### 添加学生页面
```
GET /students/add

权限: 管理员
响应: 学生表单HTML页面
```

### 保存学生
```
POST /students/save
Content-Type: application/x-www-form-urlencoded

参数:
- studentNo: 学号 (必填)
- name: 姓名 (必填)
- gender: 性别
- birthDate: 出生日期
- phone: 电话
- email: 邮箱
- classId: 班级ID
- createAccount: 是否创建账号 (true/false)
- _csrf: CSRF Token (必填)

权限: 管理员
响应: 302 重定向到 /students
```

### 编辑学生页面
```
GET /students/edit/{id}

权限: 管理员
响应: 学生表单HTML页面
```

### 更新学生
```
POST /students/update
Content-Type: application/x-www-form-urlencoded

参数: 同保存学生，额外需要 id 字段

权限: 管理员
响应: 302 重定向到 /students
```

### 删除学生 (JSON)
```
POST /students/delete/{id}

权限: 管理员
响应:
{
    "code": 200,
    "message": "删除成功"
}
```

---

## 课程管理

### 课程列表
```
GET /courses

参数:
- page: 页码 (默认1)
- size: 每页数量 (默认10)
- keyword: 搜索关键词 (可选)

权限: 管理员、教师
响应: 课程列表HTML页面
```

### 添加课程页面
```
GET /courses/add

权限: 管理员、教师
响应: 课程表单HTML页面
```

### 保存课程
```
POST /courses/save
Content-Type: application/x-www-form-urlencoded

参数:
- courseCode: 课程代码 (必填)
- courseName: 课程名称 (必填)
- credit: 学分
- hours: 学时
- teacherName: 授课教师
- maxStudents: 最大选课人数
- semester: 学期
- description: 课程描述
- _csrf: CSRF Token (必填)

权限: 管理员、教师
响应: 302 重定向到 /courses
```

### 删除课程 (JSON)
```
POST /courses/delete/{id}

权限: 管理员
响应:
{
    "code": 200,
    "message": "删除成功"
}
```

---

## 选课管理

### 选课列表
```
GET /enrollments

参数:
- page: 页码 (默认1)
- status: 状态筛选 (0-待审核, 1-已通过, 2-已退选)

权限: 所有已登录用户
响应: 选课列表HTML页面
```

### 可选课程页面
```
GET /enrollments/available

权限: 学生
响应: 可选课程HTML页面
```

### 学生选课 (JSON)
```
POST /enrollments/enroll
Content-Type: application/x-www-form-urlencoded

参数:
- courseId: 课程ID (必填)
- _csrf: CSRF Token (必填)

权限: 学生
响应:
{
    "code": 200,
    "message": "选课成功，等待审批"
}
```

### 审批选课 (JSON)
```
POST /enrollments/approve/{id}

权限: 管理员
响应:
{
    "code": 200,
    "message": "审批成功"
}
```

### 退选 (JSON)
```
POST /enrollments/drop/{id}

权限: 管理员、学生(自己的)
响应:
{
    "code": 200,
    "message": "退选成功"
}
```

---

## 成绩管理

### 成绩列表
```
GET /scores

参数:
- page: 页码 (默认1)
- keyword: 搜索关键词 (可选)
- courseId: 课程ID筛选 (可选)
- examType: 考试类型 (1-期中, 2-期末, 3-平时)

权限: 管理员、教师
响应: 成绩列表HTML页面
```

### 我的成绩
```
GET /scores/my

权限: 学生
响应: 学生个人成绩HTML页面
```

### 成绩录入页面
```
GET /scores/input

权限: 管理员、教师
响应: 成绩录入HTML页面
```

### 保存成绩 (JSON)
```
POST /scores/save
Content-Type: application/x-www-form-urlencoded

参数:
- studentId: 学生ID (必填)
- courseId: 课程ID (必填)
- score: 成绩 (必填, 0-100)
- examType: 考试类型 (必填)
- _csrf: CSRF Token (必填)

权限: 管理员、教师
响应:
{
    "code": 200,
    "message": "成绩录入成功"
}
```

### 成绩分析
```
GET /scores/analysis

参数:
- courseId: 课程ID (可选)

权限: 管理员、教师
响应: 成绩分析HTML页面
```

---

## 用户管理

### 用户列表
```
GET /users

参数:
- page: 页码 (默认1)
- keyword: 搜索关键词 (可选)
- role: 角色筛选 (ADMIN/TEACHER/STUDENT)

权限: 管理员
响应: 用户列表HTML页面
```

### 切换用户状态 (JSON)
```
POST /users/toggle/{id}

权限: 管理员
响应:
{
    "code": 200,
    "message": "用户已启用/禁用"
}
```

### 重置密码 (JSON)
```
POST /users/reset-password/{id}
Content-Type: application/x-www-form-urlencoded

参数:
- newPassword: 新密码 (必填)
- _csrf: CSRF Token (必填)

权限: 管理员
响应:
{
    "code": 200,
    "message": "密码重置成功"
}
```

---

## 数据导出

### 导出页面
```
GET /export

权限: 管理员、教师
响应: 导出页面HTML
```

### 导出学生数据
```
GET /export/students

权限: 管理员、教师
响应: Excel文件下载 (students.xlsx)
```

### 导出课程数据
```
GET /export/courses

权限: 管理员、教师
响应: Excel文件下载 (courses.xlsx)
```

### 导出成绩数据
```
GET /export/scores

参数:
- courseId: 课程ID (可选)

权限: 管理员、教师
响应: Excel文件下载 (scores.xlsx)
```

---

## 操作日志

### 日志列表
```
GET /logs

参数:
- page: 页码 (默认1)
- module: 模块筛选 (可选)
- username: 用户名筛选 (可选)

权限: 管理员
响应: 日志列表HTML页面
```

---

## 错误响应

### 通用错误格式
```json
{
    "code": 500,
    "message": "错误描述"
}
```

### HTTP状态码
| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 302 | 重定向 |
| 400 | 请求参数错误 |
| 403 | 无权限/CSRF验证失败 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## CSRF Token 使用

### 表单提交
```html
<form method="post">
    <input type="hidden" name="_csrf" th:value="${_csrf_token}">
    <!-- 其他表单字段 -->
</form>
```

### AJAX请求
```javascript
fetch('/api/endpoint', {
    method: 'POST',
    headers: {
        'X-CSRF-TOKEN': getCsrfToken()
    },
    body: formData
});

function getCsrfToken() {
    return document.querySelector('meta[name="_csrf"]')?.content 
        || document.querySelector('input[name="_csrf"]')?.value;
}
```

---

## Swagger UI

系统集成了Swagger UI，可通过以下地址访问完整的API文档：

```
http://localhost:8081/swagger-ui.html
```
