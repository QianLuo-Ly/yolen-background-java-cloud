package com.yolen.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yolen.ai.config.AiProperties;
import com.yolen.ai.model.ChatMessage;
import com.yolen.ai.service.IAiChatService;
import com.yolen.ai.service.IChatSessionService;
import com.yolen.common.util.StringUtils;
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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: AI 对话服务实现 — OkHttp 流式调用 OpenAI 兼容 API，SSE 逐字推送
 * 支持：上下文管理、思考链展示、Token 用量统计、流式错误处理、请求日志审计
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements IAiChatService {

    private final AiProperties aiProperties;
    private final IChatSessionService sessionService;

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    /**
     * 发送消息并流式返回 AI 响应
     *
     * @param sessionId 对话会话 ID
     * @param message   用户消息
     * @param userId    当前用户 ID
     * @param emitter   SSE 发射器（逐字推送）
     */
    @Override
    public void chat(String sessionId, String message, String userId, SseEmitter emitter) {
        long startTime = System.currentTimeMillis();

        // 首条消息自动命名
        sessionService.autoTitle(sessionId, message);
        sessionService.touchSession(sessionId, userId);

        // 1. 保存用户消息到 DB + Redis
        sessionService.addMessage(sessionId, "user", message);

        // 2. 获取完整对话上下文
        List<ChatMessage> history = sessionService.getMessages(sessionId);

        // 3. 上下文管理：超出限制时截断最早消息
        history = trimContext(history, aiProperties.getMaxContextTokens());

        try {
            // 4. 构建请求体
            String requestBody = buildRequestBody(history);

            // 5. 提前插入空 AI 回复占位（流式增量保存起点，抗闪断）
            sessionService.addMessage(sessionId, "assistant", StringUtils.EMPTY);

            Request request = new Request.Builder()
                    .url(aiProperties.getBaseUrl() + "/v1/chat/completions")
                    .post(RequestBody.create(requestBody, JSON))
                    .addHeader("Authorization", "Bearer " + aiProperties.getApiKey())
                    .build();

            // 6. 异步流式调用
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    ResponseBody body = response.body();
                    if (body == null) {
                        log.error("AI 响应体为空，sessionId={}", sessionId);
                        sendErrorEvent(emitter, "AI 响应体为空");
                        return;
                    }

                    StringBuilder assistantContent = new StringBuilder();
                    boolean hasUsage = false;
                    int promptTokens = 0, completionTokens = 0, totalTokens = 0;
                    int chunkCount = 0;

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(body.byteStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6).trim();
                                if ("[DONE]".equals(data)) {
                                    break;
                                }
                                JsonNode root = MAPPER.readTree(data);

                                // 7. Token 用量统计：解析 usage 字段
                                JsonNode usageNode = root.get("usage");
                                if (usageNode != null && !usageNode.isNull()) {
                                    promptTokens = usageNode.get("prompt_tokens").asInt();
                                    completionTokens = usageNode.get("completion_tokens").asInt();
                                    totalTokens = usageNode.get("total_tokens").asInt();
                                    hasUsage = true;
                                }

                                // 8. 解析 choices delta
                                JsonNode choices = root.get("choices");
                                if (choices != null && choices.isArray() && !choices.isEmpty()) {
                                    JsonNode delta = choices.get(0).get("delta");
                                    if (delta != null) {
                                        // 思考链展示：推送 reasoning_content
                                        JsonNode reasoning = delta.get("reasoning_content");
                                        if (reasoning != null && !reasoning.isNull()) {
                                            String rc = reasoning.asText();
                                            sendSseEvent(emitter, "reasoning", rc, null);
                                        }

                                        // 正常内容推送
                                        JsonNode content = delta.get("content");
                                        if (content != null && !content.isNull()) {
                                            String c = content.asText();
                                            assistantContent.append(c);
                                            sendSseEvent(emitter, null, c, sessionId);

                                            // 每 20 个 chunk 增量保存一次（抗闪断）
                                            if (++chunkCount % 20 == 0) {
                                                sessionService.updateLastMessage(
                                                        sessionId, "assistant", assistantContent.toString());
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 9. 推送 Token 用量事件
                        if (hasUsage) {
                            try {
                                String usageJson = MAPPER.createObjectNode()
                                        .put("promptTokens", promptTokens)
                                        .put("completionTokens", completionTokens)
                                        .put("totalTokens", totalTokens)
                                        .toString();
                                emitter.send(SseEmitter.event().name("done").data(usageJson));
                            } catch (IOException ignored) {
                            }
                        }

                        // 10. 最终保存 AI 回复到 DB + Redis
                        sessionService.updateLastMessage(sessionId, "assistant", assistantContent.toString());
                        emitter.complete();

                        // 11. 请求日志审计（结构化 JSON 日志，可被 ELK 采集）
                        long costMs = System.currentTimeMillis() - startTime;
                        log.info("AI_AUDIT userId={} sessionId={} promptTokens={} completionTokens={} "
                                        + "totalTokens={} durationMs={} model={} charLen={}",
                                userId, sessionId, promptTokens, completionTokens,
                                totalTokens, costMs, aiProperties.getModel(),
                                assistantContent.length());

                        // 12. 异步 AI 智能标题生成（覆盖快速标题）
                        generateTitleAsync(sessionId, message);
                    } catch (IOException e) {
                        log.error("AI 流式读取异常，sessionId={}", sessionId, e);
                        sendErrorEvent(emitter, "流式读取异常: " + e.getMessage());
                    }
                }

                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    log.error("AI API 调用失败，sessionId={}", sessionId, e);
                    sendErrorEvent(emitter, "AI API 调用失败: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("AI 对话异常，sessionId={}", sessionId, e);
            sendErrorEvent(emitter, "系统异常: " + e.getMessage());
        }
    }

    /**
     * 上下文管理：超出 maxTokens 时截断最早的非 system 消息
     */
    private List<ChatMessage> trimContext(List<ChatMessage> messages, int maxTokens) {
        if (messages == null || messages.isEmpty()) {
            return messages;
        }
        int total = 0;
        for (ChatMessage m : messages) {
            total += estimateTokens(m.getContent());
        }
        if (total <= maxTokens) {
            return messages;
        }
        // 保留 system prompt + 最新消息，从最早的非 system 消息开始删
        List<ChatMessage> result = new ArrayList<>(messages);
        while (result.size() > 1) {
            result.remove(1); // 移除最旧的非 system 消息
            total = 0;
            for (ChatMessage m : result) {
                total += estimateTokens(m.getContent());
            }
            if (total <= maxTokens) {
                break;
            }
        }
        log.warn("上下文超长已截断，原{}条→{}条", messages.size(), result.size());
        return result;
    }

    /**
     * 粗略估计 Token 数（中文≈2字/Token，英文≈4字/Token，取保守值 2）
     */
    private int estimateTokens(String text) {
        return text == null || text.isEmpty() ? 0 : text.length() / 2;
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
     * 流式错误处理：推送 error 事件后再 completeWithError
     */
    private void sendErrorEvent(SseEmitter emitter, String errorMsg) {
        try {
            emitter.send(SseEmitter.event().name("error").data(errorMsg));
        } catch (IOException ignored) {
            log.warn("SSE 推送失败，errorMsg={}", errorMsg);
        }
        emitter.completeWithError(new IOException(errorMsg));
    }

    /**
     * SSE 事件推送
     */
    private void sendSseEvent(SseEmitter emitter, String eventName, String data, String id) {
        try {
            SseEmitter.SseEventBuilder builder = SseEmitter.event();
            if (eventName != null) {
                builder.name(eventName);
            }
            builder.data(data);
            if (id != null) {
                builder.id(id);
            }
            emitter.send(builder);
        } catch (IOException e) {
            log.warn("SSE 推送失败，event={}", eventName, e);
        }
    }

    /**
     * 异步 AI 智能标题生成：根据用户首条消息生成简洁标题
     */
    private void generateTitleAsync(String sessionId, String userMessage) {
        try {
            String prompt = "为以下对话生成一个简洁的标题（不超过20个字），直接返回标题，不要多余内容。\n用户消息：" + userMessage;

            var root = MAPPER.createObjectNode();
            root.put("model", aiProperties.getModel());
            root.put("stream", false);
            root.put("max_tokens", 50);

            var msgArray = MAPPER.createArrayNode();
            var msg = MAPPER.createObjectNode();
            msg.put("role", "user");
            msg.put("content", prompt);
            msgArray.add(msg);
            root.set("messages", msgArray);

            Request request = new Request.Builder()
                    .url(aiProperties.getBaseUrl() + "/v1/chat/completions")
                    .post(RequestBody.create(MAPPER.writeValueAsString(root), JSON))
                    .addHeader("Authorization", "Bearer " + aiProperties.getApiKey())
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    try (ResponseBody body = response.body()) {
                        if (body == null) {
                            return;
                        }
                        String respStr = body.string();
                        JsonNode json = MAPPER.readTree(respStr);
                        JsonNode choice = json.get("choices").get(0).get("message").get("content");
                        if (choice != null && !choice.isNull()) {
                            String title = choice.asText().trim();
                            if (!title.isEmpty()) {
                                sessionService.updateTitle(sessionId, title);
                                log.info("AI 标题生成成功，sessionId={}，title={}", sessionId, title);
                            }
                        }
                    } catch (Exception e) {
                        log.warn("AI 标题生成解析失败，sessionId={}", sessionId, e);
                    }
                }

                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    log.warn("AI 标题生成调用失败，sessionId={}", sessionId, e);
                }
            });
        } catch (Exception e) {
            log.warn("AI 标题生成异常，sessionId={}", sessionId, e);
        }
    }
}
