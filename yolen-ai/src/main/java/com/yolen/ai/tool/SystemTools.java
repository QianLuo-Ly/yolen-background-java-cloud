package com.yolen.ai.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yolen.common.enums.ResultCodeEnum;
import com.yolen.common.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: Spring AI 工具组件（@Tool 注解实现 function calling）
 */
@Slf4j
@Component
public class SystemTools {

    /** 网关地址（从配置注入，支持不同环境切换） */
    @Value("${ai.gateway-url:http://localhost:9000}")
    private String gatewayUrl;

    /** JSON 序列化 */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** HTTP 客户端（调网关 API 用） */
    private final RestTemplate restTemplate = new RestTemplate();

    // ==================== 系统业务工具 ====================

    /**
     * 分页查询系统用户列表
     * @param current 页码，从 1 开始，默认 1
     * @param size    每页条数，默认 10
     * @return 用户列表 JSON（含用户ID、用户名、昵称、手机号、邮箱、状态、创建时间）
     */
    @Tool(name = "query_users", description = "分页查询系统用户列表，返回用户ID、用户名、昵称、手机号、邮箱、状态、创建时间")
    public String queryUsers(@ToolParam(description = "页码，默认1") Integer current,
                             @ToolParam(description = "每页条数，默认10") Integer size) {
        int page = current != null && current > 0 ? current : 1;
        int limit = size != null && size > 0 ? size : 10;
        log.info("工具调用：queryUsers(current={}, size={})", page, limit);
        return callGateway("/system/user/page?current=" + page + "&size=" + limit);
    }

    /**
     * 根据 ID 查询用户详情
     * @param userId 用户 ID（必填）
     * @return 用户详情 JSON
     */
    @Tool(name = "query_user_by_id", description = "根据用户ID查询用户详细信息，包含角色和权限")
    public String queryUserById(@ToolParam(description = "用户ID，必填") Long userId) {
        log.info("工具调用：queryUserById(userId={})", userId);
        return callGateway("/system/user/" + userId);
    }

    /**
     * 分页查询角色列表
     * @param current 页码，默认 1
     * @param size    每页条数，默认 10
     * @return 角色列表 JSON（含角色ID、名称、编码、状态、备注）
     */
    @Tool(name = "query_roles", description = "分页查询系统角色列表，返回角色ID、名称、编码、状态、备注")
    public String queryRoles(@ToolParam(description = "页码，默认1") Integer current,
                             @ToolParam(description = "每页条数，默认10") Integer size) {
        int page = current != null && current > 0 ? current : 1;
        int limit = size != null && size > 0 ? size : 10;
        log.info("工具调用：queryRoles(current={}, size={})", page, limit);
        return callGateway("/system/role/page?current=" + page + "&size=" + limit);
    }

    /**
     * 查询系统菜单树
     * @return 菜单树 JSON（完整层级：目录 → 菜单 → 按钮）
     */
    @Tool(name = "query_menu_tree", description = "查询系统菜单树形结构，返回完整的菜单层级（目录→菜单→按钮）")
    public String queryMenuTree() {
        log.info("工具调用：queryMenuTree()");
        return callGateway("/system/menu/tree");
    }

    /**
     * 获取服务器基本信息
     * @return 服务名称、当前时间、运行状态
     */
    @Tool(name = "get_server_info", description = "获取当前服务器时间和系统基本信息，无需参数")
    public String getServerInfo() {
        log.info("工具调用：getServerInfo()");
        try {
            return MAPPER.writeValueAsString(Map.of(
                    "serverName", "yolen-ai",
                    "currentTime", LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern(DateUtils.DATETIME_PATTERN)),
                    "status", "running"
            ));
        } catch (JsonProcessingException e) {
            return "{\"error\": \"序列化异常\"}";
        }
    }

    // ==================== 内部方法 ====================

    /**
     * 通过网关 API 获取数据，自动拆解 Result 包装只返回 data 字段给 AI
     * @param path 请求路径（如 /system/user/page?current=1&size=10）
     * @return data 部分的 JSON 字符串，失败时返回错误描述
     */
    private String callGateway(String path) {
        String url = gatewayUrl + path;
        log.debug("调网关：{}", url);
        try {
            String body = restTemplate.getForObject(url, String.class);
            if (body == null || body.isBlank()) {
                return "{\"error\": \"空响应\"}";
            }
            JsonNode root = MAPPER.readTree(body);
            int code = root.has("code") ? root.get("code").asInt() : -1;
            if (code != ResultCodeEnum.SUCCESS.getCode()) {
                String msg = root.has("msg") ? root.get("msg").asText() : "未知错误";
                log.warn("网关返回错误：code={}, msg={}", code, msg);
                return "{\"error\": \"" + msg + "\"}";
            }
            JsonNode data = root.get("data");
            if (data == null || data.isNull()) {
                return "{\"error\": \"data 为空\"}";
            }
            log.debug("网关响应：path={}, data_len={}", path, data.toPrettyString().length());
            return MAPPER.writeValueAsString(data);
        } catch (Exception e) {
            log.error("调网关失败：path={}", path, e);
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }
}
