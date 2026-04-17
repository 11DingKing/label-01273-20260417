package com.recruit;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 招聘系统启动类
 *
 * @author Recruit
 */
@SpringBootApplication
@MapperScan("com.recruit.project.*.mapper")
@EnableAsync
@EnableScheduling
public class RecruitApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecruitApplication.class, args);
        System.out.println("========================================");
        System.out.println("  招聘系统启动成功!");
        System.out.println("  API文档: http://localhost:9999/api/doc.html");
        System.out.println("========================================");
    }
}
