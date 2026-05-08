package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.ClassInfo;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.mapper.StudentMapper;
import com.studentmgmt.mapper.UserMapper;
import com.studentmgmt.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
    private static final String[] TEMPLATE_HEADERS = {"学号", "姓名", "性别", "出生日期", "电话", "邮箱", "班级名称"};
    
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final ClassService classService;
    
    @Value("${app.student.default-password:123456}")
    private String defaultPassword;
    
    public Student findByIdWithClass(Integer id) {
        return studentMapper.findByIdWithClass(id);
    }
    
    public List<Student> findAllWithClass() {
        return studentMapper.findAllWithClass();
    }
    
    public IPage<Student> findPage(int pageNum, int pageSize, String keyword, Integer classId) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        return studentMapper.findPageWithClass(page, keyword, classId);
    }
    
    /**
     * 按教师姓名分页查询学生（只查询选了该教师课程的学生）
     */
    public IPage<Student> findPageByTeacher(int pageNum, int pageSize, String keyword, Integer classId, String teacherName) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        return studentMapper.findPageByTeacher(page, keyword, classId, teacherName);
    }
    
    /**
     * 查询选了指定教师课程的所有学生
     */
    public List<Student> findAllByTeacher(String teacherName) {
        return studentMapper.findAllByTeacher(teacherName);
    }
    
    /**
     * 查询选了指定课程的所有学生（已通过审批的）
     */
    public List<Student> findByCourseId(Integer courseId) {
        return studentMapper.findByCourseId(courseId);
    }
    
    @Transactional
    public boolean createStudent(Student student, boolean createAccount) {
        // 检查学号是否存在
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, student.getStudentNo());
        if (count(wrapper) > 0) {
            log.warn("学号已存在: {}", student.getStudentNo());
            return false;
        }
        
        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());
        
        // 创建关联用户账号
        if (createAccount) {
            User user = new User();
            user.setUsername(student.getStudentNo());
            user.setPassword(PasswordUtil.encode(defaultPassword));
            user.setRole(User.ROLE_STUDENT);
            user.setRealName(student.getName());
            user.setEnabled(1);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(user);
            student.setUserId(user.getId());
            log.info("创建学生账号: {}, 默认密码已设置", student.getStudentNo());
        }
        
        return save(student);
    }
    
    @Transactional
    public boolean updateStudent(Student student) {
        student.setUpdatedAt(LocalDateTime.now());
        return updateById(student);
    }
    
    @Transactional
    public boolean deleteStudent(Integer id) {
        Student student = getById(id);
        if (student == null) return false;
        
        // 删除关联用户
        if (student.getUserId() != null) {
            userMapper.deleteById(student.getUserId());
        }
        
        log.info("删除学生: ID={}, 学号={}", id, student.getStudentNo());
        return removeById(id);
    }
    
    public Student findByUserId(Integer userId) {
        return studentMapper.findByUserId(userId);
    }
    
    public Student findByStudentNo(String studentNo) {
        return studentMapper.findByStudentNo(studentNo);
    }
    
    public boolean existsByStudentNo(String studentNo) {
        return studentMapper.findByStudentNo(studentNo) != null;
    }
    
    public int countAll() {
        return studentMapper.countAll();
    }
    
    public byte[] generateImportTemplate() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生导入模板");
            
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(TEMPLATE_HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 18 * 256);
            }
            
            Row sampleRow = sheet.createRow(1);
            sampleRow.createCell(0).setCellValue("2024001");
            sampleRow.createCell(1).setCellValue("张三");
            sampleRow.createCell(2).setCellValue("男");
            sampleRow.createCell(3).setCellValue("2000-01-15");
            sampleRow.createCell(4).setCellValue("13800138000");
            sampleRow.createCell(5).setCellValue("zhangsan@example.com");
            sampleRow.createCell(6).setCellValue("计算机科学与技术1班");
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }
    
    @Transactional
    public Map<String, Object> importStudents(MultipartFile file, boolean createAccount) throws IOException {
        List<ClassInfo> allClasses = classService.findAllWithCount();
        Map<String, ClassInfo> classNameMap = new HashMap<>();
        for (ClassInfo ci : allClasses) {
            classNameMap.put(ci.getClassName(), ci);
        }
        
        int successCount = 0;
        int failCount = 0;
        List<String> errors = new ArrayList<>();
        List<Map<String, String>> accountCreated = new ArrayList<>();
        List<Map<String, String>> accountNotCreated = new ArrayList<>();
        Set<String> fileStudentNos = new HashSet<>();
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                errors.add("Excel文件中没有工作表");
                return buildImportResult(0, 0, errors, accountCreated, accountNotCreated);
            }
            
            int dataRowCount = 0;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                String studentNo = getCellStringValue(row.getCell(0)).trim();
                if (studentNo.isEmpty()) continue;
                
                dataRowCount++;
                int rowNum = i + 1;
                
                String name = getCellStringValue(row.getCell(1)).trim();
                if (name.isEmpty()) {
                    errors.add("第" + rowNum + "行：姓名不能为空");
                    failCount++;
                    continue;
                }
                
                if (fileStudentNos.contains(studentNo)) {
                    errors.add("第" + rowNum + "行：文件内学号重复(" + studentNo + ")");
                    failCount++;
                    continue;
                }
                
                if (existsByStudentNo(studentNo)) {
                    errors.add("第" + rowNum + "行：学号已存在(" + studentNo + ")");
                    failCount++;
                    continue;
                }
                
                String className = getCellStringValue(row.getCell(6)).trim();
                Integer classId = null;
                if (!className.isEmpty()) {
                    ClassInfo classInfo = classNameMap.get(className);
                    if (classInfo == null) {
                        errors.add("第" + rowNum + "行：班级不存在(" + className + ")");
                        failCount++;
                        continue;
                    }
                    classId = classInfo.getId();
                }
                
                Student student = new Student();
                student.setStudentNo(studentNo);
                student.setName(name);
                student.setGender(getCellStringValue(row.getCell(2)).trim());
                
                String birthDateStr = getCellStringValue(row.getCell(3)).trim();
                if (!birthDateStr.isEmpty()) {
                    try {
                        student.setBirthDate(LocalDate.parse(birthDateStr));
                    } catch (Exception e) {
                        errors.add("第" + rowNum + "行：出生日期格式错误(" + birthDateStr + ")，应为yyyy-MM-dd");
                        failCount++;
                        continue;
                    }
                }
                
                student.setPhone(getCellStringValue(row.getCell(4)).trim());
                student.setEmail(getCellStringValue(row.getCell(5)).trim());
                student.setClassId(classId);
                student.setCreatedAt(LocalDateTime.now());
                student.setUpdatedAt(LocalDateTime.now());
                
                Map<String, String> studentInfo = new LinkedHashMap<>();
                studentInfo.put("studentNo", studentNo);
                studentInfo.put("name", name);
                
                if (createAccount) {
                    User user = new User();
                    user.setUsername(studentNo);
                    user.setPassword(PasswordUtil.encode(defaultPassword));
                    user.setRole(User.ROLE_STUDENT);
                    user.setRealName(name);
                    user.setEnabled(1);
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());
                    userMapper.insert(user);
                    student.setUserId(user.getId());
                    accountCreated.add(studentInfo);
                } else {
                    accountNotCreated.add(studentInfo);
                }
                
                save(student);
                fileStudentNos.add(studentNo);
                successCount++;
            }
            
            if (dataRowCount == 0) {
                errors.add("Excel文件中没有数据行");
            }
        }
        
        return buildImportResult(successCount, failCount, errors, accountCreated, accountNotCreated);
    }
    
    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    yield String.valueOf((long) val);
                }
                yield String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception e) {
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> "";
        };
    }
    
    private Map<String, Object> buildImportResult(int successCount, int failCount, List<String> errors,
                                                   List<Map<String, String>> accountCreated,
                                                   List<Map<String, String>> accountNotCreated) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        result.put("accountCreated", accountCreated);
        result.put("accountNotCreated", accountNotCreated);
        return result;
    }
    
}
