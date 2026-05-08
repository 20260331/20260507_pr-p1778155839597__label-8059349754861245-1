package com.studentmgmt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studentmgmt.common.Result;
import com.studentmgmt.entity.Course;
import com.studentmgmt.entity.Enrollment;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.CourseService;
import com.studentmgmt.service.EnrollmentService;
import com.studentmgmt.service.OperationLogService;
import com.studentmgmt.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 选课管理控制器
 */
@Slf4j
@Controller
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final StudentService studentService;
    private final OperationLogService operationLogService;
    
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) Integer status,
                       HttpSession session,
                       Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        IPage<Enrollment> pageResult;
        if (user.isStudent()) {
            // 学生只能看到自己的选课记录
            Student student = studentService.findByUserId(user.getId());
            Integer studentId = student != null ? student.getId() : null;
            pageResult = enrollmentService.findPage(page, size, status, studentId);
        } else if (user.isTeacher()) {
            // 教师只能看到自己课程的选课记录
            pageResult = enrollmentService.findPageByTeacher(page, size, status, user.getRealName());
        } else {
            // 管理员可以看到所有选课记录
            pageResult = enrollmentService.findPage(page, size, status, null);
        }
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "enrollments");
        model.addAttribute("page", pageResult);
        model.addAttribute("status", status);
        return "enrollment/list";
    }
    
    @GetMapping("/available")
    public String availableCourses(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "enrollments");
        
        if (!user.isStudent()) {
            return "redirect:/enrollments";
        }
        
        Student student = studentService.findByUserId(user.getId());
        if (student == null) {
            model.addAttribute("error", "未找到学生信息");
            model.addAttribute("courses", List.of());
            return "enrollment/available";
        }
        
        List<Course> courses = courseService.findAllForStudent(student.getId());
        
        model.addAttribute("student", student);
        model.addAttribute("courses", courses);
        return "enrollment/available";
    }
    
    @PostMapping("/enroll")
    @ResponseBody
    public Result<?> enroll(@RequestParam Integer courseId,
                            HttpSession session,
                            HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        Student student = studentService.findByUserId(user.getId());
        if (student == null) {
            return Result.error("未找到学生信息");
        }
        
        String error = enrollmentService.enroll(student.getId(), courseId);
        if (error != null) {
            return Result.error(error);
        }
        
        Course course = courseService.getById(courseId);
        operationLogService.log(user, "选课", "选课管理", 
            "学生选课: " + course.getCourseName(), request);
        
        return Result.success("选课成功，等待审核");
    }
    
    @PostMapping("/drop/{id}")
    @ResponseBody
    public Result<?> drop(@PathVariable Integer id,
                          HttpSession session,
                          HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        Enrollment enrollment = enrollmentService.getById(id);
        if (enrollment == null) {
            return Result.error("选课记录不存在");
        }
        
        // 学生只能退选自己的课
        if (user.isStudent()) {
            Student student = studentService.findByUserId(user.getId());
            if (student == null || !student.getId().equals(enrollment.getStudentId())) {
                return Result.error("无权操作");
            }
        }
        
        if (enrollmentService.drop(id)) {
            operationLogService.log(user, "退选", "选课管理", 
                "退选课程ID: " + enrollment.getCourseId(), request);
            return Result.success("退选成功");
        }
        return Result.error("退选失败");
    }
    
    @PostMapping("/approve/{id}")
    @ResponseBody
    public Result<?> approve(@PathVariable Integer id,
                             HttpSession session,
                             HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 只有管理员和教师可以审批
        if (user.isStudent()) {
            return Result.error("无权操作");
        }
        
        // 教师只能审批自己课程的选课
        if (user.isTeacher()) {
            Enrollment enrollment = enrollmentService.getById(id);
            if (enrollment != null) {
                Course course = courseService.getById(enrollment.getCourseId());
                if (course == null || !user.getRealName().equals(course.getTeacherName())) {
                    return Result.error("无权审批此选课申请");
                }
            }
        }
        
        if (enrollmentService.approve(id)) {
            operationLogService.log(user, "审批", "选课管理", 
                "审批通过选课ID: " + id, request);
            return Result.success("审批通过");
        }
        return Result.error("审批失败");
    }
}
