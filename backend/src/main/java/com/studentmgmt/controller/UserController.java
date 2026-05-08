package com.studentmgmt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studentmgmt.common.Result;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.OperationLogService;
import com.studentmgmt.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户管理控制器
 */
@Slf4j
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final OperationLogService operationLogService;
    
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String role,
                       HttpSession session,
                       Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        IPage<User> pageResult = userService.findPage(page, size, keyword, role);
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "users");
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        return "user/list";
    }
    
    @GetMapping("/add")
    public String addPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "users");
        model.addAttribute("newUser", new User());
        return "user/form";
    }
    
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("newUser") User newUser,
                       HttpSession session,
                       HttpServletRequest request,
                       RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        if (userService.createUser(newUser)) {
            operationLogService.log(user, "新增", "用户管理", 
                "新增用户: " + newUser.getUsername(), request);
            redirectAttributes.addFlashAttribute("success", "用户添加成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "用户名已存在");
        }
        return "redirect:/users";
    }
    
    @PostMapping("/toggle/{id}")
    @ResponseBody
    public Result<?> toggle(@PathVariable Integer id,
                            HttpSession session,
                            HttpServletRequest request) {
        User currentUser = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        User targetUser = userService.getById(id);
        
        if (targetUser == null) {
            return Result.error("用户不存在");
        }
        
        // 不能禁用自己
        if (currentUser.getId().equals(id)) {
            return Result.error("不能禁用自己");
        }
        
        if (userService.toggleEnabled(id)) {
            String action = targetUser.getEnabled() == 1 ? "禁用" : "启用";
            operationLogService.log(currentUser, action, "用户管理", 
                action + "用户: " + targetUser.getUsername(), request);
            return Result.success(action + "成功");
        }
        return Result.error("操作失败");
    }
    
    @PostMapping("/reset-password/{id}")
    @ResponseBody
    public Result<?> resetPassword(@PathVariable Integer id,
                                   @RequestParam String newPassword,
                                   HttpSession session,
                                   HttpServletRequest request) {
        User currentUser = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        User targetUser = userService.getById(id);
        
        if (targetUser == null) {
            return Result.error("用户不存在");
        }
        
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        
        if (userService.resetPassword(id, newPassword)) {
            operationLogService.log(currentUser, "重置密码", "用户管理", 
                "重置用户密码: " + targetUser.getUsername(), request);
            return Result.success("密码重置成功");
        }
        return Result.error("重置失败");
    }
}
