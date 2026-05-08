package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.Score;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
    
    @Select("""
        SELECT sc.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        JOIN tb_student s ON sc.student_id = s.id
        JOIN tb_course c ON sc.course_id = c.id
        ORDER BY sc.recorded_at DESC
    """)
    List<Score> findAllWithDetails();
    
    @Select("""
        <script>
        SELECT sc.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        JOIN tb_student s ON sc.student_id = s.id
        JOIN tb_course c ON sc.course_id = c.id
        WHERE 1=1
        <if test="keyword != null and keyword != ''">
            AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') 
                 OR s.name LIKE CONCAT('%', #{keyword}, '%')
                 OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test="courseId != null">
            AND sc.course_id = #{courseId}
        </if>
        <if test="examType != null">
            AND sc.exam_type = #{examType}
        </if>
        ORDER BY sc.recorded_at DESC
        </script>
    """)
    IPage<Score> findPageWithDetails(Page<Score> page, @Param("keyword") String keyword, 
                                      @Param("courseId") Integer courseId, @Param("examType") Integer examType);
    
    @Select("""
        SELECT sc.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        JOIN tb_student s ON sc.student_id = s.id
        JOIN tb_course c ON sc.course_id = c.id
        WHERE sc.student_id = #{studentId}
        ORDER BY sc.recorded_at DESC
    """)
    List<Score> findByStudentId(Integer studentId);
    
    @Select("""
        SELECT sc.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        JOIN tb_student s ON sc.student_id = s.id
        JOIN tb_course c ON sc.course_id = c.id
        WHERE sc.course_id = #{courseId}
        ORDER BY sc.score DESC
    """)
    List<Score> findByCourseId(Integer courseId);
    
    @Select("SELECT * FROM tb_score WHERE student_id = #{studentId} AND course_id = #{courseId} AND exam_type = #{examType}")
    Score findByStudentCourseExam(@Param("studentId") Integer studentId, 
                                   @Param("courseId") Integer courseId, 
                                   @Param("examType") Integer examType);
    
    @Select("""
        SELECT 
            CASE 
                WHEN score >= 90 THEN 'A'
                WHEN score >= 80 THEN 'B'
                WHEN score >= 70 THEN 'C'
                WHEN score >= 60 THEN 'D'
                ELSE 'F'
            END as grade_level,
            COUNT(*) as count
        FROM tb_score
        WHERE exam_type = 2
        GROUP BY grade_level
        ORDER BY 
            CASE grade_level
                WHEN 'A' THEN 1
                WHEN 'B' THEN 2
                WHEN 'C' THEN 3
                WHEN 'D' THEN 4
                ELSE 5
            END
    """)
    List<Map<String, Object>> getScoreDistribution();
    
    @Select("SELECT AVG(score) FROM tb_score WHERE exam_type = 2")
    Double getAverageScore();
    
    @Select("SELECT COUNT(*) FROM tb_score WHERE score >= 60 AND exam_type = 2")
    int countPassedScores();
    
    @Select("SELECT COUNT(*) FROM tb_score WHERE exam_type = 2")
    int countTotalFinalScores();
    
    @Select("""
        <script>
        SELECT sc.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        JOIN tb_student s ON sc.student_id = s.id
        JOIN tb_course c ON sc.course_id = c.id
        WHERE c.teacher_name = #{teacherName}
        <if test="keyword != null and keyword != ''">
            AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') 
                 OR s.name LIKE CONCAT('%', #{keyword}, '%')
                 OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test="courseId != null">
            AND sc.course_id = #{courseId}
        </if>
        <if test="examType != null">
            AND sc.exam_type = #{examType}
        </if>
        ORDER BY sc.recorded_at DESC
        </script>
    """)
    IPage<Score> findPageByTeacher(Page<Score> page, @Param("keyword") String keyword, 
                                    @Param("courseId") Integer courseId, @Param("examType") Integer examType,
                                    @Param("teacherName") String teacherName);
    
    @Select("""
        SELECT sc.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        JOIN tb_student s ON sc.student_id = s.id
        JOIN tb_course c ON sc.course_id = c.id
        WHERE c.teacher_name = #{teacherName}
        ORDER BY sc.recorded_at DESC
    """)
    List<Score> findAllByTeacher(@Param("teacherName") String teacherName);
}
