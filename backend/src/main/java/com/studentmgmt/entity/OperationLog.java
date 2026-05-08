package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@TableName("sys_operation_log")
public class OperationLog {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private Integer userId;
    
    private String username;
    
    private String operation;
    
    private String module;
    
    private String detail;
    
    private String ip;
    
    private LocalDateTime createdAt;
}
