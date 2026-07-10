package com.yolen.ai.service;

import com.yolen.common.response.Result;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI Function Calling 服务接口
 */
public interface IAiFuncCallService {

    /**
     * Function Calling 演示
     * @param message 用户消息
     * @return 包含回复内容、调用轮次、耗时的结果
     */
    Result<Map<String, Object>> demo(String message);
}
