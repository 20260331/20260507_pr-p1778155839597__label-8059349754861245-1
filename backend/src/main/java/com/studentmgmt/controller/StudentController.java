package com.studentmgmt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.studentmgmt.common.Result;
import com.studentmgmt.dto.ImportResult;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.interceptor.AuthInterceptor;
import com.studentmgmt.service.ClassService;
import com.studentmgmt.service.ExportService;
import com.studentmgmt.service.OperationLogService;
import com.studentmgmt.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 学生管理控制器
 */
@Slf4j
@Controller
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {
    
    private final StudentService studentService;
    private final ClassService classService;
    private final OperationLogService operationLogService;
    private final ExportService exportService;
    
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer classId,
                       HttpSession session,
                       Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        IPage<Student> pageResult;
        if (user.isTeacher()) {
            // 教师只能看到选了自己课程的学生
            pageResult = studentService.findPageByTeacher(page, size, keyword, classId, user.getRealName());
        } else {
            // 管理员可以看到所有学生
            pageResult = studentService.findPage(page, size, keyword, classId);
        }
        
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "students");
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("classId", classId);
        model.addAttribute("classes", classService.findAllWithCount());
        return "student/list";
    }
    
    @GetMapping("/add")
    public String addPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "students");
        model.addAttribute("student", new Student());
        model.addAttribute("classes", classService.findAllWithCount());
        return "student/form";
    }
    
    @PostMapping("/save")
    public String save(@Valid Student student,
                       @RequestParam(defaultValue = "false") boolean createAccount,
                       HttpSession session,
                       HttpServletRequest request,
                       RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        if (studentService.createStudent(student, createAccount)) {
            operationLogService.log(user, "新增", "学生管理", 
                "新增学生: " + student.getStudentNo() + " - " + student.getName(), request);
            redirectAttributes.addFlashAttribute("success", "学生添加成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "学号已存在");
        }
        return "redirect:/students";
    }
    
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, HttpSession session, Model model) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        Student student = studentService.findByIdWithClass(id);
        if (student == null) {
            return "redirect:/students";
        }
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "students");
        model.addAttribute("student", student);
        model.addAttribute("classes", classService.findAllWithCount());
        return "student/form";
    }
    
    @PostMapping("/update")
    public String update(@Valid Student student,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        if (studentService.updateStudent(student)) {
            operationLogService.log(user, "修改", "学生管理", 
                "修改学生: " + student.getStudentNo(), request);
            redirectAttributes.addFlashAttribute("success", "学生信息更新成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "更新失败");
        }
        return "redirect:/students";
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Integer id,
                            HttpSession session,
                            HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        Student student = studentService.getById(id);
        
        if (student != null && studentService.deleteStudent(id)) {
            operationLogService.log(user, "删除", "学生管理", 
                "删除学生: " + student.getStudentNo() + " - " + student.getName(), request);
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
    
    @GetMapping("/import/template")
    public void downloadTemplate(HttpSession session,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws IOException {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        byte[] data = exportService.generateStudentImportTemplate();
        String filename = "学生信息导入模板.xlsx";
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", 
            "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
        response.getOutputStream().write(data);
        
        operationLogService.log(user, "下载", "学生管理", "下载学生信息导入模板", request);
        log.info("用户 {} 下载学生信息导入模板", user.getUsername());
    }
    
    @PostMapping("/import")
    @ResponseBody
    public Result<ImportResult> importStudents(@RequestParam("file") MultipartFile file,
                                               @RequestParam(defaultValue = "false") boolean createAccount,
                                               HttpSession session,
                                               HttpServletRequest request) {
        User user = (User) session.getAttribute(AuthInterceptor.SESSION_USER);
        
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要导入的Excel文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".xlsx")) {
            return Result.error("仅支持 .xlsx 格式的Excel文件");
        }
        
        try {
            ImportResult result = studentService.importStudents(file.getInputStream(), createAccount);
            
            StringBuilder logMsg = new StringBuilder();
            logMsg.append("批量导入学生信息：共 ").append(result.getTotalCount())
                  .append(" 条，成功 ").append(result.getSuccessCount())
                  .append(" 条，失败 ").append(result.getFailCount()).append(" 条");
            operationLogService.log(user, "导入", "学生管理", logMsg.toString(), request);
            
            log.info("用户 {} 批量导入学生信息：共 {} 条，成功 {} 条，失败 {} 条", 
                user.getUsername(), result.getTotalCount(), result.getSuccessCount(), result.getFailCount());
            
            return Result.success("导入完成", result);
        } catch (IOException e) {
            log.error("导入学生信息失败", e);
            return Result.error("导入失败：" + e.getMessage());
        }
    }
}
