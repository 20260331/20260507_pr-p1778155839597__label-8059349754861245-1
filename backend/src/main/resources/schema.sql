-- 学生管理系统数据库初始化脚本
-- SQLite Database Schema

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    real_name VARCHAR(50),
    enabled INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 班级表
CREATE TABLE IF NOT EXISTS tb_class (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    class_name VARCHAR(50) NOT NULL,
    grade VARCHAR(20),
    major VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 学生表
CREATE TABLE IF NOT EXISTS tb_student (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_no VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(200),
    class_id INTEGER,
    user_id INTEGER,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (class_id) REFERENCES tb_class(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 课程表
CREATE TABLE IF NOT EXISTS tb_course (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    course_name VARCHAR(100) NOT NULL,
    credit INTEGER DEFAULT 0,
    hours INTEGER DEFAULT 0,
    teacher_name VARCHAR(50),
    max_students INTEGER DEFAULT 100,
    semester VARCHAR(20),
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 选课表
CREATE TABLE IF NOT EXISTS tb_enrollment (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    enroll_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    status INTEGER DEFAULT 0,
    FOREIGN KEY (student_id) REFERENCES tb_student(id),
    FOREIGN KEY (course_id) REFERENCES tb_course(id),
    UNIQUE(student_id, course_id)
);

-- 成绩表
CREATE TABLE IF NOT EXISTS tb_score (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    score DECIMAL(5,2),
    grade_level VARCHAR(5),
    exam_type INTEGER DEFAULT 2,
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    recorded_by VARCHAR(50),
    FOREIGN KEY (student_id) REFERENCES tb_student(id),
    FOREIGN KEY (course_id) REFERENCES tb_course(id)
);

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    username VARCHAR(50),
    operation VARCHAR(50),
    module VARCHAR(50),
    detail TEXT,
    ip VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引 (性能优化)
CREATE INDEX IF NOT EXISTS idx_student_no ON tb_student(student_no);
CREATE INDEX IF NOT EXISTS idx_student_class ON tb_student(class_id);
CREATE INDEX IF NOT EXISTS idx_student_user ON tb_student(user_id);
CREATE INDEX IF NOT EXISTS idx_student_name ON tb_student(name);
CREATE INDEX IF NOT EXISTS idx_course_code ON tb_course(course_code);
CREATE INDEX IF NOT EXISTS idx_course_semester ON tb_course(semester);
CREATE INDEX IF NOT EXISTS idx_enrollment_student ON tb_enrollment(student_id);
CREATE INDEX IF NOT EXISTS idx_enrollment_course ON tb_enrollment(course_id);
CREATE INDEX IF NOT EXISTS idx_enrollment_status ON tb_enrollment(status);
CREATE INDEX IF NOT EXISTS idx_enrollment_composite ON tb_enrollment(student_id, course_id);
CREATE INDEX IF NOT EXISTS idx_score_student ON tb_score(student_id);
CREATE INDEX IF NOT EXISTS idx_score_course ON tb_score(course_id);
CREATE INDEX IF NOT EXISTS idx_score_exam_type ON tb_score(exam_type);
CREATE INDEX IF NOT EXISTS idx_score_composite ON tb_score(student_id, course_id, exam_type);
CREATE INDEX IF NOT EXISTS idx_log_user ON sys_operation_log(user_id);
CREATE INDEX IF NOT EXISTS idx_log_created ON sys_operation_log(created_at);
CREATE INDEX IF NOT EXISTS idx_user_username ON sys_user(username);
CREATE INDEX IF NOT EXISTS idx_user_role ON sys_user(role);

-- 初始化管理员账户 (密码: admin123)
INSERT OR IGNORE INTO sys_user (username, password, role, real_name, enabled) 
VALUES ('admin', '0192023a7bbd73250516f069df18b500', 'ADMIN', '系统管理员', 1);

-- 初始化教师账户 (密码: teacher123)
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (2, 'teacher', 'a426dcf72ba25d046591f81a5495eab7', 'TEACHER', '张老师', 1);

-- 初始化更多教师账户 (密码: 123456)
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (4, 'liteacher', 'e10adc3949ba59abbe56e057f20f883e', 'TEACHER', '李老师', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (5, 'wangteacher', 'e10adc3949ba59abbe56e057f20f883e', 'TEACHER', '王老师', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (6, 'zhaoteacher', 'e10adc3949ba59abbe56e057f20f883e', 'TEACHER', '赵老师', 1);

-- 初始化学生账户 (密码: student123) - 关联到测试学生
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (3, 'student', 'ad6a280417a0f533d8b670c61667e1a0', 'STUDENT', '测试学生', 1);

-- 更多学生账户 (密码: 123456)
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (10, '2023001', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '张三', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (11, '2023002', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '李四', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (12, '2023003', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '王五', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (13, '2023004', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '赵六', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (14, '2023005', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '钱七', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (15, '2023006', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '孙八', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (16, '2023007', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '周九', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (17, '2023008', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '吴十', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (18, '2023009', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '郑十一', 1);
INSERT OR IGNORE INTO sys_user (id, username, password, role, real_name, enabled) 
VALUES (19, '2023010', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '冯十二', 1);

-- 初始化测试班级
INSERT OR IGNORE INTO tb_class (id, class_name, grade, major) VALUES (1, '计算机2301班', '2023级', '计算机科学与技术');
INSERT OR IGNORE INTO tb_class (id, class_name, grade, major) VALUES (2, '软件工程2301班', '2023级', '软件工程');
INSERT OR IGNORE INTO tb_class (id, class_name, grade, major) VALUES (3, '计算机2302班', '2023级', '计算机科学与技术');
INSERT OR IGNORE INTO tb_class (id, class_name, grade, major) VALUES (4, '软件工程2302班', '2023级', '软件工程');
INSERT OR IGNORE INTO tb_class (id, class_name, grade, major) VALUES (5, '人工智能2301班', '2023级', '人工智能');

-- 初始化测试课程
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (1, 'CS101', '程序设计基础', 4, 64, '张老师', 60, '2024春季', 'C语言程序设计入门课程，培养编程思维和基础能力');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (2, 'CS102', '数据结构', 4, 64, '李老师', 60, '2024春季', '学习常用数据结构及其算法实现');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (3, 'CS201', '数据库原理', 3, 48, '王老师', 50, '2024春季', '关系数据库理论与SQL语言');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (4, 'CS202', '操作系统', 4, 64, '赵老师', 50, '2024春季', '操作系统原理与Linux实践');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (5, 'CS301', '计算机网络', 3, 48, '张老师', 50, '2024春季', 'TCP/IP协议栈与网络编程');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (6, 'CS302', '软件工程', 3, 48, '李老师', 50, '2024春季', '软件开发流程与项目管理');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (7, 'CS401', '人工智能导论', 3, 48, '王老师', 40, '2024春季', '机器学习与深度学习基础');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (8, 'CS402', 'Web开发技术', 3, 48, '赵老师', 45, '2024春季', '前后端开发技术与框架');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (9, 'MA101', '高等数学', 5, 80, '刘老师', 80, '2024春季', '微积分与线性代数');
INSERT OR IGNORE INTO tb_course (id, course_code, course_name, credit, hours, teacher_name, max_students, semester, description)
VALUES (10, 'EN101', '大学英语', 2, 32, '陈老师', 60, '2024春季', '英语听说读写综合训练');

-- 初始化测试学生（关联到学生用户账号）
-- 为默认student账户创建学生记录
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (100, 'TEST001', '测试学生', '男', '2004-01-01', '13800000000', 'test@student.edu', '测试地址', 1, 3);

INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (1, '2023001', '张三', '男', '2004-03-15', '13800138001', 'zhangsan@student.edu', '北京市海淀区', 1, 10);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (2, '2023002', '李四', '女', '2004-07-22', '13800138002', 'lisi@student.edu', '上海市浦东新区', 1, 11);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (3, '2023003', '王五', '男', '2004-01-08', '13800138003', 'wangwu@student.edu', '广州市天河区', 1, 12);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (4, '2023004', '赵六', '女', '2004-11-30', '13800138004', 'zhaoliu@student.edu', '深圳市南山区', 2, 13);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (5, '2023005', '钱七', '男', '2004-05-18', '13800138005', 'qianqi@student.edu', '杭州市西湖区', 2, 14);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (6, '2023006', '孙八', '女', '2004-09-25', '13800138006', 'sunba@student.edu', '南京市鼓楼区', 2, 15);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (7, '2023007', '周九', '男', '2004-02-14', '13800138007', 'zhoujiu@student.edu', '成都市武侯区', 3, 16);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (8, '2023008', '吴十', '女', '2004-08-06', '13800138008', 'wushi@student.edu', '武汉市洪山区', 3, 17);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (9, '2023009', '郑十一', '男', '2004-12-20', '13800138009', 'zheng11@student.edu', '西安市雁塔区', 4, 18);
INSERT OR IGNORE INTO tb_student (id, student_no, name, gender, birth_date, phone, email, address, class_id, user_id)
VALUES (10, '2023010', '冯十二', '女', '2004-04-10', '13800138010', 'feng12@student.edu', '重庆市渝北区', 5, 19);

-- 初始化选课数据 (status: 0=待审核, 1=已通过, 2=已退选)
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (1, 1, 1, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (2, 1, 2, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (3, 1, 3, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (4, 1, 9, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (5, 2, 1, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (6, 2, 2, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (7, 2, 4, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (8, 3, 1, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (9, 3, 3, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (10, 3, 5, 0);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (11, 4, 2, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (12, 4, 6, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (13, 5, 1, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (14, 5, 7, 0);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (15, 6, 3, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (16, 6, 8, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (17, 7, 1, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (18, 7, 4, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (19, 8, 2, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (20, 8, 5, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (21, 9, 6, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (22, 9, 7, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (23, 10, 7, 1);
INSERT OR IGNORE INTO tb_enrollment (id, student_id, course_id, status) VALUES (24, 10, 8, 1);

-- 初始化成绩数据 (exam_type: 1=期中, 2=期末, 3=平时)
-- 张三的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (1, 1, 1, 92, 'A', 2, '张老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (2, 1, 2, 88, 'B', 2, '李老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (3, 1, 3, 85, 'B', 2, '王老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (4, 1, 9, 78, 'C', 2, '刘老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (5, 1, 1, 88, 'B', 1, '张老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (6, 1, 1, 90, 'A', 3, '张老师');

-- 李四的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (7, 2, 1, 95, 'A', 2, '张老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (8, 2, 2, 91, 'A', 2, '李老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (9, 2, 4, 87, 'B', 2, '赵老师');

-- 王五的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (10, 3, 1, 76, 'C', 2, '张老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (11, 3, 3, 82, 'B', 2, '王老师');

-- 赵六的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (12, 4, 2, 89, 'B', 2, '李老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (13, 4, 6, 94, 'A', 2, '李老师');

-- 钱七的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (14, 5, 1, 68, 'D', 2, '张老师');

-- 孙八的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (15, 6, 3, 72, 'C', 2, '王老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (16, 6, 8, 86, 'B', 2, '赵老师');

-- 周九的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (17, 7, 1, 55, 'F', 2, '张老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (18, 7, 4, 63, 'D', 2, '赵老师');

-- 吴十的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (19, 8, 2, 79, 'C', 2, '李老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (20, 8, 5, 84, 'B', 2, '张老师');

-- 郑十一的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (21, 9, 6, 90, 'A', 2, '李老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (22, 9, 7, 88, 'B', 2, '王老师');

-- 冯十二的成绩
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (23, 10, 7, 96, 'A', 2, '王老师');
INSERT OR IGNORE INTO tb_score (id, student_id, course_id, score, grade_level, exam_type, recorded_by) VALUES (24, 10, 8, 92, 'A', 2, '赵老师');

-- 初始化操作日志示例
INSERT OR IGNORE INTO sys_operation_log (id, user_id, username, operation, module, detail, ip) 
VALUES (1, 1, 'admin', '登录', '认证', '管理员登录系统', '127.0.0.1');
INSERT OR IGNORE INTO sys_operation_log (id, user_id, username, operation, module, detail, ip) 
VALUES (2, 1, 'admin', '添加', '学生管理', '添加学生: 张三', '127.0.0.1');
INSERT OR IGNORE INTO sys_operation_log (id, user_id, username, operation, module, detail, ip) 
VALUES (3, 2, 'teacher', '登录', '认证', '教师登录系统', '127.0.0.1');
INSERT OR IGNORE INTO sys_operation_log (id, user_id, username, operation, module, detail, ip) 
VALUES (4, 2, 'teacher', '录入', '成绩管理', '录入课程CS101成绩', '127.0.0.1');
INSERT OR IGNORE INTO sys_operation_log (id, user_id, username, operation, module, detail, ip) 
VALUES (5, 10, '2023001', '登录', '认证', '学生登录系统', '127.0.0.1');
INSERT OR IGNORE INTO sys_operation_log (id, user_id, username, operation, module, detail, ip) 
VALUES (6, 10, '2023001', '选课', '选课管理', '选择课程: 程序设计基础', '127.0.0.1');
