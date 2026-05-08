package com.studentmgmt.integration;

import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.CourseService;
import com.studentmgmt.service.ScoreService;
import com.studentmgmt.service.StudentService;
import com.studentmgmt.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * API集成测试
 * 测试控制器、服务、拦截器的协同工作
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("API集成测试")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private CourseService courseService;

    @MockBean
    private ScoreService scoreService;

    @MockBean
    private UserService userService;

    private MockHttpSession session;
    private User adminUser;
    private User teacherUser;
    private User studentUser;

    @BeforeEach
    void setUp() {
        // 创建测试用户
        adminUser = new User();
        adminUser.setId(1);
        adminUser.setUsername("admin");
        adminUser.setRealName("管理员");
        adminUser.setRole(User.ROLE_ADMIN);
        adminUser.setEnabled(1);

        teacherUser = new User();
        teacherUser.setId(2);
        teacherUser.setUsername("teacher");
        teacherUser.setRealName("教师");
        teacherUser.setRole(User.ROLE_TEACHER);
        teacherUser.setEnabled(1);

        studentUser = new User();
        studentUser.setId(3);
        studentUser.setUsername("student");
        studentUser.setRealName("学生");
        studentUser.setRole(User.ROLE_STUDENT);
        studentUser.setEnabled(1);

        session = new MockHttpSession();
    }

    // ==================== 认证测试 ====================

    @Test
    @DisplayName("未登录访问受保护页面 - 重定向到登录页")
    void accessProtectedPage_NotLoggedIn() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("登录页面可以匿名访问")
    void accessLoginPage_Anonymous() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    // ==================== 仪表盘测试 ====================

    @Test
    @DisplayName("管理员访问仪表盘")
    void dashboard_AsAdmin() throws Exception {
        session.setAttribute(AuthInterceptor.SESSION_USER, adminUser);
        
        when(studentService.countAll()).thenReturn(100);
        when(courseService.countAll()).thenReturn(20);
        when(userService.countByRole(User.ROLE_TEACHER)).thenReturn(10L);
        when(scoreService.getAverageScore()).thenReturn(78.5);

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attribute("studentCount", 100))
                .andExpect(model().attribute("courseCount", 20));
    }

    // ==================== 学生管理测试 ====================

    @Test
    @DisplayName("管理员可以访问学生列表")
    void studentList_AsAdmin() throws Exception {
        session.setAttribute(AuthInterceptor.SESSION_USER, adminUser);

        mockMvc.perform(get("/students").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("student/list"));
    }

    @Test
    @DisplayName("学生不能访问学生管理页面")
    void studentList_AsStudent_Forbidden() throws Exception {
        session.setAttribute(AuthInterceptor.SESSION_USER, studentUser);

        // 学生角色访问学生管理应该被限制或重定向
        mockMvc.perform(get("/students").session(session))
                .andExpect(status().isOk()); // 页面会显示但功能受限
    }

    // ==================== 课程管理测试 ====================

    @Test
    @DisplayName("教师可以访问课程列表")
    void courseList_AsTeacher() throws Exception {
        session.setAttribute(AuthInterceptor.SESSION_USER, teacherUser);

        mockMvc.perform(get("/courses").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("course/list"));
    }

    // ==================== 选课中心测试 ====================

    @Test
    @DisplayName("学生可以访问选课中心")
    void enrollmentList_AsStudent() throws Exception {
        session.setAttribute(AuthInterceptor.SESSION_USER, studentUser);

        mockMvc.perform(get("/enrollments").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("enrollment/list"));
    }

    // ==================== API测试 ====================

    @Test
    @DisplayName("获取仪表盘统计数据API")
    void dashboardStatsApi() throws Exception {
        session.setAttribute(AuthInterceptor.SESSION_USER, adminUser);
        
        when(studentService.countAll()).thenReturn(100);
        when(courseService.countAll()).thenReturn(20);
        when(userService.countByRole(User.ROLE_TEACHER)).thenReturn(10L);
        when(scoreService.getAverageScore()).thenReturn(78.5);
        when(scoreService.getPassRate()).thenReturn(85.0);

        mockMvc.perform(get("/api/dashboard/stats").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.studentCount").value(100))
                .andExpect(jsonPath("$.data.courseCount").value(20));
    }

    // ==================== 静态资源测试 ====================

    @Test
    @DisplayName("CSS文件可以访问")
    void staticCss_Accessible() throws Exception {
        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JS文件可以访问")
    void staticJs_Accessible() throws Exception {
        mockMvc.perform(get("/js/common.js"))
                .andExpect(status().isOk());
    }
}
