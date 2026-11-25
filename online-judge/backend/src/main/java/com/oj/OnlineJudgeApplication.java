package com.oj;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 在线编程与自动判题系统 启动类
 */
@SpringBootApplication
@EnableAsync // 开启异步判题支持
@MapperScan("com.oj.mapper") // 扫描 MyBatis Mapper 接口
public class OnlineJudgeApplication {
    public static void main(String[] args) {
        SpringApplication.run(OnlineJudgeApplication.class, args);
        System.out.println("==== 在线编程与自动判题系统启动成功 (端口:8080) ====");
    }
}
