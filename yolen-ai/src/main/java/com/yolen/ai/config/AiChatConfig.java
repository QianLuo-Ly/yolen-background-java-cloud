package com.yolen.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 聊天客户端配置
 *
 * <p>Spring AI 1.0.x 自动配置只提供 {@link ChatClient.Builder} Bean，
 * 需要手动调用 {@code builder.build()} 创建 {@link ChatClient} Bean。
 */
@Configuration
public class AiChatConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
