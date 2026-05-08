package com.studentmgmt.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 密码工具类测试
 */
@DisplayName("密码工具类测试")
class PasswordUtilTest {

    @Test
    @DisplayName("BCrypt加密 - 正常密码")
    void encode_NormalPassword() {
        String encoded = PasswordUtil.encode("password123");
        
        assertNotNull(encoded);
        assertTrue(encoded.startsWith("$2")); // BCrypt格式
        assertTrue(encoded.length() > 50);
    }

    @Test
    @DisplayName("BCrypt加密 - 空密码返回null")
    void encode_EmptyPassword() {
        assertNull(PasswordUtil.encode(""));
        assertNull(PasswordUtil.encode(null));
    }

    @Test
    @DisplayName("BCrypt加密 - 相同密码产生不同哈希（盐值不同）")
    void encode_DifferentHashForSamePassword() {
        String encoded1 = PasswordUtil.encode("password123");
        String encoded2 = PasswordUtil.encode("password123");
        
        assertNotEquals(encoded1, encoded2);
    }

    @Test
    @DisplayName("密码验证 - BCrypt密码匹配")
    void matches_BCryptPassword() {
        String rawPassword = "mySecurePassword";
        String encoded = PasswordUtil.encode(rawPassword);
        
        assertTrue(PasswordUtil.matches(rawPassword, encoded));
        assertFalse(PasswordUtil.matches("wrongPassword", encoded));
    }

    @Test
    @DisplayName("密码验证 - MD5密码兼容（旧密码）")
    void matches_MD5Password() {
        String rawPassword = "admin123";
        String md5Hash = MD5Util.md5(rawPassword); // 32位MD5
        
        assertTrue(PasswordUtil.matches(rawPassword, md5Hash));
        assertFalse(PasswordUtil.matches("wrongPassword", md5Hash));
    }

    @Test
    @DisplayName("密码验证 - null参数返回false")
    void matches_NullParams() {
        assertFalse(PasswordUtil.matches(null, "encoded"));
        assertFalse(PasswordUtil.matches("password", null));
        assertFalse(PasswordUtil.matches(null, null));
    }

    @Test
    @DisplayName("检测BCrypt格式")
    void isBCryptEncoded() {
        String bcryptHash = PasswordUtil.encode("password");
        String md5Hash = MD5Util.md5("password");
        
        assertTrue(PasswordUtil.isBCryptEncoded(bcryptHash));
        assertFalse(PasswordUtil.isBCryptEncoded(md5Hash));
        assertFalse(PasswordUtil.isBCryptEncoded(null));
        assertFalse(PasswordUtil.isBCryptEncoded(""));
    }

    @Test
    @DisplayName("BCrypt强度测试 - 加密耗时合理")
    void encode_PerformanceTest() {
        long start = System.currentTimeMillis();
        PasswordUtil.encode("testPassword");
        long duration = System.currentTimeMillis() - start;
        
        // BCrypt with strength 12 should take ~200-500ms
        assertTrue(duration < 2000, "加密耗时应在合理范围内");
    }
}
