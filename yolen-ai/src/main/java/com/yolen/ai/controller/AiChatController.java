package com.yolen.ai.controller;

import com.yolen.ai.dto.ChatRequestDTO;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.service.IAiChatService;
import com.yolen.ai.service.IChatSessionService;
import com.yolen.ai.vo.SessionVO;
import com.yolen.common.response.Result;
import com.yolen.framework.util.RequestUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话控制器 — SSE 流式聊天接口
 */
@Tag(name = "ai-AI 对话")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    /** AI 聊天服务 */
    private final IAiChatService aiChatService;

    /** 会话管理服务 */
    private final IChatSessionService sessionService;

    /**
     * 创建新会话
     * @return 会话 ID
     */
    @Operation(summary = "创建新会话")
    @PostMapping("/sessions")
    public Result<Map<String, String>> createSession() {
        String userId = RequestUtils.getCurrentUserId();
        String sessionId = sessionService.createSession(userId);
        return Result.ok(Map.of("sessionId", sessionId));
    }

    /**
     * 获取当前用户的会话列表
     * @return 会话列表
     */
    @Operation(summary = "获取会话列表")
    @GetMapping("/sessions")
    public Result<List<SessionVO>> listSessions() {
        String userId = RequestUtils.getCurrentUserId();
        return Result.ok(sessionService.getUserSessions(userId));
    }

    /**
     * 获取会话消息记录
     * @param sessionId 会话 ID
     * @return 消息列表
     */
    @Operation(summary = "获取会话消息记录")
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ChatMessage>> getMessages(@PathVariable String sessionId) {
        // 校验会话归属，防止越权读取他人会话
        sessionService.checkSessionOwner(sessionId);
        return Result.ok(sessionService.getVisibleMessages(sessionId));
    }

    /**
     * 发送消息（SSE 流式响应）
     * @param request 聊天请求参数
     * @return SSE 事件流
     */
    @Operation(summary = "发送消息（SSE 流式）")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestBody ChatRequestDTO request) {
        SseEmitter emitter = new SseEmitter(0L);
        aiChatService.chat(request, emitter);
        return emitter;
    }

    /**
     * 删除会话
     * @param sessionId 会话 ID
     * @return 操作结果
     */
    @Operation(summary = "删除会话")
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable String sessionId) {
        // 校验会话归属，防止越权删除他人会话
        sessionService.checkSessionOwner(sessionId);
        sessionService.deleteSession(sessionId);
        return Result.ok();
    }
}
