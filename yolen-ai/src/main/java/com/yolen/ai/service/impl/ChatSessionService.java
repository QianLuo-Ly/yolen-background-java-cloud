package com.yolen.ai.service.impl;

import com.yolen.ai.config.AiProperties;
import com.yolen.ai.entity.AiMessageEntity;
import com.yolen.ai.entity.AiSessionEntity;
import com.yolen.ai.mapper.AiMessageMapper;
import com.yolen.ai.mapper.AiSessionMapper;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.vo.SessionVO;
import com.yolen.common.util.JsonUtil;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 对话会话管理 — 双存储策略：
 * - DB（PostgreSQL）做持久化，重启不丢
 * - Redis 做热缓存 + 用户会话索引（ZSet）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final RedisUtil redisUtil;
    private final AiProperties aiProperties;
    private final AiSessionMapper aiSessionMapper;
    private final AiMessageMapper aiMessageMapper;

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
     * 创建新会话（DB + Redis）
     *
     * @param userId 用户 ID
     * @return 会话 ID
     */
    @Transactional
    public String createSession(String userId) {
        String sessionId = StringUtils.uuid();
        LocalDateTime now = LocalDateTime.now();

        // 1. DB：插入会话记录
        AiSessionEntity session = new AiSessionEntity();
        session.setSessionId(sessionId);
        session.setUserId(userId);
        session.setTitle("新对话");
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        aiSessionMapper.insert(session);

        // 2. DB：插入 system prompt 消息
        AiMessageEntity sysMsg = new AiMessageEntity();
        sysMsg.setSessionId(sessionId);
        sysMsg.setRole("system");
        sysMsg.setContent(aiProperties.getSystemPrompt());
        sysMsg.setCreatedAt(now);
        aiMessageMapper.insert(sysMsg);

        // 3. Redis：缓存消息列表（含 system prompt）
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", aiProperties.getSystemPrompt()));
        saveSessionToRedis(sessionId, messages);

        // 4. Redis：缓存会话元数据
        long nowTs = System.currentTimeMillis();
        Map<String, String> meta = new HashMap<>();
        meta.put("title", "新对话");
        meta.put("userId", userId);
        meta.put("createdAt", String.valueOf(nowTs));
        meta.put("updatedAt", String.valueOf(nowTs));
        redisUtil.hSetAll(META_KEY_PREFIX + sessionId, meta);
        redisUtil.expire(META_KEY_PREFIX + sessionId, DEFAULT_TTL, TimeUnit.SECONDS);

        // 5. Redis：用户会话索引（ZSet 按时间排序）
        redisUtil.zAdd(USER_SESSIONS_PREFIX + userId, sessionId, nowTs);
        redisUtil.expire(USER_SESSIONS_PREFIX + userId, DEFAULT_TTL, TimeUnit.SECONDS);

        return sessionId;
    }

    /**
     * 根据用户首条消息自动命名会话（DB + Redis）
     */
    public void autoTitle(String sessionId, String userMessage) {
        if (userMessage == null || userMessage.isEmpty()) {
            return;
        }
        String title = userMessage.length() > 30
                ? userMessage.substring(0, 30) + "..."
                : userMessage;

        // DB：更新标题
        aiSessionMapper.updateTitleBySessionId(sessionId, title);

        // Redis：更新元数据
        redisUtil.hSet(META_KEY_PREFIX + sessionId, "title", title);
    }

    /**
     * 更新会话时间戳（聊天时调用，排序用）
     */
    public void touchSession(String sessionId, String userId) {
        long nowTs = System.currentTimeMillis();

        // DB：更新 updated_at
        aiSessionMapper.updateUpdatedAtBySessionId(sessionId);

        // Redis：更新元数据 + 时间戳
        redisUtil.hSet(META_KEY_PREFIX + sessionId, "updatedAt", String.valueOf(nowTs));
        redisUtil.zAdd(USER_SESSIONS_PREFIX + userId, sessionId, nowTs);
    }

    /**
     * 获取用户会话列表（按更新时间倒序）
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
     * Redis 优先，缓存未命中则从 DB 回源
     */
    public List<ChatMessage> getMessages(String sessionId) {
        // 1. Redis 缓存读取
        String json = redisUtil.get(SESSION_KEY_PREFIX + sessionId);
        if (json != null) {
            return JsonUtil.fromJsonToList(json, ChatMessage.class);
        }

        // 2. 缓存未命中：从 DB 回源
        List<AiMessageEntity> dbMessages = aiMessageMapper.selectListBySessionId(sessionId);
        if (dbMessages == null || dbMessages.isEmpty()) {
            return new ArrayList<>();
        }

        // 3. 构建消息列表
        List<ChatMessage> messages = dbMessages.stream()
                .map(m -> new ChatMessage(m.getRole(), m.getContent()))
                .toList();

        // 4. 写回 Redis 缓存
        saveSessionToRedis(sessionId, messages);

        return messages;
    }

    /**
     * 获取用户可见的消息记录（过滤 system prompt，供前端展示）
     */
    public List<ChatMessage> getVisibleMessages(String sessionId) {
        return getMessages(sessionId).stream()
                .filter(m -> !"system".equals(m.getRole()))
                .toList();
    }

    /**
     * 添加消息到会话（DB + Redis）
     *
     * @param sessionId 会话 ID
     * @param role      角色（user / assistant / system）
     * @param content   消息内容
     */
    @Transactional
    public void addMessage(String sessionId, String role, String content) {
        // 1. DB：插入消息
        AiMessageEntity msg = new AiMessageEntity();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setCreatedAt(LocalDateTime.now());
        aiMessageMapper.insert(msg);

        // 2. Redis：追加到缓存列表
        List<ChatMessage> messages = getMessages(sessionId);
        messages.add(new ChatMessage(role, content));
        saveSessionToRedis(sessionId, messages);
    }

    /**
     * 更新指定角色最后一条消息的内容（用于流式增量保存）
     * 写入 DB + Redis
     */
    public void updateLastMessage(String sessionId, String role, String content) {
        // 1. DB：更新最后一条消息内容
        aiMessageMapper.updateLastBySessionAndRole(sessionId, role, content);

        // 2. Redis：更新缓存中的最后一条消息
        String json = redisUtil.get(SESSION_KEY_PREFIX + sessionId);
        if (json != null) {
            List<ChatMessage> messages = JsonUtil.fromJsonToList(json, ChatMessage.class);
            for (int i = messages.size() - 1; i >= 0; i--) {
                if (role.equals(messages.get(i).getRole())) {
                    messages.get(i).setContent(content);
                    break;
                }
            }
            saveSessionToRedis(sessionId, messages);
        }
    }

    /**
     * 删除会话（DB + Redis）
     */
    @Transactional
    public void deleteSession(String sessionId) {
        // 1. 获取 userId（用于清理索引）
        String userId = redisUtil.hGet(META_KEY_PREFIX + sessionId, "userId");

        // 2. DB：删除消息与会话
        aiMessageMapper.deleteBySessionId(sessionId);
        aiSessionMapper.deleteBySessionId(sessionId);

        // 3. Redis：清理消息、元数据、索引
        redisUtil.delete(SESSION_KEY_PREFIX + sessionId);
        redisUtil.delete(META_KEY_PREFIX + sessionId);
        if (userId != null) {
            redisUtil.zRemove(USER_SESSIONS_PREFIX + userId, sessionId);
        }
    }

    // ==================== Redis 缓存辅助方法 ====================

    /**
     * 保存消息列表到 Redis，带 TTL
     */
    private void saveSessionToRedis(String sessionId, List<ChatMessage> messages) {
        redisUtil.set(SESSION_KEY_PREFIX + sessionId, JsonUtil.toJson(messages),
                DEFAULT_TTL, TimeUnit.SECONDS);
    }
}
