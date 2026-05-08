package com.studentmgmt.util;

import java.util.regex.Pattern;

/**
 * SQL注入防护工具类
 * 
 * <p>提供SQL注入检测和清理功能，作为MyBatis-Plus参数化查询的补充防护层。
 * 
 * <p>防护策略：
 * <ul>
 *   <li>关键字检测 - 识别SELECT、DROP、UNION等SQL关键字</li>
 *   <li>特殊字符过滤 - 移除单引号、分号、注释符等危险字符</li>
 *   <li>白名单验证 - 对排序字段等动态SQL部分进行严格校验</li>
 * </ul>
 * 
 * <p>使用场景：
 * <ul>
 *   <li>用户登录时的用户名检测</li>
 *   <li>搜索关键字的清理</li>
 *   <li>动态排序字段的验证</li>
 * </ul>
 * 
 * <p>注意：这是防御性编程的补充措施，主要防护仍依赖MyBatis的参数化查询。
 */
public class SqlInjectionUtil {
    
    /**
     * SQL注入关键字正则表达式
     * 
     * <p>匹配以下危险模式：
     * <ul>
     *   <li>SQL关键字：select, insert, update, delete, drop, truncate等</li>
     *   <li>系统表访问：sysobjects, syscolumns, information_schema</li>
     *   <li>存储过程：xp_, sp_开头的调用</li>
     *   <li>注释和特殊字符：--, ;, ', ", 块注释符号</li>
     * </ul>
     */
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "(?i)(\\b(select|insert|update|delete|drop|truncate|alter|create|exec|execute|union|" +
        "declare|cast|convert|char|nchar|varchar|nvarchar|set|open|fetch|cursor|" +
        "sysobjects|syscolumns|information_schema|xp_|sp_|0x)\\b)|" +
        "(--|;|'|\"|\\/\\*|\\*\\/|@@|@)",
        Pattern.CASE_INSENSITIVE
    );
    
    /** 需要移除的危险字符列表 */
    private static final String[] DANGEROUS_CHARS = {"'", "\"", ";", "--", "/*", "*/", "@@", "@"};
    
    /**
     * 检查输入是否包含SQL注入风险
     * 
     * @param input 用户输入
     * @return true表示检测到SQL注入风险
     */
    public static boolean hasSqlInjection(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        return SQL_INJECTION_PATTERN.matcher(input).find();
    }
    
    /**
     * 清理SQL注入风险字符
     * 
     * <p>移除所有危险字符，适用于必须接受用户输入但需要额外防护的场景。
     * 
     * @param input 用户输入
     * @return 清理后的字符串
     */
    public static String cleanSqlInjection(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        String result = input;
        for (String dangerous : DANGEROUS_CHARS) {
            result = result.replace(dangerous, "");
        }
        return result;
    }
    
    /**
     * 清理搜索关键字
     * 
     * <p>只保留安全字符：字母、数字、中文、空格和基本标点（.,@-）
     * <p>适用于模糊搜索场景，防止通过LIKE语句注入。
     * 
     * @param keyword 搜索关键字
     * @return 清理后的关键字
     */
    public static String sanitizeSearchKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return keyword;
        }
        // 正则说明：\w匹配字母数字下划线，\u4e00-\u9fa5匹配中文
        return keyword.replaceAll("[^\\w\\u4e00-\\u9fa5\\s.,@-]", "").trim();
    }
    
    /**
     * 验证排序字段名是否合法
     * 
     * <p>ORDER BY子句的字段名不能参数化，需要白名单验证。
     * <p>只允许：以字母或下划线开头，后跟字母、数字或下划线。
     * 
     * @param columnName 字段名
     * @return 是否为合法的字段名
     */
    public static boolean isValidColumnName(String columnName) {
        if (columnName == null || columnName.isEmpty()) {
            return false;
        }
        // 只允许字母、数字和下划线，且必须以字母或下划线开头
        return columnName.matches("^[a-zA-Z_][a-zA-Z0-9_]*$");
    }
}
