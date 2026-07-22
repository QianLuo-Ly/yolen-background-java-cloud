package com.yolen.framework.handler;

import com.yolen.common.enums.ResultCodeEnum;
import com.yolen.common.response.Result;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.framework.exception.BusinessException;
import com.yolen.framework.exception.ForbiddenException;
import com.yolen.framework.exception.UnauthorizedException;
import com.yolen.framework.util.I18nUtil;
import com.yolen.framework.util.RequestUtil;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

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
                .findFirst().orElse(I18nUtil.getMessage("global.paramValidation"));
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
                .findFirst().orElse(I18nUtil.getMessage("global.paramValidation"));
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
                .findFirst().orElse(I18nUtil.getMessage("global.paramValidation"));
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
        logBanner("权限不足", ResultCodeEnum.FORBIDDEN.getCode(), I18nUtil.getMessage("global.permissionDenied"), null);
        return Result.fail(ResultCodeEnum.FORBIDDEN.getCode(), I18nUtil.getMessage("global.permissionDenied"));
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
        return Result.fail(ResultCodeEnum.ERROR.getCode(), I18nUtil.getMessage(ResultCodeEnum.ERROR.name(), ResultCodeEnum.ERROR.getMsg()));
    }

    /**
     * 请求方法不支持：405
     * @param e 方法不支持异常
     * @return 统一失败结果
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        String msg = I18nUtil.getMessage("global.methodNotSupported", e.getMethod());
        logBanner("方法不支持", ResultCodeEnum.METHOD_NOT_ALLOWED.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.METHOD_NOT_ALLOWED.getCode(), msg);
    }

    /**
     * 请求体格式错误（JSON解析失败）
     * @param e 消息不可读异常
     * @return 统一失败结果
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMessageNotReadable(HttpMessageNotReadableException e) {
        String msg = I18nUtil.getMessage("global.jsonParseError");
        logBanner("请求体格式错误", ResultCodeEnum.BAD_REQUEST.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.BAD_REQUEST.getCode(), msg);
    }

    /**
     * Content-Type不支持：415
     * @param e 媒体类型不支持异常
     * @return 统一失败结果
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<Void> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        String msg = I18nUtil.getMessage("global.mediaTypeNotSupported", e.getContentType());
        logBanner("媒体类型不支持", ResultCodeEnum.UNSUPPORTED_MEDIA_TYPE.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.UNSUPPORTED_MEDIA_TYPE.getCode(), msg);
    }

    /**
     * 资源不存在：404
     * @param e 资源未找到异常
     * @return 统一失败结果
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNoResourceFound(NoResourceFoundException e) {
        String msg = I18nUtil.getMessage("global.resourceNotFound", e.getResourcePath());
        logBanner("资源不存在", ResultCodeEnum.NOT_FOUND.getCode(), msg, null);
        return Result.fail(ResultCodeEnum.NOT_FOUND.getCode(), msg);
    }

    /**
     * 文件上传超限：413
     * @param e 上传超限异常
     * @return 统一失败结果
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        logBanner("文件过大", ResultCodeEnum.PAYLOAD_TOO_LARGE.getCode(), ResultCodeEnum.PAYLOAD_TOO_LARGE.getMsg(), null);
        return Result.fail(ResultCodeEnum.PAYLOAD_TOO_LARGE.getCode(), I18nUtil.getMessage(ResultCodeEnum.PAYLOAD_TOO_LARGE.name(), ResultCodeEnum.PAYLOAD_TOO_LARGE.getMsg()));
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
