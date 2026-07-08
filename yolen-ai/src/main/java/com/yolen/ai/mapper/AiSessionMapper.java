package com.yolen.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.ai.entity.AiSessionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * @Author: YoLen
 * @Date: 2026/07/08
 * @Describe: AI 对话会话数据访问
 **/
@Mapper
public interface AiSessionMapper extends BaseMapper<AiSessionEntity> {

    @Update("UPDATE ai_session SET title = #{title} WHERE session_id = #{sessionId}")
    int updateTitleBySessionId(@Param("sessionId") String sessionId, @Param("title") String title);

    @Update("UPDATE ai_session SET updated_at = CURRENT_TIMESTAMP WHERE session_id = #{sessionId}")
    int updateUpdatedAtBySessionId(@Param("sessionId") String sessionId);

    @Update("DELETE FROM ai_session WHERE session_id = #{sessionId}")
    int deleteBySessionId(@Param("sessionId") String sessionId);
}
