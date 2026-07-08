package com.yolen.ai.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话服务接口 — 流式调用大模型 API
 */
public interface IAiChatService {

    /**
     * 发送消息并流式返回 AI 响应
     *
     * @param sessionId 对话会话 ID
     * @param message   用户消息
     * @param userId    当前用户 ID
     * @param emitter   SSE 发射器（逐字推送）
     */
    void chat(String sessionId, String message, String userId, SseEmitter emitter);
}
