package com.yolen.common.core.exception;

import com.yolen.common.core.enums.ResultCodeEnum;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 400参数错误异常
 **/
public class BadRequestException extends BusinessException {

    public BadRequestException(String message) {
        super(ResultCodeEnum.BAD_REQUEST, message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(ResultCodeEnum.BAD_REQUEST.getCode(), message);
        if (cause != null) {
            initCause(cause);
        }
    }
}
