package com.studentmgmt.service;

import com.studentmgmt.entity.Course;
import com.studentmgmt.entity.Enrollment;
import com.studentmgmt.mapper.CourseMapper;
import com.studentmgmt.mapper.EnrollmentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 选课服务测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("选课服务测试")
class EnrollmentServiceTest {

    @Mock
    private EnrollmentMapper enrollmentMapper;

    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Course testCourse;
    private Enrollment testEnrollment;

    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setId(1);
        testCourse.setCourseCode("CS101");
        testCourse.setCourseName("计算机基础");
        testCourse.setMaxStudents(50);

        testEnrollment = new Enrollment();
        testEnrollment.setId(1);
        testEnrollment.setStudentId(1);
        testEnrollment.setCourseId(1);
        testEnrollment.setStatus(Enrollment.STATUS_PENDING);
        testEnrollment.setEnrollTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("选课成功 - 首次选课")
    void enroll_Success_FirstTime() {
        when(enrollmentMapper.findByStudentAndCourse(1, 1)).thenReturn(null);
        when(courseMapper.selectById(1)).thenReturn(testCourse);
        when(enrollmentMapper.countByCourseId(1)).thenReturn(10);

        String result = enrollmentService.enroll(1, 1);

        assertNull(result); // null表示成功
        verify(enrollmentMapper, times(1)).findByStudentAndCourse(1, 1);
        verify(courseMapper, times(1)).selectById(1);
    }

    @Test
    @DisplayName("选课成功 - 重新选课（之前已退课）")
    void enroll_Success_ReEnroll() {
        testEnrollment.setStatus(Enrollment.STATUS_DROPPED);
        when(enrollmentMapper.findByStudentAndCourse(1, 1)).thenReturn(testEnrollment);

        String result = enrollmentService.enroll(1, 1);

        assertNull(result);
        assertEquals(Enrollment.STATUS_PENDING, testEnrollment.getStatus());
    }

    @Test
    @DisplayName("选课失败 - 已选择该课程")
    void enroll_Fail_AlreadyEnrolled() {
        testEnrollment.setStatus(Enrollment.STATUS_APPROVED);
        when(enrollmentMapper.findByStudentAndCourse(1, 1)).thenReturn(testEnrollment);

        String result = enrollmentService.enroll(1, 1);

        assertEquals("您已选择该课程", result);
    }

    @Test
    @DisplayName("选课失败 - 课程不存在")
    void enroll_Fail_CourseNotFound() {
        when(enrollmentMapper.findByStudentAndCourse(1, 999)).thenReturn(null);
        when(courseMapper.selectById(999)).thenReturn(null);

        String result = enrollmentService.enroll(1, 999);

        assertEquals("课程不存在", result);
    }

    @Test
    @DisplayName("选课失败 - 课程已满")
    void enroll_Fail_CourseFull() {
        testCourse.setMaxStudents(50);
        when(enrollmentMapper.findByStudentAndCourse(1, 1)).thenReturn(null);
        when(courseMapper.selectById(1)).thenReturn(testCourse);
        when(enrollmentMapper.countByCourseId(1)).thenReturn(50); // 已满

        String result = enrollmentService.enroll(1, 1);

        assertEquals("课程已满，无法选课", result);
    }

    @Test
    @DisplayName("选课失败 - 参数为空")
    void enroll_Fail_NullParams() {
        assertEquals("参数错误", enrollmentService.enroll(null, 1));
        assertEquals("参数错误", enrollmentService.enroll(1, null));
        assertEquals("参数错误", enrollmentService.enroll(null, null));
    }

    @Test
    @DisplayName("退课成功")
    void drop_Success() {
        when(enrollmentService.getById(1)).thenReturn(testEnrollment);

        boolean result = enrollmentService.drop(1);

        assertTrue(result);
        assertEquals(Enrollment.STATUS_DROPPED, testEnrollment.getStatus());
    }

    @Test
    @DisplayName("退课失败 - 记录不存在")
    void drop_Fail_NotFound() {
        when(enrollmentService.getById(999)).thenReturn(null);

        boolean result = enrollmentService.drop(999);

        assertFalse(result);
    }

    @Test
    @DisplayName("审批通过")
    void approve_Success() {
        when(enrollmentService.getById(1)).thenReturn(testEnrollment);

        boolean result = enrollmentService.approve(1);

        assertTrue(result);
        assertEquals(Enrollment.STATUS_APPROVED, testEnrollment.getStatus());
    }

    @Test
    @DisplayName("查询学生选课列表")
    void findByStudentId() {
        List<Enrollment> enrollments = Arrays.asList(testEnrollment);
        when(enrollmentMapper.findByStudentId(1)).thenReturn(enrollments);

        List<Enrollment> result = enrollmentService.findByStudentId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("统计课程选课人数")
    void countByCourseId() {
        when(enrollmentMapper.countByCourseId(1)).thenReturn(25);

        int count = enrollmentService.countByCourseId(1);

        assertEquals(25, count);
    }
}
