package com.yolen.gateway.filter;

import com.yolen.common.core.util.StringUtils;
import com.yolen.gateway.config.GatewayProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 链路追踪过滤器 — 为每个请求生成唯一 TraceId 并全链路透传
 * <p>
 * 优先级最高（order=-200），在鉴权之前生成 TraceId，确保异常/日志均能关联
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class TraceIdFilter implements GlobalFilter, Ordered {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private final GatewayProperties gatewayProperties;

    @Override
    public int getOrder() {
        return gatewayProperties.getFilter().getTraceIdOrder();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = StringUtils.uuid();
        MDC.put("traceId", traceId);

        // 透传给下游
        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header(TRACE_ID_HEADER, traceId)
                .build();

        // 响应头也带上，方便前端排查
        exchange.getResponse().getHeaders().set(TRACE_ID_HEADER, traceId);

        ServerWebExchange mutatedExchange = exchange.mutate().request(mutated).build();

        return chain.filter(mutatedExchange)
                .doFinally(signalType -> MDC.remove("traceId"));
    }
}
