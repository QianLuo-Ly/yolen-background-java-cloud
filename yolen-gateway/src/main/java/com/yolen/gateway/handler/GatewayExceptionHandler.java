package com.yolen.gateway.handler;

import com.yolen.common.response.Result;
import com.yolen.common.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 网关全局异常处理器，兑底所有未捕获异常并返回统一 JSON 响应
 **/
@Slf4j
@Component
@Order(-1)
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    /**
     * 捕获网关层所有未处理异常，返回统一 JSON 错误响应
     * @param exchange 当前请求上下文
     * @param ex 异常对象
     * @return Mono信号，表示响应已写入
     */
    @NonNull
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, @NonNull Throwable ex) {
        log.error("网关异常: path={}, error={}", exchange.getRequest().getURI().getPath(), ex.getMessage(), ex);

        HttpStatus status = resolveHttpStatus(ex);
        Result<Void> result = Result.fail(status.value(), extractMessage(ex));

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        byte[] bytes = JsonUtils.toJson(result).getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    /**
     * 根据异常类型推断 HTTP 状态码
     * @param ex 异常对象
     * @return 对应的 HTTP 状态码
     */
    private HttpStatus resolveHttpStatus(Throwable ex) {
        // 优先走 cause 链判断
        Throwable cause = findRootCause(ex);
        if (cause instanceof TimeoutException || cause instanceof ConnectException) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        if (ex instanceof ResponseStatusException rse) {
            return HttpStatus.valueOf(rse.getStatusCode().value());
        }
        String cn = ex.getClass().getName();
        if (cn.contains("NotFoundException") || cn.contains("NoHandlerFound")) {
            return HttpStatus.NOT_FOUND;
        }
        if (cn.contains("Unauthorized") || cn.contains("AuthenticationException")) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (cn.contains("AccessDenied") || cn.contains("Forbidden")) {
            return HttpStatus.FORBIDDEN;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /**
     * 提取可读错误消息，避免暴露内部细节
     * @param ex 异常对象
     * @return 用户友好的错误消息
     */
    private String extractMessage(Throwable ex) {
        // 优先走 cause 链判断
        Throwable cause = findRootCause(ex);
        if (cause instanceof TimeoutException || cause instanceof ConnectException) {
            return "服务暂时不可用，请稍后重试";
        }
        return switch (ex) {
            case IllegalArgumentException e -> e.getMessage();
            case IllegalStateException e -> e.getMessage();
            default -> ex.getClass().getName().contains("NotFoundException")
                    ? "请求的资源不存在"
                    : "系统繁忙，请稍后重试";
        };
    }

    /**
     * 递归查找根因异常
     * @param ex 异常对象
     * @return 根因异常
     */
    private Throwable findRootCause(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }
}
