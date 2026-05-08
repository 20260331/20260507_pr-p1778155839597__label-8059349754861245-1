package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.Course;
import com.studentmgmt.mapper.CourseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 课程服务单元测试
 * 测试CourseService的核心业务逻辑
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("课程服务测试")
class CourseServiceTest {

    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private CourseService courseService;

    private Course testCourse;

    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setId(1);
        testCourse.setCourseCode("CS101");
        testCourse.setCourseName("计算机基础");
        testCourse.setCredit(3);
        testCourse.setHours(48);
        testCourse.setTeacherName("李老师");
        testCourse.setMaxStudents(50);
        testCourse.setSemester("2024春季");
    }

    @Test
    @DisplayName("统计课程总数")
    void countAll() {
        when(courseMapper.countAll()).thenReturn(20);
        
        int count = courseService.countAll();
        
        assertEquals(20, count);
        verify(courseMapper, times(1)).countAll();
    }

    @Test
    @DisplayName("查询所有课程（带选课人数）")
    void findAllWithEnrollCount() {
        List<Course> courses = Arrays.asList(testCourse);
        when(courseMapper.findAllWithEnrollCount()).thenReturn(courses);
        
        List<Course> result = courseService.findAllWithEnrollCount();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CS101", result.get(0).getCourseCode());
        verify(courseMapper, times(1)).findAllWithEnrollCount();
    }

    @Test
    @DisplayName("分页查询课程")
    void findPage() {
        Page<Course> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testCourse));
        page.setTotal(1);
        
        when(courseMapper.findPageWithEnrollCount(any(Page.class), anyString())).thenReturn(page);
        
        IPage<Course> result = courseService.findPage(1, 10, "");
        
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        verify(courseMapper, times(1)).findPageWithEnrollCount(any(Page.class), eq(""));
    }

    @Test
    @DisplayName("分页查询课程 - 带关键字搜索")
    void findPage_WithKeyword() {
        Page<Course> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testCourse));
        page.setTotal(1);
        
        when(courseMapper.findPageWithEnrollCount(any(Page.class), eq("计算机"))).thenReturn(page);
        
        IPage<Course> result = courseService.findPage(1, 10, "计算机");
        
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(courseMapper, times(1)).findPageWithEnrollCount(any(Page.class), eq("计算机"));
    }

    @Test
    @DisplayName("查询学生可选课程列表")
    void findAllForStudent() {
        List<Course> courses = Arrays.asList(testCourse);
        when(courseMapper.findAllForStudent(1)).thenReturn(courses);
        
        List<Course> result = courseService.findAllForStudent(1);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(courseMapper, times(1)).findAllForStudent(1);
    }
}
