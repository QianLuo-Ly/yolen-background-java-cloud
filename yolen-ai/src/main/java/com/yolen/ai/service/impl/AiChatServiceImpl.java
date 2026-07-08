package com.yolen.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yolen.ai.config.AiProperties;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.service.IAiChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话服务实现 — OkHttp 流式调用 OpenAI 兼容 API，SSE 逐字推送
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements IAiChatService {

    private final AiProperties aiProperties;
    private final ChatSessionService sessionService;

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    @Override
    public void chat(String sessionId, String message, String userId, SseEmitter emitter) {
        // 首条消息自动命名
        sessionService.autoTitle(sessionId, message);
        sessionService.touchSession(sessionId, userId);

        // 1. 保存用户消息
        sessionService.addMessage(sessionId, "user", message);

        // 2. 获取完整对话上下文
        List<ChatMessage> history = sessionService.getMessages(sessionId);

        try {
            // 3. 构建请求体
            String requestBody = buildRequestBody(history);

            Request request = new Request.Builder()
                    .url(aiProperties.getBaseUrl() + "/v1/chat/completions")
                    .post(RequestBody.create(requestBody, JSON))
                    .addHeader("Authorization", "Bearer " + aiProperties.getApiKey())
                    .build();

            // 4. 异步流式调用
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    ResponseBody body = response.body();
                    if (body == null) {
                        log.error("AI 响应体为空，sessionId={}", sessionId);
                        emitter.completeWithError(new IOException("响应体为空"));
                        return;
                    }
                    StringBuilder assistantContent = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(body.byteStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6).trim();
                                if ("[DONE]".equals(data)) {
                                    break;
                                }
                                String content = parseDeltaContent(data);
                                if (content != null && !content.isEmpty()) {
                                    assistantContent.append(content);
                                    emitter.send(SseEmitter.event()
                                            .data(content)
                                            .id(sessionId));
                                }
                            }
                        }
                        // 5. 保存 AI 响应到上下文
                        sessionService.addMessage(sessionId, "assistant", assistantContent.toString());
                        emitter.complete();
                        log.info("AI 对话完成，sessionId={}，响应长度={}", sessionId, assistantContent.length());
                    } catch (IOException e) {
                        log.error("AI 流式读取异常，sessionId={}", sessionId, e);
                        emitter.completeWithError(e);
                    }
                }

                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    log.error("AI API 调用失败，sessionId={}", sessionId, e);
                    emitter.completeWithError(e);
                }
            });
        } catch (Exception e) {
            log.error("AI 对话异常，sessionId={}", sessionId, e);
            emitter.completeWithError(e);
        }
    }

    /**
     * 构建 OpenAI 兼容的请求体 JSON
     */
    private String buildRequestBody(List<ChatMessage> messages) {
        try {
            var root = MAPPER.createObjectNode();
            root.put("model", aiProperties.getModel());
            root.put("stream", true);
            root.put("max_tokens", aiProperties.getMaxTokens());

            var msgArray = MAPPER.createArrayNode();
            for (ChatMessage msg : messages) {
                var node = MAPPER.createObjectNode();
                node.put("role", msg.getRole());
                node.put("content", msg.getContent());
                msgArray.add(node);
            }
            root.set("messages", msgArray);

            return MAPPER.writeValueAsString(root);
        } catch (Exception e) {
            log.error("构建请求体失败", e);
            throw new RuntimeException("构建 AI 请求体失败", e);
        }
    }

    /**
     * 解析 SSE 数据中的 delta content
     *
     * @param data SSE 数据行（如 {"choices":[{"delta":{"content":"你好"}}]}）
     * @return 增量文本，无可解析内容时返回 null
     */
    private String parseDeltaContent(String data) {
        try {
            JsonNode root = MAPPER.readTree(data);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && !choices.isEmpty()) {
                JsonNode delta = choices.get(0).get("delta");
                if (delta != null) {
                    JsonNode content = delta.get("content");
                    if (content != null && !content.isNull()) {
                        return content.asText();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析 SSE delta 失败，data={}", data, e);
        }
        return null;
    }
}
