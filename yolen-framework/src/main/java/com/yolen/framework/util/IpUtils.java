package com.yolen.framework.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 11:00
 * @Describe: IP地址工具类 —— 获取真实客户端IP、IPv4/IPv6判断、内网检测、CIDR匹配
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IpUtils {

    private static final String UNKNOWN = "unknown";
    private static final String LOCALHOST_V4 = "127.0.0.1";
    private static final String LOCALHOST_V6 = "0:0:0:0:0:0:0:1";
    private static final String[] PROXY_HEADERS = {
            "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP",
            "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"
    };

    /**
     * 从HttpServletRequest获取客户端真实IP（穿透代理）
     * @param request HTTP请求
     * @return 客户端IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN;
        }
        String ip = tryHeader(request);
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 判断是否为IPv4
     * @param ip IP地址字符串
     * @return true=IPv4地址
     */
    public static boolean isIpv4(String ip) {
        return ip != null && ip.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$");
    }

    /**
     * 判断是否为IPv6（简单判断）
     * @param ip IP地址字符串
     * @return true=IPv6地址
     */
    public static boolean isIpv6(String ip) {
        return ip != null && ip.contains(":");
    }

    /**
     * 标准化IPv6地址
     * @param ip IPv6地址字符串
     * @return 标准化后的地址
     */
    public static String normalizeIpv6(String ip) {
        if (!isIpv6(ip)) {
            return ip;
        }
        try {
            return InetAddress.getByName(ip).getHostAddress();
        } catch (UnknownHostException e) {
            log.warn("IPv6标准化失败: {}", ip);
            return ip;
        }
    }

    /**
     * 判断是否为内网IP
     * @param ip IP地址字符串
     * @return true=内网地址
     */
    public static boolean isInnerIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        try {
            InetAddress addr = InetAddress.getByName(ip);
            return addr.isLoopbackAddress() || addr.isAnyLocalAddress()
                    || addr.isLinkLocalAddress() || addr.isSiteLocalAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    /**
     * 判断是否为本地回环地址
     * @param ip IP地址字符串
     * @return true=回环地址
     */
    public static boolean isLocalhost(String ip) {
        return LOCALHOST_V4.equals(ip) || LOCALHOST_V6.equals(ip);
    }

    /**
     * 获取本机IP
     * @return 本机IP地址
     */
    public static String getLocalIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return LOCALHOST_V4;
        }
    }

    /**
     * 获取本机IPv4
     * @return 本机IPv4地址
     */
    public static String getLocalIpv4() {
        try {
            for (InetAddress addr : InetAddress.getAllByName(InetAddress.getLocalHost().getHostName())) {
                if (addr instanceof Inet4Address) {
                    return addr.getHostAddress();
                }
            }
        } catch (UnknownHostException ignored) {}
        return LOCALHOST_V4;
    }

    /**
     * 获取本机IPv6
     * @return 本机IPv6地址
     */
    public static String getLocalIpv6() {
        try {
            for (InetAddress addr : InetAddress.getAllByName(InetAddress.getLocalHost().getHostName())) {
                if (addr instanceof Inet6Address) {
                    return addr.getHostAddress();
                }
            }
        } catch (UnknownHostException ignored) {}
        return "::1";
    }

    /**
     * 判断IP是否在CIDR网段内（如 192.168.1.0/24）
     * @param ip IP地址
     * @param cidr CIDR网段
     * @return true=在网段内
     */
    public static boolean inCidr(String ip, String cidr) {
        if (ip == null || cidr == null || !cidr.contains("/")) {
            return false;
        }
        try {
            String[] parts = cidr.split("/");
            long mask = -1L << (32 - Integer.parseInt(parts[1]));
            return (ipToLong(ip) & mask) == (ipToLong(parts[0]) & mask);
        } catch (Exception e) {
            return false;
        }
    }

    // ---- private ----

    /**
     * 从请求中依次尝试获取代理 Header 的值，返回第一个非空非 unknown 的值
     * @param request HTTP请求
     * @return 代理头IP，未获取到返回null
     */
    private static String tryHeader(HttpServletRequest request) {
        for (String name : PROXY_HEADERS) {
            String value = request.getHeader(name);
            if (value != null && !value.isEmpty() && !UNKNOWN.equalsIgnoreCase(value)) {
                return value;
            }
        }
        return null;
    }

    /**
     * IPv4 地址转为 long 值，用于 CIDR 网段计算
     * @param ip IPv4 地址字符串（如 192.168.1.1）
     * @return 对应的 long 值
     */
    private static long ipToLong(String ip) {
        long result = 0;
        for (String part : ip.split("\\.")) {
            result = result * 256 + Long.parseLong(part);
        }
        return result;
    }
}
