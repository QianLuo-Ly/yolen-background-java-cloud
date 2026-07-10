package com.yolen.framework.handler;

import com.yolen.common.response.Result;
import com.yolen.common.enums.ResultCodeEnum;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.framework.exception.BusinessException;
import com.yolen.framework.exception.ForbiddenException;
import com.yolen.framework.exception.UnauthorizedException;
import com.yolen.framework.util.RequestUtil;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：返回自定义消息
     * @param e 业务异常
     * @return 统一失败结果
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleBusinessException(BusinessException e) {
        logBanner("业务异常", e.getCode(), e.getMessage(), null);
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 请求参数异常：400
     * @param e 请求参数异常
     * @return 统一失败结果
     */
    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBadRequestException(BadRequestException e) {
        logBanner("参数异常", ResultCodeEnum.BAD_REQUEST.getCode(), e.getMessage(), null);
        return Result.fail(ResultCodeEnum.BAD_REQUEST.getCode(), e.getMessage());
    }

    /**
     * DTO @Valid 校验失败（JSON请求体）
     * @param e 校验异常
     * @return 统一失败结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + StringUtils.COLON + f.getDefaultMessage())
                .findFirst().orElse("参数校验失败");
        logBanner("参数校验失败", ResultCodeEnum.BAD_REQUEST.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.BAD_REQUEST.getCode(), msg);
    }

    /**
     * @Valid 校验失败（Query参数/表单）
     * @param e 绑定异常
     * @return 统一失败结果
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + StringUtils.COLON + f.getDefaultMessage())
                .findFirst().orElse("参数校验失败");
        logBanner("参数校验失败", ResultCodeEnum.BAD_REQUEST.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.BAD_REQUEST.getCode(), msg);
    }

    /**
     * @Validated 校验失败（路径/Query参数）
     * @param e 约束违反异常
     * @return 统一失败结果
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleConstraintViolation(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .findFirst().orElse("参数校验失败");
        logBanner("参数校验失败", ResultCodeEnum.BAD_REQUEST.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.BAD_REQUEST.getCode(), msg);
    }

    /**
     * 未授权：401
     * @param e 未授权异常
     * @return 统一失败结果
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleUnauthorizedException(UnauthorizedException e) {
        logBanner("未授权", ResultCodeEnum.UNAUTHORIZED.getCode(), e.getMessage(), null);
        return Result.fail(ResultCodeEnum.UNAUTHORIZED.getCode(), e.getMessage());
    }

    /**
     * 无权限：403
     * @param e 禁止访问异常
     * @return 统一失败结果
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleForbiddenException(ForbiddenException e) {
        logBanner("无权限", ResultCodeEnum.FORBIDDEN.getCode(), e.getMessage(), null);
        return Result.fail(ResultCodeEnum.FORBIDDEN.getCode(), e.getMessage());
    }

    /**
     * Spring Security 权限不足
     * @param e 权限拒绝异常
     * @return 统一失败结果
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e) {
        logBanner("权限不足", ResultCodeEnum.FORBIDDEN.getCode(), "权限不足", null);
        return Result.fail(ResultCodeEnum.FORBIDDEN.getCode(), "权限不足");
    }

    /**
     * 兜底：未预期的系统异常
     * @param e 系统异常
     * @return 统一失败结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        logBanner("系统异常", ResultCodeEnum.ERROR.getCode(), e.getMessage(), sw.toString());
        return Result.fail(ResultCodeEnum.ERROR.getCode(), ResultCodeEnum.ERROR.getMsg());
    }

    /**
     * 控制台横幅打印异常摘要，预期内异常用 WARN 级别，系统异常用 ERROR 级别
     * @param type      异常类型描述
     * @param status    HTTP 状态码
     * @param message   异常消息
     * @param stackTrace 堆栈信息（可为 null）
     */
    private void logBanner(String type, int status, String message, String stackTrace) {
        String url = RequestUtil.getRequestUri();
        String clientIp = RequestUtil.getClientIp();

        if (stackTrace != null) {
            log.error("""
                            
                            ╔══════════════════════════════════════════════════════════════╗
                            ║                    💥 {} [{}]                           ║
                            ╠══════════════════════════════════════════════════════════════╣
                            ║ 请求URL : {}
                            ║ 客户端IP: {}
                            ║ 异常信息: {}
                            ║ 堆栈    :
                            {}
                            ╚══════════════════════════════════════════════════════════════╝""",
                    type, status, url, clientIp, message, stackTrace);
        } else {
            log.warn("""
                            
                            ╔══════════════════════════════════════════════════════════════╗
                            ║                    ⚠ {} [{}]                           ║
                            ╠══════════════════════════════════════════════════════════════╣
                            ║ 请求URL : {}
                            ║ 客户端IP: {}
                            ║ 异常信息: {}
                            ╚══════════════════════════════════════════════════════════════╝""",
                    type, status, url, clientIp, message);
        }
    }
}
