package com.yolen.ai.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 🤖 手搓 Agent Demo — 不依赖 Spring AI / LangChain 等任何框架
 * <p>
 * 核心就一个 while 循环：
 * 调 LLM → 有 tool_calls？→ 执行工具 → 结果塞回去 → 继续调 LLM → …… → LLM 直接返回
 * <p>
 * 使用方式（PowerShell）：
 * $env:AI_API_KEY = "sk-你的key"
 * 然后运行 main 方法
 */
@Slf4j
public class HandCraftedAgent {

    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = System.getenv("AI_API_KEY");
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        if (API_KEY == null || API_KEY.isBlank()) {
            log.info("⚠️ 请先设置环境变量 AI_API_KEY");
            log.info("   PowerShell: $env:AI_API_KEY = \"sk-your-key\"");
            return;
        }

        // ── 跑几个测试 ──
        chat("现在几点了？");
        chat("计算 1234 × 5678 等于多少");
        chat("先查一下时间，再算一下 3.14 × 25 的平方");
    }

    // ================================================================
    //  🎯 Agent 核心循环 — 这就是 Agent 的全部
    // ================================================================
    static void chat(String userMessage) throws Exception {
        log.info("\n👤 用户: {}", userMessage);

        // ① 初始化消息列表
        List<ObjectNode> messages = new ArrayList<>();
        messages.add(systemMsg());
        messages.add(userMsg(userMessage));

        int round = 0;
        while (true) {
            round++;
            log.info("─── 第 {} 轮 ───", round);

            // ② 调大模型
            JsonNode response = callLLM(messages);
            JsonNode msg = response.get("choices").get(0).get("message");

            // ③ 看 LLM 想不想调工具
            JsonNode toolCalls = msg.get("tool_calls");
            if (toolCalls != null && !toolCalls.isNull() && !toolCalls.isEmpty()) {
                // LLM 想调工具 → 把助理消息先记入历史
                messages.add(assistantMsg(msg.has("content") ? msg.get("content").asText() : null));

                // ④ 遍历所有 tool_call，逐个执行
                for (JsonNode tc : toolCalls) {
                    String toolName = tc.get("function").get("name").asText();
                    String argsJson = tc.get("function").get("arguments").asText();
                    String toolId = tc.get("id").asText();

                    log.info("🔧 调工具: {}({})", toolName, argsJson);

                    // 执行工具
                    String result = executeTool(toolName, JSON.readTree(argsJson));
                    log.info("   ↳ 结果: {}", result);

                    // 工具结果塞回消息列表
                    messages.add(toolMsg(toolId, result));
                }
                // ⑤ 继续下一轮，让 LLM 基于工具结果推理
                continue;
            }

            // ⑥ 没 tool_calls → LLM 直接回答了
            String reply = msg.get("content").asText();
            log.info("🤖 AI: {}", reply);
            return;
        }
    }

    // ================================================================
    //  🛠️ 工具定义
    // ================================================================
    static String executeTool(String name, JsonNode args) {
        return switch (name) {
            case "get_current_time" -> {
                String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                yield "当前时间: " + now;
            }
            case "calculate" -> {
                String expr = args.get("expr").asText();
                try {
                    double result = eval(expr);
                    yield expr + " = " + result;
                } catch (Exception e) {
                    throw new RuntimeException("计算失败", e);
                }
            }
            default -> "未知工具: " + name;
        };
    }

    /** 工具注册信息 — 告诉 LLM 有哪些工具可用 */
    static ArrayNode getToolDefs() {
        ArrayNode tools = JSON.createArrayNode();

        // ── 工具1: 获取当前时间 ──
        ObjectNode t1 = tools.addObject();
        t1.put("type", "function");
        t1.putObject("function")
                .put("name", "get_current_time")
                .put("description", "获取当前系统时间，不需要参数")
                .putObject("parameters");

        // ── 工具2: 计算器 ──
        ObjectNode t2 = tools.addObject();
        t2.put("type", "function");
        ObjectNode fn2 = t2.putObject("function");
        fn2.put("name", "calculate");
        fn2.put("description", "数学表达式计算，支持加减乘除");
        ObjectNode params = fn2.putObject("parameters");
        params.put("type", "object");
        params.putObject("properties").putObject("expr")
                .put("type", "string")
                .put("description", "数学表达式，如 1234*5678");
        params.putArray("required").add("expr");

        return tools;
    }

    // ================================================================
    //  🌐 LLM API 调用
    // ================================================================
    static JsonNode callLLM(List<ObjectNode> messages) throws Exception {
        ObjectNode body = JSON.createObjectNode();
        body.put("model", "deepseek-chat");
        body.set("messages", toArray(messages));
        body.set("tools", getToolDefs());

        String json = JSON.writeValueAsString(body);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new RuntimeException("API 错误 " + resp.statusCode() + ": " + resp.body());
        }
        return JSON.readTree(resp.body());
    }

    // ================================================================
    //  🔧 辅助方法
    // ================================================================
    /**
     * 构建 system 角色消息
     * @return system 角色消息节点
     */
    static ObjectNode systemMsg() {
        return JSON.createObjectNode().put("role", "system")
                .put("content", "你是一个智能助手，可以根据需要调用工具来回答问题。");
    }

    /**
     * 构建 user 角色消息
     * @param content 用户消息内容
     * @return user 角色消息节点
     */
    static ObjectNode userMsg(String content) {
        return JSON.createObjectNode().put("role", "user").put("content", content);
    }

    /**
     * 构建 assistant 角色消息
     * @param content 助手回复内容（可为 null）
     * @return assistant 角色消息节点
     */
    static ObjectNode assistantMsg(String content) {
        return JSON.createObjectNode().put("role", "assistant").put("content", content != null ? content : "");
    }

    /**
     * 构建 tool 角色消息（工具调用结果回传）
     * @param toolCallId 工具调用 ID，关联 tool_call
     * @param content    工具执行结果
     * @return tool 角色消息节点
     */
    static ObjectNode toolMsg(String toolCallId, String content) {
        return JSON.createObjectNode()
                .put("role", "tool")
                .put("tool_call_id", toolCallId)
                .put("content", content);
    }

    /**
     * 将 List&lt;ObjectNode&gt; 转为 ArrayNode（LLM API 消息格式）
     * @param list 消息列表
     * @return ArrayNode 格式的消息数组
     */
    static ArrayNode toArray(List<ObjectNode> list) {
        ArrayNode arr = JSON.createArrayNode();
        list.forEach(arr::add);
        return arr;
    }

    /**
     * 解析四则运算表达式（支持 + - * / 和括号）
     * @param expr 数学表达式字符串
     * @return 计算结果
     */
    static double eval(String expr) {
        String e = expr.replace("×", "*").replace("÷", "/")
                .replace("X", "*").replace("x", "*")
                .replace(" ", "").replace("（", "(").replace("）", ")");
        if (!e.matches("[0-9+\\-*/.()]+")) {
            throw new IllegalArgumentException("表达式包含非法字符: " + e);
        }
        return new ExprParser(e).parse();
    }

    /**
     * 极简表达式解析器（递归下降），仅 Demo 用
     */
    static class ExprParser {
        final String s;
        int pos;

        /**
         * @param s 待解析的表达式字符串
         */
        ExprParser(String s) { this.s = s; }

        /**
         * 解析加法/减法表达式
         * @return 计算结果
         */
        double parse() {
            double v = term();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '+') { pos++; v += term(); }
                else if (c == '-') { pos++; v -= term(); }
                else {
                    break;
                }
            }
            return v;
        }

        /**
         * 解析乘法/除法表达式
         * @return 计算结果
         */
        double term() {
            double v = factor();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '*') { pos++; v *= factor(); }
                else if (c == '/') { pos++; v /= factor(); }
                else {
                    break;
                }
            }
            return v;
        }

        /**
         * 解析基本单元（数字或括号子表达式）
         * @return 基本单元的计算结果
         */
        double factor() {
            if (pos >= s.length()) {
                throw new IllegalArgumentException("表达式不完整");
            }
            char c = s.charAt(pos);
            if (c == '(') {
                pos++;
                double v = parse();
                if (pos >= s.length() || s.charAt(pos) != ')') {
                    throw new IllegalArgumentException("缺少 )");
                }
                pos++;
                return v;
            }
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new IllegalArgumentException("非法字符: " + s.charAt(pos));
            }
            return Double.parseDouble(s.substring(start, pos));
        }
    }
}
