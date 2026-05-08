package com.studentmgmt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 学生管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.studentmgmt.mapper")
@EnableAsync
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  学生管理系统启动成功!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  管理员账号: admin / admin123");
        System.out.println("  教师账号: teacher / teacher123");
        System.out.println("========================================\n");
    }
}
