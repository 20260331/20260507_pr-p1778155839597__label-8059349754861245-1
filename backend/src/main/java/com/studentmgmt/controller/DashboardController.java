package com.studentmgmt.controller;

import com.studentmgmt.common.Result;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.CourseService;
import com.studentmgmt.service.ScoreService;
import com.studentmgmt.service.StudentService;
import com.studentmgmt.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
@Tag(name = "仪表盘", description = "首页统计数据接口")
public class DashboardController {
    
    private final StudentService studentService;
    private final CourseService courseService;
    private final ScoreService scoreService;
    private final UserService userService;
    
    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "home");
        
        // 添加统计数据
        model.addAttribute("studentCount", studentService.countAll());
        model.addAttribute("courseCount", courseService.countAll());
        model.addAttribute("teacherCount", userService.countByRole(User.ROLE_TEACHER));
        
        Double avgScore = scoreService.getAverageScore();
        model.addAttribute("avgScore", avgScore != null ? String.format("%.1f", avgScore) : "-");
        
        return "dashboard";
    }
    
    @Operation(summary = "获取统计数据", description = "获取学生数、课程数、教师数、平均成绩、及格率等统计信息")
    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("studentCount", studentService.countAll());
        stats.put("courseCount", courseService.countAll());
        stats.put("teacherCount", userService.countByRole(User.ROLE_TEACHER));
        
        Double avgScore = scoreService.getAverageScore();
        stats.put("avgScore", avgScore != null ? String.format("%.1f", avgScore) : "0");
        stats.put("passRate", String.format("%.1f", scoreService.getPassRate()));
        
        return Result.success(stats);
    }
    
    @Operation(summary = "获取成绩分布", description = "获取成绩等级分布统计数据")
    @GetMapping("/api/dashboard/score-distribution")
    @ResponseBody
    public Result<List<Map<String, Object>>> getScoreDistribution() {
        return Result.success(scoreService.getScoreDistribution());
    }
}
