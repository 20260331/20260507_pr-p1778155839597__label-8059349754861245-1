package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.dto.ImportResult;
import com.studentmgmt.entity.ClassInfo;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.mapper.StudentMapper;
import com.studentmgmt.mapper.UserMapper;
import com.studentmgmt.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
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
    
    @Transactional
    public ImportResult importStudents(InputStream inputStream, boolean createAccount) throws IOException {
        ImportResult result = new ImportResult();
        List<Student> validStudents = new ArrayList<>();
        Set<String> fileStudentNos = new HashSet<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                return result;
            }
            
            int rowCount = sheet.getPhysicalNumberOfRows();
            int startRow = 3;
            
            for (int i = startRow; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) {
                    continue;
                }
                
                result.setTotalCount(result.getTotalCount() + 1);
                int excelRowNum = i + 1;
                
                String studentNo = getCellValueAsString(row.getCell(0));
                String name = getCellValueAsString(row.getCell(1));
                String gender = getCellValueAsString(row.getCell(2));
                String birthDateStr = getCellValueAsString(row.getCell(3));
                String phone = getCellValueAsString(row.getCell(4));
                String email = getCellValueAsString(row.getCell(5));
                String className = getCellValueAsString(row.getCell(6));
                String address = getCellValueAsString(row.getCell(7));
                
                boolean hasError = false;
                
                if (studentNo == null || studentNo.trim().isEmpty()) {
                    result.addError(excelRowNum, "学号", "学号不能为空");
                    hasError = true;
                } else if (fileStudentNos.contains(studentNo)) {
                    result.addError(excelRowNum, "学号", "学号在文件中重复: " + studentNo);
                    hasError = true;
                } else if (existsByStudentNo(studentNo)) {
                    result.addError(excelRowNum, "学号", "学号已存在于系统中: " + studentNo);
                    hasError = true;
                }
                
                if (name == null || name.trim().isEmpty()) {
                    result.addError(excelRowNum, "姓名", "姓名不能为空");
                    hasError = true;
                }
                
                if (className == null || className.trim().isEmpty()) {
                    result.addError(excelRowNum, "班级", "班级不能为空");
                    hasError = true;
                } else {
                    ClassInfo classInfo = classService.findByClassName(className);
                    if (classInfo == null) {
                        result.addError(excelRowNum, "班级", "班级不存在: " + className);
                        hasError = true;
                    }
                }
                
                LocalDate birthDate = null;
                if (birthDateStr != null && !birthDateStr.trim().isEmpty()) {
                    try {
                        birthDate = LocalDate.parse(birthDateStr.trim(), dateFormatter);
                    } catch (DateTimeParseException e) {
                        result.addError(excelRowNum, "出生日期", "日期格式错误，应为 yyyy-MM-dd: " + birthDateStr);
                        hasError = true;
                    }
                }
                
                if (hasError) {
                    continue;
                }
                
                fileStudentNos.add(studentNo);
                
                Student student = new Student();
                student.setStudentNo(studentNo);
                student.setName(name);
                student.setGender(gender);
                student.setBirthDate(birthDate);
                student.setPhone(phone);
                student.setEmail(email);
                student.setAddress(address);
                ClassInfo classInfo = classService.findByClassName(className);
                student.setClassId(classInfo.getId());
                student.setCreatedAt(LocalDateTime.now());
                student.setUpdatedAt(LocalDateTime.now());
                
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
                }
                
                validStudents.add(student);
            }
            
            if (!validStudents.isEmpty()) {
                saveBatch(validStudents);
                result.setSuccessCount(validStudents.size());
                log.info("批量导入学生成功，共 {} 条记录", validStudents.size());
            }
        }
        
        return result;
    }
    
    private boolean isEmptyRow(Row row) {
        if (row == null) return true;
        for (int i = 0; i < 8; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && getCellValueAsString(cell).trim().length() > 0) {
                return false;
            }
        }
        return true;
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        CellType cellType = cell.getCellType();
        if (cellType == CellType.FORMULA) {
            cellType = cell.getCachedFormulaResultType();
        }
        
        switch (cellType) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                }
                double numValue = cell.getNumericCellValue();
                if (numValue == Math.floor(numValue)) {
                    return String.valueOf((long) numValue);
                }
                return String.valueOf(numValue);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case BLANK:
                return "";
            default:
                return "";
        }
    }
    
}
