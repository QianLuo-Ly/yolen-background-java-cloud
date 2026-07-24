package com.yolen.ai.service;

import com.yolen.ai.dto.ChatRequestDTO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话服务接口 — 流式调用大模型 API
 */
public interface IAiChatService {

    /**
     * 发送消息并流式返回 AI 响应
     * @param request 聊天请求参数（含会话ID和消息内容）
     * @param emitter SSE 发射器（逐字推送）
     */
    void chat(ChatRequestDTO request, SseEmitter emitter);
}
