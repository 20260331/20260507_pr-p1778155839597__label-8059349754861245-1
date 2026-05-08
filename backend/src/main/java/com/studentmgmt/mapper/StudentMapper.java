package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.Student;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    @Select("""
        SELECT s.*, c.class_name, c.grade, c.major 
        FROM tb_student s 
        LEFT JOIN tb_class c ON s.class_id = c.id 
        WHERE s.id = #{id}
    """)
    Student findByIdWithClass(Integer id);
    
    @Select("""
        SELECT s.*, c.class_name, c.grade, c.major 
        FROM tb_student s 
        LEFT JOIN tb_class c ON s.class_id = c.id 
        ORDER BY s.id DESC
    """)
    List<Student> findAllWithClass();
    
    @Select("""
        <script>
        SELECT s.*, c.class_name, c.grade, c.major 
        FROM tb_student s 
        LEFT JOIN tb_class c ON s.class_id = c.id 
        WHERE 1=1
        <if test="keyword != null and keyword != ''">
            AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') 
                 OR s.name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test="classId != null">
            AND s.class_id = #{classId}
        </if>
        ORDER BY s.id DESC
        </script>
    """)
    IPage<Student> findPageWithClass(Page<Student> page, @Param("keyword") String keyword, @Param("classId") Integer classId);
    
    @Select("SELECT * FROM tb_student WHERE user_id = #{userId}")
    Student findByUserId(Integer userId);
    
    @Select("SELECT * FROM tb_student WHERE student_no = #{studentNo}")
    Student findByStudentNo(String studentNo);
    
    @Select("SELECT COUNT(*) FROM tb_student")
    int countAll();
    
    @Select("SELECT COUNT(*) FROM tb_student WHERE class_id = #{classId}")
    int countByClassId(Integer classId);
    
    /**
     * 按教师姓名分页查询学生（只查询选了该教师课程的学生）
     */
    @Select("""
        <script>
        SELECT DISTINCT s.*, c.class_name, c.grade, c.major 
        FROM tb_student s 
        LEFT JOIN tb_class c ON s.class_id = c.id 
        JOIN tb_enrollment e ON s.id = e.student_id
        JOIN tb_course co ON e.course_id = co.id
        WHERE co.teacher_name = #{teacherName} AND e.status = 1
        <if test="keyword != null and keyword != ''">
            AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') 
                 OR s.name LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test="classId != null">
            AND s.class_id = #{classId}
        </if>
        ORDER BY s.id DESC
        </script>
    """)
    IPage<Student> findPageByTeacher(Page<Student> page, @Param("keyword") String keyword, 
                                      @Param("classId") Integer classId, @Param("teacherName") String teacherName);
    
    /**
     * 查询选了指定教师课程的所有学生
     */
    @Select("""
        SELECT DISTINCT s.*, c.class_name, c.grade, c.major 
        FROM tb_student s 
        LEFT JOIN tb_class c ON s.class_id = c.id 
        JOIN tb_enrollment e ON s.id = e.student_id
        JOIN tb_course co ON e.course_id = co.id
        WHERE co.teacher_name = #{teacherName} AND e.status = 1
        ORDER BY s.id DESC
    """)
    List<Student> findAllByTeacher(@Param("teacherName") String teacherName);
    
    /**
     * 查询选了指定课程的所有学生（已通过审批的）
     */
    @Select("""
        SELECT s.*, c.class_name, c.grade, c.major 
        FROM tb_student s 
        LEFT JOIN tb_class c ON s.class_id = c.id 
        JOIN tb_enrollment e ON s.id = e.student_id
        WHERE e.course_id = #{courseId} AND e.status = 1
        ORDER BY s.student_no
    """)
    List<Student> findByCourseId(@Param("courseId") Integer courseId);
}
