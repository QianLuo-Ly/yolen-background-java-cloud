package com.yolen.common.core.response;

import com.yolen.common.core.enums.ResultCodeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 统一响应体
 */
@Getter
@Setter
public class Result<T> {

    @Schema(description = "状态码")
    private int code;

    @Schema(description = "消息")
    private String msg;

    @Schema(description = "数据")
    private T data;

    private Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 成功，不携带数据 */
    public static <T> Result<T> ok() {
        return new Result<>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMsg(), null);
    }

    /** 成功，携带数据 */
    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMsg(), data);
    }

    /** 失败，默认错误码 */
    public static <T> Result<T> fail() {
        return new Result<>(ResultCodeEnum.ERROR.getCode(), ResultCodeEnum.ERROR.getMsg(), null);
    }

    /** 失败，自定义消息 */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(ResultCodeEnum.ERROR.getCode(), msg, null);
    }

    /** 失败，使用枚举错误码 */
    public static <T> Result<T> fail(ResultCodeEnum code) {
        return new Result<>(code.getCode(), code.getMsg(), null);
    }

    /** 失败，枚举错误码 + 自定义消息（覆盖枚举默认消息） */
    public static <T> Result<T> fail(ResultCodeEnum code, String msg) {
        return new Result<>(code.getCode(), msg, null);
    }

    /** 失败，自定义状态码 + 消息 */
    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}
