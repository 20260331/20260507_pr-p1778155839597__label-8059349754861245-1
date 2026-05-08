package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.Enrollment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {
    
    @Select("""
        SELECT e.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.teacher_name, c.credit
        FROM tb_enrollment e
        JOIN tb_student s ON e.student_id = s.id
        JOIN tb_course c ON e.course_id = c.id
        ORDER BY e.enroll_time DESC
    """)
    List<Enrollment> findAllWithDetails();
    
    @Select("""
        <script>
        SELECT e.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.teacher_name, c.credit
        FROM tb_enrollment e
        JOIN tb_student s ON e.student_id = s.id
        JOIN tb_course c ON e.course_id = c.id
        WHERE 1=1
        <if test="status != null">
            AND e.status = #{status}
        </if>
        <if test="studentId != null">
            AND e.student_id = #{studentId}
        </if>
        ORDER BY e.enroll_time DESC
        </script>
    """)
    IPage<Enrollment> findPageWithDetails(Page<Enrollment> page, @Param("status") Integer status, @Param("studentId") Integer studentId);
    
    @Select("""
        SELECT e.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.teacher_name, c.credit
        FROM tb_enrollment e
        JOIN tb_student s ON e.student_id = s.id
        JOIN tb_course c ON e.course_id = c.id
        WHERE e.student_id = #{studentId}
        ORDER BY e.enroll_time DESC
    """)
    List<Enrollment> findByStudentId(Integer studentId);
    
    @Select("SELECT COUNT(*) FROM tb_enrollment WHERE course_id = #{courseId} AND status = 1")
    int countByCourseId(Integer courseId);
    
    @Select("SELECT * FROM tb_enrollment WHERE student_id = #{studentId} AND course_id = #{courseId} AND status != 2")
    Enrollment findByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);
    
    @Select("""
        <script>
        SELECT e.*, s.student_no, s.name as student_name, 
               c.course_code, c.course_name, c.teacher_name, c.credit
        FROM tb_enrollment e
        JOIN tb_student s ON e.student_id = s.id
        JOIN tb_course c ON e.course_id = c.id
        WHERE c.teacher_name = #{teacherName}
        <if test="status != null">
            AND e.status = #{status}
        </if>
        ORDER BY e.enroll_time DESC
        </script>
    """)
    IPage<Enrollment> findPageByTeacher(Page<Enrollment> page, @Param("status") Integer status, @Param("teacherName") String teacherName);
}
