package com.studentmgmt.service;

import com.studentmgmt.entity.User;
import com.studentmgmt.mapper.UserMapper;
import com.studentmgmt.util.MD5Util;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 用户服务单元测试
 * 测试UserService的核心业务逻辑
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("admin");
        // 使用MD5加密的密码（兼容旧密码格式）
        testUser.setPassword(MD5Util.md5("admin123"));
        testUser.setRealName("管理员");
        testUser.setRole(User.ROLE_ADMIN);
        testUser.setEnabled(1);
    }

    @Test
    @DisplayName("登录成功 - 用户名密码正确")
    void login_Success() {
        when(userMapper.findByUsername("admin")).thenReturn(testUser);
        
        User result = userService.login("admin", "admin123");
        
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        assertEquals(User.ROLE_ADMIN, result.getRole());
        verify(userMapper, times(1)).findByUsername("admin");
    }

    @Test
    @DisplayName("登录失败 - 用户不存在")
    void login_UserNotFound() {
        when(userMapper.findByUsername("nonexistent")).thenReturn(null);
        
        User result = userService.login("nonexistent", "password");
        
        assertNull(result);
        verify(userMapper, times(1)).findByUsername("nonexistent");
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void login_WrongPassword() {
        when(userMapper.findByUsername("admin")).thenReturn(testUser);
        
        User result = userService.login("admin", "wrongpassword");
        
        assertNull(result);
    }

    @Test
    @DisplayName("登录失败 - SQL注入尝试")
    void login_SqlInjectionAttempt() {
        // SQL注入尝试应该被拦截，不会调用数据库
        User result = userService.login("admin' OR '1'='1", "password");
        
        assertNull(result);
        // 由于SQL注入检测，不应该调用数据库
        verify(userMapper, never()).findByUsername(anyString());
    }

    @Test
    @DisplayName("根据角色统计用户数量")
    void countByRole() {
        when(userMapper.countByRole(User.ROLE_TEACHER)).thenReturn(5);
        
        // countByRole返回long类型
        long count = userService.countByRole(User.ROLE_TEACHER);
        
        assertEquals(5L, count);
        verify(userMapper, times(1)).countByRole(User.ROLE_TEACHER);
    }

    @Test
    @DisplayName("统计管理员数量")
    void countByRole_Admin() {
        when(userMapper.countByRole(User.ROLE_ADMIN)).thenReturn(2);
        
        long count = userService.countByRole(User.ROLE_ADMIN);
        
        assertEquals(2L, count);
    }

    @Test
    @DisplayName("统计学生数量")
    void countByRole_Student() {
        when(userMapper.countByRole(User.ROLE_STUDENT)).thenReturn(100);
        
        long count = userService.countByRole(User.ROLE_STUDENT);
        
        assertEquals(100L, count);
    }

    @Test
    @DisplayName("检查用户名是否存在 - 存在")
    void existsByUsername_Exists() {
        when(userMapper.findByUsername("admin")).thenReturn(testUser);
        
        boolean exists = userService.existsByUsername("admin");
        
        assertTrue(exists);
    }

    @Test
    @DisplayName("检查用户名是否存在 - 不存在")
    void existsByUsername_NotExists() {
        when(userMapper.findByUsername("newuser")).thenReturn(null);
        
        boolean exists = userService.existsByUsername("newuser");
        
        assertFalse(exists);
    }

    @Test
    @DisplayName("authenticate方法兼容性测试")
    void authenticate_Compatibility() {
        when(userMapper.findByUsername("admin")).thenReturn(testUser);
        
        // authenticate是login的别名
        User result = userService.authenticate("admin", "admin123");
        
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
    }
}
