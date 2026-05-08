package com.studentmgmt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.io.File;

/**
 * 数据源配置 - 确保data目录在数据源初始化前创建
 */
@Configuration
public class DataSourceConfig {
    
    @Bean
    public DataSource dataSource() {
        // 确保data目录存在
        File dataDir = new File("./data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setUrl("jdbc:sqlite:./data/student_management.db");
        return dataSource;
    }
}