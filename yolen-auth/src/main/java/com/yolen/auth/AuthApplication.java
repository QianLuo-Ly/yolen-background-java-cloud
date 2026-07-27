package com.yolen.auth;

import org.springframework.scheduling.annotation.EnableAsync;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 认证服务启动类
 */
@EnableAsync
@EnableDubbo
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = "com.yolen")
public class AuthApplication {

    /**
     * 认证服务启动入口
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
