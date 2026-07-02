package com.yolen.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 网关过滤器 + 访问日志配置
 */
@Data
@Component("yolenGatewayProperties")
@ConfigurationProperties(prefix = "gateway")
public class GatewayProperties {

    /** 过滤器优先级配置 */
    private FilterOrders filter = new FilterOrders();

    /** 访问日志配置 */
    private AccessLog accessLog = new AccessLog();

    /** 白名单路径（无需鉴） */
    private List<String> whiteList = new ArrayList<>();

    @Data
    public static class FilterOrders {
        /** 链路追踪过滤器优先级 */
        private int traceIdOrder = -200;
        /** 访问日志过滤器优先级 */
        private int accessLogOrder = -190;
        /** XSS过滤器优先级 */
        private int xssOrder = -150;
        /** 鉴权过滤器优先级 */
        private int authOrder = -100;
    }

    @Data
    public static class AccessLog {
        /** 跳过日志记录的路径前缀 */
        private List<String> skipPaths = new ArrayList<>();
        /** 跳过日志记录的文件后缀 */
        private List<String> skipExtensions = new ArrayList<>();
    }
}
