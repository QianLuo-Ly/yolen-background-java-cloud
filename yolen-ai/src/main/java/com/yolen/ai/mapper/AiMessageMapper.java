package com.yolen.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.ai.entity.AiMessageEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/08
 * @Describe: AI 对话消息数据访问
 **/
@Mapper
public interface AiMessageMapper extends BaseMapper<AiMessageEntity> {

    /**
     * 按会话ID查询所有消息（按创建时间正序）
     */
    @Select("SELECT * FROM ai_message WHERE session_id = #{sessionId} ORDER BY id ASC")
    List<AiMessageEntity> selectListBySessionId(@Param("sessionId") String sessionId);

    /**
     * 删除某会话的所有消息
     */
    @Delete("DELETE FROM ai_message WHERE session_id = #{sessionId}")
    int deleteBySessionId(@Param("sessionId") String sessionId);

    /**
     * 更新某会话中指定角色的最后一条消息内容
     * 用于流式响应中增量保存 AI 回复
     */
    @Update("""
            UPDATE ai_message SET content = #{content}
            WHERE id = (
                SELECT id FROM ai_message
                WHERE session_id = #{sessionId} AND role = #{role}
                ORDER BY id DESC LIMIT 1
            )
            """)
    int updateLastBySessionAndRole(@Param("sessionId") String sessionId,
                                   @Param("role") String role,
                                   @Param("content") String content);
}
