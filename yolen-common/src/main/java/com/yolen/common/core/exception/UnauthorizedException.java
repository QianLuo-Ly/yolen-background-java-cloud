package com.yolen.common.core.exception;

import com.yolen.common.core.enums.ResultCodeEnum;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 401未授权异常
 **/
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(ResultCodeEnum.UNAUTHORIZED, message);
    }
}
