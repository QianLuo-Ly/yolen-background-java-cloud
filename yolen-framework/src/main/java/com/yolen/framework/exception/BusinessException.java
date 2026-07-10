package com.yolen.framework.exception;

import com.yolen.common.enums.ResultCodeEnum;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 统一业务异常基类
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 错误码 */
    private final int code;

    /**
     * 通过枚举构造业务异常
     * @param resultCode 结果码枚举
     * @param message 异常消息
     */
    public BusinessException(ResultCodeEnum resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    /**
     * 通过枚举构造业务异常（使用枚举默认消息）
     * @param resultCode 结果码枚举
     */
    public BusinessException(ResultCodeEnum resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }

    /**
     * 通过状态码构造业务异常
     * @param code 状态码
     * @param message 异常消息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造默认错误码的业务异常
     * @param message 异常消息
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCodeEnum.ERROR.getCode();
    }

    /**
     * 构造带原因的默认错误码业务异常
     * @param message 异常消息
     * @param cause 原始异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCodeEnum.ERROR.getCode();
    }
}
