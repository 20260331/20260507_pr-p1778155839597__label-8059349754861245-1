package com.studentmgmt.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码工具类
 * 
 * <p>使用BCrypt算法进行密码加密，同时兼容旧的MD5密码。
 * 
 * <p>BCrypt优势：
 * <ul>
 *   <li>自带盐值，每次加密结果不同，防止彩虹表攻击</li>
 *   <li>可配置工作因子(strength)，随硬件升级可增加计算成本</li>
 *   <li>单向不可逆，即使数据库泄露也无法还原明文</li>
 * </ul>
 * 
 * <p>密码升级策略：
 * <pre>
 *   用户登录时检测密码格式：
 *   - 如果是MD5格式（32位hex），使用MD5验证
 *   - 验证通过后自动升级为BCrypt格式
 *   - 下次登录即使用BCrypt验证
 * </pre>
 * 
 * @see com.studentmgmt.service.UserService#login 登录时自动升级密码
 */
@Component
public class PasswordUtil {
    
    /** BCrypt编码器，strength=12表示2^12次哈希迭代 */
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    
    /**
     * 加密密码
     * 
     * @param rawPassword 明文密码
     * @return BCrypt加密后的密码（以$2开头），空密码返回null
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        return encoder.encode(rawPassword);
    }
    
    /**
     * 验证密码
     * 
     * <p>自动识别密码格式并使用对应算法验证：
     * <ul>
     *   <li>32位字符串 → MD5验证（兼容旧密码）</li>
     *   <li>$2开头 → BCrypt验证</li>
     * </ul>
     * 
     * @param rawPassword     用户输入的明文密码
     * @param encodedPassword 数据库中存储的加密密码
     * @return 密码是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        // 兼容旧的MD5密码（32位十六进制字符串）
        if (encodedPassword.length() == 32) {
            return MD5Util.md5(rawPassword).equals(encodedPassword);
        }
        // BCrypt密码验证
        return encoder.matches(rawPassword, encodedPassword);
    }
    
    /**
     * 检查是否为BCrypt加密的密码
     * 
     * <p>BCrypt密码特征：以"$2a$"、"$2b$"或"$2y$"开头
     * 
     * @param password 加密后的密码
     * @return 是否为BCrypt格式
     */
    public static boolean isBCryptEncoded(String password) {
        return password != null && password.startsWith("$2");
    }
}
