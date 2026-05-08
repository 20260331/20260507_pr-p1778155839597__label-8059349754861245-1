package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studentmgmt.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClassMapper extends BaseMapper<ClassInfo> {
    
    @Select("""
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_student s WHERE s.class_id = c.id) as student_count
        FROM tb_class c
        ORDER BY c.id
    """)
    List<ClassInfo> findAllWithCount();
}
