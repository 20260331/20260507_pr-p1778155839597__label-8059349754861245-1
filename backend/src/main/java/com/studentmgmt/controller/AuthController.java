package com.studentmgmt.controller;

import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.OperationLogService;
import com.studentmgmt.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 认证控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final OperationLogService operationLogService;
    
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        // 已登录则跳转首页
        if (session.getAttribute(AuthInterceptor.SESSION_USER) != null) {
            return "redirect:/";
        }
        return "login";
    }
    
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        HttpServletRequest request,
                        RedirectAttributes redirectAttributes) {
        User user = userService.authenticate(username, password);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "用户名或密码错误");
            return "redirect:/login";
        }
        
        session.setAttribute(AuthInterceptor.SESSION_USER, user);
        operationLogService.log(user, "登录", "认证", "用户登录成功", request);
        
        log.info("用户 {} 登录成功", username);
        return "redirect:/";
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        if (user != null) {
            operationLogService.log(user, "登出", "认证", "用户登出", request);
            log.info("用户 {} 登出", user.getUsername());
        }
        session.invalidate();
        return "redirect:/login";
    }
}
