package com.yolen.gateway.filter;

import com.yolen.gateway.config.GatewayProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 访问日志过滤器，记录请求/响应关键信息
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessLogFilter implements GlobalFilter, Ordered {

    private static final String START_TIME_ATTR = "accessLogStartTime";

    /** 网关配置 */
    private final GatewayProperties gatewayProperties;

    /** 跳过扩展名集合 */
    private Set<String> skipExtensionSet;

    /** 扩展名哈希缓存 */
    private int lastExtensionHash;

    /**
     * 过滤器执行优先级，在 TraceId 之后执行
     * @return 优先级数值
     */
    @Override
    public int getOrder() {
        return -190;
    }

    /**
     * 记录请求与响应信息，跳过静态资源和健康检查
     * @param exchange 当前请求上下文
     * @param chain 过滤器链
     * @return Mono信号
     */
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

            // 根据状态码系列选择日志级别
            HttpStatus.Series series = HttpStatus.Series.valueOf(status);
            if (series == HttpStatus.Series.SERVER_ERROR) {
                log.error("[{}] {} {} {} → {} ({}ms)", traceId, clientIp, method, fullPath, status, duration);
            } else if (series == HttpStatus.Series.CLIENT_ERROR) {
                log.warn("[{}] {} {} {} → {} ({}ms)", traceId, clientIp, method, fullPath, status, duration);
            } else {
                log.info("[{}] {} {} {} → {} ({}ms)", traceId, clientIp, method, fullPath, status, duration);
            }
        }));
    }

    /**
     * 获取客户端真实 IP，优先从 X-Forwarded-For 获取
     * @param request HTTP请求
     * @return 客户端 IP 地址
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
     * 判断是否跳过日志记录，静态资源和健康检查等无需记录
     * @param path 请求路径
     * @return true=跳过
     */
    private boolean shouldSkip(String path) {
        for (String skipPath : gatewayProperties.getAccessLog().getSkipPaths()) {
            if (path.startsWith(skipPath)) {
                return true;
            }
        }
        // 扩展名用 HashSet O(1) 判断，列表变化时自动刷新
        List<String> exts = gatewayProperties.getAccessLog().getSkipExtensions();
        int hash = exts.hashCode();
        if (skipExtensionSet == null || lastExtensionHash != hash) {
            skipExtensionSet = new HashSet<>(exts);
            lastExtensionHash = hash;
        }
        int dotIdx = path.lastIndexOf('.');
        return dotIdx > 0 && skipExtensionSet.contains(path.substring(dotIdx));
    }
}
