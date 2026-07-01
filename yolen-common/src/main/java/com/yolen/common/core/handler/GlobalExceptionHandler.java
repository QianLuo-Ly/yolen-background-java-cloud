package com.yolen.common.core.handler;

import com.yolen.common.core.response.Result;
import com.yolen.common.core.enums.ResultCodeEnum;
import com.yolen.common.core.exception.BadRequestException;
import com.yolen.common.core.exception.BusinessException;
import com.yolen.common.core.exception.ForbiddenException;
import com.yolen.common.core.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：返回自定义消息 */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /** 请求参数异常：400 */
    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBadRequestException(BadRequestException e) {
        log.warn("参数异常: {}", e.getMessage());
        return Result.fail(ResultCodeEnum.BAD_REQUEST.getCode(), e.getMessage());
    }

    /** 未授权：401 */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleUnauthorizedException(UnauthorizedException e) {
        log.warn("未授权: {}", e.getMessage());
        return Result.fail(ResultCodeEnum.UNAUTHORIZED.getCode(), e.getMessage());
    }

    /** 无权限：403 */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleForbiddenException(ForbiddenException e) {
        log.warn("无权限: {}", e.getMessage());
        return Result.fail(ResultCodeEnum.FORBIDDEN.getCode(), e.getMessage());
    }

    /** 兜底：未预期的系统异常 */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(ResultCodeEnum.ERROR.getCode(), ResultCodeEnum.ERROR.getMsg());
    }
}
