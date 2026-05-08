package com.studentmgmt.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 数据目录初始化器
 */
@Slf4j
@Component
@Order(1)
public class DatabaseInitializer implements ApplicationRunner {
    
    @Override
    public void run(ApplicationArguments args) {
        // 确保data目录存在
        File dataDir = new File("./data");
        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            log.info("创建数据目录: {} - {}", dataDir.getAbsolutePath(), created ? "成功" : "失败");
        }
        log.info("数据库初始化完成");
    }
}
