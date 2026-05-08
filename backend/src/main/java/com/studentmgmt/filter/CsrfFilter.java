package com.studentmgmt.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/**
 * CSRF（跨站请求伪造）防护过滤器
 * 
 * <p>CSRF攻击原理：攻击者诱导用户点击恶意链接，利用用户已登录的会话
 * 向目标网站发送伪造请求，执行非用户本意的操作。
 * 
 * <p>防护机制：
 * <ol>
 *   <li>服务端为每个会话生成唯一的CSRF Token</li>
 *   <li>Token存储在Session中，同时通过页面传递给前端</li>
 *   <li>前端提交表单或AJAX请求时必须携带Token</li>
 *   <li>服务端验证Token一致性，不一致则拒绝请求</li>
 * </ol>
 * 
 * <p>Token传递方式：
 * <ul>
 *   <li>表单：隐藏字段 &lt;input name="_csrf" value="..."&gt;</li>
 *   <li>AJAX：请求头 X-CSRF-TOKEN</li>
 *   <li>页面获取：meta标签或request属性 _csrf_token</li>
 * </ul>
 * 
 * <p>排除验证的请求：
 * <ul>
 *   <li>安全方法：GET, HEAD, OPTIONS, TRACE（不修改数据）</li>
 *   <li>特定路径：/logout, /api/, /swagger-ui等</li>
 * </ul>
 */
@Slf4j
@Component
@Order(2) // 在XssFilter之后执行
public class CsrfFilter implements Filter {

    /** Session中存储Token的属性名 */
    public static final String CSRF_TOKEN_ATTR = "_csrf_token";
    /** HTTP请求头中的Token名 */
    public static final String CSRF_TOKEN_HEADER = "X-CSRF-TOKEN";
    /** 表单参数中的Token名 */
    public static final String CSRF_TOKEN_PARAM = "_csrf";
    
    /** 不需要CSRF验证的HTTP方法（只读操作） */
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
    
    /** 不需要CSRF验证的URL路径前缀 */
    private static final Set<String> EXCLUDED_PATHS = Set.of(
        "/logout", "/api/", "/swagger-ui", "/v3/api-docs", "/webjars", "/css", "/js", "/favicon.ico"
    );
    
    /** 安全随机数生成器，用于生成Token */
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(true);
        
        // Step 1: 生成或获取CSRF Token
        // 每个会话只生成一次Token，存储在Session中
        String csrfToken = (String) session.getAttribute(CSRF_TOKEN_ATTR);
        if (csrfToken == null) {
            csrfToken = generateToken();
            session.setAttribute(CSRF_TOKEN_ATTR, csrfToken);
        }
        
        // 将Token放入request属性，供Thymeleaf模板使用
        httpRequest.setAttribute(CSRF_TOKEN_ATTR, csrfToken);
        
        // Step 2: 安全方法（GET等）不需要验证
        if (SAFE_METHODS.contains(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        
        // Step 3: 排除的路径不需要验证
        String path = httpRequest.getRequestURI();
        for (String excluded : EXCLUDED_PATHS) {
            if (path.startsWith(excluded)) {
                chain.doFilter(request, response);
                return;
            }
        }
        
        // Step 4: 验证CSRF Token
        // 优先从Header获取（AJAX请求），其次从表单参数获取
        String requestToken = httpRequest.getHeader(CSRF_TOKEN_HEADER);
        if (requestToken == null) {
            requestToken = httpRequest.getParameter(CSRF_TOKEN_PARAM);
        }
        
        // Token不匹配则拒绝请求
        if (!csrfToken.equals(requestToken)) {
            log.warn("CSRF token验证失败: path={}, expected={}, actual={}", 
                path, csrfToken, requestToken);
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token验证失败");
            return;
        }
        
        chain.doFilter(request, response);
    }

    /**
     * 生成安全的随机Token
     * 
     * <p>使用SecureRandom生成32字节随机数，Base64编码后约43个字符。
     * 
     * @return URL安全的Base64编码Token
     */
    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
