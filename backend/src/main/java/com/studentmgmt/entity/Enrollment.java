package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 选课实体
 */
@Data
@TableName("tb_enrollment")
public class Enrollment {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private Integer studentId;
    
    private Integer courseId;
    
    private LocalDateTime enrollTime;
    
    private Integer status;
    
    // 状态常量
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_DROPPED = 2;
    
    // 非数据库字段
    @TableField(exist = false)
    private String studentNo;
    
    @TableField(exist = false)
    private String studentName;
    
    @TableField(exist = false)
    private String courseCode;
    
    @TableField(exist = false)
    private String courseName;
    
    @TableField(exist = false)
    private String teacherName;
    
    @TableField(exist = false)
    private Integer credit;
    
    public String getStatusText() {
        return switch (status) {
            case STATUS_PENDING -> "待审核";
            case STATUS_APPROVED -> "已通过";
            case STATUS_DROPPED -> "已退选";
            default -> "未知";
        };
    }
}
