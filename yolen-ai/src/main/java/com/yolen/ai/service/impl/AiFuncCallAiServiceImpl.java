package com.yolen.ai.service.impl;

import com.yolen.ai.service.IAiFuncCallService;
import com.yolen.ai.tool.SystemTools;
import com.yolen.common.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * AI Function Calling 服务实现（Spring AI 版）
 *
 * <p>整个 function calling 的复杂编排全部由 Spring AI 在底层完成，
 * Service 层只需要一句话：{@code chatClient.prompt().user(msg).tools(...).call().content()}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiFuncCallAiServiceImpl implements IAiFuncCallService {

    /** Spring AI 聊天客户端，由 {@link com.yolen.ai.config.AiChatConfig} 提供 */
    private final ChatClient chatClient;

    /** @Tool 注解的工具组件，Spring AI 自动扫描并注册 */
    private final SystemTools systemTools;

    @Override
    public Result<Map<String, Object>> demo(String message) {
        long start = System.currentTimeMillis();
        log.info("Spring AI Function Calling 演示：message={}", message);

        try {
            // ─── 一句话完成 function calling 全部流程 ───
            // Spring AI 自动处理：工具注册 → 请求 AI → 解析 tool_calls → 执行工具 → 二次请求 → 返回结果
            String reply = chatClient.prompt()
                    .user(message)                      // 用户提问
                    .tools(systemTools)                 // 注入工具（@Tool 注解自动解析）
                    .call()                              // 非流式调用
                    .content();                          // 获取最终回复文本

            log.info("Spring AI 演示完成，耗时={}ms", System.currentTimeMillis() - start);

            Map<String, Object> data = new HashMap<>();
            data.put("reply", reply);
            data.put("rounds", -1);   // Spring AI 屏蔽了底层轮次细节，-1 表示由框架自动编排
            data.put("costMs", System.currentTimeMillis() - start);
            return Result.ok(data);

        } catch (Exception e) {
            log.error("Spring AI 演示异常：message={}", message, e);
            return Result.fail(500, "Spring AI 演示异常：" + e.getMessage());
        }
    }
}
