package com.yolen.framework.exception;

import com.yolen.common.enums.ResultCodeEnum;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 403禁止访问异常
 **/
public class ForbiddenException extends BusinessException {

    public ForbiddenException(String message) {
        super(ResultCodeEnum.FORBIDDEN, message);
    }
}
