package com.commerce;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.commerce.mapper") // 关键！扫描所有Mapper接口
public class AdminSupportLogisticsApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminSupportLogisticsApplication.class, args);
    }
}