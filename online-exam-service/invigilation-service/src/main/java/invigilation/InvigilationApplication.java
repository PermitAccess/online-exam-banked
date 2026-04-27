package com.exam.invigilation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.exam.invigilation.mapper")
public class InvigilationApplication {
    public static void main(String[] args) {
        SpringApplication.run(InvigilationApplication.class, args);
        System.out.println("====== 监考服务 (Invigilation-Service) 启动成功 ======");
    }
}