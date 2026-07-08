package com.yolen.ai.service.impl;

import com.yolen.ai.config.AiProperties;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.vo.SessionVO;
import com.yolen.common.util.JsonUtil;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 对话会话管理 — Redis 存储上下文，绑定用户，支持多轮对话
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final RedisUtil redisUtil;
    private final AiProperties aiProperties;

    /** 会话消息 Key 前缀 */
    private static final String SESSION_KEY_PREFIX = "ai:session:";

    /** 会话元数据 Key 前缀 */
    private static final String META_KEY_PREFIX = "ai:session-meta:";

    /** 用户会话索引 Key 前缀 */
    private static final String USER_SESSIONS_PREFIX = "ai:user-sessions:";

    /** 会话默认 TTL（秒） */
    private static final long DEFAULT_TTL = 86400;

    /** 最大显示的会话数 */
    private static final long MAX_SESSIONS = 50;

    /**
     * 创建新会话
     *
     * @param userId 用户 ID
     * @return 会话 ID
     */
    public String createSession(String userId) {
        String sessionId = StringUtils.uuid();
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", aiProperties.getSystemPrompt()));
        saveSession(sessionId, messages);

        // 保存元数据
        long now = System.currentTimeMillis();
        Map<String, String> meta = new HashMap<>();
        meta.put("title", "新对话");
        meta.put("userId", userId);
        meta.put("createdAt", String.valueOf(now));
        meta.put("updatedAt", String.valueOf(now));
        redisUtil.hSetAll(META_KEY_PREFIX + sessionId, meta);
        redisUtil.expire(META_KEY_PREFIX + sessionId, DEFAULT_TTL, TimeUnit.SECONDS);

        // 添加到用户会话索引（ZSet 按时间排序）
        redisUtil.zAdd(USER_SESSIONS_PREFIX + userId, sessionId, now);
        redisUtil.expire(USER_SESSIONS_PREFIX + userId, DEFAULT_TTL, TimeUnit.SECONDS);

        return sessionId;
    }

    /**
     * 根据用户首条消息自动命名会话
     *
     * @param sessionId   会话 ID
     * @param userMessage 用户首条消息
     */
    public void autoTitle(String sessionId, String userMessage) {
        if (userMessage != null && !userMessage.isEmpty()) {
            String title = userMessage.length() > 30
                    ? userMessage.substring(0, 30) + "..."
                    : userMessage;
            redisUtil.hSet(META_KEY_PREFIX + sessionId, "title", title);
        }
    }

    /**
     * 更新会话时间戳（聊天时调用，排序用）
     *
     * @param sessionId 会话 ID
     * @param userId    用户 ID
     */
    public void touchSession(String sessionId, String userId) {
        long now = System.currentTimeMillis();
        redisUtil.hSet(META_KEY_PREFIX + sessionId, "updatedAt", String.valueOf(now));
        redisUtil.zAdd(USER_SESSIONS_PREFIX + userId, sessionId, now);
    }

    /**
     * 获取用户会话列表（按更新时间倒序）
     *
     * @param userId 用户 ID
     * @return 会话列表
     */
    public List<SessionVO> getUserSessions(String userId) {
        Set<String> sessionIds = redisUtil.zReverseRange(USER_SESSIONS_PREFIX + userId, 0, MAX_SESSIONS - 1);
        if (sessionIds == null || sessionIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<SessionVO> result = new ArrayList<>();
        for (String sid : sessionIds) {
            Map<Object, Object> meta = redisUtil.hGetAll(META_KEY_PREFIX + sid);
            if (meta != null && !meta.isEmpty()) {
                result.add(new SessionVO(
                        sid,
                        (String) meta.getOrDefault("title", "新对话"),
                        Long.parseLong((String) meta.getOrDefault("createdAt", "0")),
                        Long.parseLong((String) meta.getOrDefault("updatedAt", "0"))
                ));
            }
        }
        return result;
    }

    /**
     * 获取会话消息列表（含 system prompt，仅供 AI 调用）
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
     * 获取用户可见的消息记录（过滤 system prompt，供前端展示）
     *
     * @param sessionId 会话 ID
     * @return user 和 assistant 的消息列表
     */
    public List<ChatMessage> getVisibleMessages(String sessionId) {
        return getMessages(sessionId).stream()
                .filter(m -> !"system".equals(m.getRole()))
                .toList();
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
     * 删除会话（清理消息、元数据、用户索引）
     *
     * @param sessionId 会话 ID
     */
    public void deleteSession(String sessionId) {
        // 1. 获取 userId（用于清理索引）
        String userId = redisUtil.hGet(META_KEY_PREFIX + sessionId, "userId");

        // 2. 删除消息 & 元数据
        redisUtil.delete(SESSION_KEY_PREFIX + sessionId);
        redisUtil.delete(META_KEY_PREFIX + sessionId);

        // 3. 从用户索引中移除
        if (userId != null) {
            redisUtil.zRemove(USER_SESSIONS_PREFIX + userId, sessionId);
        }
    }

    /**
     * 保存会话到 Redis
     */
    private void saveSession(String sessionId, List<ChatMessage> messages) {
        redisUtil.set(SESSION_KEY_PREFIX + sessionId, JsonUtil.toJson(messages), DEFAULT_TTL, TimeUnit.SECONDS);
    }
}
