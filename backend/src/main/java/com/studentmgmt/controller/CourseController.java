package com.studentmgmt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studentmgmt.common.Result;
import com.studentmgmt.entity.Course;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.CourseService;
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
 * 课程管理控制器
 */
@Slf4j
@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseService courseService;
    private final OperationLogService operationLogService;
    private final UserService userService;
    
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       HttpSession session,
                       Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师只能看到自己的课程
        IPage<Course> pageResult;
        if ("TEACHER".equals(user.getRole())) {
            pageResult = courseService.findPageByTeacher(page, size, keyword, user.getRealName());
        } else {
            pageResult = courseService.findPage(page, size, keyword);
        }
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "courses");
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        return "course/list";
    }
    
    @GetMapping("/add")
    public String addPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "courses");
        model.addAttribute("course", new Course());
        
        // 管理员可以选择教师
        if ("ADMIN".equals(user.getRole())) {
            model.addAttribute("teachers", userService.findAllTeachers());
        }
        
        return "course/form";
    }
    
    @PostMapping("/save")
    public String save(@Valid Course course,
                       HttpSession session,
                       HttpServletRequest request,
                       RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师添加课程时，自动设置授课教师为自己
        if ("TEACHER".equals(user.getRole())) {
            course.setTeacherName(user.getRealName());
        }
        
        if (courseService.createCourse(course)) {
            operationLogService.log(user, "新增", "课程管理", 
                "新增课程: " + course.getCourseCode() + " - " + course.getCourseName(), request);
            redirectAttributes.addFlashAttribute("success", "课程添加成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "课程代码已存在");
        }
        return "redirect:/courses";
    }
    
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        Course course = courseService.getById(id);
        if (course == null) {
            return "redirect:/courses";
        }
        
        // 教师只能编辑自己的课程
        if ("TEACHER".equals(user.getRole()) && !user.getRealName().equals(course.getTeacherName())) {
            return "redirect:/courses";
        }
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "courses");
        model.addAttribute("course", course);
        
        // 管理员可以选择教师
        if ("ADMIN".equals(user.getRole())) {
            model.addAttribute("teachers", userService.findAllTeachers());
        }
        
        return "course/form";
    }
    
    @PostMapping("/update")
    public String update(@Valid Course course,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        // 教师更新课程时，保持授课教师为自己
        if ("TEACHER".equals(user.getRole())) {
            course.setTeacherName(user.getRealName());
        }
        
        if (courseService.updateCourse(course)) {
            operationLogService.log(user, "修改", "课程管理", 
                "修改课程: " + course.getCourseCode(), request);
            redirectAttributes.addFlashAttribute("success", "课程信息更新成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "更新失败");
        }
        return "redirect:/courses";
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Integer id,
                            HttpSession session,
                            HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        Course course = courseService.getById(id);
        
        // 教师只能删除自己的课程
        if ("TEACHER".equals(user.getRole()) && course != null && !user.getRealName().equals(course.getTeacherName())) {
            return Result.error("无权删除此课程");
        }
        
        if (course != null && courseService.removeById(id)) {
            operationLogService.log(user, "删除", "课程管理", 
                "删除课程: " + course.getCourseCode() + " - " + course.getCourseName(), request);
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
