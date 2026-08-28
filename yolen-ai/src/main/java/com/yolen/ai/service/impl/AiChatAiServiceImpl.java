package com.yolen.ai.service.impl;

import com.yolen.ai.config.AiProperties;
import com.yolen.ai.dto.ChatRequestDTO;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.service.IAiChatService;
import com.yolen.ai.service.IChatSessionService;
import com.yolen.framework.util.RequestUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话服务实现（Spring AI 流式版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatAiServiceImpl implements IAiChatService {

    /** Spring AI 聊天客户端，由 {@link com.yolen.ai.config.AiChatConfig} 提供 */
    private final ChatClient chatClient;

    /** 对话会话服务（会话 CRUD + 消息持久化） */
    private final IChatSessionService sessionService;

    /** AI 模型配置（systemPrompt / maxContextTokens 等，支持 Nacos 动态刷新） */
    private final AiProperties aiProperties;

    /**
     * 流式对话入口，完整编排会话管理、上下文截断、流式调用、增量保存、审计日志
     * @param request 聊天请求参数（含会话ID和消息内容）
     * @param emitter SSE 发射器（逐字推送）
     */
    @Override
    public void chat(ChatRequestDTO request, SseEmitter emitter) {
        String sessionId = request.getSessionId();
        String message = request.getMessage();
        String userId = RequestUtils.getCurrentUserId();
        long startTime = System.currentTimeMillis();

        try {
            // ───────── ⓪ 会话归属校验 ─────────
            // 防止越权向他人会话注入消息 / 读取他人上下文（未通过校验直接抛异常）
            sessionService.checkSessionOwner(sessionId);

            // ───────── ① 会话管理 ─────────
            // 首条消息自动从消息内容截取前30字作为标题
            sessionService.autoTitle(sessionId, message);
            // 更新最后活跃时间（Redis ZSet 排序用）
            sessionService.touchSession(sessionId, userId);
            // 保存用户消息到 DB + Redis
            sessionService.addMessage(sessionId, "user", message);

            // ② 获取完整对话上下文（含 system prompt + 历史消息）
            List<ChatMessage> history = sessionService.getMessages(sessionId);

            // ③ 上下文截断：超出 maxContextTokens 时移除最早的非 system 消息
            history = trimContext(history, aiProperties.getMaxContextTokens());

            // ④ 提前插入空 AI 回复占位（流式增量保存起点，抗闪断）
            sessionService.addMessage(sessionId, "assistant", "");

            // ⑤ 将项目自定义 ChatMessage 转为 Spring AI Message
            List<Message> springMessages = convertToSpringMessages(history);

            // ⑥ 流式调用 AI 模型 — 一句话完成 请求发送 + SSE 解析 + 逐块回调
            StringBuilder assistantContent = new StringBuilder();
            AtomicInteger chunkCount = new AtomicInteger(0);

            chatClient.prompt()
                    .messages(springMessages)
                    .stream()
                    .content()
                    .doOnNext(chunk -> {
                        // 逐块接收 AI 回复增量，推送到前端 SSE
                        assistantContent.append(chunk);
                        sendSseEvent(emitter, chunk, sessionId);

                        // 每 20 个 chunk 增量保存一次（抗闪断：即使连接断开也不丢失进度）
                        if (chunkCount.incrementAndGet() % 20 == 0) {
                            sessionService.updateLastMessage(
                                    sessionId, "assistant", assistantContent.toString());
                        }
                    })
                    .doOnComplete(() -> {
                        // 最终保存完整 AI 回复到 DB + Redis
                        sessionService.updateLastMessage(
                                sessionId, "assistant", assistantContent.toString());
                        emitter.complete();

                        // 请求日志审计（结构化 JSON，可被 ELK 采集）
                        long costMs = System.currentTimeMillis() - startTime;
                        log.info("AI_AUDIT userId={} sessionId={} durationMs={} charLen={}",
                                userId, sessionId, costMs, assistantContent.length());

                        // 异步生成 AI 智能标题（非阻塞，不影响 SSE 响应）
                        CompletableFuture.runAsync(
                                () -> generateTitle(sessionId, message));
                    })
                    .doOnError(error -> {
                        log.error("AI 流式异常，sessionId={}", sessionId, error);
                        sendErrorEvent(emitter, "AI 流式异常: " + error.getMessage());
                    })
                    .subscribe();
        } catch (Exception e) {
            // 捕获同步阶段的异常（如参数错误、非法 sessionId 等）
            log.error("AI 对话初始化异常，sessionId={}", sessionId, e);
            sendErrorEvent(emitter, "系统异常: " + e.getMessage());
        }
    }

    // ==================== 上下文管理 ====================

    /**
     * 上下文截断，超出 maxTokens 时从最早的非 system 消息开始逐条移除
     * @param messages  消息列表
     * @param maxTokens 最大上下文 Token 数
     * @return 截断后的消息列表
     */
    private List<ChatMessage> trimContext(List<ChatMessage> messages, int maxTokens) {
        if (messages == null || messages.isEmpty()) {
            return messages;
        }
        int total = 0;
        for (ChatMessage m : messages) {
            total += estimateTokens(m.getContent());
        }
        if (total <= maxTokens) {
            return messages;
        }
        // 保留 system prompt（索引 0）+ 最新消息，从最早的非 system 消息开始删
        List<ChatMessage> result = new ArrayList<>(messages);
        while (result.size() > 1) {
            result.remove(1);
            total = 0;
            for (ChatMessage m : result) {
                total += estimateTokens(m.getContent());
            }
            if (total <= maxTokens) {
                break;
            }
        }
        log.warn("上下文超长已截断，原{}条→{}条", messages.size(), result.size());
        return result;
    }

    /**
     * 粗略估计文本 Token 数（中文≈2字/Token，英文≈4字/Token，取保守值 2）
     * @param text 待估算文本
     * @return 预估 Token 数
     */
    private int estimateTokens(String text) {
        return text == null || text.isEmpty() ? 0 : text.length() / 2;
    }

    // ==================== 消息格式转换 ====================

    /**
     * 将项目自定义 ChatMessage 列表转换为 Spring AI Message 列表
     * @param chatMessages 项目自定义消息列表
     * @return Spring AI 消息列表
     */
    private List<Message> convertToSpringMessages(List<ChatMessage> chatMessages) {
        List<Message> messages = new ArrayList<>();
        for (ChatMessage msg : chatMessages) {
            switch (msg.getRole()) {
                case "system" -> messages.add(new SystemMessage(msg.getContent()));
                case "user" -> messages.add(new UserMessage(msg.getContent()));
                case "assistant" -> messages.add(new AssistantMessage(msg.getContent()));
                default -> log.warn("未知消息角色: {}", msg.getRole());
            }
        }
        return messages;
    }

    // ==================== SSE 推送 ====================

    /**
     * 流式错误处理，推送 named error 事件后 completeWithError
     * @param emitter  SSE 发射器
     * @param errorMsg 错误描述
     */
    private void sendErrorEvent(SseEmitter emitter, String errorMsg) {
        try {
            emitter.send(SseEmitter.event().name("error").data(errorMsg));
        } catch (IOException ignored) {
            log.warn("SSE 推送错误事件失败，errorMsg={}", errorMsg);
        }
        emitter.completeWithError(new IOException(errorMsg));
    }

    /**
     * SSE 事件推送，将数据块发送到前端
     * @param emitter SSE 发射器
     * @param data    数据内容
     * @param id      SSE 事件 ID（可为 null）
     */
    private void sendSseEvent(SseEmitter emitter, String data, String id) {
        try {
            SseEmitter.SseEventBuilder builder = SseEmitter.event();
            builder.data(data);
            if (id != null) {
                builder.id(id);
            }
            emitter.send(builder);
        } catch (IOException e) {
            log.warn("SSE 推送失败，id={}", id, e);
        }
    }

    // ==================== 标题生成 ====================

    /**
     * AI 智能标题生成，根据用户首条消息异步生成简洁标题（非阻塞）
     * @param sessionId   对话会话 ID
     * @param userMessage 用户首条消息
     */
    private void generateTitle(String sessionId, String userMessage) {
        try {
            String prompt = "为以下对话生成一个简洁的标题（不超过20个字），直接返回标题，不要多余内容。\n用户消息：" + userMessage;
            String title = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            if (title != null && !title.trim().isEmpty()) {
                sessionService.updateTitle(sessionId, title.trim());
                log.info("AI 标题生成成功，sessionId={}，title={}", sessionId, title.trim());
            }
        } catch (Exception e) {
            log.warn("AI 标题生成异常，sessionId={}", sessionId, e);
        }
    }
}
