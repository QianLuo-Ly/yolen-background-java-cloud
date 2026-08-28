package com.yolen.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.ai.entity.AiSessionEntity;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.vo.SessionVO;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 对话会话服务接口 — 管理会话生命周期与消息持久化
 */
public interface IChatSessionService extends IService<AiSessionEntity> {

    /**
     * 创建新会话
     * @param userId 用户ID
     * @return 新建会话的唯一标识
     */
    String createSession(String userId);

    /**
     * 首条消息快速标题，若已非默认标题则跳过
     * @param sessionId   会话ID
     * @param userMessage 用户消息原文，截取前30字作为标题
     */
    void autoTitle(String sessionId, String userMessage);

    /**
     * AI 智能标题更新，覆盖快速标题
     * @param sessionId 会话ID
     * @param title     AI 生成的标题（不超过20字）
     */
    void updateTitle(String sessionId, String title);

    /**
     * 更新会话最后活跃时间戳
     * @param sessionId 会话ID
     * @param userId    用户ID（用于更新 ZSet 排序）
     */
    void touchSession(String sessionId, String userId);

    /**
     * 获取用户会话列表，按最后更新时间倒序，优先读 Redis 兜底查 DB
     * @param userId 用户ID
     * @return 会话视图列表
     */
    List<SessionVO> getUserSessions(String userId);

    /**
     * 获取完整消息列表（含 system prompt），优先读 Redis 兜底查 DB
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<ChatMessage> getMessages(String sessionId);

    /**
     * 获取用户可见消息列表，过滤 system prompt
     * @param sessionId 会话ID
     * @return 用户可见消息列表
     */
    List<ChatMessage> getVisibleMessages(String sessionId);

    /**
     * 校验当前登录用户是否为会话归属者，不是则抛出异常（防越权访问他人会话）
     * @param sessionId 会话ID
     */
    void checkSessionOwner(String sessionId);

    /**
     * 添加一条消息到会话，同步写 DB 与 Redis
     * @param sessionId 会话ID
     * @param role      角色（system/user/assistant）
     * @param content   消息内容
     */
    void addMessage(String sessionId, String role, String content);

    /**
     * 更新会话中指定角色的最后一条消息，用于流式增量保存
     * @param sessionId 会话ID
     * @param role      角色（assistant）
     * @param content   更新后的消息内容
     */
    void updateLastMessage(String sessionId, String role, String content);

    /**
     * 删除会话及所有消息
     * @param sessionId 会话ID
     */
    void deleteSession(String sessionId);
}
