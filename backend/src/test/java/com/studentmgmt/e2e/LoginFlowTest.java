package com.studentmgmt.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 登录流程端到端测试
 * 测试完整的用户登录、访问受保护资源、登出流程
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("登录流程E2E测试")
class LoginFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("完整登录流程 - 登录->访问首页->登出")
    void completeLoginFlow() throws Exception {
        // 1. 访问登录页面
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));

        // 2. 获取CSRF Token
        MvcResult loginPageResult = mockMvc.perform(get("/login"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginPageResult.getRequest().getSession();
        String csrfToken = (String) session.getAttribute("_csrf_token");

        // 3. 执行登录（使用测试数据库中的admin账号）
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", "admin")
                        .param("password", "admin123")
                        .param("_csrf", csrfToken))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        // 4. 获取登录后的session
        MockHttpSession loggedInSession = (MockHttpSession) loginResult.getRequest().getSession();

        // 5. 访问首页（需要登录）
        mockMvc.perform(get("/")
                        .session(loggedInSession))
                .andExpect(status().isOk());

        // 6. 登出
        mockMvc.perform(get("/logout")
                        .session(loggedInSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("未登录访问受保护资源 - 重定向到登录页")
    void accessProtectedResourceWithoutLogin() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("登录失败 - 错误的密码")
    void loginWithWrongPassword() throws Exception {
        MvcResult result = mockMvc.perform(get("/login")).andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession();
        String csrfToken = (String) session.getAttribute("_csrf_token");

        mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", "admin")
                        .param("password", "wrongpassword")
                        .param("_csrf", csrfToken))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
