package com.yolen.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.ai.entity.AiSessionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话会话数据访问
 */
@Mapper
public interface AiSessionMapper extends BaseMapper<AiSessionEntity> {
}
