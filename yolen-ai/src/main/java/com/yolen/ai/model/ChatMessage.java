package com.yolen.ai.model;

import lombok.Data;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: 对话消息 POJO — 角色与内容
 */
@Data
public class ChatMessage {

    /** 角色：system / user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    public ChatMessage() {}

    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }
}
