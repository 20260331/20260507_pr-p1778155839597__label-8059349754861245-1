package com.studentmgmt.service;

import com.studentmgmt.entity.Score;
import com.studentmgmt.mapper.ScoreMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("成绩服务测试")
class ScoreServiceTest {

    @Mock
    private ScoreMapper scoreMapper;

    @InjectMocks
    private ScoreService scoreService;

    private Score testScore;

    @BeforeEach
    void setUp() {
        testScore = new Score();
        testScore.setId(1);
        testScore.setStudentId(1);
        testScore.setCourseId(1);
        testScore.setScore(new BigDecimal("85.5"));
        testScore.setGradeLevel("B");
        testScore.setExamType(Score.EXAM_FINAL);
    }

    @Test
    @DisplayName("计算平均成绩")
    void getAverageScore() {
        when(scoreMapper.getAverageScore()).thenReturn(78.5);
        
        Double avg = scoreService.getAverageScore();
        
        assertEquals(78.5, avg);
        verify(scoreMapper, times(1)).getAverageScore();
    }

    @Test
    @DisplayName("计算及格率")
    void getPassRate() {
        when(scoreMapper.countPassedScores()).thenReturn(85);
        when(scoreMapper.countTotalFinalScores()).thenReturn(100);
        
        double rate = scoreService.getPassRate();
        
        assertEquals(85.0, rate);
    }

    @Test
    @DisplayName("获取成绩分布")
    void getScoreDistribution() {
        Map<String, Object> dist1 = new HashMap<>();
        dist1.put("grade_range", "90-100");
        dist1.put("count", 10);
        
        Map<String, Object> dist2 = new HashMap<>();
        dist2.put("grade_range", "80-89");
        dist2.put("count", 20);
        
        List<Map<String, Object>> distribution = Arrays.asList(dist1, dist2);
        when(scoreMapper.getScoreDistribution()).thenReturn(distribution);
        
        List<Map<String, Object>> result = scoreService.getScoreDistribution();
        
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("根据学生ID查询成绩")
    void findByStudentId() {
        List<Score> scores = Arrays.asList(testScore);
        when(scoreMapper.findByStudentId(1)).thenReturn(scores);
        
        List<Score> result = scoreService.findByStudentId(1);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(new BigDecimal("85.5"), result.get(0).getScore());
    }

    @Test
    @DisplayName("计算成绩等级")
    void calculateGradeLevel() {
        assertEquals("A", Score.calculateGradeLevel(new BigDecimal("95")));
        assertEquals("B", Score.calculateGradeLevel(new BigDecimal("85")));
        assertEquals("C", Score.calculateGradeLevel(new BigDecimal("75")));
        assertEquals("D", Score.calculateGradeLevel(new BigDecimal("65")));
        assertEquals("F", Score.calculateGradeLevel(new BigDecimal("55")));
    }

    @Test
    @DisplayName("保存成绩 - 成功")
    void saveScore_Success() {
        Score score = new Score();
        score.setStudentId(1);
        score.setCourseId(1);
        score.setScore(new BigDecimal("85"));
        score.setExamType(Score.EXAM_FINAL);
        
        when(scoreMapper.findByStudentCourseExam(1, 1, Score.EXAM_FINAL)).thenReturn(null);
        
        // 不抛出异常即为成功
        assertDoesNotThrow(() -> scoreService.saveScore(score, "admin"));
    }

    @Test
    @DisplayName("保存成绩 - 分数超出范围")
    void saveScore_InvalidScore() {
        Score score = new Score();
        score.setStudentId(1);
        score.setCourseId(1);
        score.setExamType(Score.EXAM_FINAL);
        
        // 分数超过100
        score.setScore(new BigDecimal("150"));
        assertThrows(IllegalArgumentException.class, () -> scoreService.saveScore(score, "admin"));
        
        // 分数小于0
        score.setScore(new BigDecimal("-10"));
        assertThrows(IllegalArgumentException.class, () -> scoreService.saveScore(score, "admin"));
    }

    @Test
    @DisplayName("保存成绩 - 分数为空")
    void saveScore_NullScore() {
        Score score = new Score();
        score.setStudentId(1);
        score.setCourseId(1);
        score.setScore(null);
        
        assertThrows(IllegalArgumentException.class, () -> scoreService.saveScore(score, "admin"));
    }

    @Test
    @DisplayName("保存成绩 - 学生或课程为空")
    void saveScore_NullStudentOrCourse() {
        Score score = new Score();
        score.setScore(new BigDecimal("85"));
        
        score.setStudentId(null);
        score.setCourseId(1);
        assertThrows(IllegalArgumentException.class, () -> scoreService.saveScore(score, "admin"));
        
        score.setStudentId(1);
        score.setCourseId(null);
        assertThrows(IllegalArgumentException.class, () -> scoreService.saveScore(score, "admin"));
    }
}
