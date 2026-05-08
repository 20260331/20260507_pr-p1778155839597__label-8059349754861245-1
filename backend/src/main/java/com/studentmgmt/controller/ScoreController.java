package com.studentmgmt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studentmgmt.common.Result;
import com.studentmgmt.entity.Course;
import com.studentmgmt.entity.Score;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 成绩管理控制器
 */
@Slf4j
@Controller
@RequestMapping("/scores")
@RequiredArgsConstructor
public class ScoreController {
    
    private final ScoreService scoreService;
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final OperationLogService operationLogService;
    
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer courseId,
                       @RequestParam(required = false) Integer examType,
                       HttpSession session,
                       Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        IPage<Score> pageResult;
        List<Course> courses;
        
        if (user.isTeacher()) {
            // 教师只能看到自己课程的成绩
            pageResult = scoreService.findPageByTeacher(page, size, keyword, courseId, examType, user.getRealName());
            courses = courseService.findAllByTeacher(user.getRealName());
        } else {
            // 管理员可以看到所有成绩
            pageResult = scoreService.findPage(page, size, keyword, courseId, examType);
            courses = courseService.findAllWithEnrollCount();
        }
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "scores");
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("courseId", courseId);
        model.addAttribute("examType", examType);
        model.addAttribute("courses", courses);
        return "score/list";
    }
    
    @GetMapping("/my")
    public String myScores(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "myscores");
        
        Student student = studentService.findByUserId(user.getId());
        if (student == null) {
            model.addAttribute("error", "未找到学生信息");
            model.addAttribute("scores", List.of());
            return "score/my";
        }
        
        List<Score> scores = scoreService.findByStudentId(student.getId());
        
        model.addAttribute("student", student);
        model.addAttribute("scores", scores);
        return "score/my";
    }
    
    @GetMapping("/input")
    public String inputPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "scores");
        
        List<Course> courses;
        if (user.isTeacher()) {
            // 教师只能录入自己课程的成绩
            courses = courseService.findAllByTeacher(user.getRealName());
        } else {
            courses = courseService.findAllWithEnrollCount();
        }
        model.addAttribute("courses", courses);
        
        // 学生列表会通过AJAX根据选择的课程动态加载
        model.addAttribute("students", List.of());
        return "score/input";
    }
    
    @GetMapping("/api/students/{courseId}")
    @ResponseBody
    public Result<List<Student>> getStudentsByCourse(@PathVariable Integer courseId, HttpSession session) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师只能查看自己课程的学生
        if (user.isTeacher()) {
            Course course = courseService.getById(courseId);
            if (course == null || !user.getRealName().equals(course.getTeacherName())) {
                return Result.error("无权访问此课程");
            }
        }
        
        List<Student> students = studentService.findByCourseId(courseId);
        return Result.success(students);
    }
    
    @PostMapping("/save")
    @ResponseBody
    public Result<?> save(@RequestBody Score score,
                          HttpSession session,
                          HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        if (score.getStudentId() == null || score.getCourseId() == null || score.getScore() == null) {
            return Result.error("请填写完整信息");
        }
        
        // 教师只能录入自己课程的成绩
        if (user.isTeacher()) {
            Course course = courseService.getById(score.getCourseId());
            if (course == null || !user.getRealName().equals(course.getTeacherName())) {
                return Result.error("无权录入此课程的成绩");
            }
        }
        
        if (scoreService.saveScore(score, user.getUsername())) {
            Student student = studentService.getById(score.getStudentId());
            operationLogService.log(user, "录入成绩", "成绩管理", 
                "录入成绩: " + (student != null ? student.getName() : "") + " - " + score.getScore(), request);
            return Result.success("成绩保存成功");
        }
        return Result.error("保存失败");
    }
    
    @GetMapping("/analysis")
    public String analysis(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "scores");
        
        List<Course> courses;
        if (user.isTeacher()) {
            courses = courseService.findAllByTeacher(user.getRealName());
        } else {
            courses = courseService.findAllWithEnrollCount();
        }
        model.addAttribute("courses", courses);
        return "score/analysis";
    }
    
    @GetMapping("/api/analysis/{courseId}")
    @ResponseBody
    public Result<Map<String, Object>> getCourseAnalysis(@PathVariable Integer courseId, HttpSession session) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师只能查看自己课程的成绩分析
        if (user.isTeacher()) {
            Course course = courseService.getById(courseId);
            if (course == null || !user.getRealName().equals(course.getTeacherName())) {
                return Result.error("无权查看此课程的成绩分析");
            }
        }
        
        List<Score> scores = scoreService.findByCourseId(courseId);
        
        if (scores.isEmpty()) {
            return Result.error("暂无成绩数据");
        }
        
        // 计算统计数据
        double sum = 0, max = 0, min = 100;
        int passCount = 0;
        for (Score score : scores) {
            double s = score.getScore().doubleValue();
            sum += s;
            if (s > max) max = s;
            if (s < min) min = s;
            if (s >= 60) passCount++;
        }
        
        Map<String, Object> result = Map.of(
            "scores", scores,
            "avg", String.format("%.1f", sum / scores.size()),
            "max", String.format("%.1f", max),
            "min", String.format("%.1f", min),
            "passRate", String.format("%.1f", (double) passCount / scores.size() * 100),
            "total", scores.size()
        );
        
        return Result.success(result);
    }
}
