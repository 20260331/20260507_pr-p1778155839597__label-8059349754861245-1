package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 课程实体
 */
@Data
@TableName("tb_course")
public class Course {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private String courseCode;
    
    private String courseName;
    
    private Integer credit;
    
    private Integer hours;
    
    private String teacherName;
    
    private Integer maxStudents;
    
    private String semester;
    
    private String description;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 非数据库字段
    @TableField(exist = false)
    private Integer enrolledCount;
    
    @TableField(exist = false)
    private Boolean enrolled;
}
