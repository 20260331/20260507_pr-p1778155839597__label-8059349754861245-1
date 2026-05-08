package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生实体
 */
@Data
@TableName("tb_student")
public class Student {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private String studentNo;
    
    private String name;
    
    private String gender;
    
    private LocalDate birthDate;
    
    private String phone;
    
    private String email;
    
    private String address;
    
    private Integer classId;
    
    private Integer userId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 非数据库字段
    @TableField(exist = false)
    private String className;
    
    @TableField(exist = false)
    private String grade;
    
    @TableField(exist = false)
    private String major;
}
