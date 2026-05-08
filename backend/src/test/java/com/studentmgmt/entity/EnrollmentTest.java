package com.studentmgmt.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("选课实体测试")
class EnrollmentTest {

    @Test
    @DisplayName("获取状态文本 - 待审核")
    void getStatusText_Pending() {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(Enrollment.STATUS_PENDING);
        
        assertEquals("待审核", enrollment.getStatusText());
    }

    @Test
    @DisplayName("获取状态文本 - 已通过")
    void getStatusText_Approved() {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(Enrollment.STATUS_APPROVED);
        
        assertEquals("已通过", enrollment.getStatusText());
    }

    @Test
    @DisplayName("获取状态文本 - 已退选")
    void getStatusText_Dropped() {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(Enrollment.STATUS_DROPPED);
        
        assertEquals("已退选", enrollment.getStatusText());
    }

    @Test
    @DisplayName("获取状态文本 - 未知状态")
    void getStatusText_Unknown() {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(99);
        
        assertEquals("未知", enrollment.getStatusText());
    }

    @Test
    @DisplayName("状态常量值正确")
    void statusConstants() {
        assertEquals(0, Enrollment.STATUS_PENDING);
        assertEquals(1, Enrollment.STATUS_APPROVED);
        assertEquals(2, Enrollment.STATUS_DROPPED);
    }
}
