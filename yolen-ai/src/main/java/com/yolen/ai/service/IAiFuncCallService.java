package com.yolen.ai.service;

import com.yolen.common.response.Result;

import java.util.Map;

/**
 * AI Function Calling 服务接口
 * <p>
 * 处理 AI 模型 function calling 完整流程：
 * 工具注册 → 请求 AI → 工具执行 → 二次请求 → 返回结果
 */
public interface IAiFuncCallService {

    /**
     * Function Calling 演示
     *
     * @param message 用户消息
     * @return 包含回复内容、调用轮次、耗时的结果
     */
    Result<Map<String, Object>> demo(String message);
}
