package com.studentmgmt.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("成绩实体测试")
class ScoreTest {

    @Test
    @DisplayName("获取考试类型文本 - 期中考试")
    void getExamTypeText_Midterm() {
        Score score = new Score();
        score.setExamType(Score.EXAM_MIDTERM);
        
        assertEquals("期中考试", score.getExamTypeText());
    }

    @Test
    @DisplayName("获取考试类型文本 - 期末考试")
    void getExamTypeText_Final() {
        Score score = new Score();
        score.setExamType(Score.EXAM_FINAL);
        
        assertEquals("期末考试", score.getExamTypeText());
    }

    @Test
    @DisplayName("获取考试类型文本 - 平时成绩")
    void getExamTypeText_Regular() {
        Score score = new Score();
        score.setExamType(Score.EXAM_REGULAR);
        
        assertEquals("平时成绩", score.getExamTypeText());
    }

    @Test
    @DisplayName("计算成绩等级 - 优秀(A)")
    void calculateGradeLevel_A() {
        assertEquals("A", Score.calculateGradeLevel(new BigDecimal("90")));
        assertEquals("A", Score.calculateGradeLevel(new BigDecimal("95")));
        assertEquals("A", Score.calculateGradeLevel(new BigDecimal("100")));
    }

    @Test
    @DisplayName("计算成绩等级 - 良好(B)")
    void calculateGradeLevel_B() {
        assertEquals("B", Score.calculateGradeLevel(new BigDecimal("80")));
        assertEquals("B", Score.calculateGradeLevel(new BigDecimal("85")));
        assertEquals("B", Score.calculateGradeLevel(new BigDecimal("89")));
    }

    @Test
    @DisplayName("计算成绩等级 - 中等(C)")
    void calculateGradeLevel_C() {
        assertEquals("C", Score.calculateGradeLevel(new BigDecimal("70")));
        assertEquals("C", Score.calculateGradeLevel(new BigDecimal("75")));
        assertEquals("C", Score.calculateGradeLevel(new BigDecimal("79")));
    }

    @Test
    @DisplayName("计算成绩等级 - 及格(D)")
    void calculateGradeLevel_D() {
        assertEquals("D", Score.calculateGradeLevel(new BigDecimal("60")));
        assertEquals("D", Score.calculateGradeLevel(new BigDecimal("65")));
        assertEquals("D", Score.calculateGradeLevel(new BigDecimal("69")));
    }

    @Test
    @DisplayName("计算成绩等级 - 不及格(F)")
    void calculateGradeLevel_F() {
        assertEquals("F", Score.calculateGradeLevel(new BigDecimal("0")));
        assertEquals("F", Score.calculateGradeLevel(new BigDecimal("50")));
        assertEquals("F", Score.calculateGradeLevel(new BigDecimal("59")));
    }

    @Test
    @DisplayName("计算成绩等级 - null值")
    void calculateGradeLevel_Null() {
        assertEquals("N/A", Score.calculateGradeLevel(null));
    }
}
