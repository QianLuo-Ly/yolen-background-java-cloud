package com.yolen.gateway.handler;

import com.yolen.common.core.response.Result;
import com.yolen.common.core.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 网关全局异常处理器 — 兜底所有未捕获异常，返回统一 JSON 响应
 * <p>
 * 覆盖场景：下游服务不可达、连接超时、路由失败等
 **/
@Slf4j
@Component
@Order(-1)
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    @NotNull
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, @NotNull Throwable ex) {
        log.error("网关异常: path={}, error={}", exchange.getRequest().getURI().getPath(), ex.getMessage(), ex);

        HttpStatus status = resolveHttpStatus(ex);
        Result<Void> result = Result.fail(status.value(), extractMessage(ex));

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        byte[] bytes = JsonUtil.toJson(result).getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    /** 根据异常类型推断 HTTP 状态码 */
    private HttpStatus resolveHttpStatus(Throwable ex) {
        // ResponseStatusException 直接取状态码
        if (ex instanceof ResponseStatusException rse) {
            return HttpStatus.valueOf(rse.getStatusCode().value());
        }
        // 优先走 cause 链判断
        Throwable cause = findRootCause(ex);
        if (cause instanceof TimeoutException || cause instanceof java.net.ConnectException) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        // 回退到异常类名匹配（兼容第三方异常）
        String className = ex.getClass().getName();
        if (className.contains("NotFoundException") || className.contains("NoHandlerFound")) {
            return HttpStatus.NOT_FOUND;
        }
        if (className.contains("Unauthorized") || className.contains("AuthenticationException")) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (className.contains("AccessDenied") || className.contains("Forbidden")) {
            return HttpStatus.FORBIDDEN;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /** 提取可读错误消息，避免暴露内部细节 */
    private String extractMessage(Throwable ex) {
        if (ex instanceof IllegalArgumentException || ex instanceof IllegalStateException) {
            return ex.getMessage();
        }
        Throwable cause = findRootCause(ex);
        if (cause instanceof TimeoutException || cause instanceof java.net.ConnectException) {
            return "服务暂时不可用，请稍后重试";
        }
        String className = ex.getClass().getName();
        if (className.contains("NotFoundException")) {
            return "请求的资源不存在";
        }
        return "系统繁忙，请稍后重试";
    }

    /** 递归查找根因异常 */
    private Throwable findRootCause(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }
}
