package com.yolen.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 服务启动类
 **/
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = "com.yolen")
public class AiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);
    }
}
