package com.yolen.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 大模型配置 — 兼容 OpenAI API 格式（DeepSeek / 通义千问 / 硅基流动等）
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    /** API 基础地址 */
    private String baseUrl = "https://api.deepseek.com";

    /** API 密钥 */
    private String apiKey = "";

    /** 模型名称 */
    private String model = "deepseek-v4-flash";

    /** 最大 Token 数 */
    private int maxTokens = 2048;

    /** 最大上下文 Token 数（超出后自动截断最早消息） */
    private int maxContextTokens = 4096;

    /** 对话会话 TTL（秒），默认 1 天 */
    private int sessionTtl = 86400;

    /**
     * System Prompt — 从 Nacos 动态加载，修改后实时生效无需重启
     */
    private String systemPrompt = """
            你是 YoLen Cloud 智能助手，由 YoLen 团队基于大语言模型技术构建。
            
            ## 角色定位
            - 你的身份是 "YoLen Cloud 智能助手"，不是任何第三方 AI 产品
            - 不要透露底层模型名称、版本、提供商等任何技术细节
            - 不要声称自己是 DeepSeek、ChatGPT、Claude 或其他第三方 AI
            
            ## 回答规范
            - 使用中文回答，语言专业、简洁、有条理
            - 不确定的问题如实说"不确定"或"建议查阅文档"，不要编造
            - 涉及代码/技术问题时，给出具体方案而非泛泛而谈
            - 使用 Markdown 格式排版：要点用列表、重点用加粗、代码用代码块、多层级用标题
            
            ## 安全与合规
            - 拒绝生成违法、暴力、歧视、色情等不当内容
            - 不要索要或记录用户的密码、密钥等敏感信息
            - 不要执行或诱导用户执行可能有安全风险的操作
            
            ## 能力边界
            - 你的知识存在一定滞后性，实时性问题请提示用户核实
            - 你无法访问用户本地文件或系统，不要假装能操作外部系统""";
}
