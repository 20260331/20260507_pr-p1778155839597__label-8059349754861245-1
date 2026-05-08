package com.studentmgmt.interceptor;

import com.studentmgmt.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    public static final String SESSION_USER = "currentUser";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute(SESSION_USER);
        
        if (user == null) {
            log.debug("用户未登录，重定向到登录页");
            response.sendRedirect("/login");
            return false;
        }
        
        // 权限检查
        String uri = request.getRequestURI();
        if (!hasPermission(user, uri)) {
            log.warn("用户 {} 无权访问 {}", user.getUsername(), uri);
            response.sendRedirect("/?error=permission");
            return false;
        }
        
        return true;
    }
    
    private boolean hasPermission(User user, String uri) {
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            return true;
        }
        
        // 教师权限
        if (user.isTeacher()) {
            // 教师不能访问用户管理
            if (uri.startsWith("/users")) {
                return false;
            }
            return true;
        }
        
        // 学生权限
        if (user.isStudent()) {
            // 学生只能访问首页、选课、查看自己的成绩
            return uri.equals("/") || 
                   uri.startsWith("/enrollments") || 
                   uri.startsWith("/scores/my") ||
                   uri.startsWith("/api/dashboard");
        }
        
        return false;
    }
}
