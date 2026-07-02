package com.yolen.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/02 10:00
 * @Describe: 访问日志过滤器 — 记录请求/响应关键信息
 * <p>
 * 在 TraceId 之后执行，输出格式：[TraceId] method path → status (耗时ms)
 **/
@Slf4j
@Component
public class AccessLogFilter implements GlobalFilter, Ordered {

    private static final String START_TIME_ATTR = "accessLogStartTime";

    @Value("${gateway.filter.access-log-order:-190}")
    private int accessLogOrder;

    @Value("${gateway.access-log.skip-paths:/actuator}")
    private List<String> skipPaths;

    @Value("${gateway.access-log.skip-extensions:.ico,.js,.css,.png,.jpg}")
    private List<String> skipExtensions;

    @Override
    public int getOrder() {
        return accessLogOrder;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String method = request.getMethod().name();
        String path = request.getURI().getPath();
        String query = request.getURI().getQuery();
        String clientIp = getClientIp(request);
        String traceId = request.getHeaders().getFirst(TraceIdFilter.TRACE_ID_HEADER);

        // 跳过静态资源和健康检查
        if (shouldSkip(path)) {
            return chain.filter(exchange);
        }

        exchange.getAttributes().put(START_TIME_ATTR, System.currentTimeMillis());

        String fullPath = query != null ? path + "?" + query : path;

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            ServerHttpResponse response = exchange.getResponse();
            Long startTime = exchange.getAttribute(START_TIME_ATTR);
            long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;
            int status = response.getStatusCode() != null ? response.getStatusCode().value() : 0;

            // 根据状态码选择日志级别
            if (status >= 500) {
                log.error("[{}] {} {} {} → {} ({}ms)", traceId, clientIp, method, fullPath, status, duration);
            } else if (status >= 400) {
                log.warn("[{}] {} {} {} → {} ({}ms)", traceId, clientIp, method, fullPath, status, duration);
            } else {
                log.info("[{}] {} {} {} → {} ({}ms)", traceId, clientIp, method, fullPath, status, duration);
            }
        }));
    }

    /**
     * 获取客户端真实 IP<br/>
     * 优先从 X-Forwarded-For 获取，否则取 RemoteAddress
     */
    private String getClientIp(ServerHttpRequest request) {
        String xff = request.getHeaders().getFirst("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        String realIp = request.getHeaders().getFirst("X-Real-IP");
        if (realIp != null && !realIp.isEmpty()) {
            return realIp;
        }
        return request.getRemoteAddress() != null
                ? request.getRemoteAddress().getAddress().getHostAddress()
                : "unknown";
    }

    /**
     * 判断是否跳过日志记录<br/>
     * 静态资源、健康检查等无需记录
     */
    private boolean shouldSkip(String path) {
        for (String skipPath : skipPaths) {
            if (path.startsWith(skipPath)) {
                return true;
            }
        }
        for (String ext : skipExtensions) {
            if (path.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
}
