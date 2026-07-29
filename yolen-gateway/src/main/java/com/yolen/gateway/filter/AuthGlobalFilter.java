package com.yolen.gateway.filter;

import com.yolen.common.response.Result;
import com.yolen.common.enums.ResultCodeEnum;
import com.yolen.common.util.JsonUtils;
import com.yolen.framework.util.JwtUtils;
import com.yolen.framework.util.RequestUtils;
import com.yolen.gateway.config.GatewayProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 网关鉴权过滤器 — JWT校验 / 白名单 / 用户ID透传
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    /** JWT 工具类 */
    private final JwtUtils jwtUtils;

    /** 网关配置 */
    private final GatewayProperties gatewayProperties;

    /**
     * 过滤器执行优先级，值越小优先级越高，默认 -100
     * @return 优先级数值
     */
    @Override
    public int getOrder() {
        return -100;
    }

    /**
     * 全局鉴权过滤器核心逻辑：OPTIONS 预检直接放行，白名单直接放行，校验 Bearer Token 并透传用户 ID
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
        if (authHeader == null || !authHeader.startsWith(RequestUtils.BEARER_PREFIX)) {
            return unauthorized(exchange, "未携带Token");
        }

        String token = authHeader.substring(RequestUtils.BEARER_PREFIX_LENGTH);
        if (jwtUtils.isTokenInvalid(token) || jwtUtils.isRefreshToken(token)) {
            return unauthorized(exchange, "Token无效或已过期");
        }

        String userId = jwtUtils.getUserId(token);
        String username = jwtUtils.getUsername(token);
        ServerHttpRequest.Builder builder = request.mutate()
                .header(RequestUtils.HEADER_USER_ID, userId);
        if (username != null) {
            builder.header(RequestUtils.HEADER_USERNAME, username);
        }
        return chain.filter(exchange.mutate().request(builder.build()).build());
    }

    /**
     * 判断当前请求路径是否在白名单内，使用前缀匹配
     * @param path 请求路径
     * @return true 在白名单内
     */
    private boolean isWhiteListed(String path) {
        return gatewayProperties.getWhiteList().stream().anyMatch(path::startsWith);
    }

    /**
     * 返回 401 未授权 JSON 响应
     * @param exchange 当前请求上下文
     * @param msg      错误提示信息
     * @return Mono 信号，表示响应已写入
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = JsonUtils.toJson(Result.fail(ResultCodeEnum.UNAUTHORIZED, msg));
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
