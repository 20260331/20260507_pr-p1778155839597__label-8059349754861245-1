package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 班级实体
 */
@Data
@TableName("tb_class")
public class ClassInfo {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private String className;
    
    private String grade;
    
    private String major;
    
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private Integer studentCount;
}
