package com.yolen.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 聊天请求参数
 * @Author: YoLen
 * @Date: 2026-07-24 16:10
 */
@Data
@Schema(description = "聊天请求参数")
public class ChatRequestDTO {

    /** 会话 ID */
    @Schema(description = "会话 ID", example = "a1b2c3d4")
    private String sessionId;

    /** 用户消息内容 */
    @Schema(description = "用户消息内容", example = "你好，今天天气怎么样？")
    private String message;
}
