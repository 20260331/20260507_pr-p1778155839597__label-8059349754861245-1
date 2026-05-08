package com.studentmgmt.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户实体单元测试
 */
@DisplayName("用户实体测试")
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    @DisplayName("isAdmin - 管理员角色返回true")
    void isAdmin_AdminRole() {
        user.setRole(User.ROLE_ADMIN);
        assertTrue(user.isAdmin());
        assertFalse(user.isTeacher());
        assertFalse(user.isStudent());
    }

    @Test
    @DisplayName("isTeacher - 教师角色返回true")
    void isTeacher_TeacherRole() {
        user.setRole(User.ROLE_TEACHER);
        assertFalse(user.isAdmin());
        assertTrue(user.isTeacher());
        assertFalse(user.isStudent());
    }

    @Test
    @DisplayName("isStudent - 学生角色返回true")
    void isStudent_StudentRole() {
        user.setRole(User.ROLE_STUDENT);
        assertFalse(user.isAdmin());
        assertFalse(user.isTeacher());
        assertTrue(user.isStudent());
    }

    @Test
    @DisplayName("角色常量值正确")
    void roleConstants() {
        assertEquals("ADMIN", User.ROLE_ADMIN);
        assertEquals("TEACHER", User.ROLE_TEACHER);
        assertEquals("STUDENT", User.ROLE_STUDENT);
    }

    @Test
    @DisplayName("null角色 - 所有角色检查返回false")
    void nullRole() {
        user.setRole(null);
        assertFalse(user.isAdmin());
        assertFalse(user.isTeacher());
        assertFalse(user.isStudent());
    }

    @Test
    @DisplayName("Getter和Setter正常工作")
    void getterAndSetter() {
        user.setId(1);
        user.setUsername("testuser");
        user.setPassword("password");
        user.setRealName("测试用户");
        user.setEnabled(1);

        assertEquals(1, user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("password", user.getPassword());
        assertEquals("测试用户", user.getRealName());
        assertEquals(1, user.getEnabled());
    }
}
