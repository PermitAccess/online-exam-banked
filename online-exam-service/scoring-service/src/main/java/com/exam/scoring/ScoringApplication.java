package com.exam.scoring;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.exam.scoring.mapper")
@EnableFeignClients(basePackages = "com.exam.api.client")
// 【核心修改】：彻底删除了 @ComponentScan(basePackages = {"...", "com.exam.exam"})
public class ScoringApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScoringApplication.class, args);
        System.out.println("====== 评分与成绩服务启动成功 ======");
    }
}