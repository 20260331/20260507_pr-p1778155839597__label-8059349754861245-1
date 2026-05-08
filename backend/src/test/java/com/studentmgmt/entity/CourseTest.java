package com.studentmgmt.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 课程实体单元测试
 */
@DisplayName("课程实体测试")
class CourseTest {

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course();
    }

    @Test
    @DisplayName("基本属性设置和获取")
    void basicProperties() {
        course.setId(1);
        course.setCourseCode("CS101");
        course.setCourseName("程序设计基础");
        course.setCredit(4);
        course.setHours(64);
        course.setTeacherName("张老师");
        course.setMaxStudents(60);
        course.setSemester("2024春季");
        course.setDescription("计算机入门课程");

        assertEquals(1, course.getId());
        assertEquals("CS101", course.getCourseCode());
        assertEquals("程序设计基础", course.getCourseName());
        assertEquals(4, course.getCredit());
        assertEquals(64, course.getHours());
        assertEquals("张老师", course.getTeacherName());
        assertEquals(60, course.getMaxStudents());
        assertEquals("2024春季", course.getSemester());
        assertEquals("计算机入门课程", course.getDescription());
    }

    @Test
    @DisplayName("非数据库字段 - enrolledCount")
    void enrolledCount() {
        course.setEnrolledCount(30);
        assertEquals(30, course.getEnrolledCount());
    }

    @Test
    @DisplayName("非数据库字段 - enrolled")
    void enrolled() {
        course.setEnrolled(true);
        assertTrue(course.getEnrolled());

        course.setEnrolled(false);
        assertFalse(course.getEnrolled());
    }

    @Test
    @DisplayName("默认值测试")
    void defaultValues() {
        // 新创建的课程，非数据库字段应为null
        assertNull(course.getEnrolledCount());
        assertNull(course.getEnrolled());
    }
}
