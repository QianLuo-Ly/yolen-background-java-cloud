package com.yolen.common.response;

import com.yolen.common.enums.ResultCodeEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 统一响应体（纯 POJO，无框架依赖，留在 common 层供所有模块共用）
 */
@Getter
@Setter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Result<T> {

    /** 状态码 */
    private final int code;

    /** 提示信息 */
    private final String msg;

    /** 响应数据 */
    private final T data;

    /**
     * 成功响应，不携带数据
     * @return 成功 Result
     */
    public static <T> Result<T> ok() {
        return new Result<>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMsg(), null);
    }

    /**
     * 成功响应，携带数据
     * @param data 响应数据
     * @return 成功 Result
     */
    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMsg(), data);
    }

    /**
     * 失败响应，默认错误码和消息
     * @return 失败 Result
     */
    public static <T> Result<T> fail() {
        return new Result<>(ResultCodeEnum.ERROR.getCode(), ResultCodeEnum.ERROR.getMsg(), null);
    }

    /**
     * 失败响应，自定义消息
     * @param msg 错误消息
     * @return 失败 Result
     */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(ResultCodeEnum.ERROR.getCode(), msg, null);
    }

    /**
     * 失败响应，使用枚举错误码
     * @param code 结果状态码枚举
     * @return 失败 Result
     */
    public static <T> Result<T> fail(ResultCodeEnum code) {
        return new Result<>(code.getCode(), code.getMsg(), null);
    }

    /**
     * 失败响应，枚举错误码 + 自定义消息
     * @param code 结果状态码枚举
     * @param msg  自定义消息（覆盖枚举默认消息）
     * @return 失败 Result
     */
    public static <T> Result<T> fail(ResultCodeEnum code, String msg) {
        return new Result<>(code.getCode(), msg, null);
    }

    /**
     * 失败响应，自定义状态码和消息
     * @param code 自定义状态码
     * @param msg  自定义消息
     * @return 失败 Result
     */
    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}
