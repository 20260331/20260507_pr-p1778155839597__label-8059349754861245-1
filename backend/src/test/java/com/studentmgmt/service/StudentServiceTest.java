package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.Student;
import com.studentmgmt.mapper.StudentMapper;
import com.studentmgmt.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学生服务单元测试
 * 测试StudentService的核心业务逻辑
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("学生服务测试")
class StudentServiceTest {

    @Mock
    private StudentMapper studentMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private StudentService studentService;

    private Student testStudent;

    @BeforeEach
    void setUp() {
        testStudent = new Student();
        testStudent.setId(1);
        testStudent.setStudentNo("2024001");
        testStudent.setName("张三");
        testStudent.setGender("男");
        testStudent.setBirthDate(LocalDate.of(2000, 1, 15));
        testStudent.setPhone("13800138000");
        testStudent.setEmail("zhangsan@example.com");
        testStudent.setClassId(1);
    }

    @Test
    @DisplayName("统计学生总数")
    void countAll() {
        when(studentMapper.countAll()).thenReturn(100);
        
        int count = studentService.countAll();
        
        assertEquals(100, count);
        verify(studentMapper, times(1)).countAll();
    }

    @Test
    @DisplayName("根据学号查询学生")
    void findByStudentNo() {
        when(studentMapper.findByStudentNo("2024001")).thenReturn(testStudent);
        
        Student result = studentService.findByStudentNo("2024001");
        
        assertNotNull(result);
        assertEquals("张三", result.getName());
        assertEquals("2024001", result.getStudentNo());
        verify(studentMapper, times(1)).findByStudentNo("2024001");
    }

    @Test
    @DisplayName("根据学号查询学生 - 不存在")
    void findByStudentNo_NotFound() {
        when(studentMapper.findByStudentNo("9999999")).thenReturn(null);
        
        Student result = studentService.findByStudentNo("9999999");
        
        assertNull(result);
    }

    @Test
    @DisplayName("根据用户ID查询学生")
    void findByUserId() {
        testStudent.setUserId(10);
        when(studentMapper.findByUserId(10)).thenReturn(testStudent);
        
        Student result = studentService.findByUserId(10);
        
        assertNotNull(result);
        assertEquals(10, result.getUserId());
        verify(studentMapper, times(1)).findByUserId(10);
    }

    @Test
    @DisplayName("分页查询学生列表")
    void findPage() {
        Page<Student> page = new Page<>(1, 10);
        List<Student> students = Arrays.asList(testStudent);
        page.setRecords(students);
        page.setTotal(1);
        
        when(studentMapper.findPageWithClass(any(Page.class), anyString(), isNull()))
            .thenReturn(page);
        
        IPage<Student> result = studentService.findPage(1, 10, "", null);
        
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        verify(studentMapper, times(1)).findPageWithClass(any(Page.class), eq(""), isNull());
    }

    @Test
    @DisplayName("分页查询学生列表 - 按班级筛选")
    void findPage_WithClassId() {
        Page<Student> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testStudent));
        page.setTotal(1);
        
        when(studentMapper.findPageWithClass(any(Page.class), anyString(), eq(1)))
            .thenReturn(page);
        
        IPage<Student> result = studentService.findPage(1, 10, "", 1);
        
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(studentMapper, times(1)).findPageWithClass(any(Page.class), eq(""), eq(1));
    }

    @Test
    @DisplayName("检查学号是否存在 - 存在")
    void existsByStudentNo_Exists() {
        when(studentMapper.findByStudentNo("2024001")).thenReturn(testStudent);
        
        boolean exists = studentService.existsByStudentNo("2024001");
        
        assertTrue(exists);
    }

    @Test
    @DisplayName("检查学号是否存在 - 不存在")
    void existsByStudentNo_NotExists() {
        when(studentMapper.findByStudentNo("2024999")).thenReturn(null);
        
        boolean exists = studentService.existsByStudentNo("2024999");
        
        assertFalse(exists);
    }

    @Test
    @DisplayName("根据ID查询学生（带班级信息）")
    void findByIdWithClass() {
        testStudent.setClassName("计算机1班");
        when(studentMapper.findByIdWithClass(1)).thenReturn(testStudent);
        
        Student result = studentService.findByIdWithClass(1);
        
        assertNotNull(result);
        assertEquals("计算机1班", result.getClassName());
        verify(studentMapper, times(1)).findByIdWithClass(1);
    }

    @Test
    @DisplayName("查询所有学生（带班级信息）")
    void findAllWithClass() {
        List<Student> students = Arrays.asList(testStudent);
        when(studentMapper.findAllWithClass()).thenReturn(students);
        
        List<Student> result = studentService.findAllWithClass();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(studentMapper, times(1)).findAllWithClass();
    }
}
