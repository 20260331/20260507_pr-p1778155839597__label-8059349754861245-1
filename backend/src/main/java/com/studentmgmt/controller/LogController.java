package com.studentmgmt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studentmgmt.entity.OperationLog;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.OperationLogService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 操作日志控制器
 */
@Slf4j
@Controller
@RequestMapping("/logs")
@RequiredArgsConstructor
public class LogController {
    
    private final OperationLogService operationLogService;
    
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String module,
                       @RequestParam(required = false) String username,
                       HttpSession session,
                       Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        IPage<OperationLog> pageResult = operationLogService.findPage(page, size, module, username);
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "logs");
        model.addAttribute("page", pageResult);
        model.addAttribute("module", module);
        model.addAttribute("username", username);
        return "log/list";
    }
}
