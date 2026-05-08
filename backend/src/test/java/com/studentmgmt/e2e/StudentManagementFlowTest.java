package com.studentmgmt.e2e;

import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 学生管理流程端到端测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("学生管理E2E测试")
class StudentManagementFlowTest {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession adminSession;
    private String csrfToken;

    @BeforeEach
    void setUp() throws Exception {
        // 创建管理员会话
        adminSession = new MockHttpSession();
        User admin = new User();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setRealName("管理员");
        admin.setRole(User.ROLE_ADMIN);
        adminSession.setAttribute(AuthInterceptor.SESSION_USER, admin);
        csrfToken = "test-csrf-token";
        adminSession.setAttribute("_csrf_token", csrfToken);
    }

    @Test
    @DisplayName("管理员访问学生列表")
    void adminAccessStudentList() throws Exception {
        mockMvc.perform(get("/students")
                        .session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("student/list"))
                .andExpect(model().attributeExists("page"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    @DisplayName("管理员访问添加学生页面")
    void adminAccessAddStudentPage() throws Exception {
        mockMvc.perform(get("/students/add")
                        .session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("student/form"))
                .andExpect(model().attributeExists("student"))
                .andExpect(model().attributeExists("classes"));
    }

    @Test
    @DisplayName("学生列表分页")
    void studentListPagination() throws Exception {
        mockMvc.perform(get("/students")
                        .session(adminSession)
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("page"));
    }

    @Test
    @DisplayName("学生列表搜索")
    void studentListSearch() throws Exception {
        mockMvc.perform(get("/students")
                        .session(adminSession)
                        .param("keyword", "张三"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("keyword", "张三"));
    }

    @Test
    @DisplayName("学生权限 - 无法访问学生管理")
    void studentCannotAccessStudentManagement() throws Exception {
        MockHttpSession studentSession = new MockHttpSession();
        User student = new User();
        student.setId(3);
        student.setUsername("student");
        student.setRole(User.ROLE_STUDENT);
        studentSession.setAttribute(AuthInterceptor.SESSION_USER, student);

        mockMvc.perform(get("/students")
                        .session(studentSession))
                .andExpect(status().is3xxRedirection());
    }
}
