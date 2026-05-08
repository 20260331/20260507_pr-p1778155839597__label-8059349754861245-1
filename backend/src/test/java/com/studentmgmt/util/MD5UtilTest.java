package com.studentmgmt.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MD5工具类单元测试
 */
@DisplayName("MD5工具类测试")
class MD5UtilTest {

    @Test
    @DisplayName("MD5加密 - 正常字符串")
    void md5_NormalString() {
        String result = MD5Util.md5("admin123");
        assertNotNull(result);
        assertEquals(32, result.length()); // MD5结果为32位十六进制
        assertEquals("0192023a7bbd73250516f069df18b500", result);
    }

    @Test
    @DisplayName("MD5加密 - 空字符串")
    void md5_EmptyString() {
        String result = MD5Util.md5("");
        assertNotNull(result);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", result);
    }

    @Test
    @DisplayName("MD5加密 - null值")
    void md5_NullValue() {
        String result = MD5Util.md5(null);
        assertNull(result);
    }

    @Test
    @DisplayName("MD5加密 - 相同输入产生相同输出")
    void md5_Consistency() {
        String input = "test123";
        String result1 = MD5Util.md5(input);
        String result2 = MD5Util.md5(input);
        assertEquals(result1, result2);
    }

    @Test
    @DisplayName("MD5加密 - 不同输入产生不同输出")
    void md5_DifferentInputs() {
        String result1 = MD5Util.md5("password1");
        String result2 = MD5Util.md5("password2");
        assertNotEquals(result1, result2);
    }

    @Test
    @DisplayName("MD5加密 - 中文字符")
    void md5_ChineseCharacters() {
        String result = MD5Util.md5("测试密码");
        assertNotNull(result);
        assertEquals(32, result.length());
    }

    @Test
    @DisplayName("MD5加密 - 特殊字符")
    void md5_SpecialCharacters() {
        String result = MD5Util.md5("!@#$%^&*()");
        assertNotNull(result);
        assertEquals(32, result.length());
    }
}
