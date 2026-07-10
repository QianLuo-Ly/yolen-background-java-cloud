package com.yolen.framework.exception;

import com.yolen.common.enums.ResultCodeEnum;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 400参数错误异常
 */
public class BadRequestException extends BusinessException {

    /**
     * 构造400参数错误异常
     * @param message 异常消息
     */
    public BadRequestException(String message) {
        super(ResultCodeEnum.BAD_REQUEST, message);
    }

    /**
     * 构造400参数错误异常（带原因）
     * @param message 异常消息
     * @param cause 原始异常
     */
    public BadRequestException(String message, Throwable cause) {
        super(ResultCodeEnum.BAD_REQUEST.getCode(), message);
        if (cause != null) {
            initCause(cause);
        }
    }
}
