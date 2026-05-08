package com.studentmgmt.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("sys_user")
public class User {
    
    @TableId(type = IdType.NONE)
    private Integer id;
    
    private String username;
    
    private String password;
    
    private String role;
    
    private String realName;
    
    private Integer enabled;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 角色常量
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";
    
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(this.role);
    }
    
    public boolean isTeacher() {
        return ROLE_TEACHER.equals(this.role);
    }
    
    public boolean isStudent() {
        return ROLE_STUDENT.equals(this.role);
    }
}
