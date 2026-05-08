package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.Score;
import com.studentmgmt.mapper.ScoreMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 成绩服务
 * 
 * <p>处理学生成绩的核心业务逻辑，包括：
 * <ul>
 *   <li>成绩录入 - 教师录入学生考试成绩</li>
 *   <li>成绩查询 - 按学生、课程、考试类型等条件查询</li>
 *   <li>成绩分析 - 统计分数分布、平均分、及格率等</li>
 * </ul>
 * 
 * <p>成绩等级划分规则：
 * <pre>
 *   A: 90-100分（优秀）
 *   B: 80-89分（良好）
 *   C: 70-79分（中等）
 *   D: 60-69分（及格）
 *   F: 0-59分（不及格）
 * </pre>
 * 
 * <p>考试类型：
 * <ul>
 *   <li>1 - 期中考试</li>
 *   <li>2 - 期末考试</li>
 *   <li>3 - 平时成绩</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreService extends ServiceImpl<ScoreMapper, Score> {
    
    private final ScoreMapper scoreMapper;
    
    /**
     * 查询所有成绩（含学生和课程详情）
     */
    public List<Score> findAllWithDetails() {
        return scoreMapper.findAllWithDetails();
    }
    
    /**
     * 分页查询成绩
     * 
     * @param pageNum   页码（从1开始）
     * @param pageSize  每页数量
     * @param keyword   搜索关键字（匹配学号或姓名）
     * @param courseId  课程ID过滤（可选）
     * @param examType  考试类型过滤（可选）：1-期中, 2-期末, 3-平时
     * @return 分页结果，包含学生姓名、课程名称等关联信息
     */
    public IPage<Score> findPage(int pageNum, int pageSize, String keyword, Integer courseId, Integer examType) {
        Page<Score> page = new Page<>(pageNum, pageSize);
        return scoreMapper.findPageWithDetails(page, keyword, courseId, examType);
    }
    
    /**
     * 按教师姓名分页查询成绩（只查询该教师授课的课程成绩）
     */
    public IPage<Score> findPageByTeacher(int pageNum, int pageSize, String keyword, Integer courseId, Integer examType, String teacherName) {
        Page<Score> page = new Page<>(pageNum, pageSize);
        return scoreMapper.findPageByTeacher(page, keyword, courseId, examType, teacherName);
    }
    
    /**
     * 查询指定学生的所有成绩
     */
    public List<Score> findByStudentId(Integer studentId) {
        return scoreMapper.findByStudentId(studentId);
    }
    
    /**
     * 查询指定课程的所有成绩
     */
    public List<Score> findByCourseId(Integer courseId) {
        return scoreMapper.findByCourseId(courseId);
    }
    
    /**
     * 保存或更新成绩
     * 
     * <p>业务规则：
     * <ol>
     *   <li>成绩必须在0-100分范围内</li>
     *   <li>同一学生、同一课程、同一考试类型只能有一条成绩记录</li>
     *   <li>如果已存在记录则更新，否则新建</li>
     *   <li>自动根据分数计算成绩等级（A/B/C/D/F）</li>
     * </ol>
     * 
     * <p>幂等性设计：通过(studentId, courseId, examType)三元组唯一确定一条记录，
     * 重复提交会更新而非新增，避免数据重复。
     * 
     * @param score      成绩实体（需包含studentId, courseId, examType, score）
     * @param recordedBy 录入人姓名
     * @return 是否成功
     * @throws IllegalArgumentException 参数校验失败时抛出
     */
    @Transactional
    public boolean saveScore(Score score, String recordedBy) {
        // Step 1: 验证分数范围（0-100）
        if (score.getScore() == null) {
            throw new IllegalArgumentException("成绩不能为空");
        }
        double scoreValue = score.getScore().doubleValue();
        if (scoreValue < 0 || scoreValue > 100) {
            throw new IllegalArgumentException("成绩必须在0-100之间");
        }
        
        // Step 2: 验证必填字段
        if (score.getStudentId() == null || score.getCourseId() == null) {
            throw new IllegalArgumentException("学生和课程不能为空");
        }
        
        // Step 3: 检查是否已存在相同记录（实现幂等性）
        // 通过学生ID+课程ID+考试类型唯一确定一条成绩记录
        Score existing = scoreMapper.findByStudentCourseExam(
            score.getStudentId(), score.getCourseId(), score.getExamType());
        
        // Step 4: 自动计算成绩等级
        score.setGradeLevel(Score.calculateGradeLevel(score.getScore()));
        score.setRecordedAt(LocalDateTime.now());
        score.setRecordedBy(recordedBy);
        
        // Step 5: 更新或新增
        if (existing != null) {
            // 已存在则更新（保留原ID）
            score.setId(existing.getId());
            log.info("更新成绩: 学生ID={}, 课程ID={}, 分数={}", score.getStudentId(), score.getCourseId(), score.getScore());
            return updateById(score);
        }
        log.info("录入成绩: 学生ID={}, 课程ID={}, 分数={}", score.getStudentId(), score.getCourseId(), score.getScore());
        return save(score);
    }
    
    /**
     * 获取成绩分布统计
     * 
     * <p>按等级统计各分数段的人数，用于生成成绩分布图表。
     * 
     * @return 分布数据列表，每项包含等级(gradeLevel)和人数(count)
     */
    public List<Map<String, Object>> getScoreDistribution() {
        return scoreMapper.getScoreDistribution();
    }
    
    /**
     * 获取全校平均分
     * 
     * @return 所有期末考试成绩的平均分，无数据时返回null
     */
    public Double getAverageScore() {
        return scoreMapper.getAverageScore();
    }
    
    /**
     * 计算及格率
     * 
     * <p>计算公式：及格人数 / 总人数 × 100%
     * <p>仅统计期末考试成绩，60分及以上为及格
     * 
     * @return 及格率百分比（0-100），无数据时返回0
     */
    public double getPassRate() {
        int passed = scoreMapper.countPassedScores();  // 60分及以上的人数
        int total = scoreMapper.countTotalFinalScores(); // 期末考试总人数
        if (total == 0) return 0;
        return (double) passed / total * 100;
    }
    
    /**
     * 按教师姓名查询所有成绩（用于导出）
     */
    public List<Score> findAllByTeacher(String teacherName) {
        return scoreMapper.findAllByTeacher(teacherName);
    }
}
