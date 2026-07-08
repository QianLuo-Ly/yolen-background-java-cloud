package com.yolen.ai.service.impl;

import com.yolen.ai.model.ChatMessage;
import com.yolen.common.util.JsonUtil;
import com.yolen.framework.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 对话会话管理 — Redis 存储上下文，支持多轮对话
 */
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final RedisUtil redisUtil;

    /** 会话 Key 前缀 */
    private static final String SESSION_KEY_PREFIX = "ai:session:";

    /** 会话默认 TTL（秒） */
    private static final long DEFAULT_TTL = 86400;

    /**
     * 创建新会话
     *
     * @return 会话 ID
     */
    public String createSession() {
        String sessionId = UUID.randomUUID().toString().replace("-", "");
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", "你是一个有用的AI助手，请用中文回答用户的问题。"));
        saveSession(sessionId, messages);
        return sessionId;
    }

    /**
     * 获取会话消息列表
     *
     * @param sessionId 会话 ID
     * @return 消息列表，不存在时返回空列表
     */
    public List<ChatMessage> getMessages(String sessionId) {
        String json = redisUtil.get(SESSION_KEY_PREFIX + sessionId);
        if (json == null) {
            return new ArrayList<>();
        }
        return JsonUtil.fromJsonToList(json, ChatMessage.class);
    }

    /**
     * 添加消息到会话
     *
     * @param sessionId 会话 ID
     * @param role      角色（user / assistant / system）
     * @param content   消息内容
     */
    public void addMessage(String sessionId, String role, String content) {
        List<ChatMessage> messages = getMessages(sessionId);
        messages.add(new ChatMessage(role, content));
        saveSession(sessionId, messages);
    }

    /**
     * 删除会话
     *
     * @param sessionId 会话 ID
     */
    public void deleteSession(String sessionId) {
        redisUtil.delete(SESSION_KEY_PREFIX + sessionId);
    }

    /**
     * 保存会话到 Redis
     */
    private void saveSession(String sessionId, List<ChatMessage> messages) {
        redisUtil.set(SESSION_KEY_PREFIX + sessionId, JsonUtil.toJson(messages), DEFAULT_TTL, TimeUnit.SECONDS);
    }

}
