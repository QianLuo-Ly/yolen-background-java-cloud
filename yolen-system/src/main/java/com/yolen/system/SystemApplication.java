package com.yolen.system;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 系统服务启动类
 **/
@EnableDubbo
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = "com.yolen")
public class SystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
    }
}
