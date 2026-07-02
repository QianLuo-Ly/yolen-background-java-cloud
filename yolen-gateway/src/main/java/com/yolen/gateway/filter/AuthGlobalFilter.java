package com.yolen.gateway.filter;

import com.yolen.common.core.response.Result;
import com.yolen.common.core.enums.ResultCodeEnum;
import com.yolen.common.core.util.JsonUtil;
import com.yolen.common.core.util.JwtUtil;
import com.yolen.common.core.util.RequestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 网关鉴权过滤器 — JWT校验 / 白名单 / 用户ID透传
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    @Value("${auth.white-list:/auth/login,/auth/register,/auth/captcha,/swagger-ui.html,/swagger-ui/,/v3/,/webjars/}")
    private List<String> whiteList;

    @Value("${gateway.filter.auth-order:-100}")
    private int authOrder;

    /**
     * 过滤器执行优先级<br/>
     * 值越小优先级越高，默认 -100，可通过 {@code gateway.filter.auth-order} 配置
     *
     * @return 优先级数值
     */
    @Override
    public int getOrder() {
        return authOrder;
    }

    /**
     * 全局鉴权过滤器核心逻辑<br/>
     * 1. OPTIONS 预检请求直接放行<br/>
     * 2. 白名单路径直接放行<br/>
     * 3. 校验 Authorization 请求头中的 Bearer Token<br/>
     * 4. Token 校验通过后将用户 ID 写入请求头 {@value RequestUtil#HEADER_USER_ID} 并向下游透传
     *
     * @param exchange 当前请求上下文
     * @param chain    过滤器链
     * @return Mono 信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            return chain.filter(exchange);
        }

        if (isWhiteListed(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(RequestUtil.BEARER_PREFIX)) {
            return unauthorized(exchange, "未携带Token");
        }

        String token = authHeader.substring(RequestUtil.BEARER_PREFIX_LENGTH);
        if (!jwtUtil.validateToken(token)) {
            return unauthorized(exchange, "Token无效或已过期");
        }

        String userId = jwtUtil.getUserId(token);
        ServerHttpRequest mutated = request.mutate()
                .header(RequestUtil.HEADER_USER_ID, userId)
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    /**
     * 判断当前请求路径是否在白名单内<br/>
     * 使用前缀匹配，支持路径通配
     *
     * @param path 请求路径
     * @return true 在白名单内
     */
    private boolean isWhiteListed(String path) {
        return whiteList.stream().anyMatch(path::startsWith);
    }

    /**
     * 返回 401 未授权 JSON 响应
     *
     * @param exchange 当前请求上下文
     * @param msg      错误提示信息
     * @return Mono 信号，表示响应已写入
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = JsonUtil.toJson(Result.fail(ResultCodeEnum.UNAUTHORIZED, msg));
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
