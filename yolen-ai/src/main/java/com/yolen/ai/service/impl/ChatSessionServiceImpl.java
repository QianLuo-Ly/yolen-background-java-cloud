package com.yolen.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yolen.ai.config.AiProperties;
import com.yolen.ai.entity.AiMessageEntity;
import com.yolen.ai.entity.AiSessionEntity;
import com.yolen.ai.mapper.AiMessageMapper;
import com.yolen.ai.mapper.AiSessionMapper;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.service.IChatSessionService;
import com.yolen.ai.vo.SessionVO;
import com.yolen.common.util.IdGeneratorUtils;
import com.yolen.common.util.JsonUtils;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.framework.exception.ForbiddenException;
import com.yolen.framework.exception.UnauthorizedException;
import com.yolen.framework.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 对话会话管理实现（DB + Redis 双存储策略）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl extends ServiceImpl<AiSessionMapper, AiSessionEntity> implements IChatSessionService {

    /** Redis 工具类 */
    private final RedisUtils redisUtils;

    /** AI 模型配置 */
    private final AiProperties aiProperties;

    /** 消息 Mapper */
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
     * 创建新会话，写 DB + 缓存 Redis + 加入用户有序集合
     * @param userId 所属用户唯一标识
     * @return 新创建的会话唯一标识
     */
    @Override
    @Transactional
    public String createSession(String userId) {
        String sessionId = IdGeneratorUtils.generateUuid();
        LocalDateTime now = LocalDateTime.now();

        /* 持久化会话记录到 DB */
        AiSessionEntity session = new AiSessionEntity();
        session.setSessionId(sessionId);
        session.setUserId(userId);
        session.setTitle("新对话");
        session.setCreateTime(now);
        session.setUpdateTime(now);
        baseMapper.insert(session);

        /* 持久化 system prompt 消息到 DB */
        AiMessageEntity sysMsg = new AiMessageEntity();
        sysMsg.setSessionId(sessionId);
        sysMsg.setRole("system");
        sysMsg.setContent(aiProperties.getSystemPrompt());
        sysMsg.setCreateTime(now);
        aiMessageMapper.insert(sysMsg);

        /* 缓存消息列表到 Redis */
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", aiProperties.getSystemPrompt()));
        saveSessionToRedis(sessionId, messages);

        /* 缓存元数据并加入用户会话索引 */
        long nowTs = System.currentTimeMillis();
        saveMetaToRedis(sessionId, "新对话", userId, nowTs, nowTs);

        redisUtils.zAdd(USER_SESSIONS_PREFIX + userId, sessionId, nowTs);
        redisUtils.expire(USER_SESSIONS_PREFIX + userId, DEFAULT_TTL, TimeUnit.SECONDS);

        return sessionId;
    }

    /**
     * 首条消息自动生成会话标题，仅在标题为默认值时生效，超30字截断
     * @param sessionId   目标会话唯一标识
     * @param userMessage 用户发送的消息内容
     */
    @Override
    public void autoTitle(String sessionId, String userMessage) {
        if (userMessage == null || userMessage.isEmpty()) {
            return;
        }
        /* 标题已被手动修改过，不再自动覆盖 */
        String currentTitle = redisUtils.hGet(META_KEY_PREFIX + sessionId, "title");
        if (currentTitle != null && !"新对话".equals(currentTitle)) {
            return;
        }
        String title = userMessage.length() > 30
                ? userMessage.substring(0, 30) + "..."
                : userMessage;

        /* 同步更新 DB 与 Redis 中的标题 */
        lambdaUpdate().eq(AiSessionEntity::getSessionId, sessionId)
                .set(AiSessionEntity::getTitle, title).update();
        redisUtils.hSet(META_KEY_PREFIX + sessionId, "title", title);
    }

    /**
     * 手动更新会话标题，同步写 DB 与 Redis，空值忽略
     * @param sessionId 目标会话唯一标识
     * @param title     新标题
     */
    @Override
    public void updateTitle(String sessionId, String title) {
        if (title == null || title.isEmpty()) {
            return;
        }
        lambdaUpdate().eq(AiSessionEntity::getSessionId, sessionId)
                .set(AiSessionEntity::getTitle, title).update();
        redisUtils.hSet(META_KEY_PREFIX + sessionId, "title", title);
    }

    /**
     * 更新会话最后活跃时间，同步写 DB 与 Redis
     * @param sessionId 目标会话唯一标识
     * @param userId    所属用户唯一标识，用于更新 ZSet 中的 score
     */
    @Override
    public void touchSession(String sessionId, String userId) {
        long nowTs = System.currentTimeMillis();
        lambdaUpdate().eq(AiSessionEntity::getSessionId, sessionId)
                .set(AiSessionEntity::getUpdateTime, LocalDateTime.now()).update();
        redisUtils.hSet(META_KEY_PREFIX + sessionId, "updatedAt", String.valueOf(nowTs));
        redisUtils.zAdd(USER_SESSIONS_PREFIX + userId, sessionId, nowTs);
    }

    /**
     * 获取用户最近会话列表，按更新时间倒序，优先读 Redis 兜底查 DB
     * @param userId 用户唯一标识
     * @return 会话视图列表，无数据时返回空列表
     */
    @Override
    public List<SessionVO> getUserSessions(String userId) {
        /* 优先从 Redis ZSet 读取最近会话 ID 列表 */
        Set<String> sessionIds = redisUtils.zReverseRange(USER_SESSIONS_PREFIX + userId, 0, MAX_SESSIONS - 1);
        if (sessionIds != null && !sessionIds.isEmpty()) {
            List<SessionVO> result = new ArrayList<>();
            for (String sid : sessionIds) {
                Map<Object, Object> meta = redisUtils.hGetAll(META_KEY_PREFIX + sid);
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

        /* 缓存未命中，回退到 DB 查询 */
        List<AiSessionEntity> dbSessions = baseMapper.selectPage(
                        new Page<>(1, MAX_SESSIONS, false),
                        Wrappers.<AiSessionEntity>lambdaQuery()
                                .eq(AiSessionEntity::getUserId, userId)
                                .orderByDesc(AiSessionEntity::getUpdateTime))
                .getRecords();
        if (dbSessions == null || dbSessions.isEmpty()) {
            return Collections.emptyList();
        }

        /* 回填缓存，避免后续请求再次穿透到 DB */
        rebuildUserSessionCache(userId, dbSessions);

        return dbSessions.stream()
                .map(s -> new SessionVO(
                        s.getSessionId(),
                        s.getTitle(),
                        toEpochMillis(s.getCreateTime()),
                        toEpochMillis(s.getUpdateTime())))
                .toList();
    }

    /**
     * 获取指定会话的完整消息列表（含 system prompt），优先读 Redis 兜底查 DB
     * @param sessionId 会话唯一标识
     * @return 消息列表，无数据时返回空列表
     */
    @Override
    public List<ChatMessage> getMessages(String sessionId) {
        /* 优先命中 Redis 缓存 */
        String json = redisUtils.get(SESSION_KEY_PREFIX + sessionId);
        if (json != null) {
            return JsonUtils.fromJsonToList(json, ChatMessage.class);
        }

        /* 缓存未命中，从 DB 加载并回写缓存 */
        List<AiMessageEntity> dbMessages = aiMessageMapper.selectList(Wrappers.<AiMessageEntity>lambdaQuery()
                .eq(AiMessageEntity::getSessionId, sessionId).orderByAsc(AiMessageEntity::getId));
        if (dbMessages == null || dbMessages.isEmpty()) {
            return new ArrayList<>();
        }

        List<ChatMessage> messages = dbMessages.stream().map(m ->
                new ChatMessage(m.getRole(), m.getContent())).toList();

        saveSessionToRedis(sessionId, messages);
        return messages;
    }

    /**
     * 获取会话中用户可见的消息列表，过滤 system 角色
     * @param sessionId 会话唯一标识
     * @return 过滤后的消息列表
     */
    @Override
    public List<ChatMessage> getVisibleMessages(String sessionId) {
        return getMessages(sessionId).stream()
                .filter(m -> !"system".equals(m.getRole()))
                .toList();
    }

    /**
     * 校验当前登录用户是否为会话归属者，防止越权访问/篡改他人会话
     * 从 SecurityContext 取 JWT 中的用户 ID（不信任网关透传头，防止绕过网关直连时伪造）
     * @param sessionId 会话唯一标识
     */
    @Override
    public void checkSessionOwner(String sessionId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof String userId)) {
            throw new UnauthorizedException("未登录或登录已失效");
        }
        AiSessionEntity session = lambdaQuery()
                .eq(AiSessionEntity::getSessionId, sessionId)
                .one();
        if (session == null) {
            throw new BadRequestException("会话不存在");
        }
        if (!userId.equals(session.getUserId())) {
            throw new ForbiddenException("无权访问该会话");
        }
    }

    /**
     * 向指定会话追加一条消息，同步写 DB 并更新 Redis
     * @param sessionId 会话唯一标识
     * @param role      消息角色（user/assistant）
     * @param content   消息内容
     */
    @Override
    @Transactional
    public void addMessage(String sessionId, String role, String content) {
        /* 持久化新消息到 DB */
        AiMessageEntity msg = new AiMessageEntity();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setCreateTime(LocalDateTime.now());
        aiMessageMapper.insert(msg);

        /* 更新 Redis 缓存中的消息列表 */
        List<ChatMessage> messages = getMessages(sessionId);
        messages.add(new ChatMessage(role, content));
        saveSessionToRedis(sessionId, messages);
    }

    /**
     * 更新会话中最后一条指定角色的消息，用于流式结束后替换完整回复
     * @param sessionId 会话唯一标识
     * @param role      需更新的消息角色
     * @param content   更新后的完整内容
     */
    @Override
    public void updateLastMessage(String sessionId, String role, String content) {
        /* 查找 DB 中该角色的最后一条消息并更新内容 */
        AiMessageEntity lastMsg = aiMessageMapper.selectOne(
                Wrappers.<AiMessageEntity>lambdaQuery()
                        .eq(AiMessageEntity::getSessionId, sessionId)
                        .eq(AiMessageEntity::getRole, role)
                        .orderByDesc(AiMessageEntity::getId));
        if (lastMsg != null) {
            lastMsg.setContent(content);
            aiMessageMapper.updateById(lastMsg);
        }

        /* 同步更新 Redis 缓存中对应消息的内容 */
        String json = redisUtils.get(SESSION_KEY_PREFIX + sessionId);
        if (json != null) {
            List<ChatMessage> messages = JsonUtils.fromJsonToList(json, ChatMessage.class);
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
     * 删除指定会话及关联数据（DB + Redis + ZSet）
     * @param sessionId 待删除的会话唯一标识
     */
    @Override
    @Transactional
    public void deleteSession(String sessionId) {
        /* 删除 Redis 元数据前先取出 userId，避免随后被清除而丢失关联信息 */
        String userId = redisUtils.hGet(META_KEY_PREFIX + sessionId, "userId");

        /* 清除数据库中该会话的所有消息记录与会话记录 */
        aiMessageMapper.delete(Wrappers.<AiMessageEntity>lambdaQuery()
                .eq(AiMessageEntity::getSessionId, sessionId));
        remove(Wrappers.<AiSessionEntity>lambdaQuery()
                .eq(AiSessionEntity::getSessionId, sessionId));

        /* 清除 Redis 中该会话的缓存数据 */
        redisUtils.delete(SESSION_KEY_PREFIX + sessionId);
        redisUtils.delete(META_KEY_PREFIX + sessionId);
        if (userId != null) {
            redisUtils.zRemove(USER_SESSIONS_PREFIX + userId, sessionId);
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 保存会话消息列表到 Redis，覆盖写并设置 TTL
     * @param sessionId 会话ID
     * @param messages  消息列表
     */
    private void saveSessionToRedis(String sessionId, List<ChatMessage> messages) {
        redisUtils.set(SESSION_KEY_PREFIX + sessionId, JsonUtils.toJson(messages),
                DEFAULT_TTL, TimeUnit.SECONDS);
    }

    /**
     * 保存会话元数据到 Redis Hash（标题/用户/时间戳 + TTL）
     * @param sessionId 会话ID
     * @param title     会话标题
     * @param userId    用户ID
     * @param createdAt 创建时间戳
     * @param updatedAt 更新时间戳
     */
    private void saveMetaToRedis(String sessionId, String title, String userId,
                                  long createdAt, long updatedAt) {
        Map<String, String> meta = new HashMap<>();
        meta.put("title", title);
        meta.put("userId", userId);
        meta.put("createdAt", String.valueOf(createdAt));
        meta.put("updatedAt", String.valueOf(updatedAt));
        redisUtils.hSetAll(META_KEY_PREFIX + sessionId, meta);
        redisUtils.expire(META_KEY_PREFIX + sessionId, DEFAULT_TTL, TimeUnit.SECONDS);
    }

    /**
     * 从 DB 重建用户会话缓存（ZSet + Meta Hash），用于缓存兜底
     * @param userId   用户ID
     * @param sessions 会话列表
     */
    private void rebuildUserSessionCache(String userId, List<AiSessionEntity> sessions) {
        String zsetKey = USER_SESSIONS_PREFIX + userId;
        for (AiSessionEntity s : sessions) {
            String sid = s.getSessionId();
            long updatedTs = toEpochMillis(s.getUpdateTime());
            redisUtils.zAdd(zsetKey, sid, updatedTs);
            saveMetaToRedis(sid, s.getTitle(), s.getUserId(),
                    toEpochMillis(s.getCreateTime()), updatedTs);
        }
        redisUtils.expire(zsetKey, DEFAULT_TTL, TimeUnit.SECONDS);
    }

    /**
     * LocalDateTime 转毫秒时间戳
     * @param dt 日期时间对象
     * @return 毫秒时间戳
     */
    private static long toEpochMillis(LocalDateTime dt) {
        return dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}
