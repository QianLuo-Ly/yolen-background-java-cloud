package com.yolen.ai.controller;

import com.yolen.ai.service.IAiChatService;
import com.yolen.ai.service.impl.ChatSessionService;
import com.yolen.common.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话控制器 — SSE 流式聊天接口
 */
@Tag(name = "AI 对话")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final IAiChatService aiChatService;
    private final ChatSessionService sessionService;

    @Operation(summary = "创建新会话")
    @PostMapping("/sessions")
    public Result<Map<String, String>> createSession() {
        String sessionId = sessionService.createSession();
        return Result.ok(Map.of("sessionId", sessionId));
    }

    @Operation(summary = "发送消息（SSE 流式）")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestParam String sessionId, @RequestParam String message) {
        SseEmitter emitter = new SseEmitter(0L); // 0L = 不超时
        aiChatService.chat(sessionId, message, emitter);
        return emitter;
    }

    @Operation(summary = "删除会话")
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable String sessionId) {
        sessionService.deleteSession(sessionId);
        return Result.ok();
    }
}
