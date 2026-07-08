package com.yolen.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 大模型配置 — 兼容 OpenAI API 格式（DeepSeek / 通义千问 / 硅基流动等）
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    /** API 基础地址 */
    private String baseUrl = "https://api.deepseek.com";

    /** API 密钥 */
    private String apiKey = "";

    /** 模型名称 */
    private String model = "deepseek-chat";

    /** 最大 Token 数 */
    private int maxTokens = 2048;

    /** 对话会话 TTL（秒），默认 1 天 */
    private int sessionTtl = 86400;
}
