package com.yolen.system;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 系统服务启动类
 **/
@EnableDubbo
@EnableDiscoveryClient
@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.yolen")
public class SystemApplication {

    /**
     * 系统服务启动入口
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
    }
}
