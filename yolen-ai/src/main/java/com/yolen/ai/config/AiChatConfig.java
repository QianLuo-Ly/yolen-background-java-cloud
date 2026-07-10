package com.yolen.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: Spring AI 聊天客户端配置（手动创建 ChatClient Bean）
 */
@Configuration
public class AiChatConfig {

    /**
     * 创建 Spring AI 聊天客户端 Bean
     * @param builder Spring AI 自动配置的 Builder
     * @return 构建完成的 ChatClient 实例
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
