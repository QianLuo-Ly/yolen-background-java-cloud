package com.yolen.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 会话列表 VO
 */
@Data
@AllArgsConstructor
public class SessionVO {

    /** 会话 ID */
    private String sessionId;

    /** 会话标题 */
    private String title;

    /** 创建时间（时间戳） */
    private long createdAt;

    /** 最后更新时间（时间戳） */
    private long updatedAt;
}
