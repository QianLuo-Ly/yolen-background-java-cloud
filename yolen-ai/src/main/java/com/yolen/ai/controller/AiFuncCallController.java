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
 * AI Function Calling 演示控制器
 * <p>
 * 仅做参数校验和路由分发，业务逻辑下沉到 Service 层。
 */
@Tag(name = "AI Function Calling 演示")
@RestController
@RequestMapping("/ai/func-call")
@RequiredArgsConstructor
public class AiFuncCallController {

    private final IAiFuncCallService funcCallService;

    @Operation(summary = "Function Calling 演示（非流式）")
    @PostMapping("/demo")
    public Result<Map<String, Object>> demo(@RequestParam String message) {
        return funcCallService.demo(message);
    }
}
