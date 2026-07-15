package com.yolen.ai.controller;

import com.yolen.ai.service.IAiFuncCallService;
import com.yolen.common.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI Function Calling 演示控制器
 */
@Tag(name = "ai-AI Function Calling 演示")
@RestController
@RequestMapping("/ai/func-call")
@RequiredArgsConstructor
public class AiFuncCallController {

    /** AI Function Calling 服务 */
    private final IAiFuncCallService funcCallService;

    /**
     * Function Calling 演示
     * @param message 用户消息
     * @return 工具调用结果
     */
    @Operation(summary = "Function Calling 演示（非流式）")
    @PostMapping("/demo")
    public Result<Map<String, Object>> demo(@RequestParam String message) {
        return funcCallService.demo(message);
    }
}
