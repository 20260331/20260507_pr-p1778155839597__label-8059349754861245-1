package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import com.studentmgmt.mapper.StudentMapper;
import com.studentmgmt.mapper.UserMapper;
import com.studentmgmt.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    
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
    
}
