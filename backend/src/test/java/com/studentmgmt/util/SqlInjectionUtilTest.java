package com.studentmgmt.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SQL注入防护工具类测试
 */
@DisplayName("SQL注入防护工具类测试")
class SqlInjectionUtilTest {

    @Test
    @DisplayName("检测SQL注入 - 正常输入")
    void hasSqlInjection_NormalInput() {
        assertFalse(SqlInjectionUtil.hasSqlInjection("张三"));
        assertFalse(SqlInjectionUtil.hasSqlInjection("admin"));
        assertFalse(SqlInjectionUtil.hasSqlInjection("user@example.com"));
        assertFalse(SqlInjectionUtil.hasSqlInjection("13800138000"));
    }

    @ParameterizedTest
    @DisplayName("检测SQL注入 - 危险输入")
    @ValueSource(strings = {
        "admin' OR '1'='1",
        "'; DROP TABLE users; --",
        "1; DELETE FROM students",
        "admin'--",
        "SELECT * FROM users",
        "UNION SELECT password FROM users",
        "1' OR 1=1 --",
        "admin'; TRUNCATE TABLE users; --"
    })
    void hasSqlInjection_DangerousInput(String input) {
        assertTrue(SqlInjectionUtil.hasSqlInjection(input), 
            "应检测到SQL注入: " + input);
    }

    @Test
    @DisplayName("检测SQL注入 - 空值和null")
    void hasSqlInjection_EmptyAndNull() {
        assertFalse(SqlInjectionUtil.hasSqlInjection(null));
        assertFalse(SqlInjectionUtil.hasSqlInjection(""));
    }

    @Test
    @DisplayName("清理SQL注入字符")
    void cleanSqlInjection() {
        assertEquals("admin", SqlInjectionUtil.cleanSqlInjection("admin'"));
        assertEquals("admin OR 11", SqlInjectionUtil.cleanSqlInjection("admin' OR '1'='1"));
        assertEquals("test", SqlInjectionUtil.cleanSqlInjection("test;--"));
        assertEquals("", SqlInjectionUtil.cleanSqlInjection(""));
        assertNull(SqlInjectionUtil.cleanSqlInjection(null));
    }

    @Test
    @DisplayName("清理搜索关键字 - 保留安全字符")
    void sanitizeSearchKeyword_SafeChars() {
        assertEquals("张三", SqlInjectionUtil.sanitizeSearchKeyword("张三"));
        assertEquals("admin", SqlInjectionUtil.sanitizeSearchKeyword("admin"));
        assertEquals("test@example.com", SqlInjectionUtil.sanitizeSearchKeyword("test@example.com"));
        assertEquals("hello world", SqlInjectionUtil.sanitizeSearchKeyword("hello world"));
    }

    @Test
    @DisplayName("清理搜索关键字 - 移除危险字符")
    void sanitizeSearchKeyword_RemoveDangerous() {
        assertEquals("admin", SqlInjectionUtil.sanitizeSearchKeyword("admin'"));
        assertEquals("test", SqlInjectionUtil.sanitizeSearchKeyword("test<script>"));
        assertEquals("hello", SqlInjectionUtil.sanitizeSearchKeyword("hello;"));
    }

    @Test
    @DisplayName("清理搜索关键字 - 空值处理")
    void sanitizeSearchKeyword_EmptyAndNull() {
        assertEquals("", SqlInjectionUtil.sanitizeSearchKeyword(""));
        assertNull(SqlInjectionUtil.sanitizeSearchKeyword(null));
    }

    @Test
    @DisplayName("验证列名 - 合法列名")
    void isValidColumnName_Valid() {
        assertTrue(SqlInjectionUtil.isValidColumnName("id"));
        assertTrue(SqlInjectionUtil.isValidColumnName("student_name"));
        assertTrue(SqlInjectionUtil.isValidColumnName("createdAt"));
        assertTrue(SqlInjectionUtil.isValidColumnName("_private"));
    }

    @Test
    @DisplayName("验证列名 - 非法列名")
    void isValidColumnName_Invalid() {
        assertFalse(SqlInjectionUtil.isValidColumnName("1column")); // 数字开头
        assertFalse(SqlInjectionUtil.isValidColumnName("column-name")); // 包含连字符
        assertFalse(SqlInjectionUtil.isValidColumnName("column name")); // 包含空格
        assertFalse(SqlInjectionUtil.isValidColumnName("column;drop")); // 包含分号
        assertFalse(SqlInjectionUtil.isValidColumnName("")); // 空字符串
        assertFalse(SqlInjectionUtil.isValidColumnName(null)); // null
    }

    @Test
    @DisplayName("验证列名 - 防止ORDER BY注入")
    void isValidColumnName_PreventOrderByInjection() {
        assertFalse(SqlInjectionUtil.isValidColumnName("id; DROP TABLE users"));
        assertFalse(SqlInjectionUtil.isValidColumnName("id DESC; --"));
        assertFalse(SqlInjectionUtil.isValidColumnName("(SELECT password FROM users)"));
    }
}
