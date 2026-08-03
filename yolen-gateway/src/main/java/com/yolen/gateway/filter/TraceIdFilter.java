package com.yolen.gateway.filter;

import com.yolen.common.util.IdGeneratorUtils;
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
 * @Describe: 链路追踪过滤器，为每个请求生成唯一 TraceId 并全链路透传
 **/
@Slf4j
@Component
public class TraceIdFilter implements GlobalFilter, Ordered {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * 过滤器执行优先级，优先级最高，在鉴权之前执行
     * @return 优先级数值
     */
    @Override
    public int getOrder() {
        return -200;
    }

    /**
     * 生成 TraceId 并透传给下游及响应头，完成时清理 MDC
     * @param exchange 当前请求上下文
     * @param chain 过滤器链
     * @return Mono信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = IdGeneratorUtils.generateUuid();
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
