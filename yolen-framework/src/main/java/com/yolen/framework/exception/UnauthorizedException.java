package com.yolen.framework.exception;

import com.yolen.common.enums.ResultCodeEnum;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 401未授权异常
 */
public class UnauthorizedException extends BusinessException {

    /**
     * 构造401未授权异常
     * @param message 异常消息
     */
    public UnauthorizedException(String message) {
        super(ResultCodeEnum.UNAUTHORIZED, message);
    }
}
