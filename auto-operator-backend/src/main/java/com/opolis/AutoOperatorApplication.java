package com.opolis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 智能运维驾驶舱平台后端启动类
 * 
 * @author Auto Operator Team
 * @since 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class AutoOperatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoOperatorApplication.class, args);
        System.out.println("====================================");
        System.out.println("  Auto Operator Backend Started!");
        System.out.println("  API文档地址: http://localhost:8080/api/swagger-ui.html");
        System.out.println("====================================");
    }
}