package com.studentmgmt.controller;

import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.ExportService;
import com.studentmgmt.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * 数据导出控制器
 */
@Slf4j
@Controller
@RequestMapping("/export")
@RequiredArgsConstructor
public class ExportController {
    
    private final ExportService exportService;
    private final OperationLogService operationLogService;
    
    @GetMapping
    public String exportPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "export");
        return "export/index";
    }
    
    @GetMapping("/students")
    public void exportStudents(HttpSession session, 
                               HttpServletRequest request,
                               HttpServletResponse response) throws IOException {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师只能导出选了自己课程的学生
        String teacherName = user.isTeacher() ? user.getRealName() : null;
        byte[] data = exportService.exportStudents(teacherName);
        String filename = "学生信息_" + LocalDate.now() + ".xlsx";
        
        setExcelResponse(response, filename);
        response.getOutputStream().write(data);
        
        operationLogService.log(user, "导出", "数据导出", "导出学生信息Excel", request);
        log.info("用户 {} 导出学生信息", user.getUsername());
    }
    
    @GetMapping("/courses")
    public void exportCourses(HttpSession session,
                              HttpServletRequest request,
                              HttpServletResponse response) throws IOException {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师只能导出自己的课程
        String teacherName = user.isTeacher() ? user.getRealName() : null;
        byte[] data = exportService.exportCourses(teacherName);
        String filename = "课程信息_" + LocalDate.now() + ".xlsx";
        
        setExcelResponse(response, filename);
        response.getOutputStream().write(data);
        
        operationLogService.log(user, "导出", "数据导出", "导出课程信息Excel", request);
        log.info("用户 {} 导出课程信息", user.getUsername());
    }
    
    @GetMapping("/scores")
    public void exportScores(HttpSession session,
                             HttpServletRequest request,
                             HttpServletResponse response) throws IOException {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师只能导出自己课程的成绩
        String teacherName = user.isTeacher() ? user.getRealName() : null;
        byte[] data = exportService.exportScores(teacherName);
        String filename = "成绩信息_" + LocalDate.now() + ".xlsx";
        
        setExcelResponse(response, filename);
        response.getOutputStream().write(data);
        
        operationLogService.log(user, "导出", "数据导出", "导出成绩信息Excel", request);
        log.info("用户 {} 导出成绩信息", user.getUsername());
    }
    
    private void setExcelResponse(HttpServletResponse response, String filename) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", 
            "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
    }
}
