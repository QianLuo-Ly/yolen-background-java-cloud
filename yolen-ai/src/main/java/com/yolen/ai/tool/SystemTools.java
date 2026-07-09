package com.yolen.ai.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Spring AI 工具组件
 *
 * <p>通过 @Tool 注解定义 AI 可调用的工具函数，Spring AI 自动将其注册为 function calling 工具。
 * 每个 @Tool 方法对应一个工具，描述写在注解里，AI 根据描述决定是否调用。</p>
 *
 * <p>工具内部通过 RestTemplate 调用网关 API 获取数据，
 * 不走 RPC 或直接查库，保持与演示服务（yolen-ai）的职责单一。</p>
 */
@Slf4j
@Component
public class SystemTools {

    /** 网关地址（所有微服务统一入口） */
    private static final String GATEWAY_URL = "http://localhost:8081";

    /** JSON 序列化 */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** HTTP 客户端（调网关 API 用） */
    private final RestTemplate restTemplate = new RestTemplate();

    // ==================== 系统业务工具 ====================

    /**
     * 分页查询系统用户列表
     *
     * @param current 页码，从 1 开始，默认 1
     * @param size    每页条数，默认 10
     * @return 用户列表 JSON（含用户ID、用户名、昵称、手机号、邮箱、状态、创建时间）
     */
    @Tool(name = "query_users", description = "分页查询系统用户列表，返回用户ID、用户名、昵称、手机号、邮箱、状态、创建时间")
    public String queryUsers(
            @ToolParam(description = "页码，默认1") Integer current,
            @ToolParam(description = "每页条数，默认10") Integer size) {
        int page = current != null && current > 0 ? current : 1;
        int limit = size != null && size > 0 ? size : 10;
        log.info("工具调用：queryUsers(current={}, size={})", page, limit);
        return callGateway("/system/user/page?current=" + page + "&size=" + limit);
    }

    /**
     * 根据 ID 查询用户详情
     *
     * @param userId 用户 ID（必填）
     * @return 用户详情 JSON
     */
    @Tool(name = "query_user_by_id", description = "根据用户ID查询用户详细信息，包含角色和权限")
    public String queryUserById(
            @ToolParam(description = "用户ID，必填") Long userId) {
        log.info("工具调用：queryUserById(userId={})", userId);
        return callGateway("/system/user/" + userId);
    }

    /**
     * 分页查询角色列表
     *
     * @param current 页码，默认 1
     * @param size    每页条数，默认 10
     * @return 角色列表 JSON（含角色ID、名称、编码、状态、备注）
     */
    @Tool(name = "query_roles", description = "分页查询系统角色列表，返回角色ID、名称、编码、状态、备注")
    public String queryRoles(
            @ToolParam(description = "页码，默认1") Integer current,
            @ToolParam(description = "每页条数，默认10") Integer size) {
        int page = current != null && current > 0 ? current : 1;
        int limit = size != null && size > 0 ? size : 10;
        log.info("工具调用：queryRoles(current={}, size={})", page, limit);
        return callGateway("/system/role/page?current=" + page + "&size=" + limit);
    }

    /**
     * 查询系统菜单树
     *
     * @return 菜单树 JSON（完整层级：目录 → 菜单 → 按钮）
     */
    @Tool(name = "query_menu_tree", description = "查询系统菜单树形结构，返回完整的菜单层级（目录→菜单→按钮）")
    public String queryMenuTree() {
        log.info("工具调用：queryMenuTree()");
        return callGateway("/system/menu/tree");
    }

    /**
     * 获取服务器基本信息
     *
     * @return 服务名称、当前时间、运行状态
     */
    @Tool(name = "get_server_info", description = "获取当前服务器时间和系统基本信息，无需参数")
    public String getServerInfo() {
        log.info("工具调用：getServerInfo()");
        try {
            return MAPPER.writeValueAsString(Map.of(
                    "serverName", "yolen-ai",
                    "currentTime", java.time.LocalDateTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    "status", "running"
            ));
        } catch (JsonProcessingException e) {
            return "{\"error\": \"序列化异常\"}";
        }
    }

    // ==================== 内部方法 ====================

    /**
     * 通过网关 API 获取数据
     *
     * @param path 请求路径（如 /system/user/page?current=1&size=10）
     * @return 网关返回的原始 JSON 字符串
     */
    private String callGateway(String path) {
        String url = GATEWAY_URL + path;
        log.debug("调网关：{}", url);
        try {
            String result = restTemplate.getForObject(url, String.class);
            log.debug("网关响应：path={}, len={}", path,
                    result != null ? result.length() : 0);
            return result != null ? result : "{\"error\": \"empty response\"}";
        } catch (Exception e) {
            log.error("调网关失败：path={}", path, e);
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }
}
