package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩实体
 */
@Data
@TableName("tb_score")
public class Score {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private Integer studentId;
    
    private Integer courseId;
    
    private BigDecimal score;
    
    private String gradeLevel;
    
    private Integer examType;
    
    private LocalDateTime recordedAt;
    
    private String recordedBy;
    
    // 考试类型常量
    public static final int EXAM_MIDTERM = 1;
    public static final int EXAM_FINAL = 2;
    public static final int EXAM_REGULAR = 3;
    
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
    private Integer credit;
    
    public String getExamTypeText() {
        return switch (examType) {
            case EXAM_MIDTERM -> "期中考试";
            case EXAM_FINAL -> "期末考试";
            case EXAM_REGULAR -> "平时成绩";
            default -> "未知";
        };
    }
    
    /**
     * 根据分数计算等级
     */
    public static String calculateGradeLevel(BigDecimal score) {
        if (score == null) return "N/A";
        double s = score.doubleValue();
        if (s >= 90) return "A";
        if (s >= 80) return "B";
        if (s >= 70) return "C";
        if (s >= 60) return "D";
        return "F";
    }
}
