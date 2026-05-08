package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.Course;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {
    
    @Select("""
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_enrollment e WHERE e.course_id = c.id AND e.status = 1) as enrolled_count
        FROM tb_course c
        ORDER BY c.id DESC
    """)
    List<Course> findAllWithEnrollCount();
    
    @Select("""
        <script>
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_enrollment e WHERE e.course_id = c.id AND e.status = 1) as enrolled_count
        FROM tb_course c
        WHERE 1=1
        <if test="keyword != null and keyword != ''">
            AND (c.course_code LIKE CONCAT('%', #{keyword}, '%') 
                 OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        ORDER BY c.id DESC
        </script>
    """)
    IPage<Course> findPageWithEnrollCount(Page<Course> page, @Param("keyword") String keyword);
    
    @Select("""
        <script>
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_enrollment e WHERE e.course_id = c.id AND e.status = 1) as enrolled_count
        FROM tb_course c
        WHERE c.teacher_name = #{teacherName}
        <if test="keyword != null and keyword != ''">
            AND (c.course_code LIKE CONCAT('%', #{keyword}, '%') 
                 OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        ORDER BY c.id DESC
        </script>
    """)
    IPage<Course> findPageByTeacher(Page<Course> page, @Param("keyword") String keyword, @Param("teacherName") String teacherName);
    
    @Select("""
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_enrollment e WHERE e.course_id = c.id AND e.status = 1) as enrolled_count,
               CASE WHEN EXISTS(SELECT 1 FROM tb_enrollment e WHERE e.course_id = c.id AND e.student_id = #{studentId} AND e.status != 2) 
                    THEN 1 ELSE 0 END as enrolled
        FROM tb_course c
        ORDER BY c.id DESC
    """)
    List<Course> findAllForStudent(@Param("studentId") Integer studentId);
    
    @Select("SELECT COUNT(*) FROM tb_course")
    int countAll();
    
    @Select("""
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_enrollment e WHERE e.course_id = c.id AND e.status = 1) as enrolled_count
        FROM tb_course c
        WHERE c.teacher_name = #{teacherName}
        ORDER BY c.id DESC
    """)
    List<Course> findAllByTeacher(@Param("teacherName") String teacherName);
}
