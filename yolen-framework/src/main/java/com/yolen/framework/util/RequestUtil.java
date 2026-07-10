package com.yolen.framework.util;

import com.yolen.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 请求工具类
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RequestUtil {

    // ---- Header 常量 ----
    public static final String HEADER_FORWARDED_FOR = "X-Forwarded-For";
    public static final String HEADER_REAL_IP = "X-Real-IP";
    public static final String HEADER_USER_AGENT = "User-Agent";
    public static final String HEADER_REQUESTED_WITH = "X-Requested-With";
    public static final String HEADER_USER_ID = "X-UserId";
    public static final String HEADER_USERNAME = "X-Username";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();
    private static final String UNKNOWN_IP = "unknown";
    private static final String AJAX_HEADER_VALUE = "XMLHttpRequest";

    /**
     * 获取当前线程绑定的 HttpServletRequest
     * @return 当前请求对象，非 Web 上下文时返回 null
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * 获取当前请求 URI（格式：METHOD /path）
     * @return 请求 URI 字符串
     */
    public static String getRequestUri() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return StringUtils.EMPTY;
        }
        return request.getMethod() + " " + request.getRequestURI();
    }

    /**
     * 获取客户端真实 IP（穿透代理），依次检查 X-Forwarded-For → X-Real-IP → remoteAddr
     * @return 客户端 IP 地址
     */
    public static String getClientIp() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return StringUtils.EMPTY;
        }
        String ip = request.getHeader(HEADER_FORWARDED_FOR);
        if (ip == null || ip.isEmpty() || UNKNOWN_IP.equalsIgnoreCase(ip)) {
            ip = request.getHeader(HEADER_REAL_IP);
        }
        if (ip == null || ip.isEmpty() || UNKNOWN_IP.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 获取 User-Agent 头
     * @return User-Agent 字符串
     */
    public static String getUserAgent() {
        HttpServletRequest request = getRequest();
        return request != null ? request.getHeader(HEADER_USER_AGENT) : StringUtils.EMPTY;
    }

    /**
     * 判断是否为 AJAX 请求（X-Requested-With: XMLHttpRequest）
     * @return true=AJAX 请求
     */
    public static boolean isAjax() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return false;
        }
        return AJAX_HEADER_VALUE.equals(request.getHeader(HEADER_REQUESTED_WITH));
    }

    /**
     * 从请求头获取网关透传的当前用户 ID
     * @return 用户 ID，未登录时返回 null
     */
    public static String getCurrentUserId() {
        HttpServletRequest request = getRequest();
        return request != null ? request.getHeader(HEADER_USER_ID) : null;
    }

    /**
     * 从请求头获取网关透传的当前用户名
     * @return 用户名，未登录时返回 null
     */
    public static String getCurrentUsername() {
        HttpServletRequest request = getRequest();
        return request != null ? request.getHeader(HEADER_USERNAME) : null;
    }

    /**
     * 从 Authorization 头提取 Bearer token
     * @param request HTTP请求
     * @return token字符串，未找到返回null
     */
    public static String getToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String header = request.getHeader(HEADER_AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX_LENGTH);
        }
        return null;
    }
}
